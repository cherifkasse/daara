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
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;

/**
 * Entité représentant la progression d'un Talibé dans l'apprentissage d'une Sourate.
 */
@Data
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@ToString(exclude = {"talibe", "sourate"})
@Entity
@Table(name = "progressions",
        indexes = {
                @Index(name = "idx_progression_talibe", columnList = "talibe_id"),
                @Index(name = "idx_progression_sourate", columnList = "sourate_id"),
                @Index(name = "idx_progression_statut", columnList = "statut"),
                @Index(name = "idx_progression_date_debut", columnList = "date_debut")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_progression_talibe_sourate", columnNames = {"talibe_id", "sourate_id"})
        })
public class Progression extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talibe_id", nullable = false)
    private Talibe talibe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sourate_id", nullable = false)
    private Sourate sourate;

    @Column(name = "versets_valides", columnDefinition = "TEXT")
    private String versetsValides; // JSON array des numéros de versets validés

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProgressionStatus statut = ProgressionStatus.NON_EVALUE;

    @Min(value = 0, message = "Le pourcentage ne peut être inférieur à 0")
    @Max(value = 100, message = "Le pourcentage ne peut être supérieur à 100")
    @Column(nullable = false)
    private Integer pourcentage = 0;

    @Column(name = "date_debut")
    private LocalDateTime dateDebut;

    @Column(name = "date_fin")
    private LocalDateTime dateFin;

    @Column(name = "date_derniere_recitation")
    private LocalDateTime dateDerniereRecitation;

    @Size(max = 1000, message = "Le commentaire ne peut dépasser 1000 caractères")
    @Column(columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "nombre_sessions")
    private Integer nombreSessions = 0;

    @Column(name = "temps_total_minutes")
    private Integer tempsTotalMinutes = 0;

    @Column(name = "objectif_completion")
    private LocalDateTime objectifCompletion;

    // Méthodes utilitaires
    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (dateDebut == null) {
            dateDebut = LocalDateTime.now();
        }
    }

    public boolean isCompleted() {
        return statut == ProgressionStatus.VALIDE && pourcentage == 100;
    }

    public boolean isInProgress() {
        return statut == ProgressionStatus.NON_EVALUE && pourcentage > 0 && pourcentage < 100;
    }

    public void incrementSessions() {
        this.nombreSessions = (this.nombreSessions == null ? 0 : this.nombreSessions) + 1;
        this.dateDerniereRecitation = LocalDateTime.now();
    }

    public void addTempsEtude(int minutes) {
        this.tempsTotalMinutes = (this.tempsTotalMinutes == null ? 0 : this.tempsTotalMinutes) + minutes;
    }

    public void completer() {
        this.statut = ProgressionStatus.VALIDE;
        this.pourcentage = 100;
        this.dateFin = LocalDateTime.now();
    }

    public void marquerAReprendre(String raison) {
        this.statut = ProgressionStatus.A_REPRENDRE;
        this.commentaire = raison;
    }
}
