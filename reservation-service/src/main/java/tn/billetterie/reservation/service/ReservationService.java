package tn.billetterie.reservation.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import tn.billetterie.commun.*;
import tn.billetterie.reservation.model.*;
import tn.billetterie.reservation.soap.ClientsSoap;
import tn.billetterie.reservation.soap.banque.*;

/** Orchestrateur de la saga de réservation. */
public class ReservationService {
    private final Jpa jpa = new Jpa("reservations");
    private final ClientsSoap soap = new ClientsSoap();
    private final String evenements = Config.get("EVENEMENT_URL", "http://localhost:8082");
    private final String places = Config.get("PLACE_URL", "http://localhost:8083");
    private final boolean modeDemo = Boolean.parseBoolean(Config.get("MODE_DEMO", "true"));
    /** Contrôle d'affluence : nombre maximal de sagas en parallèle. */
    private final Semaphore admission = new Semaphore(Integer.parseInt(Config.get("MAX_SIMULTANE", "30")), true);

    public record Resultat(boolean nouvelle, Reservation reservation) {}

    public Resultat reserver(Jwt.Utilisateur u, long evenementId, int quantite, String carte,
                             String cle, String panne) {
        if (quantite > 6) throw new ApiException(400, "6 places maximum par réservation");
        Reservation deja = parCle(u.id(), cle);
        if (deja != null) return new Resultat(false, deja);
        try {
            if (!admission.tryAcquire(3, TimeUnit.SECONDS))
                throw new ApiException(503, "Forte affluence, réessayez dans quelques secondes");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(503, "Requête interrompue");
        }
        try {
            return saga(u, evenementId, quantite, carte, cle, modeDemo ? panne : "");
        } finally {
            admission.release();
        }
    }

    private Resultat saga(Jwt.Utilisateur u, long evenementId, int quantite, String carte,
                          String cle, String panne) {
        JsonNode evt = Appel.json("GET", evenements + "/evenements/" + evenementId, null);
        double montant = evt.path("prix").asDouble() * quantite;

        // 1. Créer la réservation EN_ATTENTE
        Reservation r = new Reservation(u.id(), u.email(), evenementId, quantite, montant, cle);
        try {
            jpa.tx(em -> { em.persist(r); return null; });
        } catch (RuntimeException e) {          // deux requêtes simultanées avec la même clé
            Reservation autre = parCle(u.id(), cle);
            if (autre != null) return new Resultat(false, autre);
            throw e;
        }
        long id = r.getId();
        String ref = "RES-" + id;

        // 2. Bloquer les places
        try {
            Appel.json("POST", places + "/blocages",
                    Map.of("reservationId", id, "evenementId", evenementId, "quantite", quantite));
        } catch (ApiException e) {
            throw echec(id, e.getCode(), e.getMessage());
        }

        // 3. Autoriser le paiement (SOAP)
        String transaction;
        try {
            transaction = soap.paiement().autoriserPaiement(ref, carte, montant).getTransactionId();
            if ("PAIEMENT_TIMEOUT".equals(panne)) throw new IllegalStateException("Réponse perdue (simulation)");
        } catch (CarteInvalideFault e) {
            throw echec(id, 400, e.getMessage());
        } catch (FondsInsuffisantFault e) {
            throw echec(id, 402, e.getMessage());
        } catch (RuntimeException e) {
            transaction = verifierPaiement(ref);    // la banque a-t-elle débité malgré tout ?
            if (transaction == null) throw echec(id, 503, "Service de paiement indisponible");
        }
        String tx = transaction;
        jpa.tx(em -> { em.find(Reservation.class, id).setTransactionId(tx); return null; });

        // 4. Confirmer les places
        try {
            if ("CONFIRMATION".equals(panne)) Appel.json("DELETE", places + "/blocages/" + id, null);
            Appel.json("PUT", places + "/blocages/" + id + "/confirmation", null);
        } catch (ApiException e) {
            throw echec(id, e.getCode(), "Confirmation des places impossible : " + e.getMessage());
        }

        // 5. Générer la facture (3 tentatives, puis traitement manuel)
        Long factureId = facturer(ref, u.email(), montant, "FACTURATION".equals(panne));

        // 6. Réservation CONFIRMEE + événement, dans la même transaction
        Reservation finale = jpa.tx(em -> {
            Reservation x = em.find(Reservation.class, id);
            if (!x.getStatut().equals("EN_ATTENTE")) throw new ApiException(409, "Réservation déjà traitée");
            x.setStatut("CONFIRMEE");
            x.setFacture(factureId, factureId == null ? "A_TRAITER_MANUELLEMENT" : "GENEREE");
            em.persist(message("ReservationConfirmee", x));
            return x;
        });
        return new Resultat(true, finale);
    }

