package com.daara.reporting.dto;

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
 * DTO pour les statistiques rapides et KPIs.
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
@Schema(description = "Statistiques rapides et indicateurs clés de performance")
public class QuickStats {

    @Schema(description = "Nombre total de Talibés", example = "45")
    @JsonProperty("totalTalibes")
    private Integer totalTalibes;

    @Schema(description = "Nombre total de sessions", example = "1250")
    @JsonProperty("totalSessions")
    private Integer totalSessions;

    @Schema(description = "Progression moyenne", example = "78.5")
    @JsonProperty("averageProgression")
    private Double averageProgression;

    @Schema(description = "Sessions effectuées aujourd'hui", example = "12")
    @JsonProperty("sessionsToday")
    private Integer sessionsToday;

    @Schema(description = "Score moyen global", example = "85.2")
    @JsonProperty("averageScore")
    private Double averageScore;

    @Schema(description = "Taux de réussite global", example = "92.3")
    @JsonProperty("successRate")
    private Double successRate;

    @Schema(description = "Temps d'étude total en heures", example = "450.5")
    @JsonProperty("totalStudyHours")
    private Double totalStudyHours;

    @Schema(description = "Nombre de Sourates en cours", example = "28")
    @JsonProperty("activeSourates")
    private Integer activeSourates;

    @Schema(description = "Nombre de Sourates terminées", example = "67")
    @JsonProperty("completedSourates")
    private Integer completedSourates;

    @Schema(description = "Talibés actifs cette semaine", example = "42")
    @JsonProperty("activeTalibesThisWeek")
    private Integer activeTalibesThisWeek;

    @Schema(description = "Nouvelles progressions ce mois", example = "15")
    @JsonProperty("newProgressionsThisMonth")
    private Integer newProgressionsThisMonth;

    @Schema(description = "Tendance des sessions", example = "CROISSANTE")
    @JsonProperty("sessionsTrend")
    private String sessionsTrend; // CROISSANTE, STABLE, DECROISSANTE

    @Schema(description = "Pourcentage de changement des sessions", example = "12.5")
    @JsonProperty("sessionsChangePercent")
    private Double sessionsChangePercent;

    @Schema(description = "Tendance de progression", example = "STABLE")
    @JsonProperty("progressionTrend")
    private String progressionTrend;

    @Schema(description = "Pourcentage de changement de progression", example = "3.2")
    @JsonProperty("progressionChangePercent")
    private Double progressionChangePercent;

    @Schema(description = "Alertes actives", example = "2")
    @JsonProperty("activeAlerts")
    private Integer activeAlerts;

    @Schema(description = "Niveau d'engagement", example = "ELEVE")
    @JsonProperty("engagementLevel")
    private String engagementLevel; // FAIBLE, MOYEN, ELEVE, EXCELLENT

    @Schema(description = "Score d'engagement", example = "87.5")
    @JsonProperty("engagementScore")
    private Double engagementScore;

    @Schema(description = "Prochaine session recommandée", example = "2024-01-16T09:00:00")
    @JsonProperty("nextRecommendedSession")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime nextRecommendedSession;

    @Schema(description = "Temps moyen par session", example = "25.6")
    @JsonProperty("averageSessionDuration")
    private Double averageSessionDuration;

    @Schema(description = "Fréquence de révision", example = "0.75")
    @JsonProperty("revisionFrequency")
    private Double revisionFrequency;

    @Schema(description = "Performances de la semaine")
    @JsonProperty("weeklyPerformance")
    private WeeklyPerformance weeklyPerformance;

    @Schema(description = "Comparaison avec le mois précédent")
    @JsonProperty("monthlyComparison")
    private MonthlyComparison monthlyComparison;

    @Schema(description = "Top 3 des métriques importantes")
    @JsonProperty("topMetrics")
    private TopMetrics topMetrics;

    @Schema(description = "Date de génération", example = "2024-01-15T10:30:00")
    @JsonProperty("generatedAt")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Builder.Default
    private LocalDateTime generatedAt = LocalDateTime.now();

    // =============================================================================
    // CLASSES INTERNES
    // =============================================================================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Performance hebdomadaire")
    public static class WeeklyPerformance {

        @Schema(description = "Sessions cette semaine", example = "89")
        @JsonProperty("sessionsThisWeek")
        private Integer sessionsThisWeek;

        @Schema(description = "Sessions semaine précédente", example = "76")
        @JsonProperty("sessionsLastWeek")
        private Integer sessionsLastWeek;

