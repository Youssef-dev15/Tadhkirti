package tn.billetterie.paiement.service;

import jakarta.xml.ws.WebFault;

@WebFault(name = "FondsInsuffisantFault", targetNamespace = "http://banque.billetterie.tn/")
public class FondsInsuffisantFault extends Exception {
    private final InfoFault faultInfo;
    public FondsInsuffisantFault(String message) { super(message); this.faultInfo = new InfoFault(message); }
    public InfoFault getFaultInfo() { return faultInfo; }
}
