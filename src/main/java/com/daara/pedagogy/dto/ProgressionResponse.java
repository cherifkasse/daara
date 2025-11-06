package com.daara.pedagogy.dto;

import com.daara.common.enums.ProgressionStatus;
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
 * DTO pour les réponses de progression d'un Talibé.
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
@Schema(description = "Progression d'un Talibé dans une Sourate")
public class ProgressionResponse {

    @Schema(description = "ID de la progression", example = "1")
    @JsonProperty("id")
    private Long id;

    @Schema(description = "Informations sur le Talibé")
    @JsonProperty("talibe")
    private TalibeSummaryResponse talibe;

    @Schema(description = "Informations sur la Sourate")
    @JsonProperty("sourate")
    private SourateSummaryResponse sourate;

    @Schema(description = "Versets validés (JSON)", example = "[1,2,3,5]")
    @JsonProperty("versetsValides")
    private String versetsValides;

    @Schema(description = "Statut de la progression")
    @JsonProperty("statut")
    private ProgressionStatus statut;

    @Schema(description = "Pourcentage de completion", example = "75")
    @JsonProperty("pourcentage")
    private Integer pourcentage;

    @Schema(description = "Date de début", example = "2025-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("dateDebut")
    private LocalDateTime dateDebut;

    @Schema(description = "Date de fin", example = "2025-01-20T15:45:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("dateFin")
    private LocalDateTime dateFin;

    @Schema(description = "Date de dernière récitation", example = "2025-01-18T09:15:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("dateDerniereRecitation")
    private LocalDateTime dateDerniereRecitation;

    @Schema(description = "Commentaire de l'Oustaz")
    @JsonProperty("commentaire")
    private String commentaire;

    @Schema(description = "Nombre de sessions effectuées", example = "12")
    @JsonProperty("nombreSessions")
    private Integer nombreSessions;

    @Schema(description = "Temps total d'étude en minutes", example = "180")
    @JsonProperty("tempsTotalMinutes")
    private Integer tempsTotalMinutes;

    @Schema(description = "Objectif de completion", example = "2025-02-01T00:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("objectifCompletion")
    private LocalDateTime objectifCompletion;

    @Schema(description = "Date de création", example = "2025-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    @Schema(description = "Indicateur de completion", example = "false")
    @JsonProperty("isCompleted")
    private Boolean isCompleted;

    @Schema(description = "Indicateur de progression en cours", example = "true")
    @JsonProperty("isInProgress")
    private Boolean isInProgress;
}