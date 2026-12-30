package tn.billetterie.evenement.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import tn.billetterie.commun.*;
import tn.billetterie.evenement.model.Evenement;
import static tn.billetterie.commun.Requete.*;

public class EvenementService {
    private final Jpa jpa = new Jpa("evenements");
    private final String places = Config.get("PLACE_URL", "http://localhost:8083");

    public Map<String, Object> rechercher(String q, String categorie, int page, int taille) {
        if (page < 1 || taille < 1 || taille > 100) throw new ApiException(400, "page >= 1 et 1 <= taille <= 100");
        String filtre = " from Evenement e where lower(e.titre) like :q and (:c = '' or lower(e.categorie) = :c)";
        String motif = "%" + q.toLowerCase() + "%";
        return jpa.tx(em -> {
            long total = em.createQuery("select count(e)" + filtre, Long.class)
                    .setParameter("q", motif).setParameter("c", categorie.toLowerCase()).getSingleResult();
            var contenu = em.createQuery(filtre.trim() + " order by e.id", Evenement.class)
                    .setParameter("q", motif).setParameter("c", categorie.toLowerCase())
                    .setFirstResult((page - 1) * taille).setMaxResults(taille).getResultList();
            return Map.of("page", page, "taille", taille, "total", total, "contenu", contenu);
        });
    }

    public Evenement trouver(long id) {
        Evenement e = jpa.tx(em -> em.find(Evenement.class, id));
        if (e == null) throw new ApiException(404, "Événement introuvable");
        return e;
    }

    public Evenement creer(JsonNode c) {
        Evenement e = new Evenement();
        remplir(e, c);
        e.setCapacite(entier(c, "capacite"));
        jpa.tx(em -> { em.persist(e); return null; });
        try {
            Appel.json("POST", places + "/stocks", Map.of("evenementId", e.getId(), "capacite", e.getCapacite()));
        } catch (ApiException ex) {
            // Compensation : pas d'événement sans stock
            jpa.tx(em -> { em.remove(em.find(Evenement.class, e.getId())); return null; });
            throw ex;
        }
        return e;
    }

    public Evenement modifier(long id, JsonNode c) {
        trouver(id);
        return jpa.tx(em -> { Evenement e = em.find(Evenement.class, id); remplir(e, c); return e; });
    }

    public void supprimer(long id) {
        trouver(id);
        Appel.json("DELETE", places + "/stocks/" + id, null);   // refusé (409) si des places sont prises
        jpa.tx(em -> { em.remove(em.find(Evenement.class, id)); return null; });
    }

    private static void remplir(Evenement e, JsonNode c) {
        LocalDate date;
        try { date = LocalDate.parse(texte(c, "dateEvenement")); }
        catch (DateTimeParseException ex) { throw new ApiException(400, "Date attendue : AAAA-MM-JJ"); }
        e.modifier(texte(c, "titre"), texte(c, "categorie"), texte(c, "lieu"), date, positif(c, "prix"));
    }
}
