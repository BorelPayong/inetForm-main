package fr.inetum.form.domain.port;

import fr.inetum.form.domain.model.ResultatPagine;
import fr.inetum.form.domain.model.Utilisateur;

import java.util.Optional;

/**
 * Stockage des utilisateurs.
 */
public interface UtilisateurRepository {

    /**
     * Cree ou met a jour l'utilisateur.
     *
     * @return l'utilisateur enregistre, avec son identifiant
     */
    Utilisateur save(Utilisateur utilisateur);

    Optional<Utilisateur> findById(long id);

    boolean existsByEmail(String email);

    /**
     * @return la page demandee, triee par nom puis prenom
     */
    ResultatPagine<Utilisateur> findAll(int page, int taille);

    void delete(Utilisateur utilisateur);
}
