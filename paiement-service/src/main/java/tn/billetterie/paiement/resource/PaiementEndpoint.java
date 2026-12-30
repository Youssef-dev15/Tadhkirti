package tn.billetterie.paiement.resource;

import jakarta.jws.*;
import tn.billetterie.paiement.model.Transaction;
import tn.billetterie.paiement.service.*;

/** Point d'entrée SOAP (équivalent de la couche resource). */
@WebService(name = "Paiement", serviceName = "PaiementService", portName = "PaiementSoapPort",
        targetNamespace = "http://banque.billetterie.tn/")
public class PaiementEndpoint {
    private final PaiementService service;
    public PaiementEndpoint(PaiementService service) { this.service = service; }

    @WebMethod
    public Transaction autoriserPaiement(@WebParam(name = "reference") String reference,
            @WebParam(name = "numeroCarte") String numeroCarte, @WebParam(name = "montant") double montant)
            throws CarteInvalideFault, FondsInsuffisantFault {
        return service.autoriser(reference, numeroCarte, montant);
    }

    @WebMethod
    public Transaction annulerPaiement(@WebParam(name = "reference") String reference) {
        return service.annuler(reference);
    }

    @WebMethod
    public String consulterStatut(@WebParam(name = "reference") String reference) {
        return service.statut(reference);
    }
}
