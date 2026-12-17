package fr.inetum.form.application.utilisateur;

import fr.inetum.form.domain.exception.ConflitException;
import fr.inetum.form.domain.exception.ElementIntrouvableException;
import fr.inetum.form.domain.model.ResultatPagine;
import fr.inetum.form.domain.model.Utilisateur;
import fr.inetum.form.domain.port.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Cas d'usage de gestion des utilisateurs. Chaque methode publique est une transaction sur la base technique.
 */
@Service
@Transactional
public class UtilisateurService {

    private static final Logger LOGGER = LoggerFactory.getLogger(UtilisateurService.class);

    private static final String TYPE = "Utilisateur";

    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurService(final UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    /**
     * @throws IllegalArgumentException si les donnees sont invalides
     * @throws ConflitException         si l'email est deja utilise
     */
    public Utilisateur creer(final String email, final String nom, final String prenom, final LocalDate dateNaissance) {
        final Utilisateur utilisateur = Utilisateur.builder().email(email).nom(nom).prenom(prenom)
                .dateNaissance(dateNaissance).build();
        if (utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
            throw new ConflitException("Un utilisateur existe deja avec cet email");
        }
        final Utilisateur cree = utilisateurRepository.save(utilisateur);
        LOGGER.info("Utilisateur {} cree", cree.getId());
        return cree;
    }

    /**
     * @throws ElementIntrouvableException si l'utilisateur n'existe pas
     */
    @Transactional(readOnly = true)
    public Utilisateur obtenir(final long id) {
        return utilisateurRepository.findById(id).orElseThrow(() -> new ElementIntrouvableException(TYPE, id));
    }

    @Transactional(readOnly = true)
    public ResultatPagine<Utilisateur> lister(final int page, final int taille) {
        return utilisateurRepository.findAll(page, taille);
    }

    /**
     * @throws ElementIntrouvableException si l'utilisateur n'existe pas
     * @throws IllegalArgumentException    si le nom ou le prenom est invalide
     */
    public Utilisateur renommer(final long id, final String nom, final String prenom, LocalDate dateNaissance) {
        final Utilisateur utilisateur = obtenir(id);
        utilisateur.renommer(nom, prenom);
        utilisateur.changerDateNaissance(dateNaissance);
        return utilisateurRepository.save(utilisateur);
    }

    /**
     * @throws ElementIntrouvableException si l'utilisateur n'existe pas
     */
    public void supprimer(final long id) {
        utilisateurRepository.delete(obtenir(id));
        LOGGER.info("Utilisateur {} supprime", id);
    }
}
