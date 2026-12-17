package fr.inetum.form.infrastructure.persistence.technical;

import fr.inetum.form.domain.model.ResultatPagine;
import fr.inetum.form.domain.model.Utilisateur;
import fr.inetum.form.domain.port.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

@SpringBootTest
@ActiveProfiles("infra-test")
class JpaUtilisateurRepositoryIT {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void viderLaTable() {
        jdbcTemplate.update("DELETE FROM UTILISATEUR");
    }

    private static Utilisateur nouveau(final String email, final String nom, final String prenom) {
        return Utilisateur.builder().email(email).nom(nom).prenom(prenom).build();
    }

    @Test
    void save_attribue_un_identifiant_issu_de_la_sequence_et_relit_les_donnees() {
        final Utilisateur enregistre = utilisateurRepository.save(nouveau("jeanne@inetum.fr", "Martin", "Jeanne"));

        assertThat(enregistre.getId()).isNotNull().isPositive();
        assertThat(utilisateurRepository.findById(enregistre.getId())).hasValueSatisfying(relu -> {
            assertThat(relu.getEmail()).isEqualTo("jeanne@inetum.fr");
            assertThat(relu.getNom()).isEqualTo("Martin");
            assertThat(relu.getPrenom()).isEqualTo("Jeanne");
        });
    }

    @Test
    void findById_renvoie_vide_si_absent() {
        assertThat(utilisateurRepository.findById(-1L)).isEmpty();
    }

    @Test
    void existsByEmail_detecte_un_email_deja_utilise() {
        utilisateurRepository.save(nouveau("jeanne@inetum.fr", "Martin", "Jeanne"));

        assertThat(utilisateurRepository.existsByEmail("jeanne@inetum.fr")).isTrue();
        assertThat(utilisateurRepository.existsByEmail("autre@inetum.fr")).isFalse();
    }

    @Test
    void la_base_garantit_l_unicite_de_l_email() {
        utilisateurRepository.save(nouveau("jeanne@inetum.fr", "Martin", "Jeanne"));

        assertThatExceptionOfType(DataIntegrityViolationException.class)
                .isThrownBy(() -> utilisateurRepository.save(nouveau("jeanne@inetum.fr", "Autre", "Personne")));
    }

    @Test
    void findAll_pagine_et_trie_par_nom_puis_prenom() {
        utilisateurRepository.save(nouveau("c@inetum.fr", "Martin", "Zoe"));
        utilisateurRepository.save(nouveau("a@inetum.fr", "Durand", "Paul"));
        utilisateurRepository.save(nouveau("b@inetum.fr", "Martin", "Anne"));

        final ResultatPagine<Utilisateur> premiere = utilisateurRepository.findAll(0, 2);
        final ResultatPagine<Utilisateur> seconde = utilisateurRepository.findAll(1, 2);

        assertThat(premiere.elements()).extracting(Utilisateur::getPrenom).containsExactly("Paul", "Anne");
        assertThat(seconde.elements()).extracting(Utilisateur::getPrenom).containsExactly("Zoe");
        assertThat(premiere.total()).isEqualTo(3);
        assertThat(premiere.totalPages()).isEqualTo(2);
    }

    @Test
    void delete_supprime_l_utilisateur() {
        final Utilisateur enregistre = utilisateurRepository.save(nouveau("jeanne@inetum.fr", "Martin", "Jeanne"));

        utilisateurRepository.delete(enregistre);

        assertThat(utilisateurRepository.findById(enregistre.getId())).isEmpty();
    }
}
