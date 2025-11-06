package com.daara.reporting.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO pour les demandes d'export de rapports.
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
@Schema(description = "Demande d'export de rapport")
public class ExportRequest {

    @NotBlank(message = "Le type d'export est obligatoire")
    @Schema(description = "Type de rapport à exporter", example = "PROGRESSION",
            allowableValues = {"PROGRESSION", "ACTIVITY", "SOURATE_STATS", "HEATMAP", "DASHBOARD"})
    @JsonProperty("type")
    private String type;

    @NotBlank(message = "Le format d'export est obligatoire")
    @Schema(description = "Format de sortie", example = "PDF", allowableValues = {"PDF", "CSV", "EXCEL"})
    @JsonProperty("format")
    private String format;

    @Schema(description = "Titre personnalisé du rapport", example = "Rapport de Progression - Janvier 2024")
    @JsonProperty("title")
    private String title;

    @Schema(description = "Description du rapport")
    @JsonProperty("description")
    private String description;

    @Schema(description = "Filtres à appliquer au rapport")
    @JsonProperty("filters")
    private ExportFilters filters;

    @Schema(description = "Colonnes à inclure dans l'export")
    @JsonProperty("columns")
    private List<ColumnDefinition> columns;

    @Schema(description = "Options de formatage")
    @JsonProperty("formatting")
    private FormattingOptions formatting;

    @Schema(description = "Options de tri")
    @JsonProperty("sorting")
    private List<SortOption> sorting;

    @Schema(description = "Inclure les graphiques", example = "true")
    @JsonProperty("includeCharts")
    @Builder.Default
    private Boolean includeCharts = false;

    @Schema(description = "Inclure le résumé exécutif", example = "true")
    @JsonProperty("includeSummary")
    @Builder.Default
    private Boolean includeSummary = true;

    @Schema(description = "Langue du rapport", example = "fr")
    @JsonProperty("language")
    @Builder.Default
    private String language = "fr";

    @Schema(description = "Orientation de la page", example = "PORTRAIT", allowableValues = {"PORTRAIT", "LANDSCAPE"})
    @JsonProperty("orientation")
    @Builder.Default
    private String orientation = "PORTRAIT";

    @Schema(description = "Taille de page", example = "A4", allowableValues = {"A4", "A3", "LETTER", "LEGAL"})
    @JsonProperty("pageSize")
    @Builder.Default
    private String pageSize = "A4";

    @Schema(description = "Métadonnées additionnelles")
    @JsonProperty("metadata")
    private Map<String, Object> metadata;

    @Schema(description = "Notifier par email à la fin", example = "false")
    @JsonProperty("emailNotification")
    @Builder.Default
    private Boolean emailNotification = false;

    @Schema(description = "Email de notification")
    @JsonProperty("notificationEmail")
    private String notificationEmail;

    @Schema(description = "Date de demande", example = "2024-01-15T10:30:00")
    @JsonProperty("requestedAt")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Builder.Default
    private LocalDateTime requestedAt = LocalDateTime.now();

    @Schema(description = "ID de l'utilisateur demandeur", example = "123")
    @JsonProperty("requestedBy")
    private Long requestedBy;

    // =============================================================================
    // CLASSES INTERNES
    // =============================================================================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Filtres pour l'export")
    public static class ExportFilters {

        @Schema(description = "Filtre par Oustaz", example = "123")
        @JsonProperty("oustazId")
        private Long oustazId;

        @Schema(description = "Filtre par Daara", example = "456")
        @JsonProperty("daaraId")
        private Long daaraId;

        @Schema(description = "Filtre par Talibé", example = "789")
        @JsonProperty("talibeId")
        private Long talibeId;

        @Schema(description = "Filtre par Sourate", example = "1")
        @JsonProperty("sourateId")
        private Long sourateId;

        @Schema(description = "Filtre par statut", example = "VALIDE")
        @JsonProperty("statut")
        private String statut;

        @Schema(description = "Date de début", example = "2024-01-01")
        @JsonProperty("dateDebut")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate dateDebut;

        @Schema(description = "Date de fin", example = "2024-01-31")
        @JsonProperty("dateFin")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate dateFin;

        @Schema(description = "Score minimum", example = "70")
        @JsonProperty("scoreMin")
        private Integer scoreMin;

        @Schema(description = "Score maximum", example = "100")
        @JsonProperty("scoreMax")
        private Integer scoreMax;

        @Schema(description = "Niveau", example = "Intermédiaire")
        @JsonProperty("niveau")
        private String niveau;

        @Schema(description = "Filtres personnalisés")
        @JsonProperty("customFilters")
        private Map<String, Object> customFilters;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Définition d'une colonne")
    public static class ColumnDefinition {

        @NotBlank(message = "Le nom de la colonne est obligatoire")
        @Schema(description = "Nom de la colonne", example = "talibeNom")
        @JsonProperty("name")
        private String name;

        @Schema(description = "Libellé d'affichage", example = "Nom du Talibé")
        @JsonProperty("label")
        private String label;

