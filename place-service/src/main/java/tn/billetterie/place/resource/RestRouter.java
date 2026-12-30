package tn.billetterie.place.resource;

import java.util.Map;
import tn.billetterie.commun.*;
import tn.billetterie.place.service.PlaceService;
import static tn.billetterie.commun.Requete.entier;

public class RestRouter extends Routeur {
    public RestRouter(PlaceService service) {
        get("/stocks/{id}", r -> Reponse.ok(service.consulter(r.id())));
        post("/stocks", r -> {
            r.exigerService();
            var c = r.corps();
            return Reponse.cree(service.creer(entier(c, "evenementId"), entier(c, "capacite")));
        });
        put("/stocks/{id}", r -> {
            r.exigerAdmin();
            return Reponse.ok(service.changerCapacite(r.id(), entier(r.corps(), "capacite")));
        });
        delete("/stocks/{id}", r -> {
            r.exigerService();
            service.supprimer(r.id());
            return Reponse.ok(Map.of("message", "Stock supprimé"));
        });
        // Opérations de la saga
        post("/blocages", r -> {
            r.exigerService();
            var c = r.corps();
            return Reponse.cree(service.reserver(entier(c, "reservationId"), entier(c, "evenementId"),
                    entier(c, "quantite")));
        });
        put("/blocages/{id}/confirmation", r -> { r.exigerService(); return Reponse.ok(service.confirmer(r.id())); });
        delete("/blocages/{id}", r -> { r.exigerService(); return Reponse.ok(service.liberer(r.id())); });
    }
}
