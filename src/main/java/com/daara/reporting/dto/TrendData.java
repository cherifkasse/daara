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
 * DTO pour les données de tendances temporelles.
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
@Schema(description = "Données de tendance temporelle pour graphiques et analyses")
public class TrendData {

    @Schema(description = "Date du point de données", example = "2024-01-15")
    @JsonProperty("date")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @Schema(description = "Label formaté pour affichage", example = "15 Jan")
    @JsonProperty("label")
    private String label;

    @Schema(description = "Valeur numérique", example = "25")
    @JsonProperty("value")
    private Integer value;

    @Schema(description = "Valeur décimale", example = "25.5")
    @JsonProperty("decimalValue")
    private Double decimalValue;

    @Schema(description = "Valeur de la période précédente", example = "20")
    @JsonProperty("previousValue")
    private Integer previousValue;

    @Schema(description = "Variation absolue", example = "5")
    @JsonProperty("change")
    private Integer change;

    @Schema(description = "Variation en pourcentage", example = "25.0")
    @JsonProperty("changePercent")
    private Double changePercent;

    @Schema(description = "Type de variation", example = "INCREASE")
    @JsonProperty("changeType")
    private String changeType; // INCREASE, DECREASE, STABLE

    @Schema(description = "Catégorie de données", example = "SESSIONS")
    @JsonProperty("category")
    private String category;

    @Schema(description = "Couleur pour le graphique", example = "#28a745")
    @JsonProperty("color")
    private String color;

    @Schema(description = "Taille du point (pour graphiques en bulles)", example = "10")
    @JsonProperty("size")
    private Integer size;

    @Schema(description = "Métadonnées additionnelles")
    @JsonProperty("metadata")
    private TrendMetadata metadata;

    @Schema(description = "Données détaillées par sous-catégorie")
    @JsonProperty("breakdown")
    private Map<String, Integer> breakdown;

    @Schema(description = "Indicateurs de qualité")
    @JsonProperty("qualityIndicators")
    private QualityIndicators qualityIndicators;

    @Schema(description = "Prédiction pour la période suivante", example = "28")
    @JsonProperty("prediction")
    private Integer prediction;

    @Schema(description = "Niveau de confiance de la prédiction", example = "85.5")
    @JsonProperty("predictionConfidence")
    private Double predictionConfidence;

    @Schema(description = "Seuil minimum attendu", example = "15")
    @JsonProperty("minThreshold")
    private Integer minThreshold;

    @Schema(description = "Seuil maximum attendu", example = "35")
    @JsonProperty("maxThreshold")
    private Integer maxThreshold;

    @Schema(description = "Indique si la valeur est dans la plage normale", example = "true")
    @JsonProperty("isWithinNormalRange")
    private Boolean isWithinNormalRange;

    @Schema(description = "Niveau d'alerte", example = "NORMAL")
    @JsonProperty("alertLevel")
    private String alertLevel; // NORMAL, LOW, HIGH, CRITICAL

    @Schema(description = "Notes contextuelles")
    @JsonProperty("notes")
    private List<String> notes;

    @Schema(description = "Événements marquants ce jour", example = "Nouvelle inscription")
    @JsonProperty("events")
    private List<String> events;

    @Schema(description = "Jour de la semaine", example = "LUNDI")
    @JsonProperty("dayOfWeek")
    private String dayOfWeek;

    @Schema(description = "Numéro de la semaine", example = "3")
    @JsonProperty("weekNumber")
    private Integer weekNumber;

    @Schema(description = "Numéro du mois", example = "1")
    @JsonProperty("monthNumber")
    private Integer monthNumber;

    @Schema(description = "Trimestre", example = "Q1")
    @JsonProperty("quarter")
    private String quarter;

    // =============================================================================
    // CLASSES INTERNES
    // =============================================================================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Métadonnées de tendance")
    public static class TrendMetadata {

        @Schema(description = "Source des données", example = "SESSIONS_RECITATION")
        @JsonProperty("dataSource")
        private String dataSource;

        @Schema(description = "Méthode de calcul", example = "COUNT")
        @JsonProperty("calculationMethod")
        private String calculationMethod; // COUNT, AVERAGE, SUM, MEDIAN, MAX, MIN

        @Schema(description = "Période d'agrégation", example = "DAILY")
        @JsonProperty("aggregationPeriod")
        private String aggregationPeriod; // HOURLY, DAILY, WEEKLY, MONTHLY

        @Schema(description = "Filtres appliqués")
        @JsonProperty("appliedFilters")
        private Map<String, Object> appliedFilters;

        @Schema(description = "Nombre d'échantillons", example = "15")
        @JsonProperty("sampleCount")
        private Integer sampleCount;

        @Schema(description = "Dernière mise à jour", example = "2024-01-15T10:30:00")
        @JsonProperty("lastUpdated")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime lastUpdated;

        @Schema(description = "Fiabilité des données", example = "95.5")
        @JsonProperty("dataReliability")
        private Double dataReliability;

