package fr.inetum.form.exposition.controller;

import fr.inetum.form.application.utilisateur.UtilisateurService;
import fr.inetum.form.domain.model.Utilisateur;
import fr.inetum.form.exposition.dto.CreationUtilisateurRequete;
import fr.inetum.form.exposition.dto.ModificationUtilisateurRequete;
import fr.inetum.form.exposition.dto.PageReponse;
import fr.inetum.form.exposition.dto.UtilisateurReponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

/**
 * API de gestion des utilisateurs. Aucune logique metier ici : validation des entrees, appel du cas d'usage,
 * conversion en DTO. Les erreurs sont traduites par {@code GlobalExceptionHandler}.
 */
@RestController
@RequestMapping(path = UtilisateurController.CHEMIN, produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Utilisateurs", description = "Gestion des utilisateurs")
@ApiResponse(responseCode = "500", description = "Erreur interne",
        content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class)))
public class UtilisateurController {

    static final String CHEMIN = "/api/v1/utilisateurs";

    private static final String PROBLEM_JSON = MediaType.APPLICATION_PROBLEM_JSON_VALUE;

    private final UtilisateurService utilisateurService;

    public UtilisateurController(final UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @GetMapping
    @Operation(summary = "Lister les utilisateurs", description = "Liste paginee, triee par nom puis prenom")
    @ApiResponse(responseCode = "200", description = "Page d'utilisateurs")
    @ApiResponse(responseCode = "400", description = "Parametres de pagination invalides",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    public PageReponse<UtilisateurReponse> lister(
            @Parameter(description = "Numero de page (commence a 0)")
            @RequestParam(defaultValue = "0") @Min(0) final int page,
            @Parameter(description = "Nombre d'elements par page (1 a 100)")
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) final int taille) {
        return PageReponse.depuis(utilisateurService.lister(page, taille), UtilisateurReponse::depuis);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un utilisateur")
    @ApiResponse(responseCode = "200", description = "Utilisateur trouve")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    public UtilisateurReponse obtenir(@PathVariable final long id) {
        return UtilisateurReponse.depuis(utilisateurService.obtenir(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Creer un utilisateur")
    @ApiResponse(responseCode = "201", description = "Utilisateur cree ; son URL est dans l'en-tete Location")
    @ApiResponse(responseCode = "400", description = "Donnees invalides (detail par champ dans 'erreurs')",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Email deja utilise",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<UtilisateurReponse> creer(@Valid @RequestBody final CreationUtilisateurRequete requete,
                                                    final UriComponentsBuilder uriBuilder) {
        final Utilisateur cree = utilisateurService.creer(requete.email(), requete.nom(), requete.prenom(), requete.dateNaissance());
        final URI location = uriBuilder.path(CHEMIN + "/{id}").buildAndExpand(cree.getId()).toUri();
        return ResponseEntity.created(location).body(UtilisateurReponse.depuis(cree));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Modifier le nom et le prenom d'un utilisateur")
    @ApiResponse(responseCode = "200", description = "Utilisateur modifie")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    public UtilisateurReponse modifier(@PathVariable final long id,
                                       @Valid @RequestBody final ModificationUtilisateurRequete requete) {
        return UtilisateurReponse.depuis(utilisateurService.renommer(id, requete.nom(), requete.prenom(), requete.dateNaissance()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un utilisateur")
    @ApiResponse(responseCode = "204", description = "Utilisateur supprime")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    public void supprimer(@PathVariable final long id) {
        utilisateurService.supprimer(id);
    }
}
