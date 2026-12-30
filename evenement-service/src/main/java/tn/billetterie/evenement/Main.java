package tn.billetterie.evenement;

import tn.billetterie.commun.Config;
import tn.billetterie.evenement.resource.RestRouter;
import tn.billetterie.evenement.service.EvenementService;

public class Main {
    public static void main(String[] args) throws Exception {
        new RestRouter(new EvenementService()).demarrer("evenement-service", Integer.parseInt(Config.get("PORT", "8082")));
    }
}
