package com.daara.common.entity;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 11/09/2025, jeudi
 */
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un Talibé (élève du Daara).
 */
@Data
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@ToString(exclude = {"oustaz", "groupes", "progressions", "sessionsRecitation"})
@Entity
@Table(name = "talibes", indexes = {
        @Index(name = "idx_talibe_oustaz", columnList = "oustaz_id"),
        @Index(name = "idx_talibe_niveau", columnList = "niveau"),
        @Index(name = "idx_talibe_age", columnList = "age")
})
@DiscriminatorValue("TALIBE")
public class Talibe extends User {

    @Min(value = 5, message = "L'âge minimum est de 5 ans")
    @Max(value = 50, message = "L'âge maximum est de 50 ans")
    private Integer age;

    @Column(name = "date_naissance")
    private LocalDate dateNaissance;

    @Size(max = 50, message = "Le niveau ne peut dépasser 50 caractères")
    @Column(length = 50)
    private String niveau;

    @Size(max = 100, message = "Le contact parent ne peut dépasser 100 caractères")
    @Column(name = "contact_parent", length = 100)
    private String contactParent;

    @Size(max = 200, message = "L'adresse ne peut dépasser 200 caractères")
    @Column(length = 200)
    private String adresse;

    @Column(name = "date_inscription")
    private LocalDate dateInscription;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oustaz_id", nullable = false)
    private Oustaz oustaz;

    @ManyToMany(mappedBy = "talibes", fetch = FetchType.LAZY)
    private List<Groupe> groupes = new ArrayList<>();

    @OneToMany(mappedBy = "talibe", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Progression> progressions = new ArrayList<>();

    @OneToMany(mappedBy = "talibe", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SessionRecitation> sessionsRecitation = new ArrayList<>();

    // Méthodes utilitaires
    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (dateInscription == null) {
            dateInscription = LocalDate.now();
        }
        // Calculer l'âge si la date de naissance est fournie
        if (dateNaissance != null && age == null) {
            age = LocalDate.now().getYear() - dateNaissance.getYear();
        }
    }

    public void addGroupe(Groupe groupe) {
        if (!groupes.contains(groupe)) {
            groupes.add(groupe);
            groupe.getTalibes().add(this);
        }
    }

    public void removeGroupe(Groupe groupe) {
        if (groupes.contains(groupe)) {
            groupes.remove(groupe);
            groupe.getTalibes().remove(this);
        }
    }

    public int calculateAge() {
        if (dateNaissance != null) {
            LocalDate now = LocalDate.now();
            return now.getYear() - dateNaissance.getYear() -
                    (now.getDayOfYear() < dateNaissance.getDayOfYear() ? 1 : 0);
        }
        return age != null ? age : 0;
    }
}
