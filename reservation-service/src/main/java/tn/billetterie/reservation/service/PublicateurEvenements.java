package tn.billetterie.reservation.service;

import jakarta.jms.*;
import org.apache.activemq.ActiveMQConnectionFactory;
import tn.billetterie.commun.*;
import tn.billetterie.reservation.model.MessageSortant;

/** Envoie les messages de l'outbox au broker ; ils sont conservés tant que l'envoi échoue. */
public class PublicateurEvenements implements Runnable {
    private final Jpa jpa = new Jpa("reservations");
    private final ActiveMQConnectionFactory fabrique =
            new ActiveMQConnectionFactory(Config.get("BROKER_URL", "tcp://localhost:61616"));

    @Override
    public void run() {
        try {
            var liste = jpa.tx(em -> em.createQuery("from MessageSortant m where m.envoye = false",
                    MessageSortant.class).setMaxResults(100).getResultList());
            if (liste.isEmpty()) return;
            try (Connection c = fabrique.createConnection()) {
                Session s = c.createSession(false, Session.AUTO_ACKNOWLEDGE);
                MessageProducer producteur = s.createProducer(s.createQueue("reservations.evenements"));
                for (MessageSortant m : liste) {
                    producteur.send(s.createTextMessage(m.getContenu()));
                    jpa.tx(em -> { em.find(MessageSortant.class, m.getEventId()).marquerEnvoye(); return null; });
                }
            }
        } catch (Exception e) {
            System.err.println("Publication différée : " + e.getMessage());
        }
    }
}
