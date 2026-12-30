package tn.billetterie.reservation.soap.facturation;

import jakarta.jws.*;

@WebService(name = "Facturation", targetNamespace = "http://facturation.billetterie.tn/")
public interface Facturation {
    @WebMethod
    Facture genererFacture(@WebParam(name = "reference") String reference,
            @WebParam(name = "clientEmail") String clientEmail, @WebParam(name = "montant") double montant);
}
