package tn.billetterie.commun;

import com.fasterxml.jackson.databind.JsonNode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Jetons JWT signés en HS256. */
public final class Jwt {
    public record Utilisateur(long id, String email, boolean admin) {}

    private static final String SECRET = Config.get("JWT_SECRET", "secret-de-demonstration-a-changer");
    private static final Base64.Encoder B64 = Base64.getUrlEncoder().withoutPadding();

    public static String creer(long id, String email, String role) {
        String entete = b64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String charge = b64(Json.ecrire(Map.of("sub", id, "email", email, "role", role,
                "exp", Instant.now().getEpochSecond() + 7200)));
        return entete + "." + charge + "." + signer(entete + "." + charge);
    }

    public static Utilisateur verifier(String jeton) {
        String[] p = jeton.split("\\.");
        if (p.length != 3 || !MessageDigest.isEqual(signer(p[0] + "." + p[1]).getBytes(), p[2].getBytes()))
            throw new ApiException(401, "Jeton JWT invalide");
        JsonNode c = Json.lire(new String(Base64.getUrlDecoder().decode(p[1]), StandardCharsets.UTF_8));
        if (c.path("exp").asLong() < Instant.now().getEpochSecond())
            throw new ApiException(401, "Jeton JWT expiré");
        return new Utilisateur(c.path("sub").asLong(), c.path("email").asText(),
                "ADMIN".equals(c.path("role").asText()));
    }

    private static String b64(String s) { return B64.encodeToString(s.getBytes(StandardCharsets.UTF_8)); }

    private static String signer(String donnees) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return B64.encodeToString(mac.doFinal(donnees.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
}
