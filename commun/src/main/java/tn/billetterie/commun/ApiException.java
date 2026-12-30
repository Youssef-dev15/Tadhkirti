package tn.billetterie.commun;

/** Erreur métier traduite en code HTTP par le routeur. */
public class ApiException extends RuntimeException {
    private final int code;
    public ApiException(int code, String message) { super(message); this.code = code; }
    public int getCode() { return code; }
}
