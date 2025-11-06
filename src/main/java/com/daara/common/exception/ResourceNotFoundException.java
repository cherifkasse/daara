package com.daara.common.exception;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception lancée lorsqu'une ressource demandée n'est pas trouvée.
 * Utilisée pour les opérations de lecture, modification ou suppression.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    private final String resourceType;
    private final String resourceId;

    /**
     * Constructeur avec message simple
     */
    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceType = null;
        this.resourceId = null;
    }

    /**
     * Constructeur avec type de ressource et identifiant
     */
    public ResourceNotFoundException(String resourceType, String resourceId) {
        super(String.format("%s avec l'identifiant '%s' introuvable", resourceType, resourceId));
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }

    /**
     * Constructeur avec type de ressource, identifiant et message personnalisé
     */
    public ResourceNotFoundException(String resourceType, String resourceId, String customMessage) {
        super(String.format("%s avec l'identifiant '%s' introuvable: %s",
                resourceType, resourceId, customMessage));
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }

    /**
     * Constructeur avec message et cause
     */
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
        this.resourceType = null;
        this.resourceId = null;
    }

    // Getters
    public String getResourceType() {
        return resourceType;
    }

    public String getResourceId() {
        return resourceId;
    }

    // =============================================================================
    // MÉTHODES FACTORY SPÉCIFIQUES AU DOMAINE DAARA
    // =============================================================================

    /**
     * Exception pour Daara non trouvé
     */
    public static ResourceNotFoundException daaraNotFound(Long daaraId) {
        return new ResourceNotFoundException("Daara", daaraId.toString());
    }

    public static ResourceNotFoundException daaraNotFound(String daaraName) {
        return new ResourceNotFoundException("Daara", daaraName, "Vérifiez le nom du Daara");
    }

    /**
     * Exception pour Oustaz non trouvé
     */
    public static ResourceNotFoundException oustazNotFound(Long oustazId) {
        return new ResourceNotFoundException("Oustaz", oustazId.toString());
    }

    public static ResourceNotFoundException oustazNotFound(String username) {
        return new ResourceNotFoundException("Oustaz", username, "Vérifiez le nom d'utilisateur");
    }

    /**
     * Exception pour Talibé non trouvé
     */
    public static ResourceNotFoundException talibeNotFound(Long talibeId) {
        return new ResourceNotFoundException("Talibé", talibeId.toString());
    }

    public static ResourceNotFoundException talibeNotFound(String username) {
        return new ResourceNotFoundException("Talibé", username, "Vérifiez le nom d'utilisateur du Talibé");
    }

    /**
     * Exception pour Sourate non trouvée
     */
    public static ResourceNotFoundException sourateNotFound(Long sourateId) {
        return new ResourceNotFoundException("Sourate", sourateId.toString());
    }

    public static ResourceNotFoundException sourateNotFound(String sourateName) {
        return new ResourceNotFoundException("Sourate", sourateName, "Vérifiez le nom de la sourate");
    }

    public static ResourceNotFoundException sourateNotFoundByOrder(Integer order) {
        return new ResourceNotFoundException("Sourate", "ordre " + order,
                "Vérifiez l'ordre de la sourate dans le Coran");
    }

    /**
     * Exception pour Verset non trouvé
     */
    public static ResourceNotFoundException versetNotFound(Long versetId) {
        return new ResourceNotFoundException("Verset", versetId.toString());
    }

    public static ResourceNotFoundException versetNotFound(String sourateNom, Integer versetNumero) {
        return new ResourceNotFoundException("Verset",
                String.format("%s:%d", sourateNom, versetNumero),
                "Vérifiez le numéro du verset dans la sourate");
    }

    /**
     * Exception pour Progression non trouvée
     */
    public static ResourceNotFoundException progressionNotFound(Long talibeId, Long sourateId) {
        return new ResourceNotFoundException("Progression",
                String.format("Talibé %d - Sourate %d", talibeId, sourateId),
                "Aucune progression enregistrée pour ce Talibé dans cette sourate");
    }

    /**
     * Exception pour Session de récitation non trouvée
     */
    public static ResourceNotFoundException sessionNotFound(Long sessionId) {
        return new ResourceNotFoundException("Session de récitation", sessionId.toString());
    }

    /**
     * Exception pour Groupe non trouvé
     */
    public static ResourceNotFoundException groupeNotFound(Long groupeId) {
        return new ResourceNotFoundException("Groupe", groupeId.toString());
    }

    public static ResourceNotFoundException groupeNotFound(String groupeName) {
        return new ResourceNotFoundException("Groupe", groupeName, "Vérifiez le nom du groupe");
    }

    /**
     * Exception pour Message non trouvé
     */
    public static ResourceNotFoundException messageNotFound(Long messageId) {
        return new ResourceNotFoundException("Message", messageId.toString());
    }

    /**
     * Exception pour Média non trouvé
     */
    public static ResourceNotFoundException mediaNotFound(Long mediaId) {
        return new ResourceNotFoundException("Média", mediaId.toString());
    }

    public static ResourceNotFoundException mediaNotFound(String fileName) {
        return new ResourceNotFoundException("Média", fileName, "Fichier introuvable dans le stockage");
    }

    /**
     * Exception pour Utilisateur non trouvé
     */
    public static ResourceNotFoundException userNotFound(Long userId) {
        return new ResourceNotFoundException("Utilisateur", userId.toString());
    }

    public static ResourceNotFoundException userNotFound(String username) {
        return new ResourceNotFoundException("Utilisateur", username, "Nom d'utilisateur inexistant");
    }

    public static ResourceNotFoundException userNotFoundByEmail(String email) {
        return new ResourceNotFoundException("Utilisateur", email, "Aucun compte associé à cette adresse email");
    }
}

