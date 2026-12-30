package tn.billetterie.commun;

import jakarta.persistence.*;
import java.util.Map;
import java.util.function.Function;

/** Accès JPA : une base H2 par service, déclarée dans son persistence.xml. */
public class Jpa {
    private final EntityManagerFactory fabrique;

    public Jpa(String unite) {
        String url = Config.get("DB_URL", "jdbc:h2:file:./data/" + unite + ";LOCK_TIMEOUT=10000");
        fabrique = Persistence.createEntityManagerFactory(unite, Map.of("jakarta.persistence.jdbc.url", url));
    }

    /** Exécute une action dans une transaction (commit, ou rollback si erreur). */
    public <T> T tx(Function<EntityManager, T> action) {
        try (EntityManager em = fabrique.createEntityManager()) {
            EntityTransaction t = em.getTransaction();
            t.begin();
            try {
                T resultat = action.apply(em);
                t.commit();
                return resultat;
            } catch (RuntimeException e) {
                if (t.isActive()) t.rollback();
                throw e;
            }
        }
    }
}
