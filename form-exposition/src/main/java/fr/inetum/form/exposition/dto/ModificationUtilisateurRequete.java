package fr.inetum.form.exposition.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * L'email, identifiant fonctionnel, n'est pas modifiable.
 */
@Schema(name = "ModificationUtilisateur", description = "Nouveau nom et prenom de l'utilisateur")
public record ModificationUtilisateurRequete(
        @Schema(example = "Durand") @NotBlank @Size(max = 100) String nom,
        @Schema(example = "Paul") @NotBlank @Size(max = 100) String prenom,
        @Schema(example = "01-01-2026")  @NotBlank LocalDate dateNaissance) {
}
