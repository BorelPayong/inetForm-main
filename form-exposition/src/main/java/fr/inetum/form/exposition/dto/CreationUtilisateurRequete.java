package fr.inetum.form.exposition.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Les contraintes reprennent celles du domaine pour renvoyer des erreurs detaillees par champ ;
 * le domaine reste la reference et revalide a la construction.
 */
@Schema(name = "CreationUtilisateur", description = "Donnees de creation d'un utilisateur")
public record CreationUtilisateurRequete(
        @Schema(example = "jeanne.martin@inetum.fr") @NotBlank @Email @Size(max = 254) String email,
        @Schema(example = "Martin") @NotBlank @Size(max = 100) String nom,
        @Schema(example = "Jeanne") @NotBlank @Size(max = 100) String prenom,
        @Schema(example = "01-01-2026") @NotBlank LocalDate dateNaissance) {
}
