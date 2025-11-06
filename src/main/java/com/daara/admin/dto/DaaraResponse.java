package com.daara.admin.dto;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import com.daara.common.enums.UserStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO de réponse pour un Daara.
 * Contient toutes les informations d'un Daara à retourner au client.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Informations complètes d'un Daara")
public class DaaraResponse {

    @Schema(description = "Identifiant unique du Daara", example = "1")
    private Long id;

    @Schema(description = "Nom du Daara", example = "Daara Al-Azhar")
    private String nom;

    @Schema(description = "Localisation du Daara", example = "Dakar, Sénégal")
    private String localisation;

    @Schema(description = "Description du Daara", example = "École coranique spécialisée dans l'apprentissage du Coran")
    private String description;

    @Schema(description = "Numéro de téléphone", example = "+221 77 123 45 67")
    private String telephone;

    @Schema(description = "Adresse email", example = "contact@daara-alazhar.sn")
    private String email;

    @Schema(description = "Nombre maximum de Talibés autorisés", example = "100")
    private Integer nombreMaxTalibes;

    @Schema(description = "Nombre actuel d'Oustazs", example = "5")
    private Integer nombreOustazs;

    @Schema(description = "Statut du Daara", example = "ACTIF")
    private UserStatus statut;

    @Schema(description = "Date de création", example = "2024-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @Schema(description = "Date de dernière modification", example = "2024-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
}
