package fr.inetum.form.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class UtilisateurTest {

    private static Utilisateur.Builder valide() {
        return Utilisateur.builder().email("jeanne.martin@inetum.fr").nom("Martin").prenom("Jeanne");
    }

    @Test
    void le_builder_renseigne_toutes_les_valeurs() {
        final Utilisateur utilisateur = valide().id(7L).build();

        assertThat(utilisateur.getId()).isEqualTo(7L);
        assertThat(utilisateur.getEmail()).isEqualTo("jeanne.martin@inetum.fr");
        assertThat(utilisateur.getNom()).isEqualTo("Martin");
        assertThat(utilisateur.getPrenom()).isEqualTo("Jeanne");
    }

    @Test
    void un_nouvel_utilisateur_n_a_pas_d_identifiant() {
        assertThat(valide().build().getId()).isNull();
    }

    @Test
    void l_email_est_normalise_et_les_textes_nettoyes() {
        final Utilisateur utilisateur = valide().email("  Jeanne.MARTIN@Inetum.FR ").nom(" Martin ").prenom(" Jeanne").build();

        assertThat(utilisateur.getEmail()).isEqualTo("jeanne.martin@inetum.fr");
        assertThat(utilisateur.getNom()).isEqualTo("Martin");
        assertThat(utilisateur.getPrenom()).isEqualTo("Jeanne");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void l_email_est_obligatoire(final String email) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> valide().email(email).build())
                .withMessageContaining("email");
    }

    @ParameterizedTest
    @ValueSource(strings = {"sans-arobase.fr", "a@b", "deux@@arobases.fr", "es pace@inetum.fr"})
    void l_email_doit_etre_bien_forme(final String email) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> valide().email(email).build())
                .withMessage("L'email n'est pas valide");
    }

    @Test
    void l_email_est_limite_en_longueur() {
        final String tropLong = "a".repeat(Utilisateur.EMAIL_LONGUEUR_MAX) + "@inetum.fr";

        assertThatIllegalArgumentException()
                .isThrownBy(() -> valide().email(tropLong).build())
                .withMessageContaining("254");
    }

    @Test
    void le_nom_et_le_prenom_sont_obligatoires_et_bornes() {
        assertThatIllegalArgumentException().isThrownBy(() -> valide().nom(null).build()).withMessageContaining("nom");
        assertThatIllegalArgumentException().isThrownBy(() -> valide().prenom(" ").build()).withMessageContaining("prenom");
        assertThatIllegalArgumentException()
                .isThrownBy(() -> valide().nom("x".repeat(Utilisateur.NOM_LONGUEUR_MAX + 1)).build())
                .withMessageContaining("100");
    }

    @Test
    void renommer_applique_les_memes_regles() {
        final Utilisateur utilisateur = valide().build();

        utilisateur.renommer(" Durand ", "Paul");

        assertThat(utilisateur.getNom()).isEqualTo("Durand");
        assertThat(utilisateur.getPrenom()).isEqualTo("Paul");
        assertThatIllegalArgumentException().isThrownBy(() -> utilisateur.renommer("", "Paul"));
    }

    @Test
    void egalite_sur_l_identifiant() {
        final Utilisateur utilisateur = valide().id(1L).build();

        assertThat(utilisateur)
                .isEqualTo(utilisateur)
                .isEqualTo(valide().id(1L).nom("Autre").build())
                .hasSameHashCodeAs(valide().id(1L).build())
                .isNotEqualTo(valide().id(2L).build())
                .isNotEqualTo("1")
                .isNotEqualTo(null);
    }

    @Test
    void deux_utilisateurs_non_enregistres_ne_sont_egaux_que_s_ils_sont_le_meme_objet() {
        final Utilisateur nouveau = valide().build();

        assertThat(nouveau).isEqualTo(nouveau).isNotEqualTo(valide().build());
        assertThat(nouveau).isNotEqualTo(valide().id(1L).build());
    }

    @Test
    void toString_ne_divulgue_pas_les_donnees_personnelles() {
        assertThat(valide().id(3L).build().toString())
                .isEqualTo("Utilisateur[id=3]")
                .doesNotContain("jeanne", "Martin");
    }

    @Test
    void constructeur_de_persistance_cree_un_objet_vide() {
        assertThat(new Utilisateur().getId()).isNull();
    }
}
