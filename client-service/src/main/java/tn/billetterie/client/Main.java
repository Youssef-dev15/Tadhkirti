package tn.billetterie.client;

import tn.billetterie.client.resource.RestRouter;
import tn.billetterie.client.service.ClientService;
import tn.billetterie.commun.Config;

public class Main {
    public static void main(String[] args) throws Exception {
        new RestRouter(new ClientService()).demarrer("client-service", Integer.parseInt(Config.get("PORT", "8081")));
    }
}
