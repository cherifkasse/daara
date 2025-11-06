package com.daara.pedagogy.dto;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO pour les requêtes de création/modification de Talibé.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Données pour créer ou modifier un Talibé")
public class TalibeRequest {

    @Schema(description = "Nom d'utilisateur du Talibé", example = "aissatou.diallo")
    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit contenir entre 3 et 50 caractères")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Le nom d'utilisateur ne peut contenir que des lettres, chiffres, points, underscores et tirets")
    @JsonProperty("username")
    private String username;

    @Schema(description = "Mot de passe du Talibé")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
    @JsonProperty("password")
    private String password;

    @Schema(description = "Nom du Talibé", example = "Diallo")
    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    @JsonProperty("nom")
    private String nom;

    @Schema(description = "Prénom du Talibé", example = "Aïssatou")
    @Size(max = 100, message = "Le prénom ne peut dépasser 100 caractères")
    @JsonProperty("prenom")
    private String prenom;

    @Schema(description = "Email du Talibé", example = "aissatou.diallo@email.com")
    @Email(message = "Format d'email invalide")
    @Size(max = 100, message = "L'email ne peut dépasser 100 caractères")
    @JsonProperty("email")
    private String email;

    @Schema(description = "Téléphone du Talibé", example = "+221701234567")
    @Size(max = 20, message = "Le téléphone ne peut dépasser 20 caractères")
    @Pattern(regexp = "^[+]?[0-9\\s()-]+$", message = "Format de téléphone invalide")
    @JsonProperty("telephone")
    private String telephone;

    @Schema(description = "Âge du Talibé", example = "12")
    @Min(value = 5, message = "L'âge minimum est de 5 ans")
    @Max(value = 50, message = "L'âge maximum est de 50 ans")
    @JsonProperty("age")
    private Integer age;

    @Schema(description = "Date de naissance du Talibé", example = "2011-03-15")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonProperty("dateNaissance")
    private LocalDate dateNaissance;

    @Schema(description = "Niveau du Talibé", example = "Débutant")
    @Size(max = 50, message = "Le niveau ne peut dépasser 50 caractères")
    @JsonProperty("niveau")
    private String niveau;

    @Schema(description = "Contact du parent/tuteur", example = "+221701234568")
    @Size(max = 100, message = "Le contact parent ne peut dépasser 100 caractères")
    @JsonProperty("contactParent")
    private String contactParent;

    @Schema(description = "Adresse du Talibé", example = "Médina, Dakar")
    @Size(max = 200, message = "L'adresse ne peut dépasser 200 caractères")
    @JsonProperty("adresse")
    private String adresse;

    @Schema(description = "ID de l'Oustaz responsable", example = "1")
    @NotNull(message = "L'ID de l'Oustaz est obligatoire")
    @Positive(message = "L'ID de l'Oustaz doit être positif")
    @JsonProperty("oustazId")
    private Long oustazId;
}
