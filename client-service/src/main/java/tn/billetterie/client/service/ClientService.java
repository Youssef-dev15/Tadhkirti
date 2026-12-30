package tn.billetterie.client.service;

import java.util.*;
import tn.billetterie.client.model.Client;
import tn.billetterie.commun.*;

public class ClientService {
    private final Jpa jpa = new Jpa("clients");

    public ClientService() {
        // Compte administrateur de démonstration
        if (parEmail("admin@billetterie.tn") == null) creer("Admin", "admin@billetterie.tn", "admin123", "ADMIN");
    }

    public Client inscrire(String nom, String email, String motDePasse) {
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) throw new ApiException(400, "E-mail invalide");
        if (motDePasse.length() < 6) throw new ApiException(400, "Mot de passe : 6 caractères minimum");
        if (parEmail(email.toLowerCase()) != null) throw new ApiException(409, "E-mail déjà utilisé");
        return creer(nom, email.toLowerCase(), motDePasse, "CLIENT");
    }

    private Client creer(String nom, String email, String mdp, String role) {
        Client c = new Client(nom, email, MotDePasse.hacher(mdp), role);
        return jpa.tx(em -> { em.persist(c); return c; });
    }

    private Client parEmail(String email) {
        return jpa.tx(em -> em.createQuery("from Client c where c.email = :e", Client.class)
                .setParameter("e", email).getResultStream().findFirst().orElse(null));
    }

    public Map<String, Object> connecter(String email, String motDePasse) {
        Client c = parEmail(email.toLowerCase());
        if (c == null || !MotDePasse.verifier(motDePasse, c.getMotDePasse()))
            throw new ApiException(401, "Identifiants incorrects");
        return Map.of("token", Jwt.creer(c.getId(), c.getEmail(), c.getRole()), "clientId", c.getId());
    }

    public List<Client> lister() {
        return jpa.tx(em -> em.createQuery("from Client c order by c.id", Client.class).getResultList());
    }

    public Client trouver(long id) {
        Client c = jpa.tx(em -> em.find(Client.class, id));
        if (c == null) throw new ApiException(404, "Client introuvable");
        return c;
    }

    public Client renommer(long id, String nom) {
        trouver(id);
        return jpa.tx(em -> { Client c = em.find(Client.class, id); c.setNom(nom); return c; });
    }

    public void supprimer(long id) {
        trouver(id);
        jpa.tx(em -> { em.remove(em.find(Client.class, id)); return null; });
    }
}
