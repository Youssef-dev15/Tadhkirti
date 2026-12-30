package tn.billetterie.reservation.soap.banque;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
public class InfoFault {
    private String message;
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
