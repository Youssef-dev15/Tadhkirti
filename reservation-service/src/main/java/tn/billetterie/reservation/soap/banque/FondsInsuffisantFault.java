package tn.billetterie.reservation.soap.banque;

import jakarta.xml.ws.WebFault;

@WebFault(name = "FondsInsuffisantFault", targetNamespace = "http://banque.billetterie.tn/")
public class FondsInsuffisantFault extends Exception {
    private final InfoFault faultInfo;
    public FondsInsuffisantFault(String message, InfoFault faultInfo) { super(message); this.faultInfo = faultInfo; }
    public InfoFault getFaultInfo() { return faultInfo; }
}
