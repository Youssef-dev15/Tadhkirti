package tn.billetterie.client.model;

import jakarta.persistence.*;

@Entity @Table(name = "clients")
public class Client {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String nom;
    @Column(unique = true, nullable = false) private String email;
    private String motDePasse;   // empreinte PBKDF2, jamais renvoyée
    private String role;

    protected Client() {}
    public Client(String nom, String email, String motDePasse, String role) {
        this.nom = nom; this.email = email; this.motDePasse = motDePasse; this.role = role;
    }
    public Long getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    @com.fasterxml.jackson.annotation.JsonIgnore public String getMotDePasse() { return motDePasse; }
}
