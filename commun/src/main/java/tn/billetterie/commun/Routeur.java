package tn.billetterie.commun;

import com.sun.net.httpserver.*;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.regex.*;

/** Mini routeur REST au-dessus du serveur HTTP du JDK. Base de chaque RestRouter. */
public abstract class Routeur implements HttpHandler {
    private record Route(String methode, Pattern chemin, Function<Requete, Reponse> action) {}
    private final List<Route> routes = new ArrayList<>();

    protected void get(String c, Function<Requete, Reponse> a)    { route("GET", c, a); }
    protected void post(String c, Function<Requete, Reponse> a)   { route("POST", c, a); }
    protected void put(String c, Function<Requete, Reponse> a)    { route("PUT", c, a); }
    protected void delete(String c, Function<Requete, Reponse> a) { route("DELETE", c, a); }
    private void route(String m, String chemin, Function<Requete, Reponse> a) {
        routes.add(new Route(m, Pattern.compile(chemin.replace("{id}", "([^/]+)")), a));
    }

    public void demarrer(String nom, int port) {
        try {
            HttpServer serveur = HttpServer.create(new InetSocketAddress(port), 1000);
            serveur.createContext("/", this);
            serveur.setExecutor(Executors.newFixedThreadPool(64));
            serveur.start();
            System.out.println(nom + " (REST) démarré sur le port " + port);
        } catch (IOException e) { throw new IllegalStateException(e); }
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        Reponse r;
        try {
            r = dispatcher(ex);
        } catch (ApiException e) {
            r = erreur(e.getCode(), e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            r = erreur(500, "Erreur interne du service");
        }
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        if (r.code() == 503) ex.getResponseHeaders().set("Retry-After", "2");
        byte[] corps = Json.ecrire(r.corps()).getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(r.code(), corps.length);
        try (var os = ex.getResponseBody()) { os.write(corps); }
    }

    private Reponse dispatcher(HttpExchange ex) {
        String chemin = ex.getRequestURI().getPath();
        boolean cheminConnu = false;
        for (Route route : routes) {
            Matcher m = route.chemin().matcher(chemin);
            if (!m.matches()) continue;
            cheminConnu = true;
            if (!route.methode().equals(ex.getRequestMethod())) continue;
            List<String> params = new ArrayList<>();
            for (int i = 1; i <= m.groupCount(); i++) params.add(m.group(i));
            return route.action().apply(new Requete(ex, params));
        }
        throw cheminConnu ? new ApiException(405, "Méthode non autorisée")
                          : new ApiException(404, "Ressource introuvable");
    }

    private static Reponse erreur(int code, String message) {
        return new Reponse(code, Map.of("code", code, "erreur", message));
    }
}
