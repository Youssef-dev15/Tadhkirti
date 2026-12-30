package tn.billetterie.commun;

public record Reponse(int code, Object corps) {
    public static Reponse ok(Object c) { return new Reponse(200, c); }
    public static Reponse cree(Object c) { return new Reponse(201, c); }
}
