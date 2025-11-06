package com.daara.pedagogy.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO résumé pour l'Oustaz (évite les références circulaires).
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
@Schema(description = "Résumé d'un Oustaz")
public class OustazSummaryResponse {

    @Schema(description = "ID de l'Oustaz", example = "1")
    @JsonProperty("id")
    private Long id;

    @Schema(description = "Nom complet", example = "Cheikh Amadou Bamba")
    @JsonProperty("nomComplet")
    private String nomComplet;

    @Schema(description = "Spécialité", example = "Memorisation coranique")
    @JsonProperty("specialite")
    private String specialite;

    @Schema(description = "Email", example = "cheikh.bamba@daara.com")
    @JsonProperty("email")
    private String email;

    @Schema(description = "Téléphone", example = "+221701234567")
    @JsonProperty("telephone")
    private String telephone;
}

