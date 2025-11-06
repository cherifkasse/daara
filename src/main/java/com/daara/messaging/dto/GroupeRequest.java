package com.daara.messaging.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO pour les requêtes de création/modification de groupes.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Données pour créer ou modifier un groupe")
public class GroupeRequest {

    @Schema(description = "Nom du groupe", example = "Niveau Débutant 2025")
    @NotBlank(message = "Le nom du groupe est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    @JsonProperty("nom")
    private String nom;

    @Schema(description = "Description du groupe", example = "Groupe des Talibés de niveau débutant pour l'année 2025")
    @Size(max = 500, message = "La description ne peut dépasser 500 caractères")
    @JsonProperty("description")
    private String description;

    @Schema(description = "Niveau du groupe", example = "Débutant")
    @Size(max = 50, message = "Le niveau ne peut dépasser 50 caractères")
    @JsonProperty("niveau")
    private String niveau;

    @Schema(description = "Couleur du groupe (code hexadécimal)", example = "#FF5733")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "La couleur doit être un code hexadécimal valide")
    @JsonProperty("couleurGroupe")
    private String couleurGroupe;

    @Schema(description = "Liste des IDs des Talibés à ajouter au groupe")
    @NotEmpty(message = "Le groupe doit contenir au moins un Talibé")
    @JsonProperty("talibesIds")
    private List<Long> talibesIds;

    @Schema(description = "Groupe actif", example = "true")
    @JsonProperty("actif")
    @Builder.Default
    private Boolean actif = true;

    @Schema(description = "Nombre maximum de Talibés", example = "50")
    @Min(value = 1, message = "Le nombre maximum doit être supérieur à 0")
    @Max(value = 1000, message = "Le nombre maximum ne peut dépasser 1000")
    @JsonProperty("nombreMaxTalibes")
    private Integer nombreMaxTalibes;
}

