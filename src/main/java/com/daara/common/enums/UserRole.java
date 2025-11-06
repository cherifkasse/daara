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
 * Énumération des rôles d'utilisateurs dans le système Daara.
 * Définit les différents niveaux d'accès et de permissions.
 */
public enum UserRole {

    /**
     * Super administrateur - Accès complet au système
     * Peut créer des Daaras, gérer les Oustazs, voir tous les rapports
     */
    SUPER_ADMIN("Super Administrateur", "Accès complet au système", 100),

    /**
     * Oustaz - Enseignant du Daara
     * Peut gérer ses Talibés, créer des groupes, suivre les progressions
     */
    OUSTAZ("Oustaz", "Enseignant du Daara", 50),

    /**
     * Talibé - Élève du Daara
     * Peut consulter ses progressions, recevoir/envoyer des messages
     */
    TALIBE("Talibé", "Élève du Daara", 10);

    private final String libelle;
    private final String description;
    private final int niveau; // Niveau hiérarchique pour les autorisations

    UserRole(String libelle, String description, int niveau) {
        this.libelle = libelle;
        this.description = description;
        this.niveau = niveau;
    }

    @JsonValue
    public String getLibelle() {
        return libelle;
    }

    public String getDescription() {
        return description;
    }

    public int getNiveau() {
        return niveau;
    }

    /**
     * Vérifie si ce rôle a un niveau supérieur ou égal au rôle donné
     */
    public boolean hasAuthorityOver(UserRole other) {
        return this.niveau >= other.niveau;
    }

    /**
     * Vérifie si ce rôle peut gérer l'autre rôle
     */
    public boolean canManage(UserRole other) {
        return this.niveau > other.niveau;
    }

    /**
     * Retourne true si le rôle est administrateur
     */
    public boolean isAdmin() {
        return this == SUPER_ADMIN;
    }

    /**
     * Retourne true si le rôle est enseignant
     */
    public boolean isOustaz() {
        return this == OUSTAZ;
    }

    /**
     * Retourne true si le rôle est élève
     */
    public boolean isTalibe() {
        return this == TALIBE;
    }

    /**
     * Création depuis JSON/String
     */
    @JsonCreator
    public static UserRole fromString(String value) {
        if (value == null) return null;

        for (UserRole role : UserRole.values()) {
            if (role.name().equalsIgnoreCase(value) ||
                    role.libelle.equalsIgnoreCase(value)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Rôle utilisateur invalide: " + value);
    }

    /**
     * Retourne les rôles inférieurs à ce rôle
     */
    public UserRole[] getSubordinateRoles() {
        return switch (this) {
            case SUPER_ADMIN -> new UserRole[]{OUSTAZ, TALIBE};
            case OUSTAZ -> new UserRole[]{TALIBE};
            case TALIBE -> new UserRole[]{};
        };
    }

    @Override
    public String toString() {
        return libelle;
    }
}
