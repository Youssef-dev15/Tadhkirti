package tn.billetterie.place;

import java.util.concurrent.*;
import tn.billetterie.commun.Config;
import tn.billetterie.place.resource.RestRouter;
import tn.billetterie.place.service.PlaceService;

public class Main {
    public static void main(String[] args) throws Exception {
        PlaceService service = new PlaceService();
        Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(() -> {
            try { service.libererExpires(); } catch (Exception e) { System.err.println("Expiration : " + e.getMessage()); }
        }, 5, 5, TimeUnit.SECONDS);
        new RestRouter(service).demarrer("place-service", Integer.parseInt(Config.get("PORT", "8083")));
    }
}
