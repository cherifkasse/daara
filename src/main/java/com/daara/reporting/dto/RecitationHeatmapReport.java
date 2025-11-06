package com.daara.reporting.dto;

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
import java.util.List;
import java.util.Map;

/**
 * DTO pour la heatmap des récitations (visualisation temporelle).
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
@Schema(description = "Rapport heatmap des sessions de récitation")
public class RecitationHeatmapReport {

    @Schema(description = "Date de début de la période analysée", example = "2024-01-01")
    @JsonProperty("dateDebut")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateDebut;

    @Schema(description = "Date de fin de la période analysée", example = "2024-01-31")
    @JsonProperty("dateFin")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateFin;

    @Schema(description = "Nombre total de sessions dans la période", example = "150")
    @JsonProperty("totalSessions")
    private Integer totalSessions;

    @Schema(description = "Nombre de jours avec activité", example = "25")
    @JsonProperty("joursActifs")
    private Integer joursActifs;

    @Schema(description = "Heure de pic d'activité", example = "14")
    @JsonProperty("peakHour")
    private Integer peakHour;

    @Schema(description = "Jour de la semaine le plus actif", example = "MARDI")
    @JsonProperty("jourPlusActif")
    private String jourPlusActif;

    @Schema(description = "Moyenne de sessions par jour", example = "4.8")
    @JsonProperty("averageSessionsPerDay")
    private Double averageSessionsPerDay;

    @Schema(description = "Données de la heatmap par jour et heure")
    @JsonProperty("heatmapData")
    private Map<String, Map<Integer, Integer>> heatmapData;

    @Schema(description = "Statistiques par jour de la semaine")
    @JsonProperty("weekdayStats")
    private Map<String, WeekdayStats> weekdayStats;

    @Schema(description = "Statistiques par heure")
    @JsonProperty("hourlyStats")
    private Map<Integer, HourlyStats> hourlyStats;

    @Schema(description = "Tendances temporelles")
    @JsonProperty("trends")
    private TrendAnalysis trends;

    @Schema(description = "Top 10 des jours les plus actifs")
    @JsonProperty("topDays")
    private List<DayActivity> topDays;

    @Schema(description = "Périodes d'inactivité prolongée")
    @JsonProperty("inactivePeriods")
    private List<InactivePeriod> inactivePeriods;

    @Schema(description = "Métriques de régularité")
    @JsonProperty("regularity")
    private RegularityMetrics regularity;

    @Schema(description = "Date de génération du rapport", example = "2024-01-15T10:30:00")
    @JsonProperty("generatedAt")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Builder.Default
    private LocalDateTime generatedAt = LocalDateTime.now();

    @Schema(description = "Filtres appliqués")
    @JsonProperty("filters")
    private HeatmapFilters filters;

    // =============================================================================
    // CLASSES INTERNES
    // =============================================================================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Statistiques par jour de la semaine")
    public static class WeekdayStats {

        @Schema(description = "Nom du jour", example = "Lundi")
        @JsonProperty("dayName")
        private String dayName;

        @Schema(description = "Nombre total de sessions", example = "25")
        @JsonProperty("totalSessions")
        private Integer totalSessions;

        @Schema(description = "Moyenne de sessions", example = "3.6")
        @JsonProperty("averageSessions")
        private Double averageSessions;

        @Schema(description = "Heure de pic pour ce jour", example = "15")
        @JsonProperty("peakHour")
        private Integer peakHour;

        @Schema(description = "Pourcentage d'activité", example = "18.5")
        @JsonProperty("activityPercentage")
        private Double activityPercentage;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Statistiques par heure")
    public static class HourlyStats {

        @Schema(description = "Heure (0-23)", example = "14")
        @JsonProperty("hour")
        private Integer hour;

        @Schema(description = "Nombre total de sessions", example = "35")
        @JsonProperty("totalSessions")
        private Integer totalSessions;

        @Schema(description = "Moyenne de sessions pour cette heure", example = "2.3")
        @JsonProperty("averageSessions")
        private Double averageSessions;

        @Schema(description = "Jour le plus actif à cette heure", example = "Mardi")
        @JsonProperty("mostActiveDay")
        private String mostActiveDay;

        @Schema(description = "Pourcentage d'activité", example = "12.8")
        @JsonProperty("activityPercentage")
        private Double activityPercentage;

        @Schema(description = "Label formaté", example = "14h00")
        @JsonProperty("label")
        private String label;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Analyse des tendances")
    public static class TrendAnalysis {

        @Schema(description = "Tendance générale", example = "CROISSANTE")
        @JsonProperty("trend")
        private String trend;

        @Schema(description = "Pourcentage de changement", example = "15.2")
        @JsonProperty("changePercentage")
        private Double changePercentage;

        @Schema(description = "Sessions première semaine", example = "20")
        @JsonProperty("firstWeekSessions")
        private Integer firstWeekSessions;

        @Schema(description = "Sessions dernière semaine", example = "28")
        @JsonProperty("lastWeekSessions")
        private Integer lastWeekSessions;

        @Schema(description = "Pic d'activité détecté", example = "2024-01-15")
        @JsonProperty("peakDate")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate peakDate;

        @Schema(description = "Creux d'activité détecté", example = "2024-01-08")
        @JsonProperty("lowDate")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate lowDate;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Activité d'un jour spécifique")
    public static class DayActivity {

        @Schema(description = "Date du jour", example = "2024-01-15")
        @JsonProperty("date")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate date;

        @Schema(description = "Nombre de sessions", example = "12")
        @JsonProperty("sessions")
        private Integer sessions;

        @Schema(description = "Nom du jour de la semaine", example = "Lundi")
        @JsonProperty("dayOfWeek")
        private String dayOfWeek;

        @Schema(description = "Heures d'activité", example = "[9, 14, 16, 20]")
        @JsonProperty("activeHours")
        private List<Integer> activeHours;

        @Schema(description = "Durée totale en minutes", example = "180")
        @JsonProperty("totalDurationMinutes")
        private Integer totalDurationMinutes;

        @Schema(description = "Label formaté", example = "Lundi 15 Jan - 12 sessions")
        @JsonProperty("label")
        private String label;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Période d'inactivité")
    public static class InactivePeriod {

        @Schema(description = "Date de début", example = "2024-01-10")
        @JsonProperty("startDate")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate startDate;

        @Schema(description = "Date de fin", example = "2024-01-12")
        @JsonProperty("endDate")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate endDate;

        @Schema(description = "Durée en jours", example = "3")
        @JsonProperty("durationDays")
        private Integer durationDays;

        @Schema(description = "Raison possible", example = "Weekend")
        @JsonProperty("possibleReason")
        private String possibleReason;

        @Schema(description = "Impact sur la régularité", example = "FAIBLE")
        @JsonProperty("impact")
        private String impact;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Métriques de régularité")
    public static class RegularityMetrics {

        @Schema(description = "Score de régularité (0-100)", example = "78.5")
        @JsonProperty("regularityScore")
        private Double regularityScore;

        @Schema(description = "Coefficient de variation", example = "0.32")
        @JsonProperty("variationCoefficient")
        private Double variationCoefficient;

        @Schema(description = "Nombre de jours consécutifs maximum", example = "7")
        @JsonProperty("maxConsecutiveDays")
        private Integer maxConsecutiveDays;

        @Schema(description = "Écart-type des sessions quotidiennes", example = "2.1")
        @JsonProperty("dailyStandardDeviation")
        private Double dailyStandardDeviation;

        @Schema(description = "Évaluation qualitative", example = "REGULIER")
        @JsonProperty("assessment")
        private String assessment;

        @Schema(description = "Recommandations d'amélioration")
        @JsonProperty("recommendations")
        private List<String> recommendations;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Filtres appliqués à la heatmap")
    public static class HeatmapFilters {

        @Schema(description = "ID de l'Oustaz filtré", example = "123")
        @JsonProperty("oustazId")
        private Long oustazId;

        @Schema(description = "Nom de l'Oustaz", example = "Cheikh Ahmed")
        @JsonProperty("oustazNom")
        private String oustazNom;

        @Schema(description = "ID du Daara filtré", example = "456")
        @JsonProperty("daaraId")
        private Long daaraId;

        @Schema(description = "Nom du Daara", example = "Daara Al-Azhar")
        @JsonProperty("daaraNom")
        private String daaraNom;

        @Schema(description = "Filtre par statut de session", example = "VALIDE")
        @JsonProperty("sessionStatus")
        private String sessionStatus;

        @Schema(description = "Score minimum", example = "70")
        @JsonProperty("minScore")
        private Integer minScore;
    }

    // =============================================================================
    // MÉTHODES UTILITAIRES
    // =============================================================================

    /**
     * Calcule les statistiques dérivées
     */
    public void calculateDerivedStats() {
        if (dateDebut != null && dateFin != null) {
            long totalDays = java.time.temporal.ChronoUnit.DAYS.between(dateDebut, dateFin) + 1;

            if (heatmapData != null) {
                this.joursActifs = (int) heatmapData.values().stream()
                        .filter(dayData -> dayData.values().stream().mapToInt(Integer::intValue).sum() > 0)
                        .count();
            }

            if (totalSessions != null && totalDays > 0) {
                this.averageSessionsPerDay = (double) totalSessions / totalDays;
            }
        }
    }

    /**
     * Détermine le jour de la semaine le plus actif
     */
    public void findMostActiveWeekday() {
        if (weekdayStats != null && !weekdayStats.isEmpty()) {
            this.jourPlusActif = weekdayStats.entrySet().stream()
                    .max(Map.Entry.comparingByValue(
                            (stats1, stats2) -> stats1.getTotalSessions().compareTo(stats2.getTotalSessions())
                    ))
                    .map(Map.Entry::getKey)
                    .orElse(null);
        }
    }

    /**
     * Génère les labels formatés pour les heures
     */
    public void generateHourlyLabels() {
        if (hourlyStats != null) {
            hourlyStats.forEach((hour, stats) -> {
                stats.setLabel(String.format("%02dh00", hour));
            });
        }
    }

    /**
     * Évalue la régularité et génère des recommandations
     */
    public void assessRegularity() {
        if (regularity != null && regularity.getRegularityScore() != null) {
            double score = regularity.getRegularityScore();

            if (score >= 80) {
                regularity.setAssessment("EXCELLENT");
                regularity.setRecommendations(List.of("Maintenez cette excellente régularité"));
            } else if (score >= 60) {
                regularity.setAssessment("REGULIER");
                regularity.setRecommendations(List.of(
                        "Essayez de maintenir des horaires fixes",
                        "Évitez les longues pauses entre les sessions"
                ));
            } else if (score >= 40) {
                regularity.setAssessment("IRREGULIER");
                regularity.setRecommendations(List.of(
                        "Établissez un planning de récitation",
                        "Fixez des rappels quotidiens",
                        "Réduisez les périodes d'inactivité"
                ));
            } else {
                regularity.setAssessment("TRES_IRREGULIER");
                regularity.setRecommendations(List.of(
                        "Créez un programme d'étude structuré",
                        "Commencez par de courtes sessions quotidiennes",
                        "Demandez l'aide de votre Oustaz pour un suivi régulier"
                ));
            }
        }
    }

    /**
     * Formate les labels des activités quotidiennes
     */
    public void formatDayActivityLabels() {
        if (topDays != null) {
            topDays.forEach(day -> {
                String dayName = day.getDayOfWeek();
                String dateStr = day.getDate().format(java.time.format.DateTimeFormatter.ofPattern("dd MMM"));
                day.setLabel(String.format("%s %s - %d sessions", dayName, dateStr, day.getSessions()));
            });
        }
    }
}
