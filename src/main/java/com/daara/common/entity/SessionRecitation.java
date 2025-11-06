package com.daara.common.entity;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 11/09/2025, jeudi
 */
import com.daara.common.enums.ProgressionStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * Entité représentant une session de récitation d'un Talibé.
 */
@Data
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@ToString(exclude = {"talibe", "sourate", "oustaz"})
@Entity
@Table(name = "sessions_recitation",
        indexes = {
                @Index(name = "idx_session_talibe", columnList = "talibe_id"),
                @Index(name = "idx_session_sourate", columnList = "sourate_id"),
                @Index(name = "idx_session_oustaz", columnList = "oustaz_id"),
                @Index(name = "idx_session_date", columnList = "date_session"),
                @Index(name = "idx_session_resultat", columnList = "resultat")
        })
public class SessionRecitation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talibe_id", nullable = false)
    private Talibe talibe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sourate_id", nullable = false)
    private Sourate sourate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oustaz_id", nullable = false)
    private Oustaz oustaz;

    @Column(name = "date_session", nullable = false)
    private LocalDateTime dateSession = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ProgressionStatus resultat;

    @Size(max = 1000, message = "Le feedback ne peut dépasser 1000 caractères")
    @Column(columnDefinition = "TEXT")
    private String feedback;

    @Column(name = "audio_url")
    private String audioUrl;

    @Min(value = 0, message = "La durée ne peut être négative")
    @Column(name = "duree_secondes")
    private Integer dureeSecondes;

    @Size(max = 500, message = "Les versets récités ne peuvent dépasser 500 caractères")
    @Column(name = "versets_recites")
    private String versetsRecites; // JSON array des numéros de versets récités

    @Min(value = 0, message = "Le score ne peut être inférieur à 0")
    @Max(value = 100, message = "Le score ne peut être supérieur à 100")
    private Integer score;

    @Min(value = 0, message = "Le nombre d'erreurs ne peut être négatif")
    @Column(name = "nombre_erreurs")
    private Integer nombreErreurs = 0;

    @Size(max = 500, message = "Les notes ne peuvent dépasser 500 caractères")
    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "session_publique")
    private Boolean sessionPublique = false;

    // Méthodes utilitaires
    public boolean hasAudio() {
        return audioUrl != null && !audioUrl.trim().isEmpty();
    }

    public boolean isValidated() {
        return resultat == ProgressionStatus.VALIDE;
    }

    public boolean needsReview() {
        return resultat == ProgressionStatus.A_REPRENDRE;
    }

    public String getSessionDuration() {
        if (dureeSecondes == null) return "Non définie";

        int minutes = dureeSecondes / 60;
        int seconds = dureeSecondes % 60;

        if (minutes > 0) {
            return String.format("%d min %d sec", minutes, seconds);
        } else {
            return String.format("%d sec", seconds);
        }
    }

    public void evaluer(ProgressionStatus resultat, String feedback, Integer score) {
        this.resultat = resultat;
        this.feedback = feedback;
        this.score = score;
    }
}
