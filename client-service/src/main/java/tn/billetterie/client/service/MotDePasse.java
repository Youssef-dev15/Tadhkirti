package tn.billetterie.client.service;

import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class MotDePasse {
    static String hacher(String clair) {
        byte[] sel = new byte[16];
        new SecureRandom().nextBytes(sel);
        var b = Base64.getEncoder();
        return b.encodeToString(sel) + ":" + b.encodeToString(deriver(clair, sel));
    }
    static boolean verifier(String clair, String stocke) {
        String[] p = stocke.split(":");
        var b = Base64.getDecoder();
        return MessageDigest.isEqual(deriver(clair, b.decode(p[0])), b.decode(p[1]));
    }
    private static byte[] deriver(String clair, byte[] sel) {
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(new PBEKeySpec(clair.toCharArray(), sel, 65_000, 256)).getEncoded();
        } catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
    }
}
