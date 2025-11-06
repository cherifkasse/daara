package com.daara.media.dto;

import com.daara.common.enums.MediaType;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

/**
 * DTO pour les requêtes d'upload de médias.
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
@Schema(description = "Données pour uploader un média")
public class MediaUploadRequest {

    @Schema(description = "Fichier à uploader")
    @NotNull(message = "Le fichier est obligatoire")
    private MultipartFile file;

    @Schema(description = "Description du média")
    @Size(max = 500, message = "La description ne peut dépasser 500 caractères")
    @JsonProperty("description")
    private String description;

    @Schema(description = "Accès public", example = "false")
    @JsonProperty("publicAccess")
    @Builder.Default
    private Boolean publicAccess = false;

    @Schema(description = "Type de média forcé (optionnel)")
    @JsonProperty("forceType")
    private MediaType forceType;

    @Schema(description = "Générer une thumbnail automatiquement", example = "true")
    @JsonProperty("generateThumbnail")
    @Builder.Default
    private Boolean generateThumbnail = true;
}

