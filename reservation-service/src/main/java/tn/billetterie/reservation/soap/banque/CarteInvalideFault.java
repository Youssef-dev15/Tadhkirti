package tn.billetterie.reservation.soap.banque;

import jakarta.xml.ws.WebFault;

@WebFault(name = "CarteInvalideFault", targetNamespace = "http://banque.billetterie.tn/")
public class CarteInvalideFault extends Exception {
    private final InfoFault faultInfo;
    public CarteInvalideFault(String message, InfoFault faultInfo) { super(message); this.faultInfo = faultInfo; }
    public InfoFault getFaultInfo() { return faultInfo; }
}