        @Schema(description = "Évolution en pourcentage", example = "17.1")
        @JsonProperty("growthPercent")
        private Double growthPercent;

        @Schema(description = "Score moyen cette semaine", example = "84.2")
        @JsonProperty("averageScoreThisWeek")
        private Double averageScoreThisWeek;

        @Schema(description = "Score moyen semaine précédente", example = "82.1")
        @JsonProperty("averageScoreLastWeek")
        private Double averageScoreLastWeek;

        @Schema(description = "Nouvelles progressions", example = "8")
        @JsonProperty("newProgressions")
        private Integer newProgressions;

        @Schema(description = "Progressions terminées", example = "5")
        @JsonProperty("completedProgressions")
        private Integer completedProgressions;

        @Schema(description = "Objectif de sessions", example = "100")
        @JsonProperty("sessionsTarget")
        private Integer sessionsTarget;

        @Schema(description = "Pourcentage d'atteinte de l'objectif", example = "89.0")
        @JsonProperty("targetAchievement")
        private Double targetAchievement;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Comparaison mensuelle")
    public static class MonthlyComparison {

        @Schema(description = "Évolution des Talibés actifs", example = "5.2")
        @JsonProperty("activeTalibesChange")
        private Double activeTalibesChange;

        @Schema(description = "Évolution du score moyen", example = "2.1")
        @JsonProperty("averageScoreChange")
        private Double averageScoreChange;

        @Schema(description = "Évolution du temps d'étude", example = "12.3")
        @JsonProperty("studyTimeChange")
        private Double studyTimeChange;

        @Schema(description = "Évolution du taux de réussite", example = "3.5")
        @JsonProperty("successRateChange")
        private Double successRateChange;

        @Schema(description = "Mois de référence", example = "Décembre 2023")
        @JsonProperty("referenceMonth")
        private String referenceMonth;

        @Schema(description = "Tendance générale", example = "POSITIVE")
        @JsonProperty("overallTrend")
        private String overallTrend; // POSITIVE, NEUTRAL, NEGATIVE
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Top métriques")
    public static class TopMetrics {

        @Schema(description = "Métrique la plus importante")
        @JsonProperty("primary")
        private MetricInfo primary;

        @Schema(description = "Métrique secondaire")
        @JsonProperty("secondary")
        private MetricInfo secondary;

        @Schema(description = "Métrique tertiaire")
        @JsonProperty("tertiary")
        private MetricInfo tertiary;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Information sur une métrique")
    public static class MetricInfo {

        @Schema(description = "Nom de la métrique", example = "Taux de réussite")
        @JsonProperty("name")
        private String name;

        @Schema(description = "Valeur actuelle", example = "92.3")
        @JsonProperty("value")
        private Double value;

        @Schema(description = "Unité de mesure", example = "%")
        @JsonProperty("unit")
        private String unit;

        @Schema(description = "Variation", example = "3.5")
        @JsonProperty("change")
        private Double change;

        @Schema(description = "Type de variation", example = "INCREASE")
        @JsonProperty("changeType")
        private String changeType; // INCREASE, DECREASE, STABLE

        @Schema(description = "Icône représentative", example = "trending-up")
        @JsonProperty("icon")
        private String icon;

        @Schema(description = "Couleur de la métrique", example = "success")
        @JsonProperty("color")
        private String color;

        @Schema(description = "Description courte", example = "En hausse ce mois")
        @JsonProperty("description")
        private String description;
    }

    // =============================================================================
    // MÉTHODES UTILITAIRES
    // =============================================================================

    /**
     * Calcule et définit les tendances basées sur les variations
     */
    public void calculateTrends() {
        // Tendance des sessions
        if (sessionsChangePercent != null) {
            if (sessionsChangePercent > 5) {
                this.sessionsTrend = "CROISSANTE";
            } else if (sessionsChangePercent < -5) {
                this.sessionsTrend = "DECROISSANTE";
            } else {
                this.sessionsTrend = "STABLE";
            }
        }

        // Tendance de progression
        if (progressionChangePercent != null) {
            if (progressionChangePercent > 2) {
                this.progressionTrend = "CROISSANTE";
            } else if (progressionChangePercent < -2) {
                this.progressionTrend = "DECROISSANTE";
            } else {
                this.progressionTrend = "STABLE";
            }
        }
    }

