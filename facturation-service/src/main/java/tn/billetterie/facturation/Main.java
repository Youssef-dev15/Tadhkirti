package tn.billetterie.facturation;

import jakarta.xml.ws.Endpoint;
import java.util.concurrent.Executors;
import tn.billetterie.commun.Config;
import tn.billetterie.facturation.resource.FacturationEndpoint;
import tn.billetterie.facturation.service.FacturationService;

public class Main {
    public static void main(String[] args) throws Exception {
        Endpoint e = Endpoint.create(new FacturationEndpoint(new FacturationService()));
        e.setExecutor(Executors.newFixedThreadPool(32));
        String url = "http://" + Config.get("HOTE", "localhost") + ":" + Config.get("PORT", "8086") + "/facturation";
        e.publish(url);
        System.out.println("facturation-service (SOAP) démarré : " + url + "?wsdl");
    }
}
