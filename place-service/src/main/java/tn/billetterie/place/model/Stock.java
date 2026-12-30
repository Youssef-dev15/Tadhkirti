package tn.billetterie.place.model;

import jakarta.persistence.*;

@Entity @Table(name = "stocks")
public class Stock {
    @Id private Long evenementId;
    private int capacite;
    private int bloquees;
    private int vendues;

    protected Stock() {}
    public Stock(Long evenementId, int capacite) { this.evenementId = evenementId; this.capacite = capacite; }
    public Long getEvenementId() { return evenementId; }
    public int getCapacite() { return capacite; }
    public int getBloquees() { return bloquees; }
    public int getVendues() { return vendues; }
    public int getDisponibles() { return capacite - bloquees - vendues; }
    public void setCapacite(int capacite) { this.capacite = capacite; }
}
