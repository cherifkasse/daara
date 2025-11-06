package com.daara.common.dto;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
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
import java.util.Map;

/**
 * Réponse d'erreur standardisée pour toutes les exceptions.
 * Fournit des informations détaillées sur les erreurs survenues.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Réponse d'erreur standardisée")
public class ErrorResponse {

    @Schema(description = "Indique qu'il s'agit d'une erreur", example = "false")
    @JsonProperty("success")
    @Builder.Default
    private Boolean success = false;

    @Schema(description = "Code d'erreur HTTP", example = "400")
    @JsonProperty("statusCode")
    private Integer statusCode;

    @Schema(description = "Nom de l'erreur", example = "BAD_REQUEST")
    @JsonProperty("error")
    private String error;

    @Schema(description = "Message d'erreur principal", example = "Validation des données échouée")
    @JsonProperty("message")
    private String message;

    @Schema(description = "Description détaillée de l'erreur")
    @JsonProperty("details")
    private String details;

    @Schema(description = "Chemin de la requête qui a causé l'erreur", example = "/api/talibes")
    @JsonProperty("path")
    private String path;

    @Schema(description = "Méthode HTTP utilisée", example = "POST")
    @JsonProperty("method")
    private String method;

    @Schema(description = "Horodatage de l'erreur", example = "2024-01-15T10:30:00")
    @JsonProperty("timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    @Schema(description = "Identifiant unique de l'erreur pour le support")
    @JsonProperty("traceId")
    private String traceId;

    @Schema(description = "Erreurs de validation spécifiques")
    @JsonProperty("validationErrors")
    private Map<String, List<String>> validationErrors;

    @Schema(description = "Suggestions pour résoudre l'erreur")
    @JsonProperty("suggestions")
    private List<String> suggestions;

    @Schema(description = "Informations de débogage (uniquement en dev)")
    @JsonProperty("debug")
    private DebugInfo debug;

    // =============================================================================
    // MÉTHODES FACTORY POUR ERREURS COURANTES
    // =============================================================================

    /**
     * Crée une réponse d'erreur de validation
     */
    public static ErrorResponse validationError(String message, Map<String, List<String>> validationErrors) {
        return ErrorResponse.builder()
                .statusCode(422)
                .error("VALIDATION_ERROR")
                .message(message)
                .validationErrors(validationErrors)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Crée une réponse d'erreur de validation avec suggestions
     */
    public static ErrorResponse validationError(String message, Map<String, List<String>> validationErrors,
                                                List<String> suggestions) {
        return ErrorResponse.builder()
                .statusCode(422)
                .error("VALIDATION_ERROR")
                .message(message)
                .validationErrors(validationErrors)
                .suggestions(suggestions)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Crée une réponse d'erreur de requête malformée
     */
    public static ErrorResponse badRequest(String message) {
        return ErrorResponse.builder()
                .statusCode(400)
                .error("BAD_REQUEST")
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Crée une réponse d'erreur non autorisé
     */
    public static ErrorResponse unauthorized(String message) {
        return ErrorResponse.builder()
                .statusCode(401)
                .error("UNAUTHORIZED")
                .message(message != null ? message : "Authentification requise")
                .suggestions(List.of("Vérifiez votre token d'authentification",
                        "Reconnectez-vous si votre session a expiré"))
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Crée une réponse d'erreur interdit
     */
    public static ErrorResponse forbidden(String message) {
        return ErrorResponse.builder()
                .statusCode(403)
                .error("FORBIDDEN")
                .message(message != null ? message : "Accès refusé")
                .suggestions(List.of("Vérifiez vos permissions",
                        "Contactez l'administrateur si nécessaire"))
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Crée une réponse d'erreur ressource non trouvée
     */
    public static ErrorResponse notFound(String message) {
        return ErrorResponse.builder()
                .statusCode(404)
                .error("NOT_FOUND")
                .message(message != null ? message : "Ressource introuvable")
                .suggestions(List.of("Vérifiez l'identifiant de la ressource",
                        "Assurez-vous que la ressource existe"))
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Crée une réponse d'erreur de conflit
     */
    public static ErrorResponse conflict(String message) {
        return ErrorResponse.builder()
                .statusCode(409)
                .error("CONFLICT")
                .message(message != null ? message : "Conflit de données")
                .suggestions(List.of("Vérifiez que la ressource n'existe pas déjà",
                        "Rafraîchissez les données avant de réessayer"))
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Crée une réponse d'erreur serveur interne
     */
    public static ErrorResponse internalError(String message) {
        return ErrorResponse.builder()
                .statusCode(500)
                .error("INTERNAL_SERVER_ERROR")
                .message(message != null ? message : "Erreur interne du serveur")
                .suggestions(List.of("Réessayez plus tard",
                        "Contactez le support si le problème persiste"))
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Crée une réponse d'erreur service indisponible
     */
    public static ErrorResponse serviceUnavailable(String message) {
        return ErrorResponse.builder()
                .statusCode(503)
                .error("SERVICE_UNAVAILABLE")
                .message(message != null ? message : "Service temporairement indisponible")
                .suggestions(List.of("Réessayez dans quelques instants",
                        "Vérifiez l'état du service"))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // =============================================================================
    // MÉTHODES UTILITAIRES
    // =============================================================================

    /**
     * Ajoute le contexte de la requête
     */
    public ErrorResponse withRequestContext(String path, String method) {
        this.path = path;
        this.method = method;
        return this;
    }

    /**
     * Ajoute un identifiant de traçabilité
     */
    public ErrorResponse withTraceId(String traceId) {
        this.traceId = traceId;
        return this;
    }

    /**
     * Ajoute des informations de débogage
     */
    public ErrorResponse withDebug(String exception, String stackTrace) {
        this.debug = new DebugInfo(exception, stackTrace);
        return this;
    }

    /**
     * Ajoute des suggestions personnalisées
     */
    public ErrorResponse withSuggestions(List<String> suggestions) {
        this.suggestions = suggestions;
        return this;
    }

    /**
     * Vérifie si l'erreur a des détails de validation
     */
    public boolean hasValidationErrors() {
        return validationErrors != null && !validationErrors.isEmpty();
    }

    /**
     * Vérifie si l'erreur a des suggestions
     */
    public boolean hasSuggestions() {
        return suggestions != null && !suggestions.isEmpty();
    }

    /**
     * Retourne le nombre total d'erreurs de validation
     */
    public int getValidationErrorCount() {
        if (!hasValidationErrors()) return 0;

        return validationErrors.values().stream()
                .mapToInt(List::size)
                .sum();
    }
    // =============================================================================
// FACTORY METHOD GENERIQUE (répond à ErrorResponse.error(...))
// =============================================================================

    /**
     * Crée une réponse d'erreur générique à partir d'un message et d'un code HTTP.
     * Ex: ErrorResponse.error("Fichier trop volumineux", 413)
     */
    public static ErrorResponse error(String message, int statusCode) {
        String name;
        try {
            name = org.springframework.http.HttpStatus.valueOf(statusCode).name();
        } catch (IllegalArgumentException ex) {
            // Si le code n'est pas reconnu par HttpStatus, on garde un libellé générique
            name = "ERROR";
        }
        return ErrorResponse.builder()
                .statusCode(statusCode)
                .error(name)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /** Variante pratique pour 413 Payload Too Large */
    public static ErrorResponse payloadTooLarge(String message) {
        return error(message, org.springframework.http.HttpStatus.PAYLOAD_TOO_LARGE.value());
    }

    // =============================================================================
    // CLASSE INTERNE POUR INFORMATIONS DE DÉBOGAGE
    // =============================================================================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Informations de débogage")
    public static class DebugInfo {

        @Schema(description = "Type d'exception", example = "java.lang.IllegalArgumentException")
        @JsonProperty("exception")
        private String exception;

        @Schema(description = "Stack trace de l'erreur")
        @JsonProperty("stackTrace")
        private String stackTrace;

        @Schema(description = "Cause racine de l'erreur")
        @JsonProperty("rootCause")
        private String rootCause;

        @Schema(description = "Informations supplémentaires")
        @JsonProperty("additionalInfo")
        private Map<String, Object> additionalInfo;

        public DebugInfo(String exception, String stackTrace) {
            this.exception = exception;
            this.stackTrace = stackTrace;
        }
    }
}
