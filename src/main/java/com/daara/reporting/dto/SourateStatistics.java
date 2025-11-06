package com.daara.reporting.dto;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, samedi
 */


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
 * DTO pour les statistiques par Sourate.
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
@Schema(description = "Statistiques de performance par Sourate")
public class SourateStatistics {

    @Schema(description = "ID de la Sourate", example = "1")
    @JsonProperty("sourateId")
    private Long sourateId;

    @Schema(description = "Nom de la Sourate", example = "Al-Fatiha")
    @JsonProperty("sourateNom")
    private String sourateNom;

    @Schema(description = "Nom arabe de la Sourate", example = "الفاتحة")
    @JsonProperty("sourateNomArabe")
    private String sourateNomArabe;

    @Schema(description = "Ordre de la Sourate dans le Coran", example = "1")
    @JsonProperty("sourateOrdre")
    private Integer sourateOrdre;

    @Schema(description = "Nombre de versets", example = "7")
    @JsonProperty("nombreVersets")
    private Integer nombreVersets;

    @Schema(description = "Lieu de révélation", example = "Mecque")
    @JsonProperty("lieuRevelation")
    private String lieuRevelation;

    @Schema(description = "Nombre total de Talibés qui étudient cette Sourate", example = "25")
    @JsonProperty("totalTalibes")
    private Integer totalTalibes;

    @Schema(description = "Nombre de Talibés qui ont terminé cette Sourate", example = "18")
    @JsonProperty("talibesTermines")
    private Integer talibesTermines;

    @Schema(description = "Nombre de Talibés en cours d'apprentissage", example = "7")
    @JsonProperty("talibesEnCours")
    private Integer talibesEnCours;

    @Schema(description = "Progression moyenne pour cette Sourate", example = "78.5")
    @JsonProperty("progressionMoyenne")
    private Double progressionMoyenne;

    @Schema(description = "Score moyen obtenu", example = "85.2")
    @JsonProperty("scoreMoyen")
    private Double scoreMoyen;

    @Schema(description = "Temps moyen d'apprentissage en heures", example = "12.5")
    @JsonProperty("tempsMoyenApprentissage")
    private Double tempsMoyenApprentissage;

    @Schema(description = "Nombre moyen de sessions nécessaires", example = "8.3")
    @JsonProperty("nombreMoyenSessions")
    private Double nombreMoyenSessions;

    @Schema(description = "Taux de réussite", example = "92.0")
    @JsonProperty("tauxReussite")
    private Double tauxReussite;

    @Schema(description = "Niveau de difficulté estimé", example = "FACILE")
    @JsonProperty("niveauDifficulte")
    private String niveauDifficulte; // FACILE, MOYEN, DIFFICILE

    @Schema(description = "Rang de popularité", example = "3")
    @JsonProperty("rangPopularite")
    private Integer rangPopularite;

    @Schema(description = "Statut d'adoption", example = "POPULAIRE")
    @JsonProperty("statutAdoption")
    private String statutAdoption; // POPULAIRE, MOYENNE, RARE

    @Schema(description = "Métriques détaillées de performance")
    @JsonProperty("performanceMetrics")
    private PerformanceMetrics performanceMetrics;

    @Schema(description = "Distribution des scores")
    @JsonProperty("scoreDistribution")
    private ScoreDistribution scoreDistribution;

    @Schema(description = "Tendances temporelles")
    @JsonProperty("trends")
    private SourateTrends trends;

    @Schema(description = "Comparaison avec les autres Sourates")
    @JsonProperty("comparaison")
    private SourateComparison comparaison;

    @Schema(description = "Top 5 des Talibés performants sur cette Sourate")
    @JsonProperty("topPerformers")
    private List<TalibePerformance> topPerformers;

    @Schema(description = "Recommandations pédagogiques")
    @JsonProperty("recommendations")
    private List<String> recommendations;

    @Schema(description = "Date de génération du rapport", example = "2024-01-15T10:30:00")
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
    @Schema(description = "Métriques détaillées de performance")
    public static class PerformanceMetrics {

        @Schema(description = "Score minimum obtenu", example = "45")
        @JsonProperty("scoreMin")
        private Integer scoreMin;

