package tn.billetterie.commun;

/** Configuration par variables d'environnement, avec une valeur locale par défaut. */
public final class Config {
    public static String get(String nom, String defaut) {
        String v = System.getenv(nom);
        return v == null || v.isBlank() ? defaut : v;
    }
}
