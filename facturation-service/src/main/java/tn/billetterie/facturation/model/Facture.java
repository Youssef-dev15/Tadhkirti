package tn.billetterie.facturation.model;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.*;

@Entity @Table(name = "factures")
@XmlAccessorType(XmlAccessType.FIELD)
public class Facture {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(unique = true) private String reference;
    private String clientEmail;
    private double montant;
    private String dateEmission;

    public Facture() {}
    public Facture(String reference, String clientEmail, double montant, String dateEmission) {
        this.reference = reference; this.clientEmail = clientEmail;
        this.montant = montant; this.dateEmission = dateEmission;
    }
    public Long getId() { return id; }
}
