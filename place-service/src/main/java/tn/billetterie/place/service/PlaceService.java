package tn.billetterie.place.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import tn.billetterie.commun.*;
import tn.billetterie.place.model.*;

/**
 * Gestion des places. La ligne du stock est verrouillée (PESSIMISTIC_WRITE) pendant
 * chaque opération : deux acheteurs ne peuvent jamais obtenir la même place.
 */
public class PlaceService {
    private final Jpa jpa = new Jpa("places");
    private final int dureeSecondes = Integer.parseInt(Config.get("DUREE_BLOCAGE", "120"));

    public Stock creer(long evenementId, int capacite) {
        return jpa.tx(em -> {
            if (em.find(Stock.class, evenementId) != null) throw new ApiException(409, "Stock déjà créé");
            Stock s = new Stock(evenementId, capacite);
            em.persist(s);
            return s;
        });
    }

    public Stock consulter(long evenementId) { return jpa.tx(em -> stock(em, evenementId, LockModeType.NONE)); }

    public Stock changerCapacite(long evenementId, int capacite) {
        return jpa.tx(em -> {
            Stock s = verrouiller(em, evenementId);
            if (capacite < s.getBloquees() + s.getVendues())
                throw new ApiException(409, "Capacité inférieure aux places déjà prises");
            s.setCapacite(capacite);
            return s;
        });
    }

    public void supprimer(long evenementId) {
        jpa.tx(em -> {
            Stock s = verrouiller(em, evenementId);
            if (s.getBloquees() + s.getVendues() > 0) throw new ApiException(409, "Des places sont déjà réservées");
            em.remove(s);
            return null;
        });
    }

    public Blocage reserver(long reservationId, long evenementId, int quantite) {
        return jpa.tx(em -> {
            verrouiller(em, evenementId);
            Blocage existant = em.find(Blocage.class, reservationId);
            if (existant != null) return existant;                 // idempotent
            int n = em.createQuery("update Stock s set s.bloquees = s.bloquees + :n where s.evenementId = :e "
                            + "and s.capacite - s.bloquees - s.vendues >= :n")
                    .setParameter("n", quantite).setParameter("e", evenementId).executeUpdate();
            if (n == 0) throw new ApiException(409, "Plus assez de places disponibles");
            Blocage b = new Blocage(reservationId, evenementId, quantite, Instant.now().plusSeconds(dureeSecondes));
            em.persist(b);
            return b;
        });
    }

    public Blocage confirmer(long reservationId) {
        return changer(reservationId, (em, b) -> {
            if (b.getStatut().equals("CONFIRME")) return;
            if (b.getStatut().equals("LIBERE")) throw new ApiException(409, "Blocage expiré ou libéré");
            deplacer(em, b.getEvenementId(), -b.getQuantite(), b.getQuantite());
            b.setStatut("CONFIRME");
        });
    }

    public Blocage liberer(long reservationId) {
        return changer(reservationId, (em, b) -> {
            if (b.getStatut().equals("BLOQUE")) deplacer(em, b.getEvenementId(), -b.getQuantite(), 0);
            else if (b.getStatut().equals("CONFIRME")) deplacer(em, b.getEvenementId(), 0, -b.getQuantite());
            b.setStatut("LIBERE");
        });
    }

    /** Libère les blocages abandonnés (appelée périodiquement). */
    public void libererExpires() {
        var ids = jpa.tx(em -> em.createQuery(
                "select b.reservationId from Blocage b where b.statut = 'BLOQUE' and b.expireLe < :t", Long.class)
                .setParameter("t", Instant.now()).getResultList());
        for (Long id : ids) {
            changer(id, (em, b) -> {
                if (b.getStatut().equals("BLOQUE") && b.getExpireLe().isBefore(Instant.now())) {
                    deplacer(em, b.getEvenementId(), -b.getQuantite(), 0);
                    b.setStatut("LIBERE");
                }
            });
        }
    }

    private interface Action { void appliquer(EntityManager em, Blocage b); }

    private Blocage changer(long reservationId, Action action) {
        return jpa.tx(em -> {
            Blocage b = em.find(Blocage.class, reservationId);
            if (b == null) throw new ApiException(404, "Blocage introuvable");
            verrouiller(em, b.getEvenementId());
            em.refresh(b);                      // relit l'état une fois le verrou obtenu
            action.appliquer(em, b);
            return b;
        });
    }

    private static void deplacer(EntityManager em, long evenementId, int bloquees, int vendues) {
        em.createQuery("update Stock s set s.bloquees = s.bloquees + :b, s.vendues = s.vendues + :v "
                        + "where s.evenementId = :e")
                .setParameter("b", bloquees).setParameter("v", vendues)
                .setParameter("e", evenementId).executeUpdate();
    }

    private static Stock verrouiller(EntityManager em, long id) { return stock(em, id, LockModeType.PESSIMISTIC_WRITE); }

    private static Stock stock(EntityManager em, long id, LockModeType mode) {
        Stock s = em.find(Stock.class, id, mode);
        if (s == null) throw new ApiException(404, "Aucun stock pour cet événement");
        return s;
    }
}
