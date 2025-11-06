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

/**
 * DTO pour les attestations de progression automatiques.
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
@Schema(description = "Attestation de progression pour un Talibé")
public class AttestationReport {

    @Schema(description = "ID unique de l'attestation", example = "ATT_2024_001")
    @JsonProperty("id")
    private String id;

    @Schema(description = "Type d'attestation", example = "SOURATE")
    @JsonProperty("type")
    private String type; // SOURATE, GENERAL, NIVEAU, CUSTOM

    @Schema(description = "Nom complet du Talibé", example = "Mamadou Diallo")
    @JsonProperty("talibeNom")
    private String talibeNom;

    @Schema(description = "Âge du Talibé", example = "12")
    @JsonProperty("talibeAge")
    private Integer talibeAge;

    @Schema(description = "Niveau du Talibé", example = "Intermédiaire")
    @JsonProperty("talibeNiveau")
    private String talibeNiveau;

    @Schema(description = "Date d'inscription du Talibé", example = "2023-09-01")
    @JsonProperty("dateInscription")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateInscription;

    @Schema(description = "Nom de la Sourate (si attestation spécifique)", example = "Al-Fatiha")
    @JsonProperty("sourateNom")
    private String sourateNom;

    @Schema(description = "Ordre de la Sourate", example = "1")
    @JsonProperty("sourateOrdre")
    private Integer sourateOrdre;

    @Schema(description = "Nombre de versets de la Sourate", example = "7")
    @JsonProperty("sourateNombreVersets")
    private Integer sourateNombreVersets;

    @Schema(description = "Date de completion", example = "2024-01-15T10:30:00")
    @JsonProperty("dateCompletion")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dateCompletion;

    @Schema(description = "Pourcentage de réussite", example = "100")
    @JsonProperty("pourcentage")
    private Integer pourcentage;

    @Schema(description = "Score final obtenu", example = "95")
    @JsonProperty("scoreFinal")
    private Integer scoreFinal;

    @Schema(description = "Mention obtenue", example = "Très Bien")
    @JsonProperty("mention")
    private String mention;

    @Schema(description = "Nombre de sessions effectuées", example = "15")
    @JsonProperty("nombreSessions")
    private Integer nombreSessions;

    @Schema(description = "Temps total d'étude en minutes", example = "300")
    @JsonProperty("tempsTotalMinutes")
    private Integer tempsTotalMinutes;

    @Schema(description = "Temps total formaté", example = "5h 0min")
    @JsonProperty("tempsTotalFormate")
    private String tempsTotalFormate;

    @Schema(description = "Informations sur l'Oustaz")
    @JsonProperty("oustazInfo")
    private OustazInfo oustazInfo;

    @Schema(description = "Informations sur le Daara")
    @JsonProperty("daaraInfo")
    private DaaraInfo daaraInfo;

    @Schema(description = "Compétences validées")
    @JsonProperty("competencesValidees")
    private List<CompetenceValidee> competencesValidees;

    @Schema(description = "Observations et commentaires")
    @JsonProperty("observations")
    private String observations;

    @Schema(description = "Recommandations pour la suite")
    @JsonProperty("recommendations")
    private List<String> recommendations;

    @Schema(description = "Prochaines étapes suggérées")
    @JsonProperty("prochailesEtapes")
    private List<String> prochailesEtapes;

    @Schema(description = "Signature numérique/Hash", example = "abc123def456")
    @JsonProperty("signatureNumerique")
    private String signatureNumerique;

    @Schema(description = "Date de génération", example = "2024-01-15T10:30:00")
    @JsonProperty("generatedAt")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Builder.Default
    private LocalDateTime generatedAt = LocalDateTime.now();

    @Schema(description = "Date d'expiration de l'attestation", example = "2025-01-15")
    @JsonProperty("dateExpiration")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateExpiration;

    @Schema(description = "Statut de l'attestation", example = "ACTIVE")
    @JsonProperty("statut")
    private String statut; // ACTIVE, EXPIRED, REVOKED

    @Schema(description = "URL de téléchargement PDF")
    @JsonProperty("pdfUrl")
    private String pdfUrl;

    @Schema(description = "URL de vérification en ligne")
    @JsonProperty("verificationUrl")
    private String verificationUrl;

    @Schema(description = "Métadonnées de l'attestation")
    @JsonProperty("metadata")
    private AttestationMetadata metadata;

    // =============================================================================
    // CLASSES INTERNES
    // =============================================================================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Informations sur l'Oustaz certificateur")
    public static class OustazInfo {

        @Schema(description = "ID de l'Oustaz", example = "123")
        @JsonProperty("id")
        private Long id;

        @Schema(description = "Nom complet de l'Oustaz", example = "Cheikh Ahmed Tidiane")
        @JsonProperty("nomComplet")
        private String nomComplet;

        @Schema(description = "Titre/Qualification", example = "Diplômé de l'Université Al-Azhar")
        @JsonProperty("titre")
        private String titre;

        @Schema(description = "Spécialité", example = "Tajwid et Mémorisation")
        @JsonProperty("specialite")
        private String specialite;

        @Schema(description = "Années d'expérience", example = "15")
        @JsonProperty("anneesExperience")
        private Integer anneesExperience;

        @Schema(description = "Signature de l'Oustaz")
        @JsonProperty("signature")
        private String signature;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Informations sur le Daara")
    public static class DaaraInfo {

        @Schema(description = "ID du Daara", example = "456")
        @JsonProperty("id")
        private Long id;

        @Schema(description = "Nom du Daara", example = "Daara Al-Azhar")
        @JsonProperty("nom")
        private String nom;

        @Schema(description = "Localisation", example = "Pikine, Dakar")
        @JsonProperty("localisation")
        private String localisation;

        @Schema(description = "Numéro d'agrément", example = "AGR-2020-001")
        @JsonProperty("numeroAgrement")
        private String numeroAgrement;

        @Schema(description = "Logo/Sceau du Daara")
        @JsonProperty("logo")
        private String logo;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Compétence validée")
    public static class CompetenceValidee {

        @Schema(description = "Nom de la compétence", example = "Mémorisation")
        @JsonProperty("nom")
        private String nom;

        @Schema(description = "Description", example = "Mémorisation complète de la Sourate")
        @JsonProperty("description")
        private String description;

        @Schema(description = "Niveau atteint", example = "Maîtrisé")
        @JsonProperty("niveau")
        private String niveau; // ACQUIS, MAITRISE, EXPERT

        @Schema(description = "Score obtenu", example = "95")
        @JsonProperty("score")
        private Integer score;

        @Schema(description = "Date de validation", example = "2024-01-15T10:30:00")
        @JsonProperty("dateValidation")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime dateValidation;

        @Schema(description = "Critères d'évaluation")
        @JsonProperty("criteres")
        private List<String> criteres;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Métadonnées de l'attestation")
    public static class AttestationMetadata {

        @Schema(description = "Version du modèle d'attestation", example = "2.1")
        @JsonProperty("version")
        private String version;

        @Schema(description = "Langue de l'attestation", example = "fr-FR")
        @JsonProperty("langue")
        private String langue;

        @Schema(description = "Format d'export", example = "PDF")
        @JsonProperty("format")
        private String format;

        @Schema(description = "Taille du fichier en octets", example = "524288")
        @JsonProperty("tailleBytes")
        private Long tailleBytes;

        @Schema(description = "Checksum/Hash du contenu", example = "sha256:abc123...")
        @JsonProperty("checksum")
        private String checksum;

        @Schema(description = "Adresse IP de génération", example = "192.168.1.100")
        @JsonProperty("ipGeneration")
        private String ipGeneration;

        @Schema(description = "User Agent de génération")
        @JsonProperty("userAgent")
        private String userAgent;
    }

    // =============================================================================
    // MÉTHODES UTILITAIRES
    // =============================================================================

    /**
     * Génère l'ID unique de l'attestation
     */
    public void generateAttestationId() {
        if (this.id == null) {
            String year = String.valueOf(generatedAt.getYear());
            String typePrefix = type != null ? type.substring(0, Math.min(3, type.length())).toUpperCase() : "ATT";
            String timestamp = String.valueOf(System.currentTimeMillis() % 100000);
            this.id = String.format("%s_%s_%s", typePrefix, year, timestamp);
        }
    }

    /**
     * Calcule la mention basée sur le score
     */
    public void calculateMention() {
        if (scoreFinal != null) {
            if (scoreFinal >= 95) {
                this.mention = "Excellent";
            } else if (scoreFinal >= 85) {
                this.mention = "Très Bien";
            } else if (scoreFinal >= 75) {
                this.mention = "Bien";
            } else if (scoreFinal >= 65) {
                this.mention = "Assez Bien";
            } else if (scoreFinal >= 50) {
                this.mention = "Passable";
            } else {
                this.mention = "Insuffisant";
            }
        }
    }

    /**
     * Formate le temps total d'étude
     */
    public void formatTempsToral() {
        if (tempsTotalMinutes != null) {
            int heures = tempsTotalMinutes / 60;
            int minutes = tempsTotalMinutes % 60;
            this.tempsTotalFormate = String.format("%dh %dmin", heures, minutes);
        }
    }

    /**
     * Génère les recommandations basées sur les performances
     */
    public void generateRecommendations() {
        if (this.recommendations == null) {
            this.recommendations = new java.util.ArrayList<>();
        }

        if (scoreFinal != null) {
            if (scoreFinal >= 90) {
                recommendations.add("Excellent travail ! Continuez sur cette lancée");
                recommendations.add("Vous pouvez passer à des Sourates plus longues");
            } else if (scoreFinal >= 75) {
                recommendations.add("Bonne progression, consolidez vos acquis");
                recommendations.add("Travaillez la fluidité de la récitation");
            } else if (scoreFinal >= 60) {
                recommendations.add("Révision recommandée avant de continuer");
                recommendations.add("Pratiquez quotidiennement la récitation");
            } else {
                recommendations.add("Reprise de l'apprentissage nécessaire");
                recommendations.add("Demandez un accompagnement personnalisé");
            }
        }

        // Recommandations basées sur le temps d'étude
        if (tempsTotalMinutes != null && nombreSessions != null) {
            double tempsMoyenParSession = (double) tempsTotalMinutes / nombreSessions;
            if (tempsMoyenParSession < 15) {
                recommendations.add("Augmentez la durée de vos sessions d'étude");
            } else if (tempsMoyenParSession > 60) {
                recommendations.add("Fractionnez vos sessions pour optimiser la mémorisation");
            }
        }
    }

    /**
     * Génère les prochaines étapes
     */
    public void generateNextSteps() {
        if (this.prochailesEtapes == null) {
            this.prochailesEtapes = new java.util.ArrayList<>();
        }

        if ("SOURATE".equals(type) && sourateOrdre != null) {
            if (sourateOrdre < 114) {
                prochailesEtapes.add("Commencer l'apprentissage de la Sourate suivante");
            } else {
                prochailesEtapes.add("Félicitations ! Vous avez terminé le Coran");
                prochailesEtapes.add("Approfondissez l'étude du Tajwid");
            }
        }

        prochailesEtapes.add("Révision régulière des Sourates apprises");
        prochailesEtapes.add("Participation aux sessions de groupe");

        if (scoreFinal != null && scoreFinal >= 85) {
            prochailesEtapes.add("Vous pourriez aider d'autres Talibés débutants");
        }
    }

    /**
     * Définit la date d'expiration (par défaut 2 ans)
     */
    public void setExpirationDate() {
        if (this.dateExpiration == null && this.generatedAt != null) {
            this.dateExpiration = this.generatedAt.toLocalDate().plusYears(2);
        }
    }

    /**
     * Génère la signature numérique
     */
    public void generateDigitalSignature() {
        if (this.signatureNumerique == null) {
            // Simulation d'une signature - en production, utiliser un vrai algorithme de hash
            String content = String.format("%s-%s-%s-%s",
                    talibeNom, sourateNom, dateCompletion, scoreFinal);
            this.signatureNumerique = "SIG_" + Math.abs(content.hashCode());
        }
    }

    /**
     * Vérifie si l'attestation est valide
     */
    public boolean isValid() {
        return "ACTIVE".equals(statut) &&
                (dateExpiration == null || LocalDate.now().isBefore(dateExpiration));
    }

    /**
     * Génère les URLs de téléchargement et vérification
     */
    public void generateUrls() {
        if (this.id != null) {
            this.pdfUrl = "/api/reporting/attestation/download/" + this.id + ".pdf";
            this.verificationUrl = "/api/reporting/attestation/verify/" + this.id;
        }
    }

    // =============================================================================
    // ENUMS POUR LES CONSTANTES
    // =============================================================================

    public enum AttestationType {
        SOURATE("Attestation de Sourate"),
        GENERAL("Attestation générale"),
        NIVEAU("Attestation de niveau"),
        CUSTOM("Attestation personnalisée");

        private final String label;

        AttestationType(String label) {
            this.label = label;
        }

        public String getLabel() { return label; }
    }

    public enum CompetenceLevel {
        ACQUIS("Acquis", 60),
        MAITRISE("Maîtrisé", 80),
        EXPERT("Expert", 95);

        private final String label;
        private final int minScore;

        CompetenceLevel(String label, int minScore) {
            this.label = label;
            this.minScore = minScore;
        }

        public String getLabel() { return label; }
        public int getMinScore() { return minScore; }
    }

    public enum AttestationStatus {
        ACTIVE("Active"),
        EXPIRED("Expirée"),
        REVOKED("Révoquée");

        private final String label;

        AttestationStatus(String label) {
            this.label = label;
        }

        public String getLabel() { return label; }
    }
}
