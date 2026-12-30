package tn.billetterie.commun;

import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Vue simplifiée d'une requête HTTP. */
public class Requete {
    private final HttpExchange echange;
    private final List<String> params;
    private final Map<String, String> query = new HashMap<>();

    Requete(HttpExchange echange, List<String> params) {
        this.echange = echange;
        this.params = params;
        String q = echange.getRequestURI().getRawQuery();
        if (q != null) for (String p : q.split("&")) {
            String[] kv = p.split("=", 2);
            query.put(dec(kv[0]), kv.length > 1 ? dec(kv[1]) : "");
        }
    }
    private static String dec(String s) {
        try { return URLDecoder.decode(s, StandardCharsets.UTF_8); }
        catch (IllegalArgumentException e) { throw new ApiException(400, "Paramètre mal encodé"); }
    }
    public long id() { return nombre(params.get(0)); }
    public String query(String nom, String defaut) { return query.getOrDefault(nom, defaut); }
    public int queryInt(String nom, int defaut) {
        return query.containsKey(nom) ? (int) nombre(query.get(nom)) : defaut;
    }
    private static long nombre(String s) {
        try { return Long.parseLong(s); }
        catch (NumberFormatException e) { throw new ApiException(400, "Nombre invalide : " + s); }
    }
    public String entete(String nom) { return echange.getRequestHeaders().getFirst(nom); }

    public JsonNode corps() {
        try {
            byte[] octets = echange.getRequestBody().readNBytes(100_000);
            JsonNode n = Json.lire(new String(octets, StandardCharsets.UTF_8));
            if (n == null || !n.isObject()) throw new ApiException(400, "Un objet JSON est attendu");
            return n;
        } catch (IOException e) { throw new ApiException(400, "Corps illisible"); }
    }
    /** Champ texte obligatoire. */
    public static String texte(JsonNode n, String champ) {
        JsonNode v = n.get(champ);
        if (v == null || !v.isTextual() || v.asText().isBlank())
            throw new ApiException(400, "Champ obligatoire : " + champ);
        return v.asText().trim();
    }
    /** Champ numérique obligatoire et strictement positif. */
    public static double positif(JsonNode n, String champ) {
        JsonNode v = n.get(champ);
        if (v == null || !v.isNumber() || v.asDouble() <= 0)
            throw new ApiException(400, "Nombre positif obligatoire : " + champ);
        return v.asDouble();
    }
    /** Champ entier obligatoire et strictement positif. */
    public static int entier(JsonNode n, String champ) {
        JsonNode v = n.get(champ);
        if (v == null || !v.isIntegralNumber() || !v.canConvertToInt() || v.asInt() <= 0)
            throw new ApiException(400, "Entier positif obligatoire : " + champ);
        return v.asInt();
    }

    // ---- Sécurité ----
    public Jwt.Utilisateur utilisateur() {
        String a = entete("Authorization");
        if (a == null || !a.startsWith("Bearer ")) throw new ApiException(401, "Jeton JWT manquant");
        return Jwt.verifier(a.substring(7));
    }
    public void exigerAdmin() {
        if (!utilisateur().admin()) throw new ApiException(403, "Réservé à l'administrateur");
    }
    public void exigerService() {
        if (!Appel.CLE_SERVICE.equals(entete("X-Service-Key")))
            throw new ApiException(403, "Appel réservé aux services internes");
    }
}