        @Schema(description = "Score maximum obtenu", example = "98")
        @JsonProperty("scoreMax")
        private Integer scoreMax;

        @Schema(description = "Médiane des scores", example = "82")
        @JsonProperty("scoreMedian")
        private Integer scoreMedian;

        @Schema(description = "Écart-type des scores", example = "12.5")
        @JsonProperty("scoreStandardDeviation")
        private Double scoreStandardDeviation;

        @Schema(description = "Temps minimum d'apprentissage en heures", example = "3.5")
        @JsonProperty("tempsMin")
        private Double tempsMin;

        @Schema(description = "Temps maximum d'apprentissage en heures", example = "25.0")
        @JsonProperty("tempsMax")
        private Double tempsMax;

        @Schema(description = "Nombre d'abandons", example = "2")
        @JsonProperty("nombreAbandons")
        private Integer nombreAbandons;

        @Schema(description = "Taux d'abandon", example = "8.0")
        @JsonProperty("tauxAbandon")
        private Double tauxAbandon;

        @Schema(description = "Nombre moyen d'erreurs par session", example = "2.3")
        @JsonProperty("erreursMoyennesParSession")
        private Double erreursMoyennesParSession;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Distribution des scores")
    public static class ScoreDistribution {

        @Schema(description = "Pourcentage avec score excellent (90-100)", example = "35.0")
        @JsonProperty("excellent")
        private Double excellent;

        @Schema(description = "Pourcentage avec très bon score (80-89)", example = "40.0")
        @JsonProperty("tresBien")
        private Double tresBien;

        @Schema(description = "Pourcentage avec bon score (70-79)", example = "20.0")
        @JsonProperty("bien")
        private Double bien;

        @Schema(description = "Pourcentage avec score passable (60-69)", example = "5.0")
        @JsonProperty("passable")
        private Double passable;

        @Schema(description = "Pourcentage avec score insuffisant (<60)", example = "0.0")
        @JsonProperty("insuffisant")
        private Double insuffisant;

        @Schema(description = "Graphique de distribution des scores")
        @JsonProperty("chartData")
        private List<DistributionPoint> chartData;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Point de distribution")
    public static class DistributionPoint {

        @Schema(description = "Intervalle de score", example = "80-89")
        @JsonProperty("range")
        private String range;

        @Schema(description = "Nombre de Talibés", example = "12")
        @JsonProperty("count")
        private Integer count;

        @Schema(description = "Pourcentage", example = "40.0")
        @JsonProperty("percentage")
        private Double percentage;

        @Schema(description = "Couleur pour le graphique", example = "#28a745")
        @JsonProperty("color")
        private String color;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Tendances temporelles pour la Sourate")
    public static class SourateTrends {

        @Schema(description = "Évolution du nombre d'étudiants par mois")
        @JsonProperty("evolutionEtudiants")
        private List<TrendPoint> evolutionEtudiants;

        @Schema(description = "Évolution du score moyen par mois")
        @JsonProperty("evolutionScores")
        private List<TrendPoint> evolutionScores;

        @Schema(description = "Tendance générale", example = "CROISSANTE")
        @JsonProperty("tendanceGenerale")
        private String tendanceGenerale;

        @Schema(description = "Pourcentage de changement ce mois", example = "15.2")
        @JsonProperty("changementMensuel")
        private Double changementMensuel;

        @Schema(description = "Prédiction pour le mois prochain", example = "28")
        @JsonProperty("predictionMoisProchain")
        private Integer predictionMoisProchain;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Point de tendance temporelle")
    public static class TrendPoint {

        @Schema(description = "Période", example = "2024-01")
        @JsonProperty("period")
        private String period;

        @Schema(description = "Valeur", example = "25")
        @JsonProperty("value")
        private Double value;

        @Schema(description = "Label formaté", example = "Jan 2024")
        @JsonProperty("label")
        private String label;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Comparaison avec d'autres Sourates")
    public static class SourateComparison {

        @Schema(description = "Position dans le classement par popularité", example = "3")
        @JsonProperty("positionPopularite")
        private Integer positionPopularite;

        @Schema(description = "Position dans le classement par score moyen", example = "1")
        @JsonProperty("positionScoreMoyen")
        private Integer positionScoreMoyen;

