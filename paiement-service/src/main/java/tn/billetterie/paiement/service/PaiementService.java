package tn.billetterie.paiement.service;

import java.util.UUID;
import tn.billetterie.commun.Jpa;
import tn.billetterie.paiement.model.Transaction;

/**
 * Règles de la banque simulée :
 *  - carte invalide si elle n'a pas 16 chiffres ou échoue au contrôle de Luhn ;
 *  - fonds insuffisants pour la carte 4000000000000002 ou au-delà de 5000 DT.
 */
public class PaiementService {
    private final Jpa jpa = new Jpa("paiements");

    public Transaction autoriser(String reference, String carte, double montant)
            throws CarteInvalideFault, FondsInsuffisantFault {
        Transaction existante = chercher(reference);
        if (existante != null) return existante;       // idempotent, y compris après annulation
        if (carte == null || !carte.matches("[0-9]{16}") || !luhn(carte))
            throw new CarteInvalideFault("Carte bancaire invalide");
        if (montant <= 0 || montant > 5000 || carte.equals("4000000000000002"))
            throw new FondsInsuffisantFault("Fonds insuffisants");
        Transaction t = new Transaction(reference, "TX-" + UUID.randomUUID(), montant, "AUTORISE");
        jpa.tx(em -> { em.persist(t); return null; });
        return t;
    }

    /** Annule ; une référence inconnue est enregistrée ANNULE pour bloquer une autorisation tardive. */
    public Transaction annuler(String reference) {
        return jpa.tx(em -> {
            Transaction t = em.find(Transaction.class, reference);
            if (t == null) { t = new Transaction(reference, "", 0, "ANNULE"); em.persist(t); }
            else t.setStatut("ANNULE");
            return t;
        });
    }

    public String statut(String reference) {
        Transaction t = chercher(reference);
        return t == null ? "INCONNU" : t.getStatut();
    }

    private Transaction chercher(String reference) { return jpa.tx(em -> em.find(Transaction.class, reference)); }

    private static boolean luhn(String n) {
        int somme = 0;
        for (int i = 0; i < n.length(); i++) {
            int c = n.charAt(n.length() - 1 - i) - '0';
            if (i % 2 == 1) { c *= 2; if (c > 9) c -= 9; }
            somme += c;
        }
        return somme % 10 == 0;
    }
}
