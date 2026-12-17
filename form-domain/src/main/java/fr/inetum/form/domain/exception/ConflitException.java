package fr.inetum.form.domain.exception;

/**
 * L'operation entre en conflit avec l'etat existant, par exemple un doublon (traduit en HTTP 409 par l'exposition).
 */
public class ConflitException extends RuntimeException {

    public ConflitException(final String message) {
        super(message);
    }
}
