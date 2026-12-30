package tn.billetterie.facturation.service;

import java.time.LocalDate;
import tn.billetterie.commun.Jpa;
import tn.billetterie.facturation.model.Facture;

public class FacturationService {
    private final Jpa jpa = new Jpa("factures");

    /** Idempotent : une seule facture par référence. */
    public Facture generer(String reference, String email, double montant) {
        return jpa.tx(em -> em.createQuery("from Facture f where f.reference = :r", Facture.class)
                .setParameter("r", reference).getResultStream().findFirst().orElseGet(() -> {
                    Facture f = new Facture(reference, email, montant, LocalDate.now().toString());
                    em.persist(f);
                    return f;
                }));
    }

    public Facture consulter(long id) throws FactureIntrouvableFault {
        Facture f = jpa.tx(em -> em.find(Facture.class, id));
        if (f == null) throw new FactureIntrouvableFault("Facture introuvable : " + id);
        return f;
    }
}