    /**
     * Détermine le niveau d'engagement basé sur les métriques
     */
    public void assessEngagementLevel() {
        if (engagementScore != null) {
            if (engagementScore >= 90) {
                this.engagementLevel = "EXCELLENT";
            } else if (engagementScore >= 75) {
                this.engagementLevel = "ELEVE";
            } else if (engagementScore >= 50) {
                this.engagementLevel = "MOYEN";
            } else {
                this.engagementLevel = "FAIBLE";
            }
        }
    }

    /**
     * Calcule le score d'engagement basé sur plusieurs métriques
     */
    public void calculateEngagementScore() {
        double score = 0;
        int factors = 0;

        // Basé sur l'activité récente
        if (activeTalibesThisWeek != null && totalTalibes != null && totalTalibes > 0) {
            score += ((double) activeTalibesThisWeek / totalTalibes) * 100 * 0.3;
            factors++;
        }

        // Basé sur les sessions quotidiennes
        if (sessionsToday != null && totalTalibes != null && totalTalibes > 0) {
            double dailyEngagement = Math.min(100, ((double) sessionsToday / totalTalibes) * 100);
            score += dailyEngagement * 0.2;
            factors++;
        }

        // Basé sur la progression moyenne
        if (averageProgression != null) {
            score += averageProgression * 0.3;
            factors++;
        }

        // Basé sur le taux de réussite
        if (successRate != null) {
            score += successRate * 0.2;
            factors++;
        }

        if (factors > 0) {
            this.engagementScore = score / factors;
            assessEngagementLevel();
        }
    }

    /**
     * Calcule les comparaisons hebdomadaires
     */
    public void calculateWeeklyComparisons() {
        if (weeklyPerformance != null) {
            WeeklyPerformance wp = weeklyPerformance;

            // Calcul de la croissance des sessions
            if (wp.getSessionsThisWeek() != null && wp.getSessionsLastWeek() != null && wp.getSessionsLastWeek() > 0) {
                double growth = ((double) (wp.getSessionsThisWeek() - wp.getSessionsLastWeek()) / wp.getSessionsLastWeek()) * 100;
                wp.setGrowthPercent(growth);
            }

            // Calcul de l'atteinte des objectifs
            if (wp.getSessionsThisWeek() != null && wp.getSessionsTarget() != null && wp.getSessionsTarget() > 0) {
                double achievement = ((double) wp.getSessionsThisWeek() / wp.getSessionsTarget()) * 100;
                wp.setTargetAchievement(achievement);
            }
        }
    }

    /**
     * Détermine la tendance générale mensuelle
     */
    public void assessMonthlyTrend() {
        if (monthlyComparison != null) {
            MonthlyComparison mc = monthlyComparison;

            // Analyse des changements
            int positiveChanges = 0;
            int negativeChanges = 0;

            if (mc.getActiveTalibesChange() != null) {
                if (mc.getActiveTalibesChange() > 0) positiveChanges++;
                else if (mc.getActiveTalibesChange() < 0) negativeChanges++;
            }

            if (mc.getAverageScoreChange() != null) {
                if (mc.getAverageScoreChange() > 0) positiveChanges++;
                else if (mc.getAverageScoreChange() < 0) negativeChanges++;
            }

            if (mc.getStudyTimeChange() != null) {
                if (mc.getStudyTimeChange() > 0) positiveChanges++;
                else if (mc.getStudyTimeChange() < 0) negativeChanges++;
            }

            if (mc.getSuccessRateChange() != null) {
                if (mc.getSuccessRateChange() > 0) positiveChanges++;
                else if (mc.getSuccessRateChange() < 0) negativeChanges++;
            }

            // Détermination de la tendance
            if (positiveChanges > negativeChanges) {
                mc.setOverallTrend("POSITIVE");
            } else if (negativeChanges > positiveChanges) {
                mc.setOverallTrend("NEGATIVE");
            } else {
                mc.setOverallTrend("NEUTRAL");
            }
        }
    }

