package com.daara.pedagogy.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour les requêtes de création/modification de Sourate.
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
@Schema(description = "Données pour créer ou modifier une Sourate")
public class SourateRequest {

    @Schema(description = "Nom de la Sourate", example = "Al-Fatiha")
    @NotBlank(message = "Le nom de la sourate est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    @JsonProperty("nom")
    private String nom;

    @Schema(description = "Nom en arabe", example = "الفاتحة")
    @Size(max = 100, message = "Le nom arabe ne peut dépasser 100 caractères")
    @JsonProperty("nomArabe")
    private String nomArabe;

    @Schema(description = "Ordre dans le Coran", example = "1")
    @NotNull(message = "L'ordre de la sourate est obligatoire")
    @Min(value = 1, message = "L'ordre doit être supérieur à 0")
    @Max(value = 114, message = "L'ordre ne peut dépasser 114")
    @JsonProperty("ordre")
    private Integer ordre;

    @Schema(description = "Nombre de versets", example = "7")
    @NotNull(message = "Le nombre de versets est obligatoire")
    @Min(value = 1, message = "Le nombre de versets doit être supérieur à 0")
    @JsonProperty("nombreVersets")
    private Integer nombreVersets;

    @Schema(description = "Description de la Sourate")
    @Size(max = 1000, message = "La description ne peut dépasser 1000 caractères")
    @JsonProperty("description")
    private String description;

    @Schema(description = "Lieu de révélation", example = "Mecque", allowableValues = {"Mecque", "Médine"})
    @Size(max = 50, message = "Le lieu de révélation ne peut dépasser 50 caractères")
    @JsonProperty("lieuRevelation")
    private String lieuRevelation;

    @Schema(description = "Ordre chronologique de révélation", example = "5")
    @Min(value = 1, message = "L'ordre de révélation doit être supérieur à 0")
    @JsonProperty("ordreRevelation")
    private Integer ordreRevelation;
}