        @Schema(description = "Type de données", example = "STRING",
                allowableValues = {"STRING", "INTEGER", "DOUBLE", "DATE", "DATETIME", "BOOLEAN"})
        @JsonProperty("type")
        private String type;

        @Schema(description = "Largeur de colonne", example = "150")
        @JsonProperty("width")
        private Integer width;

        @Schema(description = "Alignement", example = "LEFT", allowableValues = {"LEFT", "CENTER", "RIGHT"})
        @JsonProperty("alignment")
        @Builder.Default
        private String alignment = "LEFT";

        @Schema(description = "Format d'affichage", example = "dd/MM/yyyy")
        @JsonProperty("format")
        private String format;

        @Schema(description = "Inclure dans l'export", example = "true")
        @JsonProperty("included")
        @Builder.Default
        private Boolean included = true;

        @Schema(description = "Ordre d'affichage", example = "1")
        @JsonProperty("order")
        private Integer order;

        @Schema(description = "Calculer des totaux", example = "false")
        @JsonProperty("calculateTotal")
        @Builder.Default
        private Boolean calculateTotal = false;

        @Schema(description = "Fonction d'agrégation", example = "SUM",
                allowableValues = {"SUM", "AVG", "COUNT", "MIN", "MAX"})
        @JsonProperty("aggregation")
        private String aggregation;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Options de formatage")
    public static class FormattingOptions {

        @Schema(description = "Inclure l'en-tête", example = "true")
        @JsonProperty("includeHeader")
        @Builder.Default
        private Boolean includeHeader = true;

        @Schema(description = "Inclure le pied de page", example = "true")
        @JsonProperty("includeFooter")
        @Builder.Default
        private Boolean includeFooter = true;

        @Schema(description = "Inclure la numérotation des pages", example = "true")
        @JsonProperty("includePageNumbers")
        @Builder.Default
        private Boolean includePageNumbers = true;

        @Schema(description = "Inclure la date de génération", example = "true")
        @JsonProperty("includeGenerationDate")
        @Builder.Default
        private Boolean includeGenerationDate = true;

        @Schema(description = "Logo à inclure dans l'en-tête")
        @JsonProperty("logo")
        private String logo;

        @Schema(description = "Texte de l'en-tête", example = "Daara Al-Azhar - Rapport de Progression")
        @JsonProperty("headerText")
        private String headerText;

        @Schema(description = "Texte du pied de page", example = "Document confidentiel")
        @JsonProperty("footerText")
        private String footerText;

        @Schema(description = "Palette de couleurs", example = "DEFAULT",
                allowableValues = {"DEFAULT", "BLUE", "GREEN", "ORANGE", "PURPLE"})
        @JsonProperty("colorScheme")
        @Builder.Default
        private String colorScheme = "DEFAULT";

        @Schema(description = "Taille de police", example = "12")
        @JsonProperty("fontSize")
        @Builder.Default
        private Integer fontSize = 12;

        @Schema(description = "Police", example = "Arial")
        @JsonProperty("fontFamily")
        @Builder.Default
        private String fontFamily = "Arial";

        @Schema(description = "Marges en millimètres")
        @JsonProperty("margins")
        private PageMargins margins;

        @Schema(description = "Lignes alternées", example = "true")
        @JsonProperty("alternateRows")
        @Builder.Default
        private Boolean alternateRows = true;

        @Schema(description = "Grille de tableau", example = "true")
        @JsonProperty("showGrid")
        @Builder.Default
        private Boolean showGrid = true;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Marges de page")
    public static class PageMargins {

        @Schema(description = "Marge supérieure", example = "20")
        @JsonProperty("top")
        @Builder.Default
        private Integer top = 20;

        @Schema(description = "Marge inférieure", example = "20")
        @JsonProperty("bottom")
        @Builder.Default
        private Integer bottom = 20;

        @Schema(description = "Marge gauche", example = "15")
        @JsonProperty("left")
        @Builder.Default
        private Integer left = 15;

        @Schema(description = "Marge droite", example = "15")
        @JsonProperty("right")
        @Builder.Default
        private Integer right = 15;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Option de tri")
    public static class SortOption {

        @NotBlank(message = "La colonne de tri est obligatoire")
        @Schema(description = "Nom de la colonne", example = "scoreMoyen")
        @JsonProperty("column")
        private String column;

        @Schema(description = "Direction du tri", example = "DESC", allowableValues = {"ASC", "DESC"})
        @JsonProperty("direction")
        @Builder.Default
        private String direction = "ASC";

        @Schema(description = "Priorité de tri", example = "1")
        @JsonProperty("priority")
        @Builder.Default
        private Integer priority = 1;
    }

    // =============================================================================
    // MÉTHODES DE VALIDATION
    // =============================================================================

