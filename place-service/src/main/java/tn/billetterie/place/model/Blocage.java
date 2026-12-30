package tn.billetterie.place.model;

import jakarta.persistence.*;
import java.time.Instant;

/** Places bloquées pour une réservation. Statuts : BLOQUE, CONFIRME, LIBERE. */
@Entity @Table(name = "blocages")
public class Blocage {
    @Id private Long reservationId;
    private Long evenementId;
    private int quantite;
    private String statut;
    private Instant expireLe;

    protected Blocage() {}
    public Blocage(Long reservationId, Long evenementId, int quantite, Instant expireLe) {
        this.reservationId = reservationId; this.evenementId = evenementId;
        this.quantite = quantite; this.expireLe = expireLe; this.statut = "BLOQUE";
    }
    public Long getReservationId() { return reservationId; }
    public Long getEvenementId() { return evenementId; }
    public int getQuantite() { return quantite; }
    public String getStatut() { return statut; }
    public Instant getExpireLe() { return expireLe; }
    public void setStatut(String statut) { this.statut = statut; }
}
