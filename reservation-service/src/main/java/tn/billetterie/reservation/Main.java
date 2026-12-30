package tn.billetterie.reservation;

import java.util.concurrent.*;
import tn.billetterie.commun.Config;
import tn.billetterie.reservation.resource.RestRouter;
import tn.billetterie.reservation.service.*;

public class Main {
    public static void main(String[] args) throws Exception {
        ReservationService service = new ReservationService();
        var planificateur = Executors.newScheduledThreadPool(2);
        planificateur.scheduleWithFixedDelay(new PublicateurEvenements(), 2, 1, TimeUnit.SECONDS);
        planificateur.scheduleWithFixedDelay(() -> {
            try { service.reprendre(); } catch (Exception e) { System.err.println("Reprise : " + e.getMessage()); }
        }, 10, 10, TimeUnit.SECONDS);
        new RestRouter(service).demarrer("reservation-service", Integer.parseInt(Config.get("PORT", "8084")));
    }
}
