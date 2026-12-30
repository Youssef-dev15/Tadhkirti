package tn.billetterie.reservation.model;

import jakarta.persistence.*;
import java.time.Instant;

/** Statuts : EN_ATTENTE, CONFIRMEE, ANNULEE, A_COMPENSER. Le numéro de carte n'est jamais stocké. */
@Entity @Table(name = "reservations",
        uniqueConstraints = @UniqueConstraint(columnNames = {"clientId", "cleIdempotence"}))
public class Reservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long clientId;
    private String email;
    private Long evenementId;
    private int quantite;
    private double montant;
    private String statut = "EN_ATTENTE";
    @Column(length = 500) private String motif;
    private String transactionId;
    private Long factureId;
    private String factureStatut;
    private String cleIdempotence;
    private Instant creeLe = Instant.now();

    protected Reservation() {}
    public Reservation(Long clientId, String email, Long evenementId, int quantite, double montant, String cle) {
        this.clientId = clientId; this.email = email; this.evenementId = evenementId;
        this.quantite = quantite; this.montant = montant; this.cleIdempotence = cle;
    }
    public Long getId() { return id; }
    public Long getClientId() { return clientId; }
    public String getEmail() { return email; }
    public Long getEvenementId() { return evenementId; }
    public int getQuantite() { return quantite; }
    public double getMontant() { return montant; }
    public String getStatut() { return statut; }
    public String getMotif() { return motif; }
    public String getTransactionId() { return transactionId; }
    public Long getFactureId() { return factureId; }
    public String getFactureStatut() { return factureStatut; }
    public Instant getCreeLe() { return creeLe; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setMotif(String motif) { this.motif = motif; }
    public void setTransactionId(String t) { this.transactionId = t; }
    public void setFacture(Long id, String statut) { this.factureId = id; this.factureStatut = statut; }
}
