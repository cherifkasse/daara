package com.daara.media.dto;

import com.daara.common.enums.MediaType;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO pour les requêtes de recherche de médias.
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
@Schema(description = "Critères de recherche de médias")
public class MediaSearchRequest {

    @Schema(description = "Mot-clé de recherche")
    @JsonProperty("keyword")
    private String keyword;

    @Schema(description = "Type de média")
    @JsonProperty("type")
    private MediaType type;

    @Schema(description = "Taille minimum en octets")
    @JsonProperty("tailleMin")
    private Long tailleMin;

    @Schema(description = "Taille maximum en octets")
    @JsonProperty("tailleMax")
    private Long tailleMax;

    @Schema(description = "Date de début")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("dateDebut")
    private LocalDateTime dateDebut;

    @Schema(description = "Date de fin")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("dateFin")
    private LocalDateTime dateFin;

    @Schema(description = "Uniquement publics", example = "false")
    @JsonProperty("publicOnly")
    private Boolean publicOnly;

    @Schema(description = "Inclure archivés", example = "false")
    @JsonProperty("includeArchived")
    @Builder.Default
    private Boolean includeArchived = false;

    @Schema(description = "Avec thumbnail uniquement", example = "false")
    @JsonProperty("withThumbnailOnly")
    private Boolean withThumbnailOnly;

    @Schema(description = "ID du propriétaire")
    @JsonProperty("proprietaireId")
    private Long proprietaireId;
}

