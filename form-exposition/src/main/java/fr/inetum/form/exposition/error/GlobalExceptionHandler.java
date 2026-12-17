package fr.inetum.form.exposition.error;

import fr.inetum.form.domain.exception.ConflitException;
import fr.inetum.form.domain.exception.ElementIntrouvableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;
import java.util.Map;

/**
 * Traduit les exceptions en reponses d'erreur au format RFC 9457 ({@code application/problem+json}).
 * <ul>
 *     <li>{@link ElementIntrouvableException} : 404 ;</li>
 *     <li>{@link ConflitException} et violation de contrainte en base : 409 ;</li>
 *     <li>{@link IllegalArgumentException} (regle du domaine non respectee) : 400 ;</li>
 *     <li>corps de requete invalide : 400 avec le detail par champ dans la propriete {@code erreurs} ;</li>
 *     <li>autres erreurs Spring MVC (parametre invalide, methode non supportee...) : gerees par
 *     {@link ResponseEntityExceptionHandler} ;</li>
 *     <li>erreur inattendue : 500 avec un message generique, le detail technique reste dans les logs.</li>
 * </ul>
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ElementIntrouvableException.class)
    public ProblemDetail elementIntrouvable(final ElementIntrouvableException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(ConflitException.class)
    public ProblemDetail conflit(final ConflitException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    /**
     * Filet de securite si deux requetes simultanees passent la verification metier (ex. meme email) :
     * la contrainte d'unicite en base rejette la seconde. Le message SQL n'est pas expose.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail violationIntegrite(final DataIntegrityViolationException exception) {
        LOGGER.warn("Violation de contrainte en base : {}", exception.getMostSpecificCause().getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "La demande est en conflit avec les donnees existantes");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail requeteInvalide(final IllegalArgumentException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail erreurInattendue(final Exception exception) {
        LOGGER.error("Erreur inattendue", exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur");
    }

    /**
     * Ajoute au ProblemDetail standard la liste des champs en erreur : {@code erreurs: [{champ, message}]}.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(final MethodArgumentNotValidException exception,
                                                                  final HttpHeaders headers,
                                                                  final HttpStatusCode status,
                                                                  final WebRequest request) {
        final List<Map<String, String>> erreurs = exception.getBindingResult().getFieldErrors().stream()
                .map(erreur -> Map.of("champ", erreur.getField(),
                        "message", String.valueOf(erreur.getDefaultMessage())))
                .toList();
        exception.getBody().setDetail("Donnees invalides");
        exception.getBody().setProperty("erreurs", erreurs);
        return super.handleMethodArgumentNotValid(exception, headers, status, request);
    }
}
