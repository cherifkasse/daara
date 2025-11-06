package com.daara.admin.dto;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour la création d'un nouveau Daara.
 * Contient toutes les informations nécessaires pour créer un Daara.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Données pour créer un nouveau Daara")
public class CreateDaaraRequest {

    @Schema(description = "Nom du Daara", example = "Daara Al-Azhar")
    @NotBlank(message = "Le nom du Daara est obligatoire")
    @Size(min = 2, max = 255, message = "Le nom doit contenir entre 2 et 255 caractères")
    private String nom;

    @Schema(description = "Localisation du Daara", example = "Dakar, Sénégal")
    @Size(max = 500, message = "La localisation ne peut dépasser 500 caractères")
    private String localisation;

    @Schema(description = "Description du Daara", example = "École coranique spécialisée dans l'apprentissage du Coran")
    @Size(max = 1000, message = "La description ne peut dépasser 1000 caractères")
    private String description;

    @Schema(description = "Numéro de téléphone", example = "+221 77 123 45 67")
    @Size(max = 20, message = "Le téléphone ne peut dépasser 20 caractères")
    @Pattern(regexp = "^[+]?[0-9\\s\\-()]{7,20}$",
            message = "Format de téléphone invalide")
    private String telephone;

    @Schema(description = "Adresse email", example = "contact@daara-alazhar.sn")
    @Email(message = "Format d'email invalide")
    @Size(max = 100, message = "L'email ne peut dépasser 100 caractères")
    private String email;

    @Schema(description = "Nombre maximum de Talibés", example = "100")
    @Min(value = 1, message = "Le nombre maximum de Talibés doit être supérieur à 0")
    @Max(value = 10000, message = "Le nombre maximum de Talibés ne peut dépasser 10000")
    private Integer nombreMaxTalibes;
}

