package tn.billetterie.notification.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "notifications")
public class Notification {
    @Id private String evenementId;     // identifiant du message : évite les doublons
    private String type;
    private String email;
    @Column(length = 500) private String message;
    private Instant envoyeeLe;

    protected Notification() {}
    public Notification(String evenementId, String type, String email, String message) {
        this.evenementId = evenementId; this.type = type; this.email = email;
        this.message = message; this.envoyeeLe = Instant.now();
    }
    public String getEvenementId() { return evenementId; }
    public String getType() { return type; }
    public String getEmail() { return email; }
    public String getMessage() { return message; }
    public Instant getEnvoyeeLe() { return envoyeeLe; }
}
