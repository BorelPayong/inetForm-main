package fr.inetum.form.domain.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExceptionsMetierTest {

    @Test
    void element_introuvable_indique_le_type_et_l_identifiant() {
        assertThat(new ElementIntrouvableException("Utilisateur", 42L)).hasMessage("Utilisateur 42 introuvable");
    }

    @Test
    void conflit_conserve_le_message() {
        assertThat(new ConflitException("Doublon")).hasMessage("Doublon");
    }
}
