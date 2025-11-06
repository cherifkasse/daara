package com.daara.common.enums;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 11/09/2025, jeudi
 */
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Énumération des statuts de progression dans l'apprentissage des sourates.
 * Utilisé pour suivre l'état d'avancement des Talibés.
 */
public enum ProgressionStatus {

    /**
     * Progression validée - La sourate/verset est maîtrisé
     */
    VALIDE("Validé", "Apprentissage validé et maîtrisé", 100, "success", "✓"),

    /**
     * À reprendre - Nécessite plus de travail et révision
     */
    A_REPRENDRE("À reprendre", "Nécessite révision et amélioration", 50, "warning", "⚠"),

    /**
     * Non évalué - Pas encore testé ou en cours d'apprentissage
     */
    NON_EVALUE("Non évalué", "Pas encore évalué", 0, "secondary", "○"),

    /**
     * En cours - Actuellement en phase d'apprentissage
     */
    EN_COURS("En cours", "Apprentissage en cours", 25, "info", "◐"),

    /**
     * À réviser - Besoin de révision régulière
     */
    A_REVISER("À réviser", "Nécessite révision périodique", 75, "primary", "↻");

    private final String libelle;
    private final String description;
    private final int pourcentageDefaut; // Pourcentage par défaut pour ce statut
    private final String cssClass;
    private final String icone;

    ProgressionStatus(String libelle, String description, int pourcentageDefaut,
                      String cssClass, String icone) {
        this.libelle = libelle;
        this.description = description;
        this.pourcentageDefaut = pourcentageDefaut;
        this.cssClass = cssClass;
        this.icone = icone;
    }

    @JsonValue
    public String getLibelle() {
        return libelle;
    }

    public String getDescription() {
        return description;
    }

    public int getPourcentageDefaut() {
        return pourcentageDefaut;
    }

    public String getCssClass() {
        return cssClass;
    }

    public String getIcone() {
        return icone;
    }

    /**
     * Vérifie si ce statut représente une réussite
     */
    public boolean isSuccess() {
        return this == VALIDE;
    }

    /**
     * Vérifie si ce statut nécessite une action
     */
    public boolean needsAction() {
        return this == A_REPRENDRE || this == NON_EVALUE || this == A_REVISER;
    }

    /**
     * Vérifie si l'apprentissage est en cours
     */
    public boolean isInProgress() {
        return this == EN_COURS || this == A_REPRENDRE || this == A_REVISER;
    }

    /**
     * Vérifie si ce statut est considéré comme positif
     */
    public boolean isPositive() {
        return this == VALIDE || this == EN_COURS || this == A_REVISER;
    }

    /**
     * Retourne le niveau de priorité (1 = urgent, 5 = pas urgent)
     */
    public int getPriorite() {
        return switch (this) {
            case A_REPRENDRE -> 1; // Urgent
            case NON_EVALUE -> 2; // Important
            case EN_COURS -> 3; // Normal
            case A_REVISER -> 4; // Peu urgent
            case VALIDE -> 5; // Pas urgent
        };
    }

    /**
     * Création depuis JSON/String
     */
    @JsonCreator
    public static ProgressionStatus fromString(String value) {
        if (value == null) return null;

        for (ProgressionStatus status : ProgressionStatus.values()) {
            if (status.name().equalsIgnoreCase(value) ||
                    status.libelle.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Statut de progression invalide: " + value);
    }

    /**
     * Détermine le statut basé sur un pourcentage de réussite
     */
    public static ProgressionStatus fromPourcentage(int pourcentage) {
        if (pourcentage >= 90) {
            return VALIDE;
        } else if (pourcentage >= 70) {
            return A_REVISER;
        } else if (pourcentage >= 40) {
            return EN_COURS;
        } else if (pourcentage > 0) {
            return A_REPRENDRE;
        } else {
            return NON_EVALUE;
        }
    }

    /**
     * Détermine le statut basé sur le nombre d'erreurs
     */
    public static ProgressionStatus fromNombreErreurs(int erreurs, int totalVersets) {
        if (erreurs == 0) {
            return VALIDE;
        } else if (erreurs <= totalVersets * 0.1) { // 10% d'erreurs max
            return A_REVISER;
        } else if (erreurs <= totalVersets * 0.3) { // 30% d'erreurs max
            return EN_COURS;
        } else {
            return A_REPRENDRE;
        }
    }

    /**
     * Retourne les statuts suivants possibles
     */
    public ProgressionStatus[] getNextPossibleStatuses() {
        return switch (this) {
            case NON_EVALUE -> new ProgressionStatus[]{EN_COURS, A_REPRENDRE, VALIDE};
            case EN_COURS -> new ProgressionStatus[]{VALIDE, A_REPRENDRE, A_REVISER};
            case A_REPRENDRE -> new ProgressionStatus[]{EN_COURS, VALIDE};
            case A_REVISER -> new ProgressionStatus[]{VALIDE, A_REPRENDRE};
            case VALIDE -> new ProgressionStatus[]{A_REVISER}; // Peut régresser
        };
    }

    @Override
    public String toString() {
        return libelle;
    }
}
