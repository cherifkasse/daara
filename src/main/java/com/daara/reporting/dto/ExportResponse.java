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
import java.util.List;
import java.util.Map;

/**
 * DTO pour les réponses d'export de rapports.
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
@Schema(description = "Réponse d'export de rapport")
public class ExportResponse {

    @Schema(description = "ID unique de l'export", example = "EXP_2024_001")
    @JsonProperty("exportId")
    private String exportId;

    @Schema(description = "Nom du fichier généré", example = "rapport_progression_20240115.pdf")
    @JsonProperty("fileName")
    private String fileName;

    @Schema(description = "URL de téléchargement", example = "/api/reporting/export/download/rapport_progression_20240115.pdf")
    @JsonProperty("downloadUrl")
    private String downloadUrl;

    @Schema(description = "Type MIME du fichier", example = "application/pdf")
    @JsonProperty("contentType")
    private String contentType;

    @Schema(description = "Taille du fichier en octets", example = "1048576")
    @JsonProperty("fileSize")
    private Long fileSize;

    @Schema(description = "Taille formatée", example = "1.0 MB")
    @JsonProperty("fileSizeFormatted")
    private String fileSizeFormatted;

    @Schema(description = "Statut de l'export", example = "COMPLETED")
    @JsonProperty("status")
    private String status; // PENDING, PROCESSING, COMPLETED, FAILED

    @Schema(description = "Pourcentage de progression", example = "100")
    @JsonProperty("progress")
    private Integer progress;

    @Schema(description = "Date de génération", example = "2024-01-15T10:30:00")
    @JsonProperty("generatedAt")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime generatedAt;

    @Schema(description = "Date d'expiration du lien", example = "2024-01-16T10:30:00")
    @JsonProperty("expiresAt")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime expiresAt;

    @Schema(description = "Durée de génération en millisecondes", example = "5500")
    @JsonProperty("generationDuration")
    private Long generationDuration;

    @Schema(description = "Statistiques de l'export")
    @JsonProperty("statistics")
    private ExportStatistics statistics;

    @Schema(description = "Informations sur le contenu exporté")
    @JsonProperty("contentInfo")
    private ContentInfo contentInfo;

    @Schema(description = "Métadonnées du fichier")
    @JsonProperty("metadata")
    private FileMetadata metadata;

    @Schema(description = "Notifications envoyées")
    @JsonProperty("notifications")
    private List<NotificationInfo> notifications;

    @Schema(description = "Erreurs rencontrées")
    @JsonProperty("errors")
    private List<ExportError> errors;

    @Schema(description = "Avertissements")
    @JsonProperty("warnings")
    private List<String> warnings;

    @Schema(description = "Checksums de vérification")
    @JsonProperty("checksums")
    private Map<String, String> checksums;

    @Schema(description = "Informations sur la demande originale")
    @JsonProperty("originalRequest")
    private OriginalRequestInfo originalRequest;

    // =============================================================================
    // CLASSES INTERNES
    // =============================================================================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Statistiques de l'export")
    public static class ExportStatistics {

        @Schema(description = "Nombre total d'enregistrements", example = "150")
        @JsonProperty("totalRecords")
        private Integer totalRecords;

        @Schema(description = "Nombre d'enregistrements exportés", example = "148")
        @JsonProperty("exportedRecords")
        private Integer exportedRecords;

        @Schema(description = "Nombre d'enregistrements ignorés", example = "2")
        @JsonProperty("skippedRecords")
        private Integer skippedRecords;

        @Schema(description = "Nombre de pages générées", example = "12")
        @JsonProperty("totalPages")
        private Integer totalPages;

        @Schema(description = "Nombre de graphiques inclus", example = "5")
        @JsonProperty("chartsIncluded")
        private Integer chartsIncluded;

        @Schema(description = "Nombre de tableaux inclus", example = "3")
        @JsonProperty("tablesIncluded")
        private Integer tablesIncluded;

        @Schema(description = "Taille des données brutes en octets", example = "524288")
        @JsonProperty("rawDataSize")
        private Long rawDataSize;

        @Schema(description = "Taux de compression", example = "65.5")
        @JsonProperty("compressionRatio")
        private Double compressionRatio;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Informations sur le contenu")
    public static class ContentInfo {

        @Schema(description = "Titre du rapport", example = "Rapport de Progression - Janvier 2024")
        @JsonProperty("title")
        private String title;

        @Schema(description = "Type de rapport", example = "PROGRESSION")
        @JsonProperty("reportType")
        private String reportType;

        @Schema(description = "Période couverte", example = "01/01/2024 - 31/01/2024")
        @JsonProperty("periodCovered")
        private String periodCovered;

        @Schema(description = "Nombre de sections", example = "6")
        @JsonProperty("sectionsCount")
        private Integer sectionsCount;

        @Schema(description = "Sections incluses")
        @JsonProperty("sections")
        private List<SectionInfo> sections;

        @Schema(description = "Langues du rapport")
        @JsonProperty("languages")
        private List<String> languages;

        @Schema(description = "Niveau de détail", example = "DETAILED")
        @JsonProperty("detailLevel")
        private String detailLevel; // SUMMARY, STANDARD, DETAILED, COMPREHENSIVE
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Information sur une section")
    public static class SectionInfo {

        @Schema(description = "Nom de la section", example = "Vue d'ensemble")
        @JsonProperty("name")
        private String name;

        @Schema(description = "Numéro de page de début", example = "3")
        @JsonProperty("startPage")
        private Integer startPage;

        @Schema(description = "Nombre de pages", example = "2")
        @JsonProperty("pageCount")
        private Integer pageCount;

        @Schema(description = "Type de contenu", example = "TEXT_AND_CHARTS")
        @JsonProperty("contentType")
        private String contentType;

        @Schema(description = "Inclus dans l'export", example = "true")
        @JsonProperty("included")
        private Boolean included;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Métadonnées du fichier")
    public static class FileMetadata {

        @Schema(description = "Version du format", example = "1.7")
        @JsonProperty("formatVersion")
        private String formatVersion;

        @Schema(description = "Créateur", example = "Daara Reporting System")
        @JsonProperty("creator")
        private String creator;

        @Schema(description = "Producteur", example = "Daara Backend v2.1")
        @JsonProperty("producer")
        private String producer;

        @Schema(description = "Titre du document", example = "Rapport de Progression")
        @JsonProperty("title")
        private String title;

        @Schema(description = "Sujet", example = "Statistiques de progression des Talibés")
        @JsonProperty("subject")
        private String subject;

        @Schema(description = "Mots-clés")
        @JsonProperty("keywords")
        private List<String> keywords;

        @Schema(description = "Auteur", example = "Cheikh Ahmed Tidiane")
        @JsonProperty("author")
        private String author;

        @Schema(description = "Date de création", example = "2024-01-15T10:30:00")
        @JsonProperty("creationDate")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime creationDate;

        @Schema(description = "Date de modification", example = "2024-01-15T10:30:00")
        @JsonProperty("modificationDate")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime modificationDate;

        @Schema(description = "Propriétés personnalisées")
        @JsonProperty("customProperties")
        private Map<String, Object> customProperties;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Information sur une notification")
    public static class NotificationInfo {

        @Schema(description = "Type de notification", example = "EMAIL")
        @JsonProperty("type")
        private String type; // EMAIL, SMS, PUSH

        @Schema(description = "Destinataire", example = "oustaz@exemple.com")
        @JsonProperty("recipient")
        private String recipient;

        @Schema(description = "Statut d'envoi", example = "SENT")
        @JsonProperty("status")
        private String status; // PENDING, SENT, FAILED

        @Schema(description = "Date d'envoi", example = "2024-01-15T10:35:00")
        @JsonProperty("sentAt")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime sentAt;

        @Schema(description = "Message d'erreur si échec")
        @JsonProperty("errorMessage")
        private String errorMessage;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Erreur d'export")
    public static class ExportError {

        @Schema(description = "Code d'erreur", example = "DATA_MISSING")
        @JsonProperty("code")
        private String code;

        @Schema(description = "Message d'erreur", example = "Données manquantes pour la section graphiques")
        @JsonProperty("message")
        private String message;

        @Schema(description = "Niveau de sévérité", example = "WARNING")
        @JsonProperty("severity")
        private String severity; // INFO, WARNING, ERROR, CRITICAL

        @Schema(description = "Section concernée", example = "Graphiques")
        @JsonProperty("section")
        private String section;

        @Schema(description = "Ligne/Enregistrement concerné", example = "42")
        @JsonProperty("record")
        private Integer record;

        @Schema(description = "Détails techniques")
        @JsonProperty("details")
        private Map<String, Object> details;

        @Schema(description = "Date de l'erreur", example = "2024-01-15T10:32:00")
        @JsonProperty("timestamp")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime timestamp;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Informations sur la demande originale")
    public static class OriginalRequestInfo {

        @Schema(description = "ID de la demande", example = "REQ_123456")
        @JsonProperty("requestId")
        private String requestId;

        @Schema(description = "Type de rapport demandé", example = "PROGRESSION")
        @JsonProperty("requestedType")
        private String requestedType;

        @Schema(description = "Format demandé", example = "PDF")
        @JsonProperty("requestedFormat")
        private String requestedFormat;

        @Schema(description = "Utilisateur demandeur", example = "Cheikh Ahmed")
        @JsonProperty("requestedBy")
        private String requestedBy;

        @Schema(description = "Date de demande", example = "2024-01-15T10:25:00")
        @JsonProperty("requestedAt")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime requestedAt;

        @Schema(description = "Filtres appliqués")
        @JsonProperty("appliedFilters")
        private Map<String, Object> appliedFilters;

        @Schema(description = "Options utilisées")
        @JsonProperty("options")
        private Map<String, Object> options;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Fichier pour téléchargement")
    public static class FileDownload {

        @Schema(description = "Contenu du fichier en bytes")
        @JsonProperty("content")
        private byte[] content;

        @Schema(description = "Type MIME", example = "application/pdf")
        @JsonProperty("contentType")
        private String contentType;

        @Schema(description = "Nom du fichier", example = "rapport.pdf")
        @JsonProperty("fileName")
        private String fileName;

        @Schema(description = "Taille en octets", example = "1048576")
        @JsonProperty("size")
        private Long size;

        @Schema(description = "Checksums de vérification")
        @JsonProperty("checksums")
        private Map<String, String> checksums;
    }

    // =============================================================================
    // MÉTHODES UTILITAIRES
    // =============================================================================

    /**
     * Génère l'ID d'export unique
     */
    public void generateExportId() {
        if (this.exportId == null) {
            String timestamp = String.valueOf(System.currentTimeMillis() % 100000);
            String type = originalRequest != null ? originalRequest.getRequestedType() : "EXP";
            this.exportId = String.format("%s_%d_%s", type, java.time.Year.now().getValue(), timestamp);
        }
    }

    /**
     * Formate la taille du fichier en format lisible
     */
    public void formatFileSize() {
        if (fileSize != null) {
            this.fileSizeFormatted = formatBytes(fileSize);
        }
    }

    /**
     * Calcule et définit la date d'expiration (par défaut 24h)
     */
    public void setDefaultExpiration() {
        if (this.expiresAt == null && this.generatedAt != null) {
            this.expiresAt = this.generatedAt.plusHours(24);
        }
    }

    /**
     * Vérifie si l'export a expiré
     */
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * Vérifie si l'export est terminé avec succès
     */
    public boolean isSuccessful() {
        return "COMPLETED".equals(status) && (errors == null || errors.stream().noneMatch(e -> "CRITICAL".equals(e.getSeverity())));
    }

    /**
     * Compte les erreurs par niveau de sévérité
     */
    public Map<String, Long> getErrorCountBySeverity() {
        if (errors == null) return Map.of();

        return errors.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        ExportError::getSeverity,
                        java.util.stream.Collectors.counting()
                ));
    }

    /**
     * Calcule le taux de réussite de l'export
     */
    public double getSuccessRate() {
        if (statistics == null || statistics.getTotalRecords() == null || statistics.getTotalRecords() == 0) {
            return 100.0;
        }

        Integer exported = statistics.getExportedRecords();
        Integer total = statistics.getTotalRecords();

        return exported != null ? ((double) exported / total) * 100 : 0.0;
    }

    /**
     * Génère les checksums de vérification
     */
    public void generateChecksums(byte[] content) {
        if (content != null) {
            this.checksums = Map.of(
                    "md5", calculateMD5(content),
                    "sha256", calculateSHA256(content)
            );
        }
    }

    /**
     * Formate les bytes en format lisible
     */
    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024));
    }

    /**
     * Calcule le MD5 d'un contenu (simulation)
     */
    private String calculateMD5(byte[] content) {
        // En production, utiliser un vrai algorithme MD5
        return "md5_" + Math.abs(java.util.Arrays.hashCode(content));
    }

    /**
     * Calcule le SHA256 d'un contenu (simulation)
     */
    private String calculateSHA256(byte[] content) {
        // En production, utiliser un vrai algorithme SHA256
        return "sha256_" + Math.abs(java.util.Arrays.hashCode(content));
    }

    /**
     * Ajoute un avertissement
     */
    public void addWarning(String warning) {
        if (this.warnings == null) {
            this.warnings = new java.util.ArrayList<>();
        }
        this.warnings.add(warning);
    }

    /**
     * Ajoute une erreur
     */
    public void addError(String code, String message, String severity) {
        if (this.errors == null) {
            this.errors = new java.util.ArrayList<>();
        }

        ExportError error = ExportError.builder()
                .code(code)
                .message(message)
                .severity(severity)
                .timestamp(LocalDateTime.now())
                .build();

        this.errors.add(error);
    }

    /**
     * Met à jour le statut et le progrès
     */
    public void updateStatus(String newStatus, Integer newProgress) {
        this.status = newStatus;
        this.progress = newProgress;

        if ("COMPLETED".equals(newStatus)) {
            this.progress = 100;
            if (this.generatedAt == null) {
                this.generatedAt = LocalDateTime.now();
            }
            setDefaultExpiration();
        }
    }

    // =============================================================================
    // ENUMS ET CONSTANTES
    // =============================================================================

    public enum ExportStatus {
        PENDING("En attente", "info"),
        PROCESSING("En cours", "warning"),
        COMPLETED("Terminé", "success"),
        FAILED("Échec", "danger");

        private final String label;
        private final String cssClass;

        ExportStatus(String label, String cssClass) {
            this.label = label;
            this.cssClass = cssClass;
        }

        public String getLabel() { return label; }
        public String getCssClass() { return cssClass; }
    }

    public enum ErrorSeverity {
        INFO("Information", "info"),
        WARNING("Avertissement", "warning"),
        ERROR("Erreur", "danger"),
        CRITICAL("Critique", "danger");

        private final String label;
        private final String cssClass;

        ErrorSeverity(String label, String cssClass) {
            this.label = label;
            this.cssClass = cssClass;
        }

        public String getLabel() { return label; }
        public String getCssClass() { return cssClass; }
    }

    public enum DetailLevel {
        SUMMARY("Résumé"),
        STANDARD("Standard"),
        DETAILED("Détaillé"),
        COMPREHENSIVE("Complet");

        private final String label;

        DetailLevel(String label) {
            this.label = label;
        }

        public String getLabel() { return label; }
    }
}
