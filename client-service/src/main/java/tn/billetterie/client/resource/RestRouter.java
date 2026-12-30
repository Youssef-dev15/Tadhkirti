package tn.billetterie.client.resource;

import java.util.Map;
import tn.billetterie.client.service.ClientService;
import tn.billetterie.commun.*;
import static tn.billetterie.commun.Requete.texte;

public class RestRouter extends Routeur {
    public RestRouter(ClientService service) {
        post("/clients", r -> {
            var c = r.corps();
            return Reponse.cree(service.inscrire(texte(c, "nom"), texte(c, "email"), texte(c, "motDePasse")));
        });
        post("/auth/login", r -> {
            var c = r.corps();
            return Reponse.ok(service.connecter(texte(c, "email"), texte(c, "motDePasse")));
        });
        get("/clients", r -> { r.exigerAdmin(); return Reponse.ok(service.lister()); });
        get("/clients/{id}", r -> { verifier(r); return Reponse.ok(service.trouver(r.id())); });
        put("/clients/{id}", r -> { verifier(r); return Reponse.ok(service.renommer(r.id(), texte(r.corps(), "nom"))); });
        delete("/clients/{id}", r -> {
            verifier(r);
            service.supprimer(r.id());
            return Reponse.ok(Map.of("message", "Compte supprimé"));
        });
    }
    /** Un client n'accède qu'à son propre compte (sauf administrateur). */
    private static void verifier(Requete r) {
        var u = r.utilisateur();
        if (!u.admin() && u.id() != r.id()) throw new ApiException(403, "Accès interdit");
    }
}
