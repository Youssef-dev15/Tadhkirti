package tn.billetterie.notification.service;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.jms.*;
import java.util.List;
import org.apache.activemq.ActiveMQConnectionFactory;
import tn.billetterie.commun.*;
import tn.billetterie.notification.model.Notification;

/** Consommateur d'événements : simule l'envoi d'e-mails. */
public class NotificationService {
    private final Jpa jpa = new Jpa("notifications");

    public void ecouter() throws JMSException {
        String url = Config.get("BROKER_URL", "failover:(tcp://localhost:61616)");
        Connection connexion = new ActiveMQConnectionFactory(url).createConnection();
        Session session = connexion.createSession(false, Session.CLIENT_ACKNOWLEDGE);
        session.createConsumer(session.createQueue("reservations.evenements")).setMessageListener(message -> {
            try {
                traiter(Json.lire(((TextMessage) message).getText()));
                message.acknowledge();          // acquitté seulement après enregistrement
            } catch (Exception e) {
                System.err.println("Message non traité : " + e.getMessage());
                try { session.recover(); } catch (JMSException ignore) { }
            }
        });
        connexion.start();
    }

    private void traiter(JsonNode e) {
        String id = e.path("eventId").asText();
        String type = e.path("type").asText();
        String email = e.path("email").asText();
        String texte = "Réservation n°" + e.path("reservationId").asLong()
                + (type.equals("ReservationConfirmee") ? " confirmée." : " annulée : " + e.path("motif").asText());
        jpa.tx(em -> {
            if (em.find(Notification.class, id) == null) {
                em.persist(new Notification(id, type, email, texte));
                System.out.println("[E-MAIL simulé] à " + email + " : " + texte);
            }
            return null;
        });
    }

    public List<Notification> lister() {
        return jpa.tx(em -> em.createQuery("from Notification n order by n.envoyeeLe desc", Notification.class)
                .setMaxResults(100).getResultList());
    }
}
