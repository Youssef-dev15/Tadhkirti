package tn.billetterie.broker;

import org.apache.activemq.broker.BrokerService;

/** Broker de messages ActiveMQ embarqué (rien à installer). */
public class Main {
    public static void main(String[] args) throws Exception {
        BrokerService broker = new BrokerService();
        broker.setBrokerName("billetterie");
        broker.setDataDirectory("data/broker");
        broker.setUseJmx(false);
        broker.addConnector("tcp://0.0.0.0:61616");
        broker.start();
        System.out.println("broker ActiveMQ démarré sur le port 61616");
        broker.waitUntilStopped();
    }
}
