package fr.inetum.form.infrastructure.persistence.technical;

import fr.inetum.form.domain.model.ResultatPagine;
import fr.inetum.form.domain.model.Utilisateur;
import fr.inetum.form.domain.port.UtilisateurRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Adaptateur du port {@link UtilisateurRepository} : delegue a Spring Data (mapping META-INF/orm.xml).
 */
@Repository
public class JpaUtilisateurRepository implements UtilisateurRepository {

    /** Tri stable : l'identifiant departage les homonymes pour que la pagination ne saute ni ne repete de ligne. */
    private static final Sort TRI = Sort.by("nom", "prenom", "id");

    private final SpringDataUtilisateurRepository springData;

    JpaUtilisateurRepository(final SpringDataUtilisateurRepository springData) {
        this.springData = springData;
    }

    @Override
    public Utilisateur save(final Utilisateur utilisateur) {
        return springData.save(utilisateur);
    }

    @Override
    public Optional<Utilisateur> findById(final long id) {
        return springData.findById(id);
    }

    @Override
    public boolean existsByEmail(final String email) {
        return springData.existsByEmail(email);
    }

    @Override
    public ResultatPagine<Utilisateur> findAll(final int page, final int taille) {
        final Page<Utilisateur> resultat = springData.findAll(PageRequest.of(page, taille, TRI));
        return new ResultatPagine<>(resultat.getContent(), page, taille, resultat.getTotalElements());
    }

    @Override
    public void delete(final Utilisateur utilisateur) {
        springData.delete(utilisateur);
    }
}
