package com.daara.common.entity;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 11/09/2025, jeudi
 */


import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un Oustaz (enseignant du Daara).
 */
@Data
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@ToString(exclude = {"daara", "talibes", "groupes", "sessionsRecitation"})
@Entity
@Table(name = "oustazs", indexes = {
        @Index(name = "idx_oustaz_daara", columnList = "daara_id"),
        @Index(name = "idx_oustaz_specialite", columnList = "specialite")
})
@DiscriminatorValue("OUSTAZ")
public class Oustaz extends User {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "daara_id", nullable = false)
    private Daara daara;

    @Size(max = 100, message = "La spécialité ne peut dépasser 100 caractères")
    @Column(length = 100)
    private String specialite;

    @Size(max = 500, message = "La biographie ne peut dépasser 500 caractères")
    @Column(columnDefinition = "TEXT")
    private String biographie;

    @Column(name = "années_experience")
    private Integer anneesExperience;

    @OneToMany(mappedBy = "oustaz", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Talibe> talibes = new ArrayList<>();

    @OneToMany(mappedBy = "oustaz", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Groupe> groupes = new ArrayList<>();

    @OneToMany(mappedBy = "oustaz", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SessionRecitation> sessionsRecitation = new ArrayList<>();

    // Méthodes utilitaires
    public void addTalibe(Talibe talibe) {
        talibes.add(talibe);
        talibe.setOustaz(this);
    }

    public void removeTalibe(Talibe talibe) {
        talibes.remove(talibe);
        talibe.setOustaz(null);
    }

    public void addGroupe(Groupe groupe) {
        groupes.add(groupe);
        groupe.setOustaz(this);
    }

    public void removeGroupe(Groupe groupe) {
        groupes.remove(groupe);
        groupe.setOustaz(null);
    }

    public int getNombreTalibes() {
        return talibes != null ? talibes.size() : 0;
    }
}