        @Schema(description = "Valeurs manquantes estimées", example = "false")
        @JsonProperty("hasEstimatedValues")
        private Boolean hasEstimatedValues;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Indicateurs de qualité")
    public static class QualityIndicators {

        @Schema(description = "Score de qualité global", example = "88.5")
        @JsonProperty("overallScore")
        private Double overallScore;

        @Schema(description = "Régularité des données", example = "92.0")
        @JsonProperty("consistency")
        private Double consistency;

        @Schema(description = "Complétude des données", example = "95.5")
        @JsonProperty("completeness")
        private Double completeness;

        @Schema(description = "Précision estimée", example = "89.2")
        @JsonProperty("accuracy")
        private Double accuracy;

        @Schema(description = "Fraîcheur des données", example = "98.0")
        @JsonProperty("freshness")
        private Double freshness;

        @Schema(description = "Niveau de confiance", example = "HIGH")
        @JsonProperty("confidenceLevel")
        private String confidenceLevel; // LOW, MEDIUM, HIGH, VERY_HIGH

        @Schema(description = "Anomalies détectées", example = "false")
        @JsonProperty("hasAnomalies")
        private Boolean hasAnomalies;

        @Schema(description = "Description des anomalies")
        @JsonProperty("anomalyDescription")
        private String anomalyDescription;
    }

    // =============================================================================
    // MÉTHODES UTILITAIRES
    // =============================================================================

    /**
     * Calcule la variation par rapport à la valeur précédente
     */
    public void calculateChange() {
        if (value != null && previousValue != null) {
            this.change = value - previousValue;

            if (previousValue != 0) {
                this.changePercent = ((double) change / previousValue) * 100;
            }

            // Déterminer le type de variation
            if (change > 0) {
                this.changeType = "INCREASE";
            } else if (change < 0) {
                this.changeType = "DECREASE";
            } else {
                this.changeType = "STABLE";
            }
        }
    }

    /**
     * Génère un label formaté pour l'affichage
     */
    public void generateFormattedLabel() {
        if (date != null && label == null) {
            if (metadata != null && metadata.getAggregationPeriod() != null) {
                switch (metadata.getAggregationPeriod()) {
                    case "DAILY":
                        this.label = date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM"));
                        break;
                    case "WEEKLY":
                        this.label = "S" + getWeekNumber();
                        break;
                    case "MONTHLY":
                        this.label = date.format(java.time.format.DateTimeFormatter.ofPattern("MMM yyyy"));
                        break;
                    default:
                        this.label = date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM"));
                }
            } else {
                this.label = date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM"));
            }
        }
    }

    /**
     * Détermine la couleur basée sur la catégorie et le type de variation
     */
    public void determineColor() {
        if (color == null) {
            if ("INCREASE".equals(changeType)) {
                this.color = "#28a745"; // Vert
            } else if ("DECREASE".equals(changeType)) {
                this.color = "#dc3545"; // Rouge
            } else {
                this.color = "#6c757d"; // Gris
            }

            // Ajuster selon la catégorie
            if ("SESSIONS".equals(category)) {
                if ("INCREASE".equals(changeType)) this.color = "#007bff"; // Bleu
            } else if ("SCORES".equals(category)) {
                if ("INCREASE".equals(changeType)) this.color = "#28a745"; // Vert
            } else if ("ERRORS".equals(category)) {
                if ("INCREASE".equals(changeType)) this.color = "#dc3545"; // Rouge (augmentation d'erreurs = mauvais)
                else if ("DECREASE".equals(changeType)) this.color = "#28a745"; // Vert (diminution d'erreurs = bon)
            }
        }
    }

    /**
     * Vérifie si la valeur est dans la plage normale
     */
    public void checkNormalRange() {
        if (value != null && minThreshold != null && maxThreshold != null) {
            this.isWithinNormalRange = value >= minThreshold && value <= maxThreshold;

            // Déterminer le niveau d'alerte
            if (value < minThreshold) {
                if (value < minThreshold * 0.5) {
                    this.alertLevel = "CRITICAL";
                } else {
                    this.alertLevel = "LOW";
                }
            } else if (value > maxThreshold) {
                if (value > maxThreshold * 1.5) {
                    this.alertLevel = "CRITICAL";
                } else {
                    this.alertLevel = "HIGH";
                }
            } else {
                this.alertLevel = "NORMAL";
            }
        }
    }

    /**
     * Calcule les informations temporelles (jour de semaine, etc.)
     */
    public void calculateTimeInfo() {
        if (date != null) {
            // Jour de la semaine
            this.dayOfWeek = date.getDayOfWeek().name();

            // Numéro de semaine
            this.weekNumber = date.get(java.time.temporal.WeekFields.of(java.util.Locale.FRANCE).weekOfYear());

            // Numéro du mois
            this.monthNumber = date.getMonthValue();

            // Trimestre
            int month = date.getMonthValue();
            if (month <= 3) this.quarter = "Q1";
            else if (month <= 6) this.quarter = "Q2";
            else if (month <= 9) this.quarter = "Q3";
            else this.quarter = "Q4";
        }
    }

