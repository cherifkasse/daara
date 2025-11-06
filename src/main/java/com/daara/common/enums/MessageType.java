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
 * Énumération des types de messages dans le système de messagerie.
 * Détermine le format et le traitement du contenu des messages.
 */
public enum MessageType {

    /**
     * Message texte simple
     */
    TEXTE("Texte", "Message texte simple", "fas fa-comment", false, false),

    /**
     * Message audio - récitation, feedback oral
     */
    AUDIO("Audio", "Enregistrement vocal ou récitation", "fas fa-microphone", true, false),

    /**
     * Message vidéo - cours, démonstrations
     */
    VIDEO("Vidéo", "Contenu vidéo éducatif", "fas fa-video", true, false),

    /**
     * Fichier joint - documents, PDFs
     */
    FICHIER("Fichier", "Document ou fichier joint", "fas fa-paperclip", true, false),

    /**
     * Image - photos, schémas
     */
    IMAGE("Image", "Photo ou illustration", "fas fa-image", true, false),

    /**
     * Lien web - ressources externes
     */
    LIEN("Lien", "Lien vers ressource externe", "fas fa-link", false, false),

    /**
     * Annonce importante - diffusion large
     */
    ANNONCE("Annonce", "Annonce importante", "fas fa-bullhorn", false, true),

    /**
     * Devoir/Assignment - tâche à effectuer
     */
    DEVOIR("Devoir", "Assignation de tâche", "fas fa-tasks", false, true),

    /**
     * Rappel - notification de suivi
     */
    RAPPEL("Rappel", "Rappel ou notification", "fas fa-bell", false, true),

    /**
     * Feedback - évaluation de récitation
     */
    FEEDBACK("Feedback", "Retour sur récitation", "fas fa-star", false, true);

    private final String libelle;
    private final String description;
    private final String icone; // Classe CSS pour l'icône
    private final boolean needsMedia; // Nécessite un fichier média
    private final boolean isPriority; // Message prioritaire

    MessageType(String libelle, String description, String icone,
                boolean needsMedia, boolean isPriority) {
        this.libelle = libelle;
        this.description = description;
        this.icone = icone;
        this.needsMedia = needsMedia;
        this.isPriority = isPriority;
    }

    @JsonValue
    public String getLibelle() {
        return libelle;
    }

    public String getDescription() {
        return description;
    }

    public String getIcone() {
        return icone;
    }

    public boolean needsMedia() {
        return needsMedia;
    }

    public boolean isPriority() {
        return isPriority;
    }

    /**
     * Vérifie si le type nécessite un contenu texte
     */
    public boolean needsTextContent() {
        return this == TEXTE || this == ANNONCE || this == DEVOIR ||
                this == RAPPEL || this == LIEN;
    }

    /**
     * Vérifie si le type est un média
     */
    public boolean isMedia() {
        return this == AUDIO || this == VIDEO || this == IMAGE || this == FICHIER;
    }

    /**
     * Vérifie si le type nécessite une action du destinataire
     */
    public boolean requiresAction() {
        return this == DEVOIR || this == RAPPEL;
    }

    /**
     * Vérifie si le type est diffusable en masse
     */
    public boolean isBroadcastable() {
        return this == ANNONCE || this == RAPPEL || this == LIEN;
    }

    /**
     * Retourne la couleur associée au type de message
     */
    public String getColor() {
        return switch (this) {
            case TEXTE -> "#6c757d";
            case AUDIO -> "#28a745";
            case VIDEO -> "#007bff";
            case FICHIER -> "#6f42c1";
            case IMAGE -> "#fd7e14";
            case LIEN -> "#20c997";
            case ANNONCE -> "#dc3545";
            case DEVOIR -> "#ffc107";
            case RAPPEL -> "#17a2b8";
            case FEEDBACK -> "#e83e8c";
        };
    }

    /**
     * Création depuis JSON/String
     */
    @JsonCreator
    public static MessageType fromString(String value) {
        if (value == null) return null;

        for (MessageType type : MessageType.values()) {
            if (type.name().equalsIgnoreCase(value) ||
                    type.libelle.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Type de message invalide: " + value);
    }

    /**
     * Retourne les types autorisés pour un rôle donné
     */
    public static MessageType[] getTypesForRole(UserRole role) {
        return switch (role) {
            case SUPER_ADMIN -> MessageType.values(); // Tous les types
            case OUSTAZ -> new MessageType[]{
                    TEXTE, AUDIO, VIDEO, FICHIER, IMAGE, LIEN,
                    ANNONCE, DEVOIR, RAPPEL, FEEDBACK
            };
            case TALIBE -> new MessageType[]{
                    TEXTE, AUDIO, IMAGE // Types limités pour les Talibés
            };
        };
    }

    /**
     * Vérifie si ce type est autorisé pour un rôle
     */
    public boolean isAllowedForRole(UserRole role) {
        MessageType[] allowedTypes = getTypesForRole(role);
        for (MessageType type : allowedTypes) {
            if (type == this) {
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

