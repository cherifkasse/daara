package com.daara.messaging.dto;

import com.daara.pedagogy.dto.OustazSummaryResponse;
import com.daara.pedagogy.dto.TalibeSummaryResponse;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO pour les réponses contenant les données d'un groupe.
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
@Schema(description = "Données d'un groupe de discussion")
public class GroupeResponse {

    @Schema(description = "ID unique du groupe", example = "1")
    @JsonProperty("id")
    private Long id;

    @Schema(description = "Nom du groupe", example = "Niveau Débutant 2025")
    @JsonProperty("nom")
    private String nom;

    @Schema(description = "Description du groupe")
    @JsonProperty("description")
    private String description;

    @Schema(description = "Niveau du groupe", example = "Débutant")
    @JsonProperty("niveau")
    private String niveau;

    @Schema(description = "Couleur du groupe", example = "#FF5733")
    @JsonProperty("couleurGroupe")
    private String couleurGroupe;

    @Schema(description = "Informations sur l'Oustaz créateur")
    @JsonProperty("oustaz")
    private OustazSummaryResponse oustaz;

    @Schema(description = "Liste des Talibés membres du groupe")
    @JsonProperty("talibes")
    private List<TalibeSummaryResponse> talibes;

    @Schema(description = "Nombre de Talibés", example = "25")
    @JsonProperty("nombreTalibes")
    private Integer nombreTalibes;

    @Schema(description = "Nombre maximum de Talibés", example = "50")
    @JsonProperty("nombreMaxTalibes")
    private Integer nombreMaxTalibes;

    @Schema(description = "Groupe actif", example = "true")
    @JsonProperty("actif")
    private Boolean actif;

    @Schema(description = "Groupe plein", example = "false")
    @JsonProperty("complet")
    private Boolean complet;

    @Schema(description = "Peut ajouter des Talibés", example = "true")
    @JsonProperty("peutAjouter")
    private Boolean peutAjouter;

    @Schema(description = "Date de création", example = "2025-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    @Schema(description = "Date de dernière modification", example = "2025-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("updatedAt")
    private LocalDateTime updatedAt;

    @Schema(description = "Statistiques du groupe")
    @JsonProperty("statistiques")
    private GroupeStatsResponse statistiques;

    // Classe interne pour les statistiques
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Statistiques d'un groupe")
    public static class GroupeStatsResponse {

        @Schema(description = "Nombre total de messages", example = "150")
        @JsonProperty("totalMessages")
        private Integer totalMessages;

        @Schema(description = "Messages aujourd'hui", example = "5")
        @JsonProperty("messagesAujourdhui")
        private Integer messagesAujourdhui;

        @Schema(description = "Messages cette semaine", example = "25")
        @JsonProperty("messagesSemaine")
        private Integer messagesSemaine;

        @Schema(description = "Dernier message envoyé", example = "2025-01-15T10:30:00")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @JsonProperty("dernierMessage")
        private LocalDateTime dernierMessage;
    }
}

