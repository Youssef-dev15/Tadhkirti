package tn.billetterie.evenement.resource;

import java.util.Map;
import tn.billetterie.commun.*;
import tn.billetterie.evenement.service.EvenementService;

public class RestRouter extends Routeur {
    public RestRouter(EvenementService service) {
        get("/evenements", r -> Reponse.ok(service.rechercher(r.query("q", ""), r.query("categorie", ""),
                r.queryInt("page", 1), r.queryInt("taille", 10))));
        get("/evenements/{id}", r -> Reponse.ok(service.trouver(r.id())));
        post("/evenements", r -> { r.exigerAdmin(); return Reponse.cree(service.creer(r.corps())); });
        put("/evenements/{id}", r -> { r.exigerAdmin(); return Reponse.ok(service.modifier(r.id(), r.corps())); });
        delete("/evenements/{id}", r -> {
            r.exigerAdmin();
            service.supprimer(r.id());
            return Reponse.ok(Map.of("message", "Événement supprimé"));
        });
    }
}
