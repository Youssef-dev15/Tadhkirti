package tn.billetterie.reservation.soap.facturation;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
public class Facture {
    private Long id;
    private String reference;
    private String clientEmail;
    private double montant;
    private String dateEmission;
    public Long getId() { return id; }
    public String getReference() { return reference; }
    public String getClientEmail() { return clientEmail; }
    public double getMontant() { return montant; }
    public String getDateEmission() { return dateEmission; }
}
