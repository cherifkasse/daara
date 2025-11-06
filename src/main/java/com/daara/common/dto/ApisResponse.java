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

/**
 * Réponse API standardisée pour toutes les opérations.
 * Encapsule les données de réponse avec des métadonnées utiles.
 *
 * @param <T> Type des données de réponse
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Réponse API standardisée")
public class ApisResponse<T> {

    @Schema(description = "Indique si l'opération a réussi", example = "true")
    @JsonProperty("success")
    private Boolean success;

    @Schema(description = "Message de la réponse", example = "Opération réussie")
    @JsonProperty("message")
    private String message;

    @Schema(description = "Données de la réponse")
    @JsonProperty("data")
    private T data;

    @Schema(description = "Code de statut HTTP", example = "200")
    @JsonProperty("statusCode")
    private Integer statusCode;

    @Schema(description = "Horodatage de la réponse", example = "2024-01-15T10:30:00")
    @JsonProperty("timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    @Schema(description = "Chemin de la requête", example = "/api/talibes")
    @JsonProperty("path")
    private String path;

    @Schema(description = "Informations de débogage (uniquement en dev)")
    @JsonProperty("debug")
    private Object debug;

    @Schema(description = "Durée de traitement en millisecondes", example = "125")
    @JsonProperty("executionTime")
    private Long executionTime;

    @Schema(description = "Version de l'API", example = "1.0.0")
    @JsonProperty("version")
    private String version;

    /**
     * Constructeur pour réponse de succès avec données
     */
    public ApisResponse(T data, String message) {
        this.success = true;
        this.data = data;
        this.message = message;
        this.timestamp = LocalDateTime.now();
        this.statusCode = 200;
    }

    /**
     * Constructeur pour réponse de succès simple
     */
    public ApisResponse(String message) {
        this.success = true;
        this.message = message;
        this.timestamp = LocalDateTime.now();
        this.statusCode = 200;
    }

    // =============================================================================
    // MÉTHODES FACTORY POUR SUCCÈS
    // =============================================================================

    /**
     * Crée une réponse de succès avec données
     */
    public static <T> ApisResponse<T> success(T data) {
        return ApisResponse.<T>builder()
                .success(true)
                .data(data)
                .message("Opération réussie")
                .timestamp(LocalDateTime.now())
                .statusCode(200)
                .build();
    }

    /**
     * Crée une réponse de succès avec données et message personnalisé
     */
    public static <T> ApisResponse<T> success(T data, String message) {
        return ApisResponse.<T>builder()
                .success(true)
                .data(data)
                .message(message)
                .timestamp(LocalDateTime.now())
                .statusCode(200)
                .build();
    }

    /**
     * Crée une réponse de succès sans données
     */
    public static <T> ApisResponse<T> success(String message) {
        return ApisResponse.<T>builder()
                .success(true)
                .message(message)
                .timestamp(LocalDateTime.now())
                .statusCode(200)
                .build();
    }

    /**
     * Crée une réponse de création réussie
     */
    public static <T> ApisResponse<T> created(T data, String message) {
        return ApisResponse.<T>builder()
                .success(true)
                .data(data)
                .message(message)
                .timestamp(LocalDateTime.now())
                .statusCode(201)
                .build();
    }

    /**
     * Crée une réponse de suppression réussie
     */
    public static <T> ApisResponse<T> deleted(String message) {
        return ApisResponse.<T>builder()
                .success(true)
                .message(message)
                .timestamp(LocalDateTime.now())
                .statusCode(204)
                .build();
    }

    // =============================================================================
    // MÉTHODES FACTORY POUR ERREURS
    // =============================================================================

    /**
     * Crée une réponse d'erreur
     */
    public static <T> ApisResponse<T> error(String message) {
        return ApisResponse.<T>builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .statusCode(400)
                .build();
    }

    /**
     * Crée une réponse d'erreur avec code de statut
     */
    public static <T> ApisResponse<T> error(String message, int statusCode) {
        return ApisResponse.<T>builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .statusCode(statusCode)
                .build();
    }

    /**
     * Crée une réponse d'erreur avec données de débogage
     */
    public static <T> ApisResponse<T> error(String message, int statusCode, Object debug) {
        return ApisResponse.<T>builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .statusCode(statusCode)
                .debug(debug)
                .build();
    }

    /**
     * Crée une réponse d'erreur de validation
     */
    public static <T> ApisResponse<T> validationError(String message, Object validationErrors) {
        return ApisResponse.<T>builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .statusCode(422)
                .debug(validationErrors)
                .build();
    }

    /**
     * Crée une réponse d'erreur non autorisé
     */
    public static <T> ApisResponse<T> unauthorized(String message) {
        return error(message, 401);
    }

    /**
     * Crée une réponse d'erreur interdit
     */
    public static <T> ApisResponse<T> forbidden(String message) {
        return error(message, 403);
    }

    /**
     * Crée une réponse d'erreur non trouvé
     */
    public static <T> ApisResponse<T> notFound(String message) {
        return error(message, 404);
    }

    /**
     * Crée une réponse d'erreur conflit
     */
    public static <T> ApisResponse<T> conflict(String message) {
        return error(message, 409);
    }

    /**
     * Crée une réponse d'erreur serveur
     */
    public static <T> ApisResponse<T> internalError(String message) {
        return error(message, 500);
    }

    // =============================================================================
    // MÉTHODES UTILITAIRES
    // =============================================================================

    /**
     * Ajoute le chemin de la requête
     */
    public ApisResponse<T> withPath(String path) {
        this.path = path;
        return this;
    }

    /**
     * Ajoute le temps d'exécution
     */
    public ApisResponse<T> withExecutionTime(Long executionTime) {
        this.executionTime = executionTime;
        return this;
    }

    /**
     * Ajoute la version de l'API
     */
    public ApisResponse<T> withVersion(String version) {
        this.version = version;
        return this;
    }

    /**
     * Ajoute des informations de débogage
     */
    public ApisResponse<T> withDebug(Object debug) {
        this.debug = debug;
        return this;
    }

    /**
     * Vérifie si la réponse indique un succès
     */
    public boolean isSuccess() {
        return Boolean.TRUE.equals(success);
    }

    /**
     * Vérifie si la réponse indique une erreur
     */
    public boolean isError() {
        return !isSuccess();
    }

    /**
     * Vérifie si la réponse contient des données
     */
    public boolean hasData() {
        return data != null;
    }
}

