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

import java.time.LocalDateTime;

/**
 * Entité pour tracer les activités des utilisateurs dans le système.
 */
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"utilisateur"})
@Entity
@Table(name = "journal_activite",
        indexes = {
                @Index(name = "idx_journal_utilisateur", columnList = "utilisateur_id"),
                @Index(name = "idx_journal_timestamp", columnList = "timestamp"),
                @Index(name = "idx_journal_action", columnList = "action"),
                @Index(name = "idx_journal_ip", columnList = "adresse_ip")
        })
public class JournalActivite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id")
    private User utilisateur;

    @NotBlank(message = "L'action est obligatoire")
    @Size(min = 1, max = 255, message = "L'action doit contenir entre 1 et 255 caractères")
    @Column(nullable = false)
    private String action;

    @Size(max = 1000, message = "Les détails ne peuvent dépasser 1000 caractères")
    @Column(columnDefinition = "TEXT")
    private String details;

    @Size(max = 45, message = "L'adresse IP ne peut dépasser 45 caractères")
    @Column(name = "adresse_ip", length = 45)
    private String adresseIp;

    @Size(max = 500, message = "Le user agent ne peut dépasser 500 caractères")
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    @Size(max = 100, message = "Le nom de l'entité ne peut dépasser 100 caractères")
    @Column(name = "entite_nom", length = 100)
    private String entiteNom;

    @Column(name = "entite_id")
    private Long entiteId;

    @Size(max = 50, message = "Le type d'opération ne peut dépasser 50 caractères")
    @Column(name = "type_operation", length = 50)
    private String typeOperation; // CREATE, UPDATE, DELETE, READ

    @Column(name = "success")
    private Boolean success = true;

    @Size(max = 500, message = "Le message d'erreur ne peut dépasser 500 caractères")
    @Column(name = "error_message", length = 500)
    private String errorMessage;

    // Constructeurs
    public JournalActivite() {
        this.timestamp = LocalDateTime.now();
    }

    public JournalActivite(User utilisateur, String action, String details) {
        this();
        this.utilisateur = utilisateur;
        this.action = action;
        this.details = details;
    }

    public JournalActivite(User utilisateur, String action, String details, String adresseIp, String userAgent) {
        this(utilisateur, action, details);
        this.adresseIp = adresseIp;
        this.userAgent = userAgent;
    }

    // Méthodes statiques pour créer des entrées communes
    public static JournalActivite connexion(User utilisateur, String adresseIp, String userAgent) {
        return new JournalActivite(utilisateur, "CONNEXION", "Connexion utilisateur", adresseIp, userAgent);
    }

    public static JournalActivite deconnexion(User utilisateur, String adresseIp) {
        return new JournalActivite(utilisateur, "DECONNEXION", "Déconnexion utilisateur", adresseIp, null);
    }

    public static JournalActivite creation(User utilisateur, String entiteNom, Long entiteId, String details) {
        JournalActivite journal = new JournalActivite(utilisateur, "CREATION", details);
        journal.setEntiteNom(entiteNom);
        journal.setEntiteId(entiteId);
        journal.setTypeOperation("CREATE");
        return journal;
    }

    public static JournalActivite modification(User utilisateur, String entiteNom, Long entiteId, String details) {
        JournalActivite journal = new JournalActivite(utilisateur, "MODIFICATION", details);
        journal.setEntiteNom(entiteNom);
        journal.setEntiteId(entiteId);
        journal.setTypeOperation("UPDATE");
        return journal;
    }

    public static JournalActivite suppression(User utilisateur, String entiteNom, Long entiteId, String details) {
        JournalActivite journal = new JournalActivite(utilisateur, "SUPPRESSION", details);
        journal.setEntiteNom(entiteNom);
        journal.setEntiteId(entiteId);
        journal.setTypeOperation("DELETE");
        return journal;
    }

    public static JournalActivite erreur(User utilisateur, String action, String errorMessage) {
        JournalActivite journal = new JournalActivite(utilisateur, action, "Erreur lors de l'exécution");
        journal.setSuccess(false);
        journal.setErrorMessage(errorMessage);
        return journal;
    }

    // Méthode utilitaire
    public String getActionDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append(action);

        if (entiteNom != null) {
            sb.append(" - ").append(entiteNom);
            if (entiteId != null) {
                sb.append(" (ID: ").append(entiteId).append(")");
            }
        }

        if (!success && errorMessage != null) {
            sb.append(" - ERREUR: ").append(errorMessage);
        }

        return sb.toString();
    }
}
