package fr.inetum.form.domain.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class ResultatPagineTest {

    @Test
    void calcule_le_nombre_total_de_pages() {
        assertThat(new ResultatPagine<>(List.of(), 0, 20, 0).totalPages()).isZero();
        assertThat(new ResultatPagine<>(List.of(), 0, 20, 20).totalPages()).isEqualTo(1);
        assertThat(new ResultatPagine<>(List.of(), 0, 20, 21).totalPages()).isEqualTo(2);
    }

    @Test
    void map_convertit_les_elements_et_conserve_la_pagination() {
        final ResultatPagine<String> resultat = new ResultatPagine<>(List.of(1, 2), 1, 2, 4).map(String::valueOf);

        assertThat(resultat.elements()).containsExactly("1", "2");
        assertThat(resultat.page()).isEqualTo(1);
        assertThat(resultat.taille()).isEqualTo(2);
        assertThat(resultat.total()).isEqualTo(4);
    }

    @Test
    void les_elements_sont_copies_et_non_modifiables() {
        final List<Integer> source = new ArrayList<>(List.of(1));
        final ResultatPagine<Integer> resultat = new ResultatPagine<>(source, 0, 10, 1);

        source.add(2);

        assertThat(resultat.elements()).containsExactly(1);
    }

    @Test
    void refuse_une_pagination_invalide() {
        assertThatIllegalArgumentException().isThrownBy(() -> new ResultatPagine<>(List.of(), -1, 10, 0));
        assertThatIllegalArgumentException().isThrownBy(() -> new ResultatPagine<>(List.of(), 0, 0, 0));
    }
}
