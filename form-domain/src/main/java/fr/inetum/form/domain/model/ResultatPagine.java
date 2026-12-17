package fr.inetum.form.domain.model;

import java.util.List;
import java.util.function.Function;

/**
 * Page de resultats, independante de Spring Data pour ne pas faire dependre le domaine d'un framework.
 *
 * @param elements elements de la page
 * @param page     numero de page (commence a 0)
 * @param taille   nombre maximal d'elements par page
 * @param total    nombre total d'elements, toutes pages confondues
 */
public record ResultatPagine<T>(List<T> elements, int page, int taille, long total) {

    public ResultatPagine {
        if (page < 0) {
            throw new IllegalArgumentException("Le numero de page doit etre positif ou nul");
        }
        if (taille < 1) {
            throw new IllegalArgumentException("La taille de page doit etre au moins 1");
        }
        elements = List.copyOf(elements);
    }

    public int totalPages() {
        return (int) ((total + taille - 1) / taille);
    }

    public <R> ResultatPagine<R> map(final Function<? super T, ? extends R> conversion) {
        return new ResultatPagine<>(elements.stream().<R>map(conversion).toList(), page, taille, total);
    }
}
