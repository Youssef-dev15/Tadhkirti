package tn.billetterie.paiement.service;

import jakarta.xml.ws.WebFault;

@WebFault(name = "CarteInvalideFault", targetNamespace = "http://banque.billetterie.tn/")
public class CarteInvalideFault extends Exception {
    private final InfoFault faultInfo;
    public CarteInvalideFault(String message) { super(message); this.faultInfo = new InfoFault(message); }
    public InfoFault getFaultInfo() { return faultInfo; }
}
