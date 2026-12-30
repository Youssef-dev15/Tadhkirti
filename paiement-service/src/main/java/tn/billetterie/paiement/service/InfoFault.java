package tn.billetterie.paiement.service;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
public class InfoFault {
    private String message;
    public InfoFault() {}
    public InfoFault(String message) { this.message = message; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
