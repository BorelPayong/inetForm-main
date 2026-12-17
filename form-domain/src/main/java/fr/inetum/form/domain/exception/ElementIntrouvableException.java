package fr.inetum.form.domain.exception;

/**
 * L'element demande n'existe pas (traduit en HTTP 404 par l'exposition).
 */
public class ElementIntrouvableException extends RuntimeException {

    public ElementIntrouvableException(final String typeElement, final Object identifiant) {
        super(typeElement + " " + identifiant + " introuvable");
    }
}
