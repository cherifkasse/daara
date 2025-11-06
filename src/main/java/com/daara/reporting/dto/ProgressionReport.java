package com.daara.reporting.dto;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, samedi
 */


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
 * DTO pour les rapports de progression des Talibés.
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
@Schema(description = "Rapport de progression d'un Talibé pour une Sourate")
public class ProgressionReport {

    @Schema(description = "ID de la progression", example = "1")
    @JsonProperty("id")
    private Long id;

    @Schema(description = "Nom complet du Talibé", example = "Mamadou Diallo")
    @JsonProperty("talibeNom")
    private String talibeNom;

    @Schema(description = "ID du Talibé", example = "123")
    @JsonProperty("talibeId")
    private Long talibeId;

    @Schema(description = "Nom de la Sourate", example = "Al-Fatiha")
    @JsonProperty("sourateNom")
    private String sourateNom;

    @Schema(description = "ID de la Sourate", example = "1")
    @JsonProperty("sourateId")
    private Long sourateId;

    @Schema(description = "Ordre de la Sourate dans le Coran", example = "1")
    @JsonProperty("sourateOrdre")
    private Integer sourateOrdre;

    @Schema(description = "Nombre de versets de la Sourate", example = "7")
    @JsonProperty("sourateNombreVersets")
    private Integer sourateNombreVersets;

    @Schema(description = "Statut de la progression")
    @JsonProperty("statut")
    private ProgressionStatus statut;

    @Schema(description = "Pourcentage de progression", example = "75", minimum = "0", maximum = "100")
    @JsonProperty("pourcentage")
    private Integer pourcentage;

    @Schema(description = "Nombre de sessions effectuées", example = "12")
    @JsonProperty("nombreSessions")
    private Integer nombreSessions;

    @Schema(description = "Temps total d'étude en minutes", example = "180")
    @JsonProperty("tempsTotalMinutes")
    private Integer tempsTotalMinutes;

    @Schema(description = "Temps total formaté", example = "3h 0min")
    @JsonProperty("tempsTotalFormate")
    private String tempsTotalFormate;

    @Schema(description = "Date de début de l'apprentissage", example = "2024-01-15T10:30:00")
    @JsonProperty("dateDebut")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dateDebut;

    @Schema(description = "Date de fin de l'apprentissage", example = "2024-02-15T15:45:00")
    @JsonProperty("dateFin")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dateFin;

    @Schema(description = "Date de la dernière récitation", example = "2024-02-10T14:20:00")
    @JsonProperty("dateDerniereRecitation")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dateDerniereRecitation;

    @Schema(description = "Objectif de completion", example = "2024-03-01T00:00:00")
    @JsonProperty("objectifCompletion")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime objectifCompletion;

    @Schema(description = "Commentaire de l'Oustaz")
    @JsonProperty("commentaire")
    private String commentaire;

    @Schema(description = "Versets validés (JSON)", example = "[1,2,3,4,5]")
    @JsonProperty("versetsValides")
    private String versetsValides;

    @Schema(description = "Nombre de versets validés", example = "5")
    @JsonProperty("nombreVersetsValides")
    private Integer nombreVersetsValides;

    @Schema(description = "Score moyen des récitations", example = "85.5")
    @JsonProperty("scoreMoyen")
    private Double scoreMoyen;

    @Schema(description = "Dernière note obtenue", example = "92")
    @JsonProperty("derniereNote")
    private Integer derniereNote;

    @Schema(description = "Indique si la progression est terminée", example = "false")
    @JsonProperty("isTerminee")
    private Boolean isTerminee;

    @Schema(description = "Indique si la progression est en cours", example = "true")
    @JsonProperty("isEnCours")
    private Boolean isEnCours;

    @Schema(description = "Niveau de difficulté estimé", example = "MOYEN")
    @JsonProperty("niveauDifficulte")
    private String niveauDifficulte;

    @Schema(description = "Rythme d'apprentissage", example = "REGULIER")
    @JsonProperty("rythmeApprentissage")
    private String rythmeApprentissage;

