package com.daara.common.entity;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 11/09/2025, jeudi
 */
import com.daara.common.enums.MediaType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * Entité représentant un fichier média stocké dans le système.
 */
@Data
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@ToString(exclude = {"proprietaire"})
@Entity
@Table(name = "medias",
        indexes = {
                @Index(name = "idx_media_proprietaire", columnList = "proprietaire_id"),
                @Index(name = "idx_media_type", columnList = "type"),
                @Index(name = "idx_media_date", columnList = "date_upload"),
                @Index(name = "idx_media_nom", columnList = "nom")
        })
public class Media extends BaseEntity {

    @NotBlank(message = "Le nom du fichier est obligatoire")
    @Size(min = 1, max = 255, message = "Le nom doit contenir entre 1 et 255 caractères")
    @Column(nullable = false)
    private String nom;

    @NotBlank(message = "Le chemin du fichier est obligatoire")
    @Size(min = 1, max = 500, message = "Le chemin doit contenir entre 1 et 500 caractères")
    @Column(name = "chemin_fichier", nullable = false, length = 500)
    private String cheminFichier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MediaType type;

    @Min(value = 0, message = "La taille ne peut être négative")
    private Long taille;

    @Size(max = 100, message = "Le type de contenu ne peut dépasser 100 caractères")
    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "date_upload", nullable = false)
    private LocalDateTime dateUpload = LocalDateTime.now();

    @Size(max = 500, message = "La description ne peut dépasser 500 caractères")
    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "public_access")
    private Boolean publicAccess = false;

    @Column(name = "duree_secondes") // Pour les fichiers audio/vidéo
    private Integer dureeSecondes;

    @Column(name = "largeur") // Pour les images/vidéos
    private Integer largeur;

    @Column(name = "hauteur") // Pour les images/vidéos
    private Integer hauteur;

    @Size(max = 200, message = "L'URL de thumbnail ne peut dépasser 200 caractères")
    @Column(name = "thumbnail_url", length = 200)
    private String thumbnailUrl;

    @Column(name = "archive")
    private Boolean archive = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proprietaire_id")
    private User proprietaire;

    // Méthodes utilitaires
    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (dateUpload == null) {
            dateUpload = LocalDateTime.now();
        }
    }

    public String getTailleFormatee() {
        if (taille == null) return "Inconnue";

        if (taille < 1024) {
            return taille + " B";
        } else if (taille < 1024 * 1024) {
            return String.format("%.1f KB", taille / 1024.0);
        } else if (taille < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", taille / (1024.0 * 1024.0));
        } else {
            return String.format("%.1f GB", taille / (1024.0 * 1024.0 * 1024.0));
        }
    }

    public String getDureeFormatee() {
        if (dureeSecondes == null) return null;

        int heures = dureeSecondes / 3600;
        int minutes = (dureeSecondes % 3600) / 60;
        int secondes = dureeSecondes % 60;

        if (heures > 0) {
            return String.format("%02d:%02d:%02d", heures, minutes, secondes);
        } else {
            return String.format("%02d:%02d", minutes, secondes);
        }
    }

    public boolean isImage() {
        return type == MediaType.IMAGE;
    }

    public boolean isAudio() {
        return type == MediaType.AUDIO;
    }

    public boolean isVideo() {
        return type == MediaType.VIDEO;
    }

    public boolean isDocument() {
        return type == MediaType.DOCUMENT;
    }

    public boolean hasThumbnail() {
        return thumbnailUrl != null && !thumbnailUrl.trim().isEmpty();
    }

    public void archiverMedia() {
        this.archive = true;
    }

    public void desarchiverMedia() {
        this.archive = false;
    }
}

