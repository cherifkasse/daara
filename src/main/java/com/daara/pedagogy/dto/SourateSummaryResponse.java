package com.daara.pedagogy.dto;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, samedi
 */
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO résumé pour la Sourate (évite les références circulaires).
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
@Schema(description = "Résumé d'une Sourate")
public class SourateSummaryResponse {

    @Schema(description = "ID de la Sourate", example = "1")
    @JsonProperty("id")
    private Long id;

    @Schema(description = "Nom de la Sourate", example = "Al-Fatiha")
    @JsonProperty("nom")
    private String nom;

    @Schema(description = "Nom arabe", example = "الفاتحة")
    @JsonProperty("nomArabe")
    private String nomArabe;

    @Schema(description = "Ordre dans le Coran", example = "1")
    @JsonProperty("ordre")
    private Integer ordre;

    @Schema(description = "Nombre de versets", example = "7")
    @JsonProperty("nombreVersets")
    private Integer nombreVersets;
}
