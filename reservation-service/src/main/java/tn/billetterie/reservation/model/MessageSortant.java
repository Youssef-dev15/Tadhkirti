package tn.billetterie.reservation.model;

import jakarta.persistence.*;

/** Boîte d'envoi (outbox) : l'événement est écrit dans la même transaction que la réservation. */
@Entity @Table(name = "outbox")
public class MessageSortant {
    @Id private String eventId;
    @Column(length = 2000) private String contenu;
    private boolean envoye;

    protected MessageSortant() {}
    public MessageSortant(String eventId, String contenu) { this.eventId = eventId; this.contenu = contenu; }
    public String getEventId() { return eventId; }
    public String getContenu() { return contenu; }
    public void marquerEnvoye() { this.envoye = true; }
}
