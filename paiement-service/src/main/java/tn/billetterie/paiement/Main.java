package tn.billetterie.paiement;

import jakarta.xml.ws.Endpoint;
import java.util.concurrent.Executors;
import tn.billetterie.commun.Config;
import tn.billetterie.paiement.resource.PaiementEndpoint;
import tn.billetterie.paiement.service.PaiementService;

public class Main {
    public static void main(String[] args) throws Exception {
        Endpoint e = Endpoint.create(new PaiementEndpoint(new PaiementService()));
        e.setExecutor(Executors.newFixedThreadPool(32));
        String url = "http://" + Config.get("HOTE", "localhost") + ":" + Config.get("PORT", "8085") + "/paiement";
        e.publish(url);
        System.out.println("paiement-service (SOAP) démarré : " + url + "?wsdl");
    }
}
