package com.daara.common.exception;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception lancée lorsqu'une requête est malformée ou contient des données invalides.
 * Utilisée pour les erreurs de validation métier et les paramètres incorrects.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestException extends RuntimeException {

    private final String field;
    private final Object rejectedValue;

    /**
     * Constructeur avec message simple
     */
    public BadRequestException(String message) {
        super(message);
        this.field = null;
        this.rejectedValue = null;
    }

    /**
     * Constructeur avec champ et valeur rejetée
     */
    public BadRequestException(String message, String field, Object rejectedValue) {
        super(message);
        this.field = field;
        this.rejectedValue = rejectedValue;
    }

    /**
     * Constructeur avec message et cause
     */
    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
        this.field = null;
        this.rejectedValue = null;
    }

    // Getters
    public String getField() {
        return field;
    }

    public Object getRejectedValue() {
        return rejectedValue;
    }

    // =============================================================================
    // MÉTHODES FACTORY SPÉCIFIQUES AU DOMAINE DAARA
    // =============================================================================

    /**
     * Erreur de données invalides
     */
    public static BadRequestException invalidData(String message) {
        return new BadRequestException("Données invalides: " + message);
    }

    /**
     * Erreur de format de données
     */
    public static BadRequestException invalidFormat(String field, Object value, String expectedFormat) {
        return new BadRequestException(
                String.format("Format invalide pour le champ '%s'. Format attendu: %s", field, expectedFormat),
                field, value
        );
    }

    /**
     * Erreur de valeur en dehors de la plage autorisée
     */
    public static BadRequestException valueOutOfRange(String field, Object value, String range) {
        return new BadRequestException(
                String.format("Valeur '%s' en dehors de la plage autorisée pour '%s': %s", value, field, range),
                field, value
        );
    }

    /**
     * Erreur de dépendance manquante
     */
    public static BadRequestException missingDependency(String resource, String dependency) {
        return new BadRequestException(
                String.format("Impossible de %s: %s manquant ou invalide", resource, dependency)
        );
    }

    // =============================================================================
    // ERREURS SPÉCIFIQUES AU MÉTIER DAARA
    // =============================================================================

    /**
     * Erreur d'âge invalide pour un Talibé
     */
    public static BadRequestException invalidTalibeAge(Integer age) {
        return new BadRequestException(
                "L'âge d'un Talibé doit être compris entre 5 et 50 ans",
                "age", age
        );
    }

    /**
     * Erreur de capacité de groupe dépassée
     */
    public static BadRequestException groupeCapacityExceeded(String groupeName, Integer maxCapacity) {
        return new BadRequestException(
                String.format("Le groupe '%s' a atteint sa capacité maximale de %d Talibés",
                        groupeName, maxCapacity)
        );
    }

    /**
     * Erreur de Talibé déjà assigné à un Oustaz
     */
    public static BadRequestException talibeAlreadyAssigned(String talibeName, String oustazName) {
        return new BadRequestException(
                String.format("Le Talibé '%s' est déjà assigné à l'Oustaz '%s'", talibeName, oustazName)
        );
    }

    /**
     * Erreur de progression déjà existante
     */
    public static BadRequestException progressionAlreadyExists(String talibeName, String sourateName) {
        return new BadRequestException(
                String.format("Une progression existe déjà pour le Talibé '%s' dans la sourate '%s'",
                        talibeName, sourateName)
        );
    }

    /**
     * Erreur de pourcentage de progression invalide
     */
    public static BadRequestException invalidProgressionPercentage(Integer percentage) {
        return new BadRequestException(
                "Le pourcentage de progression doit être compris entre 0 et 100",
                "pourcentage", percentage
        );
    }

    /**
     * Erreur de numéro de verset invalide
     */
    public static BadRequestException invalidVersetNumber(Integer versetNumber, String sourateName, Integer maxVersets) {
        return new BadRequestException(
                String.format("Numéro de verset invalide (%d) pour la sourate '%s' (max: %d)",
                        versetNumber, sourateName, maxVersets),
                "numeroVerset", versetNumber
        );
    }

    /**
     * Erreur de type de fichier non supporté
     */
    public static BadRequestException unsupportedFileType(String fileName, String fileType) {
        return new BadRequestException(
                String.format("Type de fichier non supporté pour '%s': %s", fileName, fileType),
                "typefichier", fileType
        );
    }

    /**
     * Erreur de taille de fichier dépassée
     */
    public static BadRequestException fileSizeExceeded(String fileName, long size, long maxSize) {
        return new BadRequestException(
                String.format("Taille du fichier '%s' trop importante: %d bytes (max: %d)",
                        fileName, size, maxSize),
                "tailleFichier", size
        );
    }

    /**
     * Erreur de durée audio dépassée
     */
    public static BadRequestException audioDurationExceeded(int durationSeconds, int maxDurationSeconds) {
        return new BadRequestException(
                String.format("Durée audio trop longue: %d secondes (max: %d)",
                        durationSeconds, maxDurationSeconds),
                "dureeAudio", durationSeconds
        );
    }

    /**
     * Erreur de Daara inactif
     */
    public static BadRequestException daaraInactive(String daaraName) {
        return new BadRequestException(
                String.format("Le Daara '%s' est inactif et n'accepte pas de nouvelles opérations", daaraName)
        );
    }

    /**
     * Erreur d'utilisateur inactif
     */
    public static BadRequestException userInactive(String username) {
        return new BadRequestException(
                String.format("Le compte utilisateur '%s' est inactif", username)
        );
    }

    /**
     * Erreur de session de récitation déjà évaluée
     */
    public static BadRequestException sessionAlreadyEvaluated(Long sessionId) {
        return new BadRequestException(
                String.format("La session de récitation %d a déjà été évaluée", sessionId),
                "sessionId", sessionId
        );
    }

    /**
     * Erreur de message vide
     */
    public static BadRequestException emptyMessage() {
        return new BadRequestException("Le contenu du message ne peut pas être vide");
    }

    /**
     * Erreur de destinataire invalide
     */
    public static BadRequestException invalidRecipient(String recipient) {
        return new BadRequestException(
                String.format("Destinataire invalide: %s", recipient),
                "destinataire", recipient
        );
    }
}