    /**
     * Ajoute une note contextuelle
     */
    public void addNote(String note) {
        if (this.notes == null) {
            this.notes = new java.util.ArrayList<>();
        }
        this.notes.add(note);
    }

    /**
     * Ajoute un événement
     */
    public void addEvent(String event) {
        if (this.events == null) {
            this.events = new java.util.ArrayList<>();
        }
        this.events.add(event);
    }

    /**
     * Calcule un score de tendance global (0-100)
     */
    public double calculateTrendScore() {
        double score = 50.0; // Score neutre de base

        // Ajuster selon la variation
        if (changePercent != null) {
            if ("SESSIONS".equals(category) || "SCORES".equals(category)) {
                // Pour sessions et scores, augmentation = bon
                score += Math.min(changePercent * 2, 30);
            } else if ("ERRORS".equals(category)) {
                // Pour erreurs, diminution = bon
                score -= Math.min(changePercent * 2, 30);
            }
        }

        // Ajuster selon le niveau d'alerte
        switch (alertLevel != null ? alertLevel : "NORMAL") {
            case "CRITICAL":
                score -= 30;
                break;
            case "HIGH":
            case "LOW":
                score -= 15;
                break;
            case "NORMAL":
                score += 10;
                break;
        }

        // Ajuster selon la qualité des données
        if (qualityIndicators != null && qualityIndicators.getOverallScore() != null) {
            score += (qualityIndicators.getOverallScore() - 50) * 0.2;
        }

        // Borner entre 0 et 100
        return Math.max(0, Math.min(100, score));
    }

    /**
     * Détermine si ce point nécessite une attention particulière
     */
    public boolean requiresAttention() {
        return "CRITICAL".equals(alertLevel) ||
                "HIGH".equals(alertLevel) ||
                "LOW".equals(alertLevel) ||
                (qualityIndicators != null && Boolean.TRUE.equals(qualityIndicators.getHasAnomalies()));
    }

    /**
     * Génère une description textuelle de la tendance
     */
    public String getTrendDescription() {
        if (changeType == null || changePercent == null) {
            return "Données insuffisantes";
        }

        String direction;
        String magnitude;

        switch (changeType) {
            case "INCREASE":
                direction = "augmentation";
                break;
            case "DECREASE":
                direction = "diminution";
                break;
            default:
                return "Stable par rapport à la période précédente";
        }

        double absChange = Math.abs(changePercent);
        if (absChange < 5) {
            magnitude = "légère";
        } else if (absChange < 15) {
            magnitude = "modérée";
        } else if (absChange < 30) {
            magnitude = "importante";
        } else {
            magnitude = "très importante";
        }

        return String.format("%s %s de %.1f%%", magnitude, direction, Math.abs(changePercent));
    }

    // =============================================================================
    // ENUMS ET CONSTANTES
    // =============================================================================

    public enum ChangeType {
        INCREASE("Augmentation", "arrow-up", "#28a745"),
        DECREASE("Diminution", "arrow-down", "#dc3545"),
        STABLE("Stable", "minus", "#6c757d");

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

    public enum AlertLevel {
        NORMAL("Normal", "check-circle", "#28a745"),
        LOW("Faible", "alert-triangle", "#ffc107"),
        HIGH("Élevé", "alert-triangle", "#fd7e14"),
        CRITICAL("Critique", "alert-circle", "#dc3545");

        private final String label;
        private final String icon;
        private final String color;

        AlertLevel(String label, String icon, String color) {
            this.label = label;
            this.icon = icon;
            this.color = color;
        }

        public String getLabel() { return label; }
        public String getIcon() { return icon; }
        public String getColor() { return color; }
    }

    public enum DataCategory {
        SESSIONS("Sessions", "#007bff"),
        SCORES("Scores", "#28a745"),
        PROGRESSIONS("Progressions", "#17a2b8"),
        USERS("Utilisateurs", "#6f42c1"),
        ERRORS("Erreurs", "#dc3545"),
        ENGAGEMENT("Engagement", "#fd7e14");

        private final String label;
        private final String defaultColor;

        DataCategory(String label, String defaultColor) {
            this.label = label;
            this.defaultColor = defaultColor;
        }

        public String getLabel() { return label; }
        public String getDefaultColor() { return defaultColor; }
    }

    public enum AggregationPeriod {
        HOURLY("Horaire", "HH:mm"),
        DAILY("Quotidien", "dd/MM"),
        WEEKLY("Hebdomadaire", "'S'ww"),
        MONTHLY("Mensuel", "MMM yyyy"),
        QUARTERLY("Trimestriel", "'Q'Q yyyy"),
        YEARLY("Annuel", "yyyy");

        private final String label;
        private final String datePattern;

        AggregationPeriod(String label, String datePattern) {
            this.label = label;
            this.datePattern = datePattern;
        }

        public String getLabel() { return label; }
        public String getDatePattern() { return datePattern; }
    }
}
