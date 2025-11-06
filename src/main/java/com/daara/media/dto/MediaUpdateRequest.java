package com.daara.media.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour les requêtes de mise à jour de médias.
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
@Schema(description = "Données pour mettre à jour un média")
public class MediaUpdateRequest {

    @Schema(description = "Nouveau nom du fichier")
    @Size(min = 1, max = 255, message = "Le nom doit contenir entre 1 et 255 caractères")
    @JsonProperty("nom")
    private String nom;

    @Schema(description = "Nouvelle description")
    @Size(max = 500, message = "La description ne peut dépasser 500 caractères")
    @JsonProperty("description")
    private String description;

    @Schema(description = "Accès public", example = "false")
    @JsonProperty("publicAccess")
    private Boolean publicAccess;

    @Schema(description = "Archiver le média", example = "false")
    @JsonProperty("archive")
    private Boolean archive;
}
