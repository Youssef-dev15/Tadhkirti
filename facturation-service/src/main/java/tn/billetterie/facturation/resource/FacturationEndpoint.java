package tn.billetterie.facturation.resource;

import jakarta.jws.*;
import tn.billetterie.facturation.model.Facture;
import tn.billetterie.facturation.service.*;

@WebService(name = "Facturation", serviceName = "FacturationService", portName = "FacturationSoapPort",
        targetNamespace = "http://facturation.billetterie.tn/")
public class FacturationEndpoint {
    private final FacturationService service;
    public FacturationEndpoint(FacturationService service) { this.service = service; }

    @WebMethod
    public Facture genererFacture(@WebParam(name = "reference") String reference,
            @WebParam(name = "clientEmail") String clientEmail, @WebParam(name = "montant") double montant) {
        return service.generer(reference, clientEmail, montant);
    }

    @WebMethod
    public Facture consulterFacture(@WebParam(name = "id") long id) throws FactureIntrouvableFault {
        return service.consulter(id);
    }
}
