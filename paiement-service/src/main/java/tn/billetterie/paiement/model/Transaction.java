package tn.billetterie.paiement.model;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.*;

/** Statuts : AUTORISE, ANNULE. La référence (ex. RES-12) est unique. */
@Entity @Table(name = "transactions")
@XmlAccessorType(XmlAccessType.FIELD)
public class Transaction {
    @Id private String reference;
    private String transactionId;
    private double montant;
    private String statut;

    public Transaction() {}
    public Transaction(String reference, String transactionId, double montant, String statut) {
        this.reference = reference; this.transactionId = transactionId;
        this.montant = montant; this.statut = statut;
    }
    public String getReference() { return reference; }
    public String getTransactionId() { return transactionId; }
    public double getMontant() { return montant; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
