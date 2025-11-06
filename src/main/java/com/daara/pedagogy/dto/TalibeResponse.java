package com.daara.pedagogy.dto;

import com.daara.common.enums.UserStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO pour les réponses contenant les données d'un Talibé.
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
@Schema(description = "Données d'un Talibé")
public class TalibeResponse {

    @Schema(description = "ID unique du Talibé", example = "1")
    @JsonProperty("id")
    private Long id;

    @Schema(description = "Nom d'utilisateur", example = "aissatou.diallo")
    @JsonProperty("username")
    private String username;

    @Schema(description = "Nom complet", example = "Aïssatou Diallo")
    @JsonProperty("nomComplet")
    private String nomComplet;

    @Schema(description = "Nom", example = "Diallo")
    @JsonProperty("nom")
    private String nom;

    @Schema(description = "Prénom", example = "Aïssatou")
    @JsonProperty("prenom")
    private String prenom;

    @Schema(description = "Email", example = "aissatou.diallo@email.com")
    @JsonProperty("email")
    private String email;

    @Schema(description = "Téléphone", example = "+221701234567")
    @JsonProperty("telephone")
    private String telephone;

    @Schema(description = "Âge", example = "12")
    @JsonProperty("age")
    private Integer age;

    @Schema(description = "Date de naissance", example = "2011-03-15")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonProperty("dateNaissance")
    private LocalDate dateNaissance;

    @Schema(description = "Niveau", example = "Débutant")
    @JsonProperty("niveau")
    private String niveau;

    @Schema(description = "Contact parent", example = "+221701234568")
    @JsonProperty("contactParent")
    private String contactParent;

    @Schema(description = "Adresse", example = "Médina, Dakar")
    @JsonProperty("adresse")
    private String adresse;

    @Schema(description = "Date d'inscription", example = "2025-01-15")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonProperty("dateInscription")
    private LocalDate dateInscription;

    @Schema(description = "Statut du Talibé")
    @JsonProperty("statut")
    private UserStatus statut;

    @Schema(description = "Informations sur l'Oustaz responsable")
    @JsonProperty("oustaz")
    private OustazSummaryResponse oustaz;

    @Schema(description = "Statistiques de progression")
    @JsonProperty("statistiques")
    private TalibeStatsResponse statistiques;

    @Schema(description = "Date de création", example = "2025-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    @Schema(description = "Date de dernière modification", example = "2025-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("updatedAt")
    private LocalDateTime updatedAt;

    // Classe interne pour les statistiques
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Statistiques d'un Talibé")
    public static class TalibeStatsResponse {

        @Schema(description = "Nombre total de Sourates assignées", example = "5")
        @JsonProperty("sourates_assignees")
        private Integer souratesAssignees;

        @Schema(description = "Nombre de Sourates complétées", example = "2")
        @JsonProperty("sourates_completees")
        private Integer souratesCompletees;

        @Schema(description = "Nombre de sessions de récitation", example = "25")
        @JsonProperty("total_sessions")
        private Integer totalSessions;

        @Schema(description = "Temps total d'étude en minutes", example = "450")
        @JsonProperty("temps_total_minutes")
        private Integer tempsTotalMinutes;

        @Schema(description = "Progression moyenne en pourcentage", example = "75")
        @JsonProperty("progression_moyenne")
        private Double progressionMoyenne;

        @Schema(description = "Dernière activité", example = "2025-01-15T10:30:00")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @JsonProperty("derniere_activite")
        private LocalDateTime derniereActivite;
    }
}