package com.daara.common.entity;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 11/09/2025, jeudi
 */
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un groupe de Talibés.
 */
@Data
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@ToString(exclude = {"oustaz", "talibes", "messages"})
@Entity
@Table(name = "groupes",
        indexes = {
                @Index(name = "idx_groupe_oustaz", columnList = "oustaz_id"),
                @Index(name = "idx_groupe_nom", columnList = "nom"),
                @Index(name = "idx_groupe_niveau", columnList = "niveau")
        })
public class Groupe extends BaseEntity {

    @NotBlank(message = "Le nom du groupe est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    @Column(nullable = false, length = 100)
    private String nom;

    @Size(max = 500, message = "La description ne peut dépasser 500 caractères")
    @Column(columnDefinition = "TEXT")
    private String description;

    @Size(max = 50, message = "Le niveau ne peut dépasser 50 caractères")
    @Column(length = 50)
    private String niveau;

    @Column(name = "couleur_groupe", length = 7) // Pour code hexadécimal couleur
    private String couleurGroupe;

    @Column(name = "actif")
    private Boolean actif = true;

    @Column(name = "nombre_max_talibes")
    private Integer nombreMaxTalibes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oustaz_id", nullable = false)
    private Oustaz oustaz;

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "groupes_talibes",
            joinColumns = @JoinColumn(name = "groupe_id"),
            inverseJoinColumns = @JoinColumn(name = "talibe_id"),
            indexes = {
                    @Index(name = "idx_groupe_talibe_groupe", columnList = "groupe_id"),
                    @Index(name = "idx_groupe_talibe_talibe", columnList = "talibe_id")
            }
    )
    private List<Talibe> talibes = new ArrayList<>();

    @OneToMany(mappedBy = "groupe", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Message> messages = new ArrayList<>();

    // Méthodes utilitaires
    public void addTalibe(Talibe talibe) {
        if (!talibes.contains(talibe)) {
            talibes.add(talibe);
            talibe.getGroupes().add(this);
        }
    }

    public void removeTalibe(Talibe talibe) {
        if (talibes.contains(talibe)) {
            talibes.remove(talibe);
            talibe.getGroupes().remove(this);
        }
    }

    public int getNombreTalibes() {
        return talibes != null ? talibes.size() : 0;
    }

    public boolean isFull() {
        return nombreMaxTalibes != null && getNombreTalibes() >= nombreMaxTalibes;
    }

    public boolean canAddTalibe() {
        return actif && !isFull();
    }

    public void desactiver() {
        this.actif = false;
    }

    public void activer() {
        this.actif = true;
    }
}

