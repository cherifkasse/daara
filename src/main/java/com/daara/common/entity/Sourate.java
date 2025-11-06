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

import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant une Sourate du Coran.
 */
@Data
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@ToString(exclude = {"versets", "progressions"})
@Entity
@Table(name = "sourates",
        indexes = {
                @Index(name = "idx_sourate_ordre", columnList = "ordre"),
                @Index(name = "idx_sourate_nom", columnList = "nom")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_sourate_ordre", columnNames = "ordre"),
                @UniqueConstraint(name = "uk_sourate_nom", columnNames = "nom")
        })
public class Sourate extends BaseEntity {

    @NotBlank(message = "Le nom de la sourate est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    @Size(max = 100, message = "Le nom arabe ne peut dépasser 100 caractères")
    @Column(name = "nom_arabe", length = 100)
    private String nomArabe;

    @NotNull(message = "L'ordre de la sourate est obligatoire")
    @Min(value = 1, message = "L'ordre doit être supérieur à 0")
    @Column(nullable = false, unique = true)
    private Integer ordre;

    @NotNull(message = "Le nombre de versets est obligatoire")
    @Min(value = 1, message = "Le nombre de versets doit être supérieur à 0")
    @Column(name = "nombre_versets", nullable = false)
    private Integer nombreVersets;

    @Size(max = 1000, message = "La description ne peut dépasser 1000 caractères")
    @Column(columnDefinition = "TEXT")
    private String description;

    @Size(max = 50, message = "Le lieu de révélation ne peut dépasser 50 caractères")
    @Column(name = "lieu_revelation", length = 50)
    private String lieuRevelation; // Mecque ou Médine

    @Column(name = "ordre_revelation")
    private Integer ordreRevelation;

    @OneToMany(mappedBy = "sourate", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @OrderBy("numero ASC")
    private List<Verset> versets = new ArrayList<>();

    @OneToMany(mappedBy = "sourate", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Progression> progressions = new ArrayList<>();

    // Méthodes utilitaires
    public void addVerset(Verset verset) {
        versets.add(verset);
        verset.setSourate(this);
    }

    public void removeVerset(Verset verset) {
        versets.remove(verset);
        verset.setSourate(null);
    }

    public Verset getVersetByNumero(Integer numero) {
        return versets.stream()
                .filter(v -> v.getNumero().equals(numero))
                .findFirst()
                .orElse(null);
    }

    public boolean isComplete() {
        return versets != null && versets.size() == nombreVersets;
    }
}
