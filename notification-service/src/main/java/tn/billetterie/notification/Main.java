package tn.billetterie.notification;

import tn.billetterie.commun.Config;
import tn.billetterie.notification.resource.RestRouter;
import tn.billetterie.notification.service.NotificationService;

public class Main {
    public static void main(String[] args) throws Exception {
        NotificationService service = new NotificationService();
        new RestRouter(service).demarrer("notification-service", Integer.parseInt(Config.get("PORT", "8087")));
        service.ecouter();
    }
}