    /**
     * Génère les top métriques avec leurs informations
     */
    public void generateTopMetrics() {
        if (this.topMetrics == null) {
            this.topMetrics = TopMetrics.builder().build();
        }

        // Métrique principale : Taux de réussite
        if (successRate != null) {
            String changeType = monthlyComparison != null && monthlyComparison.getSuccessRateChange() != null
                    ? (monthlyComparison.getSuccessRateChange() > 0 ? "INCREASE" :
                    monthlyComparison.getSuccessRateChange() < 0 ? "DECREASE" : "STABLE")
                    : "STABLE";

            this.topMetrics.setPrimary(MetricInfo.builder()
                    .name("Taux de réussite")
                    .value(successRate)
                    .unit("%")
                    .change(monthlyComparison != null ? monthlyComparison.getSuccessRateChange() : null)
                    .changeType(changeType)
                    .icon("INCREASE".equals(changeType) ? "trending-up" :
                            "DECREASE".equals(changeType) ? "trending-down" : "minus")
                    .color("INCREASE".equals(changeType) ? "success" :
                            "DECREASE".equals(changeType) ? "warning" : "info")
                    .description("Performance globale")
                    .build());
        }

        // Métrique secondaire : Score moyen
        if (averageScore != null) {
            String changeType = monthlyComparison != null && monthlyComparison.getAverageScoreChange() != null
                    ? (monthlyComparison.getAverageScoreChange() > 0 ? "INCREASE" :
                    monthlyComparison.getAverageScoreChange() < 0 ? "DECREASE" : "STABLE")
                    : "STABLE";

            this.topMetrics.setSecondary(MetricInfo.builder()
                    .name("Score moyen")
                    .value(averageScore)
                    .unit("/100")
                    .change(monthlyComparison != null ? monthlyComparison.getAverageScoreChange() : null)
                    .changeType(changeType)
                    .icon("star")
                    .color("primary")
                    .description("Qualité des récitations")
                    .build());
        }

        // Métrique tertiaire : Engagement
        if (engagementScore != null) {
            this.topMetrics.setTertiary(MetricInfo.builder()
                    .name("Engagement")
                    .value(engagementScore)
                    .unit("%")
                    .changeType("STABLE")
                    .icon("heart")
                    .color("EXCELLENT".equals(engagementLevel) ? "success" :
                            "ELEVE".equals(engagementLevel) ? "info" : "warning")
                    .description("Motivation des Talibés")
                    .build());
        }
    }

    /**
     * Calcule la prochaine session recommandée
     */
    public void calculateNextRecommendedSession() {
        // Logique simple : si c'est un jour ouvrable, recommander demain à 9h
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next = now.plusDays(1).withHour(9).withMinute(0).withSecond(0);

        // Éviter les weekends (samedi et dimanche)
        while (next.getDayOfWeek().getValue() >= 6) {
            next = next.plusDays(1);
        }

        this.nextRecommendedSession = next;
    }

    /**
     * Valide la cohérence des données
     */
    public boolean isDataConsistent() {
        // Vérifications de base
        if (totalTalibes != null && totalTalibes < 0) return false;
        if (totalSessions != null && totalSessions < 0) return false;
        if (averageProgression != null && (averageProgression < 0 || averageProgression > 100)) return false;
        if (averageScore != null && (averageScore < 0 || averageScore > 100)) return false;
        if (successRate != null && (successRate < 0 || successRate > 100)) return false;

        // Cohérence entre Talibés actifs et total
        if (totalTalibes != null && activeTalibesThisWeek != null && activeTalibesThisWeek > totalTalibes) return false;

        return true;
    }

    // =============================================================================
    // ENUMS ET CONSTANTES
    // =============================================================================

    public enum TrendDirection {
        CROISSANTE("Croissante", "trending-up", "success"),
        STABLE("Stable", "minus", "info"),
        DECROISSANTE("Décroissante", "trending-down", "warning");

        private final String label;
        private final String icon;
        private final String color;

        TrendDirection(String label, String icon, String color) {
            this.label = label;
            this.icon = icon;
            this.color = color;
        }

        public String getLabel() { return label; }
        public String getIcon() { return icon; }
        public String getColor() { return color; }
    }

    public enum EngagementLevel {
        FAIBLE("Faible", "alert-triangle", "danger"),
        MOYEN("Moyen", "activity", "warning"),
        ELEVE("Élevé", "thumbs-up", "info"),
        EXCELLENT("Excellent", "star", "success");

        private final String label;
        private final String icon;
        private final String color;

        EngagementLevel(String label, String icon, String color) {
            this.label = label;
            this.icon = icon;
            this.color = color;
        }

        public String getLabel() { return label; }
        public String getIcon() { return icon; }
        public String getColor() { return color; }
    }

    public enum ChangeType {
        INCREASE("Augmentation", "arrow-up", "success"),
        DECREASE("Diminution", "arrow-down", "danger"),
        STABLE("Stable", "minus", "secondary");

        private final String label;
        private final String icon;
        private final String color;

        ChangeType(String label, String icon, String color) {
            this.label = label;
            this.icon = icon;
            this.color = color;
        }

        public String getLabel() { return label; }
        public String getIcon() { return icon; }
        public String getColor() { return color; }
    }
}
