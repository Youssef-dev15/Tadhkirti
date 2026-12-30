package tn.billetterie.evenement.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name = "evenements")
public class Evenement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String titre;
    private String categorie;
    private String lieu;
    private LocalDate dateEvenement;
    private double prix;
    private int capacite;

    public Long getId() { return id; }
    public String getTitre() { return titre; }
    public String getCategorie() { return categorie; }
    public String getLieu() { return lieu; }
    public LocalDate getDateEvenement() { return dateEvenement; }
    public double getPrix() { return prix; }
    public int getCapacite() { return capacite; }
    public void modifier(String titre, String categorie, String lieu, LocalDate date, double prix) {
        this.titre = titre; this.categorie = categorie; this.lieu = lieu;
        this.dateEvenement = date; this.prix = prix;
    }
    public void setCapacite(int capacite) { this.capacite = capacite; }
}
