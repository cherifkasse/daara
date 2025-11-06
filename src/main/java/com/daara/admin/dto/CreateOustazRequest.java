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
 * DTO pour la création d'un nouveau compte Oustaz.
 * Contient toutes les informations nécessaires pour créer un compte Oustaz.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Données pour créer un nouveau compte Oustaz")
public class CreateOustazRequest {

    @Schema(description = "Nom d'utilisateur unique", example = "oustaz_ali")
    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit contenir entre 3 et 50 caractères")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$",
            message = "Le nom d'utilisateur ne peut contenir que des lettres, chiffres et underscores")
    private String username;

    @Schema(description = "Nom de famille", example = "Diop")
    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    @Pattern(regexp = "^[a-zA-ZÀ-ÿ\\s'-]+$",
            message = "Le nom ne peut contenir que des lettres, espaces, apostrophes et tirets")
    private String nom;

    @Schema(description = "Prénom", example = "Ali")
    @Size(max = 100, message = "Le prénom ne peut dépasser 100 caractères")
    @Pattern(regexp = "^[a-zA-ZÀ-ÿ\\s'-]*$",
            message = "Le prénom ne peut contenir que des lettres, espaces, apostrophes et tirets")
    private String prenom;

    @Schema(description = "Adresse email", example = "ali.diop@email.com")
    @Email(message = "Format d'email invalide")
    @Size(max = 100, message = "L'email ne peut dépasser 100 caractères")
    private String email;

    @Schema(description = "Numéro de téléphone", example = "+221 77 123 45 67")
    @Size(max = 20, message = "Le téléphone ne peut dépasser 20 caractères")
    @Pattern(regexp = "^[+]?[0-9\\s\\-()]{7,20}$",
            message = "Format de téléphone invalide")
    private String telephone;

    @Schema(description = "ID du Daara d'affectation", example = "1")
    @NotNull(message = "L'ID du Daara est obligatoire")
    @Positive(message = "L'ID du Daara doit être positif")
    private Long daaraId;

    @Schema(description = "Spécialité de l'Oustaz", example = "Récitation et Tajweed")
    @Size(max = 100, message = "La spécialité ne peut dépasser 100 caractères")
    private String specialite;

    @Schema(description = "Biographie de l'Oustaz", example = "Expert en récitation coranique avec 10 ans d'expérience")
    @Size(max = 500, message = "La biographie ne peut dépasser 500 caractères")
    private String biographie;

    @Schema(description = "Années d'expérience", example = "10")
    @Min(value = 0, message = "Les années d'expérience ne peuvent être négatives")
    @Max(value = 60, message = "Les années d'expérience ne peuvent dépasser 60")
    private Integer anneesExperience;
}

