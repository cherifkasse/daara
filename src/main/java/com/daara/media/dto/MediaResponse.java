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
 * DTO pour les réponses contenant les données d'un média.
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
@Schema(description = "Données d'un média")
public class MediaResponse {

    @Schema(description = "ID unique du média", example = "1")
    @JsonProperty("id")
    private Long id;

    @Schema(description = "Nom du fichier", example = "recitation_fatiha.mp3")
    @JsonProperty("nom")
    private String nom;

    @Schema(description = "Type de média")
    @JsonProperty("type")
    private MediaType type;

    @Schema(description = "Taille en octets", example = "2048576")
    @JsonProperty("taille")
    private Long taille;

    @Schema(description = "Taille formatée", example = "2.0 MB")
    @JsonProperty("tailleFormatee")
    private String tailleFormatee;

    @Schema(description = "Type de contenu MIME", example = "audio/mp3")
    @JsonProperty("contentType")
    private String contentType;

    @Schema(description = "Description du média")
    @JsonProperty("description")
    private String description;

    @Schema(description = "Accès public", example = "false")
    @JsonProperty("publicAccess")
    private Boolean publicAccess;

    @Schema(description = "Durée en secondes (pour audio/vidéo)", example = "180")
    @JsonProperty("dureeSecondes")
    private Integer dureeSecondes;

    @Schema(description = "Durée formatée", example = "03:00")
    @JsonProperty("dureeFormatee")
    private String dureeFormatee;

    @Schema(description = "Largeur (pour images/vidéos)", example = "1920")
    @JsonProperty("largeur")
    private Integer largeur;

    @Schema(description = "Hauteur (pour images/vidéos)", example = "1080")
    @JsonProperty("hauteur")
    private Integer hauteur;

    @Schema(description = "URL de la thumbnail")
    @JsonProperty("thumbnailUrl")
    private String thumbnailUrl;

    @Schema(description = "URL de téléchargement/streaming")
    @JsonProperty("downloadUrl")
    private String downloadUrl;

    @Schema(description = "URL de streaming (pour audio/vidéo)")
    @JsonProperty("streamUrl")
    private String streamUrl;

    @Schema(description = "Média archivé", example = "false")
    @JsonProperty("archive")
    private Boolean archive;

    @Schema(description = "Date d'upload", example = "2025-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("dateUpload")
    private LocalDateTime dateUpload;

    @Schema(description = "Informations sur le propriétaire")
    @JsonProperty("proprietaire")
    private ProprietaireResponse proprietaire;

    @Schema(description = "Métadonnées du fichier")
    @JsonProperty("metadata")
    private MediaMetadataResponse metadata;

    @Schema(description = "Date de création", example = "2025-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    @Schema(description = "Indique si c'est une image", example = "false")
    @JsonProperty("isImage")
    private Boolean isImage;

    @Schema(description = "Indique si c'est un audio", example = "true")
    @JsonProperty("isAudio")
    private Boolean isAudio;

    @Schema(description = "Indique si c'est une vidéo", example = "false")
    @JsonProperty("isVideo")
    private Boolean isVideo;

    @Schema(description = "Indique si c'est un document", example = "false")
    @JsonProperty("isDocument")
    private Boolean isDocument;

    @Schema(description = "A une thumbnail", example = "false")
    @JsonProperty("hasThumbnail")
    private Boolean hasThumbnail;

    @Schema(description = "Est streamable", example = "true")
    @JsonProperty("isStreamable")
    private Boolean isStreamable;

    // Classes internes
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Informations sur le propriétaire")
    public static class ProprietaireResponse {
        @JsonProperty("id")
        private Long id;
        @JsonProperty("nomComplet")
        private String nomComplet;
        @JsonProperty("username")
        private String username;
        @JsonProperty("role")
        private String role;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Métadonnées du média")
    public static class MediaMetadataResponse {
        @JsonProperty("resolution")
        private String resolution;
        @JsonProperty("aspectRatio")
        private String aspectRatio;
        @JsonProperty("bitrate")
        private String bitrate;
        @JsonProperty("codec")
        private String codec;
        @JsonProperty("sampleRate")
        private String sampleRate;
    }
}

