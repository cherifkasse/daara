package com.daara.common.enums;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 11/09/2025, jeudi
 */
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Énumération des statuts des utilisateurs dans le système.
 * Détermine l'état actuel d'un compte utilisateur.
 */
public enum UserStatus {

    /**
     * Utilisateur actif - Peut se connecter et utiliser le système
     */
    ACTIF("Actif", "Utilisateur actif et opérationnel", true, "success"),

    /**
     * Utilisateur inactif - Compte temporairement désactivé
     */
    INACTIF("Inactif", "Compte temporairement désactivé", false, "warning"),

    /**
     * Utilisateur suspendu - Compte bloqué par l'administration
     */
    SUSPENDU("Suspendu", "Compte suspendu par l'administration", false, "danger"),

    /**
     * Utilisateur en attente - Nouveau compte en attente d'approbation
     */
    EN_ATTENTE("En attente", "Compte en attente d'approbation", false, "info"),

    /**
     * Utilisateur archivé - Ancien compte conservé pour l'historique
     */
    ARCHIVE("Archivé", "Compte archivé", false, "secondary");


    private final String libelle;
    private final String description;
    private final boolean actif;
    private final String cssClass; // Pour l'affichage UI

    UserStatus(String libelle, String description, boolean actif, String cssClass) {
        this.libelle = libelle;
        this.description = description;
        this.actif = actif;
        this.cssClass = cssClass;
    }

    @JsonValue
    public String getLibelle() {
        return libelle;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActif() {
        return actif;
    }

    public String getCssClass() {
        return cssClass;
    }

    /**
     * Vérifie si l'utilisateur peut se connecter
     */
    public boolean canLogin() {
        return this == ACTIF;
    }

    /**
     * Vérifie si le statut permet les opérations de lecture
     */
    public boolean canRead() {
        return this == ACTIF || this == INACTIF;
    }

    /**
     * Vérifie si le statut permet les opérations d'écriture
     */
    public boolean canWrite() {
        return this == ACTIF;
    }

    /**
     * Vérifie si le compte est bloqué
     */
    public boolean isBlocked() {
        return this == SUSPENDU || this == ARCHIVE;
    }

    /**
     * Vérifie si le compte nécessite une action administrateur
     */
    public boolean needsAdminAction() {
        return this == EN_ATTENTE || this == SUSPENDU;
    }

    /**
     * Création depuis JSON/String
     */
    @JsonCreator
    public static UserStatus fromString(String value) {
        if (value == null) return null;

        for (UserStatus status : UserStatus.values()) {
            if (status.name().equalsIgnoreCase(value) ||
                    status.libelle.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Statut utilisateur invalide: " + value);
    }

    /**
     * Retourne les statuts autorisés pour une transition depuis ce statut
     */
    public UserStatus[] getAllowedTransitions() {
        return switch (this) {
            case ACTIF -> new UserStatus[]{INACTIF, SUSPENDU, ARCHIVE};
            case INACTIF -> new UserStatus[]{ACTIF, SUSPENDU, ARCHIVE};
            case SUSPENDU -> new UserStatus[]{ACTIF, INACTIF, ARCHIVE};
            case EN_ATTENTE -> new UserStatus[]{ACTIF, SUSPENDU};
            case ARCHIVE -> new UserStatus[]{}; // Pas de retour depuis archivé
        };
    }

    /**
     * Vérifie si une transition vers le nouveau statut est autorisée
     */
    public boolean canTransitionTo(UserStatus newStatus) {
        UserStatus[] allowed = getAllowedTransitions();
        for (UserStatus status : allowed) {
            if (status == newStatus) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
