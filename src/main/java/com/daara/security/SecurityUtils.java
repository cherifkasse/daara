package com.daara.security;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import com.daara.common.entity.Daara;
import com.daara.common.entity.Oustaz;
import com.daara.common.entity.Talibe;
import com.daara.common.entity.User;
import com.daara.common.enums.UserRole;
import com.daara.common.exception.UnauthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Optional;

/**
 * Utilitaires de sécurité pour l'application Daara.
 * Fournit des méthodes pour vérifier les autorisations et accéder au contexte de sécurité.
 */
@Slf4j
@Component
public class SecurityUtils {

    /**
     * Obtient l'utilisateur actuellement authentifié
     */
    public static Optional<User> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() ||
                authentication.getPrincipal().equals("anonymousUser")) {
            return Optional.empty();
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof User user) {
            return Optional.of(user);
        }

        return Optional.empty();
    }

    /**
     * Obtient l'utilisateur actuellement authentifié ou lance une exception
     */
    public static User getCurrentUserOrThrow() {
        return getCurrentUser()
                .orElseThrow(() -> UnauthorizedException.authenticationRequired());
    }

    /**
     * Obtient le nom d'utilisateur actuellement authentifié
     */
    public static Optional<String> getCurrentUsername() {
        return getCurrentUser().map(User::getUsername);
    }

    /**
     * Obtient l'ID de l'utilisateur actuellement authentifié
     */
    public static Optional<Long> getCurrentUserId() {
        return getCurrentUser().map(User::getId);
    }

    /**
     * Obtient le rôle de l'utilisateur actuellement authentifié
     */
    public static Optional<UserRole> getCurrentUserRole() {
        return getCurrentUser().map(User::getRole);
    }

    /**
     * Vérifie si l'utilisateur actuel est un Super Admin
     */
    public static boolean isSuperAdmin() {
        return getCurrentUserRole()
                .map(role -> role == UserRole.SUPER_ADMIN)
                .orElse(false);
    }

    /**
     * Vérifie si l'utilisateur actuel est un Oustaz
     */
    public static boolean isOustaz() {
        return getCurrentUserRole()
                .map(role -> role == UserRole.OUSTAZ)
                .orElse(false);
    }

    /**
     * Vérifie si l'utilisateur actuel est un Talibé
     */
    public static boolean isTalibe() {
        return getCurrentUserRole()
                .map(role -> role == UserRole.TALIBE)
                .orElse(false);
    }

    /**
     * Vérifie si l'utilisateur actuel a un rôle spécifique
     */
    public static boolean hasRole(UserRole role) {
        return getCurrentUserRole()
                .map(currentRole -> currentRole == role)
                .orElse(false);
    }

    /**
     * Vérifie si l'utilisateur actuel a au moins un des rôles spécifiés
     */
    public static boolean hasAnyRole(UserRole... roles) {
        UserRole currentRole = getCurrentUserRole().orElse(null);
        if (currentRole == null) return false;

        for (UserRole role : roles) {
            if (currentRole == role) return true;
        }
        return false;
    }

    /**
     * Vérifie si l'utilisateur actuel a une autorité supérieure ou égale
     */
    public static boolean hasAuthorityOver(UserRole role) {
        return getCurrentUserRole()
                .map(currentRole -> currentRole.hasAuthorityOver(role))
                .orElse(false);
    }

    /**
     * Vérifie si l'utilisateur actuel peut gérer un autre rôle
     */
    public static boolean canManage(UserRole role) {
        return getCurrentUserRole()
                .map(currentRole -> currentRole.canManage(role))
                .orElse(false);
    }

    // =============================================================================
    // VÉRIFICATIONS SPÉCIFIQUES AU DOMAINE DAARA
    // =============================================================================

    /**
     * Obtient le Daara de l'utilisateur actuel (pour Oustaz et Talibé)
     */
    public static Optional<Long> getCurrentUserDaaraId() {
        return getCurrentUser().map(user -> {
            if (user instanceof Oustaz oustaz) {
                return oustaz.getDaara() != null ? oustaz.getDaara().getId() : null;
            } else if (user instanceof Talibe talibe) {
                return talibe.getOustaz() != null && talibe.getOustaz().getDaara() != null ?
                        talibe.getOustaz().getDaara().getId() : null;
            }
            return null;
        });
    }

    /**
     * Vérifie si l'utilisateur actuel appartient au même Daara
     */
    public static boolean belongsToSameDaara(Long daaraId) {
        if (isSuperAdmin()) return true; // Super admin a accès à tous les Daaras

        return getCurrentUserDaaraId()
                .map(currentDaaraId -> currentDaaraId.equals(daaraId))
                .orElse(false);
    }

    /**
     * Vérifie si l'utilisateur actuel peut accéder à un Daara
     */
    public static boolean canAccessDaara(Daara daara) {
        if (daara == null) return false;
        return belongsToSameDaara(daara.getId());
    }

    /**
     * Vérifie si l'utilisateur actuel peut accéder aux données d'un Talibé
     */
    public static boolean canAccessTalibe(Talibe talibe) {
        if (talibe == null) return false;

        User currentUser = getCurrentUserOrThrow();

        // Super admin peut tout voir
        if (currentUser.getRole() == UserRole.SUPER_ADMIN) {
            return true;
        }

        // Le Talibé peut voir ses propres données
        if (currentUser.getId().equals(talibe.getId())) {
            return true;
        }

        // L'Oustaz peut voir les données de ses Talibés
        if (currentUser instanceof Oustaz oustaz) {
            return talibe.getOustaz() != null && oustaz.getId().equals(talibe.getOustaz().getId());
        }

        return false;
    }

    /**
     * Vérifie si l'utilisateur actuel peut modifier les données d'un Talibé
     */
    public static boolean canModifyTalibe(Talibe talibe) {
        if (talibe == null) return false;

        User currentUser = getCurrentUserOrThrow();

        // Super admin peut tout modifier
        if (currentUser.getRole() == UserRole.SUPER_ADMIN) {
            return true;
        }

        // L'Oustaz peut modifier les données de ses Talibés
        if (currentUser instanceof Oustaz oustaz) {
            return talibe.getOustaz() != null && oustaz.getId().equals(talibe.getOustaz().getId());
        }

        return false;
    }

    /**
     * Vérifie si l'utilisateur actuel peut évaluer une session de récitation
     */
    public static boolean canEvaluateSession(Talibe talibe) {
        return isOustaz() && canAccessTalibe(talibe);
    }

    /**
     * Vérifie si l'utilisateur actuel peut envoyer un message à un destinataire
     */
    public static boolean canSendMessageTo(User recipient) {
        if (recipient == null) return false;

        User currentUser = getCurrentUserOrThrow();

        // Super admin peut envoyer à tous
        if (currentUser.getRole() == UserRole.SUPER_ADMIN) {
            return true;
        }

        // Oustaz peut envoyer à ses Talibés et autres Oustazs du même Daara
        if (currentUser instanceof Oustaz currentOustaz) {
            if (recipient instanceof Talibe talibe) {
                return canAccessTalibe(talibe);
            } else if (recipient instanceof Oustaz recipientOustaz) {
                return belongsToSameDaara(recipientOustaz.getDaara().getId());
            }
        }

        // Talibé peut envoyer à son Oustaz et autres Talibés du même groupe
        if (currentUser instanceof Talibe currentTalibe) {
            if (recipient instanceof Oustaz oustaz) {
                return currentTalibe.getOustaz() != null &&
                        currentTalibe.getOustaz().getId().equals(oustaz.getId());
            } else if (recipient instanceof Talibe otherTalibe) {
                return currentTalibe.getOustaz() != null &&
                        otherTalibe.getOustaz() != null &&
                        currentTalibe.getOustaz().getId().equals(otherTalibe.getOustaz().getId());
            }
        }

        return false;
    }

    // =============================================================================
    // MÉTHODES DE VALIDATION AVEC EXCEPTIONS
    // =============================================================================

    /**
     * Vérifie l'accès à un Daara ou lance une exception
     */
    public static void validateDaaraAccess(Daara daara) {
        if (!canAccessDaara(daara)) {
            throw UnauthorizedException.daaraAccessDenied(daara.getNom());
        }
    }

    /**
     * Vérifie l'accès à un Talibé ou lance une exception
     */
    public static void validateTalibeAccess(Talibe talibe) {
        if (!canAccessTalibe(talibe)) {
            throw UnauthorizedException.talibeAccessDenied();
        }
    }

    /**
     * Vérifie la permission de modification d'un Talibé ou lance une exception
     */
    public static void validateTalibeModification(Talibe talibe) {
        if (!canModifyTalibe(talibe)) {
            throw UnauthorizedException.progressionModificationDenied();
        }
    }

    /**
     * Vérifie la permission d'évaluation de session ou lance une exception
     */
    public static void validateSessionEvaluation(Talibe talibe) {
        if (!canEvaluateSession(talibe)) {
            throw UnauthorizedException.sessionEvaluationDenied();
        }
    }

    /**
     * Vérifie la permission d'envoi de message ou lance une exception
     */
    public static void validateMessagePermission(User recipient) {
        if (!canSendMessageTo(recipient)) {
            throw UnauthorizedException.messagingDenied(recipient.getRole().getLibelle());
        }
    }

    /**
     * Vérifie qu'un rôle minimum est requis ou lance une exception
     */
    public static void requireRole(UserRole requiredRole) {
        if (!hasRole(requiredRole)) {
            throw UnauthorizedException.insufficientPermissions(requiredRole.getLibelle());
        }
    }

    /**
     * Vérifie qu'au moins un des rôles est requis ou lance une exception
     */
    public static void requireAnyRole(UserRole... requiredRoles) {
        if (!hasAnyRole(requiredRoles)) {
            String roles = String.join(" ou ",
                    java.util.Arrays.stream(requiredRoles)
                            .map(UserRole::getLibelle)
                            .toArray(String[]::new));
            throw UnauthorizedException.insufficientPermissions(roles);
        }
    }

    // =============================================================================
    // MÉTHODES UTILITAIRES
    // =============================================================================

    /**
     * Vérifie si l'utilisateur est connecté
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null &&
                authentication.isAuthenticated() &&
                !authentication.getPrincipal().equals("anonymousUser");
    }

    /**
     * Obtient les autorités de l'utilisateur actuel
     */
    public static Collection<? extends GrantedAuthority> getCurrentUserAuthorities() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            return authentication.getAuthorities();
        }
        return java.util.Collections.emptyList();
    }

    /**
     * Vérifie si l'utilisateur actuel a une autorité spécifique
     */
    public static boolean hasAuthority(String authority) {
        return getCurrentUserAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(authority));
    }

    /**
     * Log des informations de sécurité pour debugging
     */
    public static void logSecurityContext() {
        if (log.isDebugEnabled()) {
            getCurrentUser().ifPresentOrElse(
                    user -> log.debug("Contexte sécurité - Utilisateur: {} (ID: {}, Rôle: {})",
                            user.getUsername(), user.getId(), user.getRole()),
                    () -> log.debug("Contexte sécurité - Aucun utilisateur authentifié")
            );
        }
    }

    /**
     * Nettoie le contexte de sécurité
     */
    public static void clearSecurityContext() {
        SecurityContextHolder.clearContext();
        log.debug("Contexte de sécurité nettoyé");
    }
}
