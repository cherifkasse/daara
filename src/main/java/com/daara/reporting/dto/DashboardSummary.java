package com.daara.reporting.dto;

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
import java.util.List;
import java.util.Map;

/**
 * DTO pour le résumé du tableau de bord principal.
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
@Schema(description = "Résumé du tableau de bord avec métriques clés")
public class DashboardSummary {

    @Schema(description = "Nombre total de Talibés", example = "45")
    @JsonProperty("totalTalibes")
    private Integer totalTalibes;

    @Schema(description = "Nombre total de Sourates disponibles", example = "114")
    @JsonProperty("totalSourates")
    private Integer totalSourates;

    @Schema(description = "Nombre total de sessions de récitation", example = "1250")
    @JsonProperty("totalSessions")
    private Integer totalSessions;

    @Schema(description = "Nombre total d'Oustazs", example = "8")
    @JsonProperty("totalOustazs")
    private Integer totalOustazs;

    @Schema(description = "Pourcentage de progression global", example = "67.5")
    @JsonProperty("progressionGlobale")
    private Double progressionGlobale;

    @Schema(description = "Sessions effectuées aujourd'hui", example = "12")
    @JsonProperty("sessionsAujourdhui")
    private Integer sessionsAujourdhui;

    @Schema(description = "Sessions effectuées cette semaine", example = "89")
    @JsonProperty("sessionsCetteSemaine")
    private Integer sessionsCetteSemaine;

    @Schema(description = "Nouvelles inscriptions ce mois", example = "6")
    @JsonProperty("nouvellesInscriptions")
    private Integer nouvellesInscriptions;

    @Schema(description = "Progressions par statut")
    @JsonProperty("progressionsByStatus")
    private Map<ProgressionStatus, Long> progressionsByStatus;

    @Schema(description = "Activités récentes")
    @JsonProperty("recentActivities")
    private List<RecentActivity> recentActivities;

    @Schema(description = "Top des Talibés performants")
    @JsonProperty("topPerformers")
    private List<TopPerformer> topPerformers;

    @Schema(description = "Statistiques de la semaine")
    @JsonProperty("weeklyStats")
    private WeeklyStats weeklyStats;

    @Schema(description = "Alertes et notifications")
    @JsonProperty("alerts")
    private List<DashboardAlert> alerts;

    @Schema(description = "Métriques de performance")
    @JsonProperty("performanceMetrics")
    private PerformanceMetrics performanceMetrics;

    @Schema(description = "Informations sur l'utilisateur connecté")
    @JsonProperty("currentUserInfo")
    private CurrentUserInfo currentUserInfo;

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
    @Schema(description = "Activité récente dans le système")
    public static class RecentActivity {

        @Schema(description = "Type d'activité", example = "NOUVELLE_PROGRESSION")
        @JsonProperty("type")
        private String type;

        @Schema(description = "Description de l'activité", example = "Ahmed a terminé Al-Fatiha")
        @JsonProperty("description")
        private String description;

        @Schema(description = "Nom de l'utilisateur concerné", example = "Ahmed Diop")
        @JsonProperty("userName")
        private String userName;

        @Schema(description = "Avatar/Photo de l'utilisateur")
        @JsonProperty("userAvatar")
        private String userAvatar;

        @Schema(description = "Date de l'activité", example = "2024-01-15T09:15:00")
        @JsonProperty("timestamp")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime timestamp;

        @Schema(description = "Icône associée", example = "check-circle")
        @JsonProperty("icon")
        private String icon;

        @Schema(description = "Couleur du badge", example = "success")
        @JsonProperty("color")
        private String color;

        @Schema(description = "Lien vers les détails")
        @JsonProperty("link")
        private String link;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Talibé performant")
    public static class TopPerformer {

        @Schema(description = "ID du Talibé", example = "123")
        @JsonProperty("talibeId")
        private Long talibeId;

        @Schema(description = "Nom complet", example = "Fatou Seck")
        @JsonProperty("nomComplet")
        private String nomComplet;

        @Schema(description = "Photo/Avatar")
        @JsonProperty("avatar")
        private String avatar;

        @Schema(description = "Score moyen", example = "92.5")
        @JsonProperty("scoreMoyen")
        private Double scoreMoyen;

        @Schema(description = "Sourates terminées", example = "5")
        @JsonProperty("souratesTerminees")
        private Integer souratesTerminees;

        @Schema(description = "Position dans le classement", example = "1")
        @JsonProperty("rank")
        private Integer rank;

        @Schema(description = "Badge de réussite", example = "EXCELLENT")
        @JsonProperty("badge")
        private String badge;

        @Schema(description = "Progression cette semaine", example = "15.5")
        @JsonProperty("progressionSemaine")
        private Double progressionSemaine;

        @Schema(description = "Temps d'étude total en heures", example = "25.5")
        @JsonProperty("tempsEtudeHeures")
        private Double tempsEtudeHeures;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Statistiques hebdomadaires")
    public static class WeeklyStats {

        @Schema(description = "Sessions cette semaine", example = "89")
        @JsonProperty("sessionsThisWeek")
        private Integer sessionsThisWeek;

        @Schema(description = "Sessions semaine précédente", example = "76")
        @JsonProperty("sessionsLastWeek")
        private Integer sessionsLastWeek;

        @Schema(description = "Progression de sessions", example = "17.1")
        @JsonProperty("sessionsGrowth")
        private Double sessionsGrowth;

        @Schema(description = "Nouvelles progressions cette semaine", example = "12")
        @JsonProperty("progressionsThisWeek")
        private Integer progressionsThisWeek;

        @Schema(description = "Score moyen cette semaine", example = "84.2")
        @JsonProperty("averageScoreThisWeek")
        private Double averageScoreThisWeek;

        @Schema(description = "Temps total d'étude cette semaine en heures", example = "156.5")
        @JsonProperty("totalStudyHoursThisWeek")
        private Double totalStudyHoursThisWeek;

        @Schema(description = "Tendance générale", example = "CROISSANTE")
        @JsonProperty("trend")
        private String trend; // CROISSANTE, STABLE, DECROISSANTE

        @Schema(description = "Jour le plus actif", example = "Mardi")
        @JsonProperty("mostActiveDay")
        private String mostActiveDay;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Alerte du tableau de bord")
    public static class DashboardAlert {

        @Schema(description = "Type d'alerte", example = "WARNING")
        @JsonProperty("type")
        private String type; // INFO, WARNING, ERROR, SUCCESS

        @Schema(description = "Titre de l'alerte", example = "Talibés inactifs")
        @JsonProperty("title")
        private String title;

        @Schema(description = "Message de l'alerte", example = "3 Talibés n'ont pas eu de session depuis 7 jours")
        @JsonProperty("message")
        private String message;

        @Schema(description = "Nombre d'éléments concernés", example = "3")
        @JsonProperty("count")
        private Integer count;

        @Schema(description = "Action recommandée", example = "Contacter les Talibés inactifs")
        @JsonProperty("action")
        private String action;

        @Schema(description = "Lien vers l'action")
        @JsonProperty("actionLink")
        private String actionLink;

        @Schema(description = "Icône de l'alerte", example = "alert-triangle")
        @JsonProperty("icon")
        private String icon;

        @Schema(description = "Priorité", example = "MEDIUM")
        @JsonProperty("priority")
        private String priority; // LOW, MEDIUM, HIGH, URGENT

        @Schema(description = "Date de création", example = "2024-01-15T08:00:00")
        @JsonProperty("createdAt")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime createdAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Métriques de performance")
    public static class PerformanceMetrics {

        @Schema(description = "Taux de réussite global", example = "87.5")
        @JsonProperty("successRate")
        private Double successRate;

        @Schema(description = "Temps moyen par session", example = "25.6")
        @JsonProperty("averageSessionDuration")
        private Double averageSessionDuration;

        @Schema(description = "Fréquence moyenne de révision", example = "0.75")
        @JsonProperty("revisionFrequency")
        private Double revisionFrequency;

        @Schema(description = "Progression moyenne par semaine", example = "12.3")
        @JsonProperty("weeklyProgressRate")
        private Double weeklyProgressRate;

        @Schema(description = "Taux d'engagement", example = "92.1")
        @JsonProperty("engagementRate")
        private Double engagementRate;

        @Schema(description = "Score de satisfaction", example = "4.6")
        @JsonProperty("satisfactionScore")
        private Double satisfactionScore;

        @Schema(description = "Comparaison avec le mois précédent")
        @JsonProperty("monthComparison")
        private Map<String, Double> monthComparison;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Informations sur l'utilisateur connecté")
    public static class CurrentUserInfo {

        @Schema(description = "ID de l'utilisateur", example = "456")
        @JsonProperty("userId")
        private Long userId;

        @Schema(description = "Nom complet", example = "Cheikh Ahmed")
        @JsonProperty("fullName")
        private String fullName;

        @Schema(description = "Rôle", example = "OUSTAZ")
        @JsonProperty("role")
        private String role;

        @Schema(description = "Photo de profil")
        @JsonProperty("avatar")
        private String avatar;

        @Schema(description = "Daara d'appartenance", example = "Daara Al-Azhar")
        @JsonProperty("daaraNom")
        private String daaraNom;

        @Schema(description = "Nombre de Talibés sous sa responsabilité", example = "15")
        @JsonProperty("nombreTalibes")
        private Integer nombreTalibes;

        @Schema(description = "Dernière connexion", example = "2024-01-15T07:30:00")
        @JsonProperty("lastLogin")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime lastLogin;

        @Schema(description = "Notifications non lues", example = "3")
        @JsonProperty("unreadNotifications")
        private Integer unreadNotifications;

        @Schema(description = "Statut en ligne", example = "true")
        @JsonProperty("isOnline")
        private Boolean isOnline;
    }

    // =============================================================================
    // MÉTHODES UTILITAIRES
    // =============================================================================

    /**
     * Calcule le pourcentage de croissance
     */
    public static double calculateGrowthPercentage(Integer current, Integer previous) {
        if (previous == null || previous == 0) return 0.0;
        return ((double) (current - previous) / previous) * 100;
    }

    /**
     * Détermine la tendance basée sur les métriques
     */
    public void calculateTrends() {
        if (weeklyStats != null) {
            if (weeklyStats.getSessionsGrowth() != null) {
                if (weeklyStats.getSessionsGrowth() > 5) {
                    weeklyStats.setTrend("CROISSANTE");
                } else if (weeklyStats.getSessionsGrowth() < -5) {
                    weeklyStats.setTrend("DECROISSANTE");
                } else {
                    weeklyStats.setTrend("STABLE");
                }
            }
        }
    }

    /**
     * Génère les alertes automatiques
     */
    public void generateAutomaticAlerts() {
        if (this.alerts == null) {
            this.alerts = new java.util.ArrayList<>();
        }

        // Alerte pour Talibés inactifs
        if (totalTalibes != null && sessionsAujourdhui != null) {
            if (sessionsAujourdhui < totalTalibes * 0.3) { // Moins de 30% d'activité
                alerts.add(DashboardAlert.builder()
                        .type("WARNING")
                        .title("Faible activité détectée")
                        .message("L'activité quotidienne est en dessous de la normale")
                        .icon("trending-down")
                        .priority("MEDIUM")
                        .createdAt(LocalDateTime.now())
                        .build());
            }
        }

        // Alerte pour performances exceptionnelles
        if (weeklyStats != null && weeklyStats.getSessionsGrowth() != null && weeklyStats.getSessionsGrowth() > 20) {
            alerts.add(DashboardAlert.builder()
                    .type("SUCCESS")
                    .title("Excellente performance !")
                    .message("Augmentation significative des sessions cette semaine")
                    .icon("trending-up")
                    .priority("LOW")
                    .createdAt(LocalDateTime.now())
                    .build());
        }
    }

    /**
     * Met à jour les badges des top performers
     */
    public void updatePerformerBadges() {
        if (topPerformers != null) {
            topPerformers.forEach(performer -> {
                Double score = performer.getScoreMoyen();
                if (score != null) {
                    if (score >= 95) {
                        performer.setBadge("EXCELLENT");
                    } else if (score >= 85) {
                        performer.setBadge("TRES_BIEN");
                    } else if (score >= 75) {
                        performer.setBadge("BIEN");
                    } else {
                        performer.setBadge("EN_PROGRES");
                    }
                }
            });
        }
    }

    /**
     * Calcule la progression globale
     */
    public void calculateGlobalProgression() {
        if (progressionsByStatus != null && !progressionsByStatus.isEmpty()) {
            long totalProgressions = progressionsByStatus.values().stream()
                    .mapToLong(Long::longValue)
                    .sum();

            if (totalProgressions > 0) {
                long completedProgressions = progressionsByStatus.getOrDefault(ProgressionStatus.VALIDE, 0L);
                this.progressionGlobale = ((double) completedProgressions / totalProgressions) * 100;
            }
        }
    }

    // =============================================================================
    // ENUMS ET CONSTANTES
    // =============================================================================

    public enum AlertType {
        INFO("Information", "info-circle", "info"),
        WARNING("Avertissement", "alert-triangle", "warning"),
        ERROR("Erreur", "alert-circle", "danger"),
        SUCCESS("Succès", "check-circle", "success");

        private final String label;
        private final String icon;
        private final String cssClass;

        AlertType(String label, String icon, String cssClass) {
            this.label = label;
            this.icon = icon;
            this.cssClass = cssClass;
        }

        public String getLabel() { return label; }
        public String getIcon() { return icon; }
        public String getCssClass() { return cssClass; }
    }

    public enum TrendDirection {
        CROISSANTE("Croissante", "trending-up", "success"),
        STABLE("Stable", "minus", "info"),
        DECROISSANTE("Décroissante", "trending-down", "warning");

        private final String label;
        private final String icon;
        private final String cssClass;

        TrendDirection(String label, String icon, String cssClass) {
            this.label = label;
            this.icon = icon;
            this.cssClass = cssClass;
        }

        public String getLabel() { return label; }
        public String getIcon() { return icon; }
        public String getCssClass() { return cssClass; }
    }
}