    /**
     * Valide la demande d'export
     */
    public List<String> validate() {
        List<String> errors = new java.util.ArrayList<>();

        // Validation du type
        if (!isValidType(type)) {
            errors.add("Type d'export invalide: " + type);
        }

        // Validation du format
        if (!isValidFormat(format)) {
            errors.add("Format d'export invalide: " + format);
        }

        // Validation des dates
        if (filters != null && filters.getDateDebut() != null && filters.getDateFin() != null) {
            if (filters.getDateDebut().isAfter(filters.getDateFin())) {
                errors.add("La date de début doit être antérieure à la date de fin");
            }
        }

        // Validation des scores
        if (filters != null && filters.getScoreMin() != null && filters.getScoreMax() != null) {
            if (filters.getScoreMin() > filters.getScoreMax()) {
                errors.add("Le score minimum doit être inférieur au score maximum");
            }
        }

        // Validation de l'email de notification
        if (emailNotification && (notificationEmail == null || notificationEmail.trim().isEmpty())) {
            errors.add("L'email de notification est requis si la notification est activée");
        }

        return errors;
    }

    /**
     * Vérifie si le type d'export est valide
     */
    private boolean isValidType(String type) {
        if (type == null) return false;
        return List.of("PROGRESSION", "ACTIVITY", "SOURATE_STATS", "HEATMAP", "DASHBOARD")
                .contains(type.toUpperCase());
    }

    /**
     * Vérifie si le format d'export est valide
     */
    private boolean isValidFormat(String format) {
        if (format == null) return false;
        return List.of("PDF", "CSV", "EXCEL").contains(format.toUpperCase());
    }

    /**
     * Génère un titre par défaut si non fourni
     */
    public void generateDefaultTitle() {
        if (title == null || title.trim().isEmpty()) {
            String typeLabel = getTypeLabel(type);
            String dateStr = LocalDate.now().toString();
            this.title = String.format("%s - %s", typeLabel, dateStr);
        }
    }

    /**
     * Obtient le libellé du type de rapport
     */
    private String getTypeLabel(String type) {
        return switch (type.toUpperCase()) {
            case "PROGRESSION" -> "Rapport de Progression";
            case "ACTIVITY" -> "Rapport d'Activité";
            case "SOURATE_STATS" -> "Statistiques par Sourate";
            case "HEATMAP" -> "Heatmap des Récitations";
            case "DASHBOARD" -> "Tableau de Bord";
            default -> "Rapport";
        };
    }

    /**
     * Applique les paramètres par défaut
     */
    public void applyDefaults() {
        generateDefaultTitle();

        if (formatting == null) {
            this.formatting = FormattingOptions.builder().build();
        }

        if (formatting.getMargins() == null) {
            this.formatting.setMargins(PageMargins.builder().build());
        }

        if (requestedAt == null) {
            this.requestedAt = LocalDateTime.now();
        }
    }

    /**
     * Ajoute une colonne à l'export
     */
    public void addColumn(String name, String label, String type) {
        if (this.columns == null) {
            this.columns = new java.util.ArrayList<>();
        }

        ColumnDefinition column = ColumnDefinition.builder()
                .name(name)
                .label(label)
                .type(type)
                .order(this.columns.size() + 1)
                .build();

        this.columns.add(column);
    }

    /**
     * Ajoute un tri
     */
    public void addSort(String column, String direction) {
        if (this.sorting == null) {
            this.sorting = new java.util.ArrayList<>();
        }

        SortOption sort = SortOption.builder()
                .column(column)
                .direction(direction)
                .priority(this.sorting.size() + 1)
                .build();

        this.sorting.add(sort);
    }

    // =============================================================================
    // ENUMS ET CONSTANTES
    // =============================================================================

    public enum ExportType {
        PROGRESSION("Rapport de Progression"),
        ACTIVITY("Rapport d'Activité"),
        SOURATE_STATS("Statistiques par Sourate"),
        HEATMAP("Heatmap des Récitations"),
        DASHBOARD("Tableau de Bord");

        private final String label;

        ExportType(String label) {
            this.label = label;
        }

        public String getLabel() { return label; }
    }

    public enum ExportFormat {
        PDF("PDF", "application/pdf"),
        CSV("CSV", "text/csv"),
        EXCEL("Excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        private final String label;
        private final String mimeType;

        ExportFormat(String label, String mimeType) {
            this.label = label;
            this.mimeType = mimeType;
        }

        public String getLabel() { return label; }
        public String getMimeType() { return mimeType; }
    }

    public enum PageOrientation {
        PORTRAIT("Portrait"),
        LANDSCAPE("Paysage");

        private final String label;

        PageOrientation(String label) {
            this.label = label;
        }

        public String getLabel() { return label; }
    }

    public enum PageSize {
        A4("A4", 210, 297),
        A3("A3", 297, 420),
        LETTER("Letter", 216, 279),
        LEGAL("Legal", 216, 356);

        private final String label;
        private final int width;
        private final int height;

        PageSize(String label, int width, int height) {
            this.label = label;
            this.width = width;
            this.height = height;
        }

        public String getLabel() { return label; }
        public int getWidth() { return width; }
        public int getHeight() { return height; }
    }
}
