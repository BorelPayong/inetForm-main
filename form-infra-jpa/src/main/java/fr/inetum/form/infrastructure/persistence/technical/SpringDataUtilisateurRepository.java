package fr.inetum.form.infrastructure.persistence.technical;

import fr.inetum.form.domain.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository Spring Data de la table UTILISATEUR, utilise uniquement par l'adaptateur
 * {@link JpaUtilisateurRepository} : le domaine ne depend pas de Spring Data.
 */
interface SpringDataUtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    boolean existsByEmail(String email);
}