        @Schema(description = "Position dans le classement par difficulté", example = "15")
        @JsonProperty("positionDifficulte")
        private Integer positionDifficulte;

        @Schema(description = "Pourcentage au-dessus de la moyenne générale", example = "12.5")
        @JsonProperty("ecartMoyenneGenerale")
        private Double ecartMoyenneGenerale;

        @Schema(description = "Sourates similaires en termes de performance")
        @JsonProperty("souratesSimilaires")
        private List<SimilarSourate> souratesSimilaires;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Sourate similaire")
    public static class SimilarSourate {

        @Schema(description = "Nom de la Sourate similaire", example = "Al-Ikhlas")
        @JsonProperty("nom")
        private String nom;

        @Schema(description = "Score de similarité", example = "0.85")
        @JsonProperty("similarityScore")
        private Double similarityScore;

        @Schema(description = "Critères de similarité")
        @JsonProperty("criteres")
        private List<String> criteres;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Performance d'un Talibé sur cette Sourate")
    public static class TalibePerformance {

        @Schema(description = "ID du Talibé", example = "123")
        @JsonProperty("talibeId")
        private Long talibeId;

        @Schema(description = "Nom du Talibé", example = "Ahmed Diop")
        @JsonProperty("nom")
        private String nom;

        @Schema(description = "Score obtenu", example = "96")
        @JsonProperty("score")
        private Integer score;

        @Schema(description = "Temps d'apprentissage en heures", example = "8.5")
        @JsonProperty("tempsApprentissage")
        private Double tempsApprentissage;

        @Schema(description = "Nombre de sessions", example = "6")
        @JsonProperty("nombreSessions")
        private Integer nombreSessions;

        @Schema(description = "Date de completion", example = "2024-01-10T15:30:00")
        @JsonProperty("dateCompletion")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime dateCompletion;

        @Schema(description = "Rang dans le classement", example = "1")
        @JsonProperty("rang")
        private Integer rang;
    }

    // =============================================================================
    // MÉTHODES UTILITAIRES
    // =============================================================================

    /**
     * Calcule le taux de réussite
     */
    public void calculateSuccessRate() {
        if (totalTalibes != null && totalTalibes > 0 && talibesTermines != null) {
            this.tauxReussite = ((double) talibesTermines / totalTalibes) * 100;
        }
    }

    /**
     * Détermine le niveau de difficulté basé sur les métriques
     */
    public void assessDifficultyLevel() {
        if (scoreMoyen != null && tempsMoyenApprentissage != null && nombreVersets != null) {
            // Algorithme simple pour déterminer la difficulté
            double difficultyScore = 0;

            // Basé sur le score moyen (inversement proportionnel)
            if (scoreMoyen < 70) difficultyScore += 3;
            else if (scoreMoyen < 80) difficultyScore += 2;
            else if (scoreMoyen < 90) difficultyScore += 1;

            // Basé sur le temps d'apprentissage
            if (tempsMoyenApprentissage > 20) difficultyScore += 3;
            else if (tempsMoyenApprentissage > 10) difficultyScore += 2;
            else if (tempsMoyenApprentissage > 5) difficultyScore += 1;

            // Basé sur le nombre de versets
            if (nombreVersets > 100) difficultyScore += 3;
            else if (nombreVersets > 50) difficultyScore += 2;
            else if (nombreVersets > 20) difficultyScore += 1;

            if (difficultyScore >= 6) {
                this.niveauDifficulte = "DIFFICILE";
            } else if (difficultyScore >= 3) {
                this.niveauDifficulte = "MOYEN";
            } else {
                this.niveauDifficulte = "FACILE";
            }
        }
    }

    /**
     * Détermine le statut d'adoption
     */
    public void assessAdoptionStatus() {
        if (totalTalibes != null) {
            if (totalTalibes >= 20) {
                this.statutAdoption = "POPULAIRE";
            } else if (totalTalibes >= 10) {
                this.statutAdoption = "MOYENNE";
            } else {
                this.statutAdoption = "RARE";
            }
        }
    }

