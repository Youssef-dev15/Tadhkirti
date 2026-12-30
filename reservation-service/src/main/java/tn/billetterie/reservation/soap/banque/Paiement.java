package tn.billetterie.reservation.soap.banque;

import jakarta.jws.*;

/** Contrat du service bancaire hérité (voir son WSDL). */
@WebService(name = "Paiement", targetNamespace = "http://banque.billetterie.tn/")
public interface Paiement {
    @WebMethod
    Transaction autoriserPaiement(@WebParam(name = "reference") String reference,
            @WebParam(name = "numeroCarte") String numeroCarte, @WebParam(name = "montant") double montant)
            throws CarteInvalideFault, FondsInsuffisantFault;

    @WebMethod
    Transaction annulerPaiement(@WebParam(name = "reference") String reference);

    @WebMethod
    String consulterStatut(@WebParam(name = "reference") String reference);
}
