package com.daara.pedagogy.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO résumé pour le Talibé (évite les références circulaires).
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
@Schema(description = "Résumé d'un Talibé")
public class TalibeSummaryResponse {

    @Schema(description = "ID du Talibé", example = "1")
    @JsonProperty("id")
    private Long id;

    @Schema(description = "Nom complet", example = "Aïssatou Diallo")
    @JsonProperty("nomComplet")
    private String nomComplet;

    @Schema(description = "Niveau", example = "Débutant")
    @JsonProperty("niveau")
    private String niveau;

    @Schema(description = "Âge", example = "12")
    @JsonProperty("age")
    private Integer age;
}

