package com.daara.common.entity;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 11/09/2025, jeudi
 */
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * Entité représentant un verset d'une sourate.
 */
@Data
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@ToString(exclude = {"sourate"})
@Entity
@Table(name = "versets",
        indexes = {
                @Index(name = "idx_verset_sourate", columnList = "sourate_id"),
                @Index(name = "idx_verset_numero", columnList = "numero"),
                @Index(name = "idx_verset_sourate_numero", columnList = "sourate_id, numero")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_verset_sourate_numero", columnNames = {"sourate_id", "numero"})
        })
public class Verset extends BaseEntity {

    @NotNull(message = "Le numéro du verset est obligatoire")
    @Min(value = 1, message = "Le numéro du verset doit être supérieur à 0")
    @Column(nullable = false)
    private Integer numero;

    @NotBlank(message = "Le texte arabe du verset est obligatoire")
    @Size(min = 1, max = 5000, message = "Le texte arabe doit contenir entre 1 et 5000 caractères")
    @Column(name = "texte_arabe", nullable = false, columnDefinition = "TEXT")
    private String texteArabe;

    @Size(max = 5000, message = "La traduction ne peut dépasser 5000 caractères")
    @Column(columnDefinition = "TEXT")
    private String traduction;

    @Size(max = 5000, message = "La translittération ne peut dépasser 5000 caractères")
    @Column(columnDefinition = "TEXT")
    private String transliteration;

    @Size(max = 1000, message = "Les notes ne peuvent dépasser 1000 caractères")
    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "audio_url")
    private String audioUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sourate_id", nullable = false)
    private Sourate sourate;

    // Méthodes utilitaires
    public String getReference() {
        if (sourate != null) {
            return sourate.getNom() + " " + numero;
        }
        return "Verset " + numero;
    }

    public boolean hasAudio() {
        return audioUrl != null && !audioUrl.trim().isEmpty();
    }

    public boolean hasTraduction() {
        return traduction != null && !traduction.trim().isEmpty();
    }

    public boolean hasTransliteration() {
        return transliteration != null && !transliteration.trim().isEmpty();
    }
}
