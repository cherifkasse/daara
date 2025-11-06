package com.daara.pedagogy.dto;

import com.daara.common.enums.ProgressionStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour les requêtes de session de récitation.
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
@Schema(description = "Données pour une session de récitation")
public class RecitationRequest {

    @Schema(description = "ID du Talibé", example = "1")
    @NotNull(message = "L'ID du Talibé est obligatoire")
    @Positive(message = "L'ID du Talibé doit être positif")
    @JsonProperty("talibeId")
    private Long talibeId;

    @Schema(description = "ID de la Sourate", example = "1")
    @NotNull(message = "L'ID de la Sourate est obligatoire")
    @Positive(message = "L'ID de la Sourate doit être positif")
    @JsonProperty("sourateId")
    private Long sourateId;

    @Schema(description = "Résultat de l'évaluation")
    @JsonProperty("resultat")
    private ProgressionStatus resultat;

    @Schema(description = "Feedback de l'Oustaz")
    @Size(max = 1000, message = "Le feedback ne peut dépasser 1000 caractères")
    @JsonProperty("feedback")
    private String feedback;

    @Schema(description = "URL de l'audio de récitation")
    @JsonProperty("audioUrl")
    private String audioUrl;

    @Schema(description = "Durée de la session en secondes", example = "300")
    @Min(value = 0, message = "La durée ne peut être négative")
    @JsonProperty("dureeSecondes")
    private Integer dureeSecondes;

    @Schema(description = "Versets récités (JSON)", example = "[1,2,3]")
    @Size(max = 500, message = "Les versets récités ne peuvent dépasser 500 caractères")
    @JsonProperty("versetsRecites")
    private String versetsRecites;

    @Schema(description = "Score de la récitation", example = "85")
    @Min(value = 0, message = "Le score ne peut être inférieur à 0")
    @Max(value = 100, message = "Le score ne peut être supérieur à 100")
    @JsonProperty("score")
    private Integer score;

    @Schema(description = "Nombre d'erreurs", example = "2")
    @Min(value = 0, message = "Le nombre d'erreurs ne peut être négatif")
    @JsonProperty("nombreErreurs")
    private Integer nombreErreurs;

    @Schema(description = "Notes additionnelles")
    @Size(max = 500, message = "Les notes ne peuvent dépasser 500 caractères")
    @JsonProperty("notes")
    private String notes;

    @Schema(description = "Session publique", example = "false")
    @JsonProperty("sessionPublique")
    private Boolean sessionPublique;
}