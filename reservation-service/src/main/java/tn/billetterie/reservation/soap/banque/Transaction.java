package tn.billetterie.reservation.soap.banque;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
public class Transaction {
    private String reference;
    private String transactionId;
    private double montant;
    private String statut;
    public String getReference() { return reference; }
    public String getTransactionId() { return transactionId; }
    public double getMontant() { return montant; }
    public String getStatut() { return statut; }
}
