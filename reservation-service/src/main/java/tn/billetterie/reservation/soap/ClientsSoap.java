package tn.billetterie.reservation.soap;

import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.Service;
import java.net.URI;
import javax.xml.namespace.QName;
import tn.billetterie.commun.Config;
import tn.billetterie.reservation.soap.banque.Paiement;
import tn.billetterie.reservation.soap.facturation.Facturation;

/** Crée les clients SOAP à partir du WSDL publié, avec des délais maximaux. */
public class ClientsSoap {
    public Paiement paiement() {
        return port(Config.get("PAIEMENT_WSDL", "http://localhost:8085/paiement?wsdl"),
                "http://banque.billetterie.tn/", "Paiement", Paiement.class);
    }
    public Facturation facturation() {
        return port(Config.get("FACTURATION_WSDL", "http://localhost:8086/facturation?wsdl"),
                "http://facturation.billetterie.tn/", "Facturation", Facturation.class);
    }
    private static <T> T port(String wsdl, String ns, String nom, Class<T> type) {
        try {
            Service service = Service.create(URI.create(wsdl).toURL(), new QName(ns, nom + "Service"));
            T port = service.getPort(new QName(ns, nom + "SoapPort"), type);
            var contexte = ((BindingProvider) port).getRequestContext();
            contexte.put("com.sun.xml.ws.connect.timeout", 3000);
            contexte.put("com.sun.xml.ws.request.timeout", 5000);
            return port;
        } catch (java.net.MalformedURLException e) { throw new IllegalStateException(e); }
    }
}