    /**
     * Génère des recommandations pédagogiques
     */
    public void generateRecommendations() {
        if (this.recommendations == null) {
            this.recommendations = new java.util.ArrayList<>();
        }

        // Recommandations basées sur le score moyen
        if (scoreMoyen != null) {
            if (scoreMoyen < 70) {
                recommendations.add("Renforcer l'accompagnement pour cette Sourate");
                recommendations.add("Organiser des sessions de groupe pour l'entraide");
                recommendations.add("Réviser la méthodologie d'enseignement");
            } else if (scoreMoyen > 90) {
                recommendations.add("Excellent niveau ! Utiliser comme référence");
                recommendations.add("Encourager l'aide entre pairs");
            }
        }

        // Recommandations basées sur le taux d'abandon
        if (performanceMetrics != null && performanceMetrics.getTauxAbandon() != null) {
            if (performanceMetrics.getTauxAbandon() > 10) {
                recommendations.add("Identifier les causes d'abandon");
                recommendations.add("Adapter le rythme d'apprentissage");
                recommendations.add("Proposer un accompagnement personnalisé");
            }
        }

        // Recommandations basées sur la difficulté
        if ("DIFFICILE".equals(niveauDifficulte)) {
            recommendations.add("Diviser en segments plus petits");
            recommendations.add("Prévoir plus de temps d'apprentissage");
            recommendations.add("Renforcer la motivation des Talibés");
        }

        // Recommandations basées sur la popularité
        if ("RARE".equals(statutAdoption)) {
            recommendations.add("Promouvoir l'étude de cette Sourate");
            recommendations.add("Expliquer l'importance et les bienfaits");
            recommendations.add("Organiser des événements thématiques");
        }
    }

    /**
     * Calcule la distribution des scores en pourcentages
     */
    public void calculateScoreDistribution() {
        if (scoreDistribution != null && totalTalibes != null && totalTalibes > 0) {
            // Simulation - en production, calculer à partir des données réelles
            scoreDistribution.setExcellent((scoreDistribution.getExcellent() / totalTalibes) * 100);
            scoreDistribution.setTresBien((scoreDistribution.getTresBien() / totalTalibes) * 100);
            scoreDistribution.setBien((scoreDistribution.getBien() / totalTalibes) * 100);
            scoreDistribution.setPassable((scoreDistribution.getPassable() / totalTalibes) * 100);
            scoreDistribution.setInsuffisant((scoreDistribution.getInsuffisant() / totalTalibes) * 100);
        }
    }

    /**
     * Formate les labels des points de tendance
     */
    public void formatTrendLabels() {
        if (trends != null && trends.getEvolutionEtudiants() != null) {
            trends.getEvolutionEtudiants().forEach(point -> {
                // Convertir "2024-01" en "Jan 2024"
                String[] parts = point.getPeriod().split("-");
                if (parts.length == 2) {
                    String[] mois = {"", "Jan", "Fév", "Mar", "Avr", "Mai", "Juin",
                            "Juil", "Août", "Sep", "Oct", "Nov", "Déc"};
                    int moisNum = Integer.parseInt(parts[1]);
                    point.setLabel(mois[moisNum] + " " + parts[0]);
                }
            });
        }
    }

    // =============================================================================
    // ENUMS ET CONSTANTES
    // =============================================================================

    public enum DifficultyLevel {
        FACILE("Facile", "success", 1),
        MOYEN("Moyen", "warning", 2),
        DIFFICILE("Difficile", "danger", 3);

        private final String label;
        private final String cssClass;
        private final int level;

        DifficultyLevel(String label, String cssClass, int level) {
            this.label = label;
            this.cssClass = cssClass;
            this.level = level;
        }

        public String getLabel() { return label; }
        public String getCssClass() { return cssClass; }
        public int getLevel() { return level; }
    }

    public enum AdoptionStatus {
        POPULAIRE("Populaire", "success"),
        MOYENNE("Adoption moyenne", "info"),
        RARE("Peu étudiée", "warning");

        private final String label;
        private final String cssClass;

        AdoptionStatus(String label, String cssClass) {
            this.label = label;
            this.cssClass = cssClass;
        }

        public String getLabel() { return label; }
        public String getCssClass() { return cssClass; }
    }
}
