package com.daara.security;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import com.daara.common.entity.User;
import com.daara.common.enums.UserStatus;
import com.daara.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Service personnalisé de chargement des détails utilisateur pour Spring Security.
 * Charge les utilisateurs depuis la base de données et gère la sécurité des comptes.
 */
@Slf4j
@Service("userDetailsService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Charge un utilisateur par son nom d'utilisateur (username ou email)
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Tentative de chargement de l'utilisateur: {}", username);

        try {
            User user = findUserByUsernameOrEmail(username);

            if (user == null) {
                log.warn("Utilisateur non trouvé: {}", username);
                throw new UsernameNotFoundException("Utilisateur non trouvé: " + username);
            }

            log.debug("Utilisateur trouvé: {} (ID: {}, Role: {}, Statut: {})",
                    user.getUsername(), user.getId(), user.getRole(), user.getStatut());

            // Vérifications de sécurité supplémentaires
            validateUserAccount(user);

            // Mettre à jour la dernière connexion si nécessaire
            updateLastLoginIfNeeded(user);

            return user;

        } catch (Exception e) {
            log.error("Erreur lors du chargement de l'utilisateur: {}", username, e);
            throw new UsernameNotFoundException("Erreur lors du chargement de l'utilisateur", e);
        }
    }

    /**
     * Trouve un utilisateur par son nom d'utilisateur ou email
     */
    private User findUserByUsernameOrEmail(String identifier) {
        try {
            // Recherche par nom d'utilisateur d'abord
            return entityManager.createQuery(
                            "SELECT u FROM User u " +
                                    "WHERE u.username = :identifier " +
                                    "AND u.enabled = true", User.class)
                    .setParameter("identifier", identifier)
                    .getSingleResult();
        } catch (NoResultException e) {
            try {
                // Recherche par email si pas trouvé par username
                return entityManager.createQuery(
                                "SELECT u FROM User u " +
                                        "WHERE u.email = :identifier " +
                                        "AND u.enabled = true", User.class)
                        .setParameter("identifier", identifier)
                        .getSingleResult();
            } catch (NoResultException ex) {
                return null;
            }
        }
    }

    /**
     * Valide le compte utilisateur (statut, verrouillage, etc.)
     */
    private void validateUserAccount(User user) {
        // Vérifier si le compte est actif
        if (user.getStatut() != UserStatus.ACTIF) {
            String message = switch (user.getStatut()) {
                case INACTIF -> "Compte inactif";
                case SUSPENDU -> "Compte suspendu";
                case EN_ATTENTE -> "Compte en attente d'approbation";
                case ARCHIVE -> "Compte archivé";
                default -> throw new IllegalStateException("Unexpected value: " + user.getStatut());
            };

            log.warn("Tentative de connexion sur un compte {}: {}", user.getStatut(), user.getUsername());
            throw new UsernameNotFoundException(message);
        }

        // Vérifier si le compte est verrouillé temporairement
        if (user.getLockedUntil() != null && LocalDateTime.now().isBefore(user.getLockedUntil())) {
            long minutesRemaining = Duration.between(LocalDateTime.now(), user.getLockedUntil()).toMinutes();
            log.warn("Tentative de connexion sur un compte verrouillé: {} (déverrouillage dans {} minutes)",
                    user.getUsername(), minutesRemaining);
            throw new UsernameNotFoundException(
                    String.format("Compte temporairement verrouillé. Réessayez dans %d minutes.", minutesRemaining));
        }
    }

    /**
     * Met à jour la date de dernière connexion si nécessaire
     */
    @Transactional
    public void updateLastLoginIfNeeded(User user) {
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime lastLogin = user.getLastLogin();

            // Mettre à jour seulement si plus d'une heure s'est écoulée
            if (lastLogin == null || Duration.between(lastLogin, now).toHours() >= 1) {
                entityManager.createQuery(
                                "UPDATE User u SET u.lastLogin = :now WHERE u.id = :userId")
                        .setParameter("now", now)
                        .setParameter("userId", user.getId())
                        .executeUpdate();

                log.debug("Dernière connexion mise à jour pour l'utilisateur: {}", user.getUsername());
            }
        } catch (Exception e) {
            log.warn("Erreur lors de la mise à jour de la dernière connexion pour {}: {}",
                    user.getUsername(), e.getMessage());
            // Ne pas faire échouer l'authentification pour cette erreur non critique
        }
    }

    /**
     * Charge un utilisateur par son ID
     */
    public UserDetails loadUserById(Long userId) {
        log.debug("Chargement de l'utilisateur par ID: {}", userId);

        try {
            User user = entityManager.createQuery(
                            "SELECT u FROM User u WHERE u.id = :userId AND u.enabled = true", User.class)
                    .setParameter("userId", userId)
                    .getSingleResult();

            validateUserAccount(user);
            return user;

        } catch (NoResultException e) {
            log.warn("Utilisateur non trouvé avec l'ID: {}", userId);
            throw new UsernameNotFoundException("Utilisateur non trouvé avec l'ID: " + userId);
        }
    }

    /**
     * Vérifie si un nom d'utilisateur existe
     */
    public boolean existsByUsername(String username) {
        try {
            Long count = entityManager.createQuery(
                            "SELECT COUNT(u) FROM User u WHERE u.username = :username", Long.class)
                    .setParameter("username", username)
                    .getSingleResult();
            return count > 0;
        } catch (Exception e) {
            log.error("Erreur lors de la vérification d'existence du username: {}", username, e);
            return false;
        }
    }

    /**
     * Vérifie si un email existe
     */
    public boolean existsByEmail(String email) {
        try {
            Long count = entityManager.createQuery(
                            "SELECT COUNT(u) FROM User u WHERE u.email = :email", Long.class)
                    .setParameter("email", email)
                    .getSingleResult();
            return count > 0;
        } catch (Exception e) {
            log.error("Erreur lors de la vérification d'existence de l'email: {}", email, e);
            return false;
        }
    }

    /**
     * Incrémente le nombre de tentatives de connexion échouées
     */
    @Transactional
    public void incrementFailedAttempts(String username) {
        try {
            User user = findUserByUsernameOrEmail(username);
            if (user != null) {
                user.incrementFailedLoginAttempts();

                // Verrouiller le compte après 5 tentatives
                if (user.getFailedLoginAttempts() >= 5) {
                    user.lockAccount(15); // 15 minutes
                    log.warn("Compte verrouillé pour 15 minutes après 5 tentatives échouées: {}", username);
                }

                entityManager.merge(user);
                log.debug("Tentatives échouées incrémentées pour {}: {}",
                        username, user.getFailedLoginAttempts());
            }
        } catch (Exception e) {
            log.error("Erreur lors de l'incrémentation des tentatives échouées pour: {}", username, e);
        }
    }

    /**
     * Réinitialise les tentatives de connexion échouées
     */
    @Transactional
    public void resetFailedAttempts(String username) {
        try {
            User user = findUserByUsernameOrEmail(username);
            if (user != null && user.getFailedLoginAttempts() > 0) {
                user.resetFailedLoginAttempts();
                entityManager.merge(user);
                log.debug("Tentatives échouées réinitialisées pour: {}", username);
            }
        } catch (Exception e) {
            log.error("Erreur lors de la réinitialisation des tentatives échouées pour: {}", username, e);
        }
    }

    /**
     * Active ou désactive un utilisateur
     */
    @Transactional
    public void setUserEnabled(Long userId, boolean enabled) {
        try {
            int updated = entityManager.createQuery(
                            "UPDATE User u SET u.enabled = :enabled WHERE u.id = :userId")
                    .setParameter("enabled", enabled)
                    .setParameter("userId", userId)
                    .executeUpdate();

            if (updated > 0) {
                log.info("Utilisateur {} {}: ID {}",
                        enabled ? "activé" : "désactivé",
                        enabled ? "enabled" : "disabled",
                        userId);
            } else {
                throw new ResourceNotFoundException("User", userId.toString());
            }
        } catch (Exception e) {
            log.error("Erreur lors de la modification du statut enabled pour l'utilisateur ID: {}", userId, e);
            throw e;
        }
    }

    /**
     * Change le statut d'un utilisateur
     */
    @Transactional
    public void changeUserStatus(Long userId, UserStatus newStatus) {
        try {
            int updated = entityManager.createQuery(
                            "UPDATE User u SET u.statut = :status WHERE u.id = :userId")
                    .setParameter("status", newStatus)
                    .setParameter("userId", userId)
                    .executeUpdate();

            if (updated > 0) {
                log.info("Statut utilisateur modifié pour ID {}: {}", userId, newStatus);
            } else {
                throw new ResourceNotFoundException("User", userId.toString());
            }
        } catch (Exception e) {
            log.error("Erreur lors de la modification du statut pour l'utilisateur ID: {}", userId, e);
            throw e;
        }
    }
}

