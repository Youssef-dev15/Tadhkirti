package tn.billetterie.reservation.resource;

import tn.billetterie.commun.*;
import tn.billetterie.reservation.model.Reservation;
import tn.billetterie.reservation.service.ReservationService;
import static tn.billetterie.commun.Requete.*;

public class RestRouter extends Routeur {
    private final ReservationService service;

    public RestRouter(ReservationService service) {
        this.service = service;
        post("/reservations", r -> {
            var u = r.utilisateur();
            var c = r.corps();
            var res = service.reserver(u, entier(c, "evenementId"), entier(c, "quantite"),
                    texte(c, "numeroCarte"), r.entete("Idempotency-Key"), c.path("simulerPanne").asText(""));
            return res.nouvelle() ? Reponse.cree(res.reservation()) : Reponse.ok(res.reservation());
        });
        get("/reservations", r -> Reponse.ok(service.lister(r.utilisateur())));
        get("/reservations/{id}", r -> Reponse.ok(autorisee(r)));
        delete("/reservations/{id}", r -> { autorisee(r); return Reponse.ok(service.annuler(r.id())); });
        put("/reservations/{id}/facture", r -> { r.exigerAdmin(); return Reponse.ok(service.refacturer(r.id())); });
    }

    private Reservation autorisee(Requete r) {
        var u = r.utilisateur();
        Reservation x = service.trouver(r.id());
        if (!u.admin() && x.getClientId() != u.id()) throw new ApiException(403, "Accès interdit");
        return x;
    }
}
