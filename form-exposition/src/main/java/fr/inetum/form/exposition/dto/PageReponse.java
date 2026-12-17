package fr.inetum.form.exposition.dto;

import fr.inetum.form.domain.model.ResultatPagine;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.function.Function;

@Schema(name = "Page", description = "Page de resultats")
public record PageReponse<T>(
        List<T> elements,
        @Schema(description = "Numero de page (commence a 0)", example = "0") int page,
        @Schema(description = "Taille de page demandee", example = "20") int taille,
        @Schema(description = "Nombre total d'elements", example = "42") long total,
        @Schema(description = "Nombre total de pages", example = "3") int totalPages) {

    public static <D, T> PageReponse<T> depuis(final ResultatPagine<D> resultat, final Function<D, T> conversion) {
        return new PageReponse<>(resultat.elements().stream().map(conversion).toList(), resultat.page(),
                resultat.taille(), resultat.total(), resultat.totalPages());
    }
}
