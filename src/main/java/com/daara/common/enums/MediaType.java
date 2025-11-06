package com.daara.common.enums;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 11/09/2025, jeudi
 */
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.List;

/**
 * Énumération des types de médias supportés par le système.
 * Définit les catégories de fichiers et leurs caractéristiques.
 */
public enum MediaType {

    /**
     * Fichiers audio - récitations, cours audio
     */
    AUDIO("Audio", "Fichier audio", "fas fa-volume-up", "#28a745",
            Arrays.asList("audio/mp3", "audio/mpeg", "audio/wav", "audio/ogg",
                    "audio/aac", "audio/m4a", "audio/flac"),
            Arrays.asList("mp3", "wav", "ogg", "aac", "m4a", "flac"),
            50 * 1024 * 1024, // 50MB
            true),

    /**
     * Fichiers vidéo - cours vidéo, démonstrations
     */
    VIDEO("Vidéo", "Fichier vidéo", "fas fa-play-circle", "#007bff",
            Arrays.asList("video/mp4", "video/avi", "video/mov", "video/wmv",
                    "video/flv", "video/webm", "video/quicktime"),
            Arrays.asList("mp4", "avi", "mov", "wmv", "flv", "webm"),
            200 * 1024 * 1024, // 200MB
            true),

    /**
     * Images - photos, illustrations
     */
    IMAGE("Image", "Fichier image", "fas fa-image", "#fd7e14",
            Arrays.asList("image/jpeg", "image/jpg", "image/png", "image/gif",
                    "image/webp", "image/svg+xml", "image/bmp"),
            Arrays.asList("jpg", "jpeg", "png", "gif", "webp", "svg", "bmp"),
            10 * 1024 * 1024, // 10MB
            false),

    /**
     * Documents - PDFs, documents texte
     */
    DOCUMENT("Document", "Fichier document", "fas fa-file-alt", "#6f42c1",
            Arrays.asList("application/pdf", "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "text/plain", "application/rtf"),
            Arrays.asList("pdf", "doc", "docx", "txt", "rtf"),
            25 * 1024 * 1024, // 25MB
            false);

    private final String libelle;
    private final String description;
    private final String icone;
    private final String couleur;
    private final List<String> mimeTypes;
    private final List<String> extensions;
    private final long tailleMax; // en bytes
    private final boolean hasDuration; // Pour les médias temporels

    MediaType(String libelle, String description, String icone, String couleur,
              List<String> mimeTypes, List<String> extensions, long tailleMax,
              boolean hasDuration) {
        this.libelle = libelle;
        this.description = description;
        this.icone = icone;
        this.couleur = couleur;
        this.mimeTypes = mimeTypes;
        this.extensions = extensions;
        this.tailleMax = tailleMax;
        this.hasDuration = hasDuration;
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

    public String getCouleur() {
        return couleur;
    }

    public List<String> getMimeTypes() {
        return mimeTypes;
    }

    public List<String> getExtensions() {
        return extensions;
    }

    public long getTailleMax() {
        return tailleMax;
    }

    public boolean hasDuration() {
        return hasDuration;
    }

    /**
     * Vérifie si un type MIME est supporté par ce type de média
     */
    public boolean supportsMimeType(String mimeType) {
        return mimeType != null && mimeTypes.contains(mimeType.toLowerCase());
    }

    /**
     * Vérifie si une extension de fichier est supportée
     */
    public boolean supportsExtension(String extension) {
        if (extension == null) return false;
        String ext = extension.toLowerCase();
        if (ext.startsWith(".")) {
            ext = ext.substring(1);
        }
        return extensions.contains(ext);
    }

    /**
     * Vérifie si la taille du fichier est autorisée
     */
    public boolean isValidFileSize(long fileSize) {
        return fileSize > 0 && fileSize <= tailleMax;
    }

    /**
     * Retourne la taille maximum formatée
     */
    public String getTailleMaxFormatee() {
        if (tailleMax < 1024) {
            return tailleMax + " B";
        } else if (tailleMax < 1024 * 1024) {
            return (tailleMax / 1024) + " KB";
        } else if (tailleMax < 1024 * 1024 * 1024) {
            return (tailleMax / (1024 * 1024)) + " MB";
        } else {
            return (tailleMax / (1024 * 1024 * 1024)) + " GB";
        }
    }

    /**
     * Création depuis JSON/String
     */
    @JsonCreator
    public static MediaType fromString(String value) {
        if (value == null) return null;

        for (MediaType type : MediaType.values()) {
            if (type.name().equalsIgnoreCase(value) ||
                    type.libelle.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Type de média invalide: " + value);
    }

    /**
     * Détermine le type de média à partir du type MIME
     */
    public static MediaType fromMimeType(String mimeType) {
        if (mimeType == null) return null;

        for (MediaType type : MediaType.values()) {
            if (type.supportsMimeType(mimeType)) {
                return type;
            }
        }
        return null;
    }

    /**
     * Détermine le type de média à partir de l'extension
     */
    public static MediaType fromExtension(String extension) {
        if (extension == null) return null;

        for (MediaType type : MediaType.values()) {
            if (type.supportsExtension(extension)) {
                return type;
            }
        }
        return null;
    }

    /**
     * Détermine le type de média à partir du nom de fichier
     */
    public static MediaType fromFileName(String fileName) {
        if (fileName == null) return null;

        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1) return null;

        String extension = fileName.substring(lastDotIndex + 1);
        return fromExtension(extension);
    }

    /**
     * Retourne les types autorisés pour un rôle donné
     */
    public static MediaType[] getTypesForRole(UserRole role) {
        return switch (role) {
            case SUPER_ADMIN -> MediaType.values(); // Tous les types
            case OUSTAZ -> MediaType.values(); // Tous les types pour les enseignants
            case TALIBE -> new MediaType[]{AUDIO, IMAGE}; // Limité pour les élèves
        };
    }

    /**
     * Vérifie si ce type est autorisé pour un rôle
     */
    public boolean isAllowedForRole(UserRole role) {
        MediaType[] allowedTypes = getTypesForRole(role);
        return Arrays.asList(allowedTypes).contains(this);
    }

    /**
     * Retourne une liste des extensions acceptées sous forme de string
     */
    public String getExtensionsString() {
        return String.join(", ", extensions);
    }

    /**
     * Vérifie si le type nécessite un transcodage
     */
    public boolean needsTranscoding() {
        return this == AUDIO || this == VIDEO;
    }

    /**
     * Vérifie si le type peut avoir une miniature
     */
    public boolean canHaveThumbnail() {
        return this == IMAGE || this == VIDEO;
    }

    /**
     * Vérifie si le type est diffusable en streaming
     */
    public boolean isStreamable() {
        return this == AUDIO || this == VIDEO;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
