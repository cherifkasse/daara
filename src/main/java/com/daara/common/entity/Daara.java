package com.daara.common.entity;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 11/09/2025, jeudi
 */
import com.daara.common.enums.UserStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un Daara (école coranique).
 */
@Data
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@ToString(exclude = {"oustazs"})
@Entity
@Table(name = "daaras", indexes = {
        @Index(name = "idx_daara_nom", columnList = "nom"),
        @Index(name = "idx_daara_statut", columnList = "statut")
})
public class Daara extends BaseEntity {

    @NotBlank(message = "Le nom du Daara est obligatoire")
    @Size(min = 2, max = 255, message = "Le nom doit contenir entre 2 et 255 caractères")
    @Column(nullable = false, unique = true)
    private String nom;

    @Size(max = 500, message = "La localisation ne peut dépasser 500 caractères")
    private String localisation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus statut = UserStatus.ACTIF;

    @Size(max = 1000, message = "La description ne peut dépasser 1000 caractères")
    @Column(columnDefinition = "TEXT")
    private String description;

    @Size(max = 20, message = "Le téléphone ne peut dépasser 20 caractères")
    private String telephone;

    @Size(max = 100, message = "L'email ne peut dépasser 100 caractères")
    private String email;

    @Column(name = "nombre_max_talibes")
    private Integer nombreMaxTalibes;

    @OneToMany(mappedBy = "daara", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Oustaz> oustazs = new ArrayList<>();

    // Méthodes utilitaires
    public void addOustaz(Oustaz oustaz) {
        oustazs.add(oustaz);
        oustaz.setDaara(this);
    }

    public void removeOustaz(Oustaz oustaz) {
        oustazs.remove(oustaz);
        oustaz.setDaara(null);
    }
}

