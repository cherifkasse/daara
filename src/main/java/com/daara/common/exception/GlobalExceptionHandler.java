package com.daara.common.exception;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import com.daara.common.dto.ErrorResponse;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;

//import java.nio.file.AccessDeniedException as NioAccessDeniedException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Gestionnaire global des exceptions pour l'application Daara.
 * Capture toutes les exceptions non gérées et les transforme en réponses HTTP appropriées.
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    private static final String TRACE_ID_HEADER = "X-Trace-ID";

    // =============================================================================
    // EXCEPTIONS PERSONNALISÉES
    // =============================================================================

    /**
     * Gestion des ressources non trouvées
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(
            ResourceNotFoundException ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("Ressource non trouvée: {} - TraceId: {}", ex.getMessage(), traceId);

        ErrorResponse errorResponse = ErrorResponse.notFound(ex.getMessage())
                .withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        if (isDevelopmentMode()) {
            errorResponse.withDebug(ex.getClass().getSimpleName(), getStackTrace(ex));
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    /**
     * Gestion des requêtes malformées
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequestException(
            BadRequestException ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("Requête malformée: {} - TraceId: {}", ex.getMessage(), traceId);

        ErrorResponse errorResponse = ErrorResponse.badRequest(ex.getMessage())
                .withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        if (isDevelopmentMode()) {
            errorResponse.withDebug(ex.getClass().getSimpleName(), getStackTrace(ex));
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    /**
     * Gestion des erreurs d'autorisation
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorizedException(
            UnauthorizedException ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("Accès non autorisé: {} - TraceId: {}", ex.getMessage(), traceId);

        ErrorResponse errorResponse = ErrorResponse.unauthorized(ex.getMessage())
                .withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    // =============================================================================
    // EXCEPTIONS DE VALIDATION
    // =============================================================================

    /**
     * Gestion des erreurs de validation des arguments de méthode
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("Erreurs de validation: {} erreurs - TraceId: {}",
                ex.getBindingResult().getErrorCount(), traceId);

        Map<String, List<String>> validationErrors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = (error instanceof FieldError) ?
                    ((FieldError) error).getField() : error.getObjectName();
            String message = error.getDefaultMessage();

            validationErrors.computeIfAbsent(fieldName, k -> new ArrayList<>()).add(message);
        });

        List<String> suggestions = generateValidationSuggestions(validationErrors);

        ErrorResponse errorResponse = ErrorResponse.validationError(
                        String.format("Validation échouée: %d erreur(s) détectée(s)",
                                ex.getBindingResult().getErrorCount()),
                        validationErrors,
                        suggestions
                ).withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        if (isDevelopmentMode()) {
            errorResponse.withDebug(ex.getClass().getSimpleName(), getStackTrace(ex));
        }

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    /**
     * Gestion des violations de contraintes
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("Violation de contraintes: {} violations - TraceId: {}",
                ex.getConstraintViolations().size(), traceId);

        Map<String, List<String>> validationErrors = new HashMap<>();

        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            String fieldName = violation.getPropertyPath().toString();
            String message = violation.getMessage();

            validationErrors.computeIfAbsent(fieldName, k -> new ArrayList<>()).add(message);
        }

        ErrorResponse errorResponse = ErrorResponse.validationError(
                        "Contraintes de validation violées",
                        validationErrors
                ).withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    // =============================================================================
    // EXCEPTIONS DE SÉCURITÉ
    // =============================================================================

    /**
     * Gestion des erreurs d'authentification
     */
    @ExceptionHandler({AuthenticationException.class, BadCredentialsException.class})
    public ResponseEntity<ErrorResponse> handleAuthenticationException(
            Exception ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("Erreur d'authentification: {} - TraceId: {}", ex.getMessage(), traceId);

        String message = "Identifiants invalides";
        List<String> suggestions = List.of(
                "Vérifiez votre nom d'utilisateur et mot de passe",
                "Assurez-vous que votre compte est actif"
        );

        if (ex instanceof DisabledException) {
            message = "Compte désactivé";
            suggestions = List.of("Contactez l'administrateur pour réactiver votre compte");
        } else if (ex instanceof LockedException) {
            message = "Compte verrouillé";
            suggestions = List.of("Attendez ou contactez l'administrateur pour déverrouiller");
        }

        ErrorResponse errorResponse = ErrorResponse.unauthorized(message)
                .withSuggestions(suggestions)
                .withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    /**
     * Gestion des erreurs d'accès refusé
     */
    @ExceptionHandler({AccessDeniedException.class})
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            Exception ex, HttpServletRequest request) throws AccessDeniedException {

        String traceId = generateTraceId();
        log.warn("Accès refusé: {} - TraceId: {}", ex.getMessage(), traceId);

        ErrorResponse errorResponse = ErrorResponse.forbidden(
                        "Vous n'avez pas les permissions nécessaires pour accéder à cette ressource"
                ).withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    // =============================================================================
    // EXCEPTIONS JWT
    // =============================================================================

    /**
     * Gestion des erreurs JWT
     */
    @ExceptionHandler({ExpiredJwtException.class, MalformedJwtException.class, SignatureException.class})
    public ResponseEntity<ErrorResponse> handleJwtException(
            Exception ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("Erreur JWT: {} - TraceId: {}", ex.getClass().getSimpleName(), traceId);

        String message;
        List<String> suggestions;

        if (ex instanceof ExpiredJwtException) {
            message = "Token d'authentification expiré";
            suggestions = List.of("Reconnectez-vous pour obtenir un nouveau token");
        } else if (ex instanceof MalformedJwtException) {
            message = "Token d'authentification invalide";
            suggestions = List.of("Vérifiez le format du token", "Reconnectez-vous");
        } else {
            message = "Token d'authentification non valide";
            suggestions = List.of("Reconnectez-vous avec des identifiants valides");
        }

        ErrorResponse errorResponse = ErrorResponse.unauthorized(message)
                .withSuggestions(suggestions)
                .withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    // =============================================================================
    // EXCEPTIONS HTTP
    // =============================================================================

    /**
     * Gestion des endpoints non trouvés
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoHandlerFound(
            NoHandlerFoundException ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("Endpoint non trouvé: {} {} - TraceId: {}",
                ex.getHttpMethod(), ex.getRequestURL(), traceId);

        ErrorResponse errorResponse = ErrorResponse.notFound(
                        String.format("Endpoint non trouvé: %s %s", ex.getHttpMethod(), ex.getRequestURL())
                ).withSuggestions(List.of("Vérifiez l'URL de la requête", "Consultez la documentation API"))
                .withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    /**
     * Gestion des méthodes HTTP non supportées
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("Méthode HTTP non supportée: {} - TraceId: {}", ex.getMethod(), traceId);

        String supportedMethods = String.join(", ", Objects.requireNonNull(ex.getSupportedMethods()));

        ErrorResponse errorResponse = ErrorResponse.error(
                        String.format("Méthode %s non supportée pour cette ressource", ex.getMethod()),
                        HttpStatus.METHOD_NOT_ALLOWED.value()
                ).withSuggestions(List.of("Méthodes supportées: " + supportedMethods))
                .withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    /**
     * Gestion des types de média non supportés
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("Type de média non supporté: {} - TraceId: {}", ex.getContentType(), traceId);

        String supportedTypes = ex.getSupportedMediaTypes().stream()
                .map(Object::toString)
                .collect(Collectors.joining(", "));

        ErrorResponse errorResponse = ErrorResponse.error(
                        "Type de contenu non supporté",
                        HttpStatus.UNSUPPORTED_MEDIA_TYPE.value()
                ).withSuggestions(List.of("Types supportés: " + supportedTypes))
                .withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    // =============================================================================
    // EXCEPTIONS DE DONNÉES
    // =============================================================================

    /**
     * Gestion des violations d'intégrité de données
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.error("Violation d'intégrité de données - TraceId: {}", traceId, ex);

        String message = "Violation d'intégrité des données";
        List<String> suggestions = List.of(
                "Vérifiez que les données ne violent pas les contraintes d'unicité",
                "Assurez-vous que les références existent"
        );

        // Analyse du message d'erreur pour des suggestions plus spécifiques
        if (ex.getMessage() != null) {
            String errorMsg = ex.getMessage().toLowerCase();
            if (errorMsg.contains("unique") || errorMsg.contains("duplicate")) {
                message = "Cette ressource existe déjà";
                suggestions = List.of("Utilisez un nom ou identifiant unique");
            } else if (errorMsg.contains("foreign key") || errorMsg.contains("constraint")) {
                message = "Référence vers une ressource inexistante";
                suggestions = List.of("Vérifiez que les ressources référencées existent");
            }
        }

        ErrorResponse errorResponse = ErrorResponse.conflict(message)
                .withSuggestions(suggestions)
                .withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        if (isDevelopmentMode()) {
            errorResponse.withDebug(ex.getClass().getSimpleName(), getStackTrace(ex));
        }

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    /**
     * Gestion des messages JSON malformés
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("Message JSON malformé - TraceId: {}", traceId);

        ErrorResponse errorResponse = ErrorResponse.badRequest(
                        "Format JSON invalide"
                ).withSuggestions(List.of(
                        "Vérifiez la syntaxe JSON",
                        "Assurez-vous que tous les guillemets sont fermés"
                )).withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    /**
     * Gestion des paramètres manquants
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(
            MissingServletRequestParameterException ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("Paramètre manquant: {} - TraceId: {}", ex.getParameterName(), traceId);

        ErrorResponse errorResponse = ErrorResponse.badRequest(
                        String.format("Paramètre requis manquant: %s", ex.getParameterName())
                ).withSuggestions(List.of(
                        String.format("Ajoutez le paramètre '%s' à votre requête", ex.getParameterName())
                )).withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    /**
     * Gestion des erreurs de type d'argument
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("Erreur de type d'argument: {} - TraceId: {}", ex.getName(), traceId);

        String expectedType = ex.getRequiredType() != null ?
                ex.getRequiredType().getSimpleName() : "unknown";

        ErrorResponse errorResponse = ErrorResponse.badRequest(
                        String.format("Type de paramètre invalide pour '%s'. Type attendu: %s",
                                ex.getName(), expectedType)
                ).withSuggestions(List.of(
                        String.format("Vérifiez que le paramètre '%s' est du bon type", ex.getName())
                )).withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    // =============================================================================
    // EXCEPTIONS DE FICHIERS
    // =============================================================================

    /**
     * Gestion des fichiers trop volumineux
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSizeExceeded(
            MaxUploadSizeExceededException ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("Fichier trop volumineux - Taille max: {} - TraceId: {}",
                ex.getMaxUploadSize(), traceId);

        String maxSize = formatFileSize(ex.getMaxUploadSize());

        ErrorResponse errorResponse = ErrorResponse.error(
                        String.format("Fichier trop volumineux. Taille maximum autorisée: %s", maxSize),
                        HttpStatus.PAYLOAD_TOO_LARGE.value()
                ).withSuggestions(List.of(
                        "Compressez votre fichier",
                        "Utilisez un format plus léger"
                )).withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    // =============================================================================
    // EXCEPTION GÉNÉRALE
    // =============================================================================

    /**
     * Gestion de toutes les autres exceptions non prévues
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.error("Erreur inattendue - TraceId: {}", traceId, ex);

        ErrorResponse errorResponse = ErrorResponse.internalError(
                        "Une erreur inattendue s'est produite"
                ).withRequestContext(request.getRequestURI(), request.getMethod())
                .withTraceId(traceId);

        if (isDevelopmentMode()) {
            errorResponse.withDebug(ex.getClass().getSimpleName(), getStackTrace(ex));
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .header(TRACE_ID_HEADER, traceId)
                .body(errorResponse);
    }

    // =============================================================================
    // MÉTHODES UTILITAIRES
    // =============================================================================

    /**
     * Génère un identifiant unique pour tracer les erreurs
     */
    private String generateTraceId() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Vérifie si nous sommes en mode développement
     */
    private boolean isDevelopmentMode() {
        return "dev".equals(activeProfile) || "development".equals(activeProfile);
    }

    /**
     * Extrait la stack trace d'une exception
     */
    private String getStackTrace(Exception ex) {
        if (!isDevelopmentMode()) return null;

        java.io.StringWriter sw = new java.io.StringWriter();
        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
        ex.printStackTrace(pw);
        return sw.toString();
    }

    /**
     * Génère des suggestions basées sur les erreurs de validation
     */
    private List<String> generateValidationSuggestions(Map<String, List<String>> validationErrors) {
        List<String> suggestions = new ArrayList<>();

        if (validationErrors.containsKey("email")) {
            suggestions.add("Vérifiez le format de l'adresse email");
        }
        if (validationErrors.containsKey("telephone")) {
            suggestions.add("Le numéro de téléphone doit être au format sénégalais");
        }
        if (validationErrors.containsKey("age")) {
            suggestions.add("L'âge doit être compris entre 5 et 50 ans pour un Talibé");
        }
        if (validationErrors.containsKey("nom") || validationErrors.containsKey("prenom")) {
            suggestions.add("Les noms doivent contenir uniquement des lettres");
        }

        if (suggestions.isEmpty()) {
            suggestions.add("Vérifiez que tous les champs requis sont remplis correctement");
        }

        return suggestions;
    }

    /**
     * Formate une taille de fichier en unités lisibles
     */
    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return (bytes / 1024) + " KB";
        if (bytes < 1024 * 1024 * 1024) return (bytes / (1024 * 1024)) + " MB";
        return (bytes / (1024 * 1024 * 1024)) + " GB";
    }
}
