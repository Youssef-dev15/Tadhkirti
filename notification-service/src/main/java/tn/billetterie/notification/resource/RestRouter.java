package tn.billetterie.notification.resource;

import tn.billetterie.commun.*;
import tn.billetterie.notification.service.NotificationService;

public class RestRouter extends Routeur {
    public RestRouter(NotificationService service) {
        get("/notifications", r -> { r.exigerAdmin(); return Reponse.ok(service.lister()); });
    }
}
