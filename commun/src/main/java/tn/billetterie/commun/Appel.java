package tn.billetterie.commun;

import com.fasterxml.jackson.databind.JsonNode;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;

/** Appels REST entre services, avec délai maximal. */
public final class Appel {
    public static final String CLE_SERVICE = Config.get("SERVICE_KEY", "cle-interne-demo");
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1).connectTimeout(Duration.ofSeconds(3)).build();

    public static JsonNode json(String methode, String url, Object corps) {
        HttpResponse<String> r;
        try {
            var b = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json").header("X-Service-Key", CLE_SERVICE)
                    .method(methode, corps == null ? HttpRequest.BodyPublishers.noBody()
                            : HttpRequest.BodyPublishers.ofString(Json.ecrire(corps)));
            r = CLIENT.send(b.build(), HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(503, "Appel interrompu");
        } catch (java.io.IOException e) {
            throw new ApiException(503, "Service indisponible, réessayez plus tard");
        }
        JsonNode n = Json.lire(r.body());
        if (r.statusCode() >= 400) throw new ApiException(r.statusCode(), n.path("erreur").asText("Erreur distante"));
        return n;
    }
}