    private String verifierPaiement(String ref) {
        try {
            Paiement banque = soap.paiement();
            if (!"AUTORISE".equals(banque.consulterStatut(ref))) return null;
            return banque.autoriserPaiement(ref, "", 0).getTransactionId();   // idempotent : relit la transaction
        } catch (Exception e) { return null; }
    }

    private Long facturer(String ref, String email, double montant, boolean panne) {
        for (int essai = 1; essai <= 3; essai++) {
            try {
                if (panne) throw new IllegalStateException("Facturation indisponible (simulation)");
                return soap.facturation().genererFacture(ref, email, montant).getId();
            } catch (RuntimeException e) {
                System.err.println("Facture " + ref + ", essai " + essai + " : " + e.getMessage());
                try { Thread.sleep(300L * essai); } catch (InterruptedException i) { Thread.currentThread().interrupt(); }
            }
        }
        return null;
    }

    public Reservation refacturer(long id) {
        Reservation r = trouver(id);
        if (!r.getStatut().equals("CONFIRMEE")) throw new ApiException(409, "Réservation non confirmée");
        Long f = facturer("RES-" + id, r.getEmail(), r.getMontant(), false);
        if (f == null) throw new ApiException(503, "Facturation toujours indisponible");
        return jpa.tx(em -> { Reservation x = em.find(Reservation.class, id); x.setFacture(f, "GENEREE"); return x; });
    }

    private ApiException echec(long id, int code, String motif) {
        compenser(id, motif);
        return new ApiException(code, motif + " (réservation n°" + id + " annulée ou en cours d'annulation)");
    }

    /** Annule le paiement et libère les places. Les deux opérations sont idempotentes. */
    private Reservation compenser(long id, String motif) {
        boolean ok = true;
        try { soap.paiement().annulerPaiement("RES-" + id); }
        catch (Exception e) { ok = false; }
        try { Appel.json("DELETE", places + "/blocages/" + id, null); }
        catch (ApiException e) { if (e.getCode() != 404) ok = false; }
        boolean complet = ok;
        return jpa.tx(em -> {
            Reservation r = em.find(Reservation.class, id);
            r.setMotif(motif);
            r.setStatut(complet ? "ANNULEE" : "A_COMPENSER");
            if (complet) em.persist(message("ReservationAnnulee", r));
            return r;
        });
    }

    /** Reprise : compensations échouées et sagas interrompues par une panne. */
    public void reprendre() {
        var liste = jpa.tx(em -> em.createQuery("from Reservation r where r.statut = 'A_COMPENSER' "
                        + "or (r.statut = 'EN_ATTENTE' and r.creeLe < :t)", Reservation.class)
                .setParameter("t", Instant.now().minusSeconds(180)).getResultList());
        for (Reservation r : liste)
            compenser(r.getId(), r.getMotif() == null ? "Traitement interrompu" : r.getMotif());
    }

    private static MessageSortant message(String type, Reservation r) {
        String eventId = UUID.randomUUID().toString();
        return new MessageSortant(eventId, Json.ecrire(Map.of("eventId", eventId, "type", type,
                "reservationId", r.getId(), "email", r.getEmail(),
                "motif", r.getMotif() == null ? "" : r.getMotif())));
    }

    private Reservation parCle(long clientId, String cle) {
        if (cle == null) return null;
        return jpa.tx(em -> em.createQuery("from Reservation r where r.clientId = :c and r.cleIdempotence = :k",
                        Reservation.class).setParameter("c", clientId).setParameter("k", cle)
                .getResultStream().findFirst().orElse(null));
    }

    public List<Reservation> lister(Jwt.Utilisateur u) {
        return jpa.tx(em -> {
            if (u.admin()) return em.createQuery("from Reservation r order by r.id", Reservation.class).getResultList();
            return em.createQuery("from Reservation r where r.clientId = :c order by r.id", Reservation.class)
                    .setParameter("c", u.id()).getResultList();
        });
    }

    public Reservation trouver(long id) {
        Reservation r = jpa.tx(em -> em.find(Reservation.class, id));
        if (r == null) throw new ApiException(404, "Réservation introuvable");
        return r;
    }

    public Reservation annuler(long id) {
        Reservation r = trouver(id);
        if (r.getStatut().equals("EN_ATTENTE")) throw new ApiException(409, "Réservation en cours de traitement");
        if (!r.getStatut().equals("CONFIRMEE")) return r;
        return compenser(id, "Annulation demandée par le client");
    }
}
