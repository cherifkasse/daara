package com.daara.media.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * DTO pour les statistiques des médias.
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
@Schema(description = "Statistiques des médias")
public class MediaStatsResponse {

    @Schema(description = "Nombre total de médias", example = "150")
    @JsonProperty("totalMedias")
    private Long totalMedias;

    @Schema(description = "Taille totale en octets", example = "1073741824")
    @JsonProperty("tailleTotale")
    private Long tailleTotale;

    @Schema(description = "Taille totale formatée", example = "1.0 GB")
    @JsonProperty("tailleTotaleFormatee")
    private String tailleTotaleFormatee;

    @Schema(description = "Nombre d'images", example = "50")
    @JsonProperty("nombreImages")
    private Long nombreImages;

    @Schema(description = "Nombre d'audios", example = "75")
    @JsonProperty("nombreAudios")
    private Long nombreAudios;

    @Schema(description = "Nombre de vidéos", example = "20")
    @JsonProperty("nombreVideos")
    private Long nombreVideos;

    @Schema(description = "Nombre de documents", example = "5")
    @JsonProperty("nombreDocuments")
    private Long nombreDocuments;

    @Schema(description = "Médias publics", example = "25")
    @JsonProperty("mediasPublics")
    private Long mediasPublics;

    @Schema(description = "Médias archivés", example = "10")
    @JsonProperty("mediasArchives")
    private Long mediasArchives;

    @Schema(description = "Répartition par type")
    @JsonProperty("repartitionParType")
    private Map<String, TypeStatsResponse> repartitionParType;

    @Schema(description = "Uploads cette semaine", example = "12")
    @JsonProperty("uploadsCetteSemaine")
    private Long uploadsCetteSemaine;

    @Schema(description = "Uploads aujourd'hui", example = "3")
    @JsonProperty("uploadsAujourdhui")
    private Long uploadsAujourdhui;

    @Schema(description = "Taille moyenne des fichiers", example = "2.5 MB")
    @JsonProperty("tailleMoyenne")
    private String tailleMoyenne;

    @Schema(description = "Plus gros fichier", example = "25.0 MB")
    @JsonProperty("plusGrosFichier")
    private String plusGrosFichier;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Statistiques par type")
    public static class TypeStatsResponse {
        @JsonProperty("count")
        private Long count;
        @JsonProperty("taille")
        private Long taille;
        @JsonProperty("tailleFormatee")
        private String tailleFormatee;
        @JsonProperty("pourcentage")
        private Double pourcentage;
    }
}

