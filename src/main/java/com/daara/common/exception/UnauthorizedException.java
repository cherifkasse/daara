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
 * Exception lancée lorsqu'un utilisateur tente d'accéder à une ressource
 * sans être authentifié ou avec des permissions insuffisantes.
 */
@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class UnauthorizedException extends RuntimeException {

    private String action;
    private String resource;
    private final String requiredRole;
    private String path;
    private String method;

    /**
     * Constructeur avec message simple
     */
    public UnauthorizedException(String message) {
        super(message);
        this.action = null;
        this.resource = null;
        this.requiredRole = null;
    }

    /**
     * Constructeur avec action et ressource
     */
    public UnauthorizedException(String action, String resource) {
        super(String.format("Non autorisé à %s la ressource '%s'", action, resource));
        this.action = action;
        this.resource = resource;
        this.requiredRole = null;
    }

    /**
     * Constructeur avec action, ressource et rôle requis
     */
    public UnauthorizedException(String action, String resource, String requiredRole) {
        super(String.format("Non autorisé à %s la ressource '%s'. Rôle requis: %s",
                action, resource, requiredRole));
        this.action = action;
        this.resource = resource;
        this.requiredRole = requiredRole;
    }

    /**
     * Constructeur avec message et cause
     */
    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
        this.action = null;
        this.resource = null;
        this.requiredRole = null;
    }

    public UnauthorizedException(String message, String path, String method, String requiredRole) {
        super(message);
        this.path = path;
        this.method = method;
        this.requiredRole = requiredRole;
    }



    // Getters
    public String getAction() {
        return action;
    }

    public String getResource() {
        return resource;
    }

    public String getRequiredRole() {
        return requiredRole;
    }

    // =============================================================================
    // MÉTHODES FACTORY GÉNÉRALES
    // =============================================================================

    /**
     * Erreur d'authentification requise
     */
    public static UnauthorizedException authenticationRequired() {
        return new UnauthorizedException("Authentification requise pour accéder à cette ressource");
    }

    /**
     * Erreur de token invalide
     */
    public static UnauthorizedException invalidToken() {
        return new UnauthorizedException("Token d'authentification invalide ou expiré");
    }

    /**
     * Erreur de permissions insuffisantes
     */
    public static UnauthorizedException insufficientPermissions(String requiredRole) {
        return new UnauthorizedException(
                String.format("Permissions insuffisantes. Rôle requis: %s", requiredRole),
                null, null, requiredRole
        );
    }

    /**
     * Erreur d'accès à la ressource d'un autre utilisateur
     */
    public static UnauthorizedException accessDenied(String resource) {
        return new UnauthorizedException("accéder à", resource);
    }

    // =============================================================================
    // ERREURS SPÉCIFIQUES AU DOMAINE DAARA
    // =============================================================================

    /**
     * Erreur d'accès Daara - seuls les membres peuvent accéder
     */
    public static UnauthorizedException daaraAccessDenied(String daaraName) {
        return new UnauthorizedException(
                String.format("Accès refusé au Daara '%s'. Seuls les membres de ce Daara peuvent y accéder", daaraName)
        );
    }

    /**
     * Erreur d'accès Oustaz - seul l'Oustaz assigné peut accéder
     */
    public static UnauthorizedException oustazAccessDenied(String talibeNames) {
        return new UnauthorizedException(
                String.format("Seul l'Oustaz assigné peut accéder aux données de %s", talibeNames)
        );
    }

    /**
     * Erreur d'accès Talibé - seul le Talibé lui-même peut accéder
     */
    public static UnauthorizedException talibeAccessDenied() {
        return new UnauthorizedException("Seul le Talibé peut accéder à ses propres données");
    }

    /**
     * Erreur de modification de progression - seul l'Oustaz peut modifier
     */
    public static UnauthorizedException progressionModificationDenied() {
        return new UnauthorizedException(
                "modifier", "progression", "OUSTAZ"
        );
    }

    /**
     * Erreur d'évaluation de session - seul l'Oustaz assigné peut évaluer
     */
    public static UnauthorizedException sessionEvaluationDenied() {
        return new UnauthorizedException(
                "Seul l'Oustaz assigné au Talibé peut évaluer ses sessions de récitation"
        );
    }

    /**
     * Erreur de création de Daara - seul le Super Admin peut créer
     */
    public static UnauthorizedException daaraCreationDenied() {
        return new UnauthorizedException(
                "créer", "Daara", "SUPER_ADMIN"
        );
    }

    /**
     * Erreur de gestion des Oustazs - seul le Super Admin peut gérer
     */
    public static UnauthorizedException oustazManagementDenied() {
        return new UnauthorizedException(
                "gérer", "comptes Oustaz", "SUPER_ADMIN"
        );
    }

    /**
     * Erreur d'accès aux rapports - rôles administratifs requis
     */
    public static UnauthorizedException reportingAccessDenied() {
        return new UnauthorizedException(
                "consulter", "rapports", "SUPER_ADMIN ou OUSTAZ"
        );
    }

    /**
     * Erreur d'envoi de message - permissions de messagerie requises
     */
    public static UnauthorizedException messagingDenied(String recipientType) {
        return new UnauthorizedException(
                String.format("Non autorisé à envoyer des messages à %s", recipientType)
        );
    }

    /**
     * Erreur d'accès aux médias - seul le propriétaire peut accéder
     */
    public static UnauthorizedException mediaAccessDenied(String fileName) {
        return new UnauthorizedException(
                String.format("Accès refusé au fichier '%s'. Seul le propriétaire peut y accéder", fileName)
        );
    }

    /**
     * Erreur de suppression de contenu - seul le créateur peut supprimer
     */
    public static UnauthorizedException deletionDenied(String resourceType) {
        return new UnauthorizedException(
                String.format("Seul le créateur peut supprimer %s", resourceType)
        );
    }

    /**
     * Erreur de modification de profil - seul l'utilisateur peut modifier son profil
     */
    public static UnauthorizedException profileModificationDenied() {
        return new UnauthorizedException(
                "Vous ne pouvez modifier que votre propre profil"
        );
    }

    /**
     * Erreur d'assignation de Talibé - seul l'Oustaz du même Daara peut assigner
     */
    public static UnauthorizedException talibeAssignmentDenied() {
        return new UnauthorizedException(
                "Vous ne pouvez assigner que des Talibés de votre propre Daara"
        );
    }

    /**
     * Erreur de création de groupe - seuls les Oustazs peuvent créer des groupes
     */
    public static UnauthorizedException groupCreationDenied() {
        return new UnauthorizedException(
                "créer", "groupe", "OUSTAZ"
        );
    }

    /**
     * Erreur d'accès au journal d'activité - seuls les administrateurs peuvent consulter
     */
    public static UnauthorizedException auditLogAccessDenied() {
        return new UnauthorizedException(
                "consulter", "journal d'activité", "SUPER_ADMIN"
        );
    }
}