    @Schema(description = "Informations sur l'Oustaz")
    @JsonProperty("oustazInfo")
    private OustazInfo oustazInfo;

    @Schema(description = "Statistiques détaillées")
    @JsonProperty("statistiques")
    private ProgressionStats statistiques;

    @Schema(description = "Date de génération du rapport", example = "2024-01-15T10:30:00")
    @JsonProperty("generatedAt")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Builder.Default
    private LocalDateTime generatedAt = LocalDateTime.now();

    // =============================================================================
    // MÉTHODES UTILITAIRES
    // =============================================================================

    /**
     * Calcule et définit le temps total formaté
     */
    public void setTempsTotalMinutes(Integer tempsTotalMinutes) {
        this.tempsTotalMinutes = tempsTotalMinutes;
        if (tempsTotalMinutes != null) {
            int heures = tempsTotalMinutes / 60;
            int minutes = tempsTotalMinutes % 60;
            this.tempsTotalFormate = String.format("%dh %dmin", heures, minutes);
        }
    }

    /**
     * Détermine le statut basé sur le pourcentage et autres critères
     */
    public void updateDerivedFields() {
        // Calculer si terminé
        this.isTerminee = statut == ProgressionStatus.VALIDE && pourcentage != null && pourcentage == 100;

        // Calculer si en cours
        this.isEnCours = !isTerminee && pourcentage != null && pourcentage > 0;

        // Estimer la difficulté basée sur les métriques
        if (sourateNombreVersets != null) {
            if (sourateNombreVersets <= 10) {
                this.niveauDifficulte = "FACILE";
            } else if (sourateNombreVersets <= 50) {
                this.niveauDifficulte = "MOYEN";
            } else {
                this.niveauDifficulte = "DIFFICILE";
            }
        }

        // Évaluer le rythme d'apprentissage
        if (nombreSessions != null && tempsTotalMinutes != null && dateDebut != null) {
            long joursEcoules = java.time.temporal.ChronoUnit.DAYS.between(dateDebut.toLocalDate(), LocalDateTime.now().toLocalDate());
            if (joursEcoules > 0) {
                double sessionsParJour = (double) nombreSessions / joursEcoules;
                if (sessionsParJour >= 1.0) {
                    this.rythmeApprentissage = "INTENSIF";
                } else if (sessionsParJour >= 0.5) {
                    this.rythmeApprentissage = "REGULIER";
                } else {
                    this.rythmeApprentissage = "LENT";
                }
            }
        }
    }

    // =============================================================================
    // CLASSES INTERNES
    // =============================================================================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Informations sur l'Oustaz responsable")
    public static class OustazInfo {

        @Schema(description = "ID de l'Oustaz", example = "456")
        @JsonProperty("id")
        private Long id;

        @Schema(description = "Nom complet de l'Oustaz", example = "Cheikh Ahmed Tidiane")
        @JsonProperty("nomComplet")
        private String nomComplet;

        @Schema(description = "Spécialité de l'Oustaz", example = "Tajwid et Mémorisation")
        @JsonProperty("specialite")
        private String specialite;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Statistiques détaillées de progression")
    public static class ProgressionStats {

        @Schema(description = "Nombre d'erreurs total", example = "5")
        @JsonProperty("nombreErreurs")
        private Integer nombreErreurs;

        @Schema(description = "Taux de réussite", example = "92.5")
        @JsonProperty("tauxReussite")
        private Double tauxReussite;

        @Schema(description = "Temps moyen par session en minutes", example = "25")
        @JsonProperty("tempsMoyenParSession")
        private Double tempsMoyenParSession;

        @Schema(description = "Progression par semaine", example = "15.5")
        @JsonProperty("progressionParSemaine")
        private Double progressionParSemaine;

        @Schema(description = "Prochaine session recommandée", example = "2024-01-16T10:00:00")
        @JsonProperty("prochainSessionRecommandee")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime prochainSessionRecommandee;

        @Schema(description = "Estimation de completion", example = "2024-02-28T00:00:00")
        @JsonProperty("estimationCompletion")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime estimationCompletion;
    }
}
