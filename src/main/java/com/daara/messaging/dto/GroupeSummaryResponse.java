package com.daara.messaging.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO résumé pour les groupes (évite les références circulaires).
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
@Schema(description = "Résumé d'un groupe")
public class GroupeSummaryResponse {

    @Schema(description = "ID du groupe", example = "1")
    @JsonProperty("id")
    private Long id;

    @Schema(description = "Nom du groupe", example = "Niveau Débutant 2025")
    @JsonProperty("nom")
    private String nom;

    @Schema(description = "Niveau du groupe", example = "Débutant")
    @JsonProperty("niveau")
    private String niveau;

    @Schema(description = "Nombre de membres", example = "25")
    @JsonProperty("nombreMembers")
    private Integer nombreMembers;

    @Schema(description = "Couleur du groupe", example = "#FF5733")
    @JsonProperty("couleurGroupe")
    private String couleurGroupe;

    @Schema(description = "Groupe actif", example = "true")
    @JsonProperty("actif")
    private Boolean actif;
}

