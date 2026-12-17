package fr.inetum.form.exposition.dto;

import fr.inetum.form.domain.model.Utilisateur;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "Utilisateur", description = "Utilisateur de l'application")
public record UtilisateurReponse(
        @Schema(description = "Identifiant technique", example = "1") Long id,
        @Schema(description = "Email (en minuscules)", example = "jeanne.martin@inetum.fr") String email,
        @Schema(example = "Martin") String nom,
        @Schema(example = "Jeanne") String prenom,
        @Schema(example = "01-01-2026") LocalDate dateNaissance) {

    public static UtilisateurReponse depuis(final Utilisateur utilisateur) {
        return new UtilisateurReponse(utilisateur.getId(), utilisateur.getEmail(), utilisateur.getNom(),
                utilisateur.getPrenom(), utilisateur.getDateNaissance());
    }
}
