package com.daara.messaging.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO pour représenter une conversation entre deux utilisateurs.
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
@Schema(description = "Données d'une conversation")
public class ConversationResponse {

    @Schema(description = "Informations sur l'interlocuteur")
    @JsonProperty("interlocuteur")
    private MessageResponse.UserSummaryResponse interlocuteur;

    @Schema(description = "Dernier message de la conversation")
    @JsonProperty("dernierMessage")
    private MessageSummaryResponse dernierMessage;

    @Schema(description = "Nombre de messages non lus", example = "3")
    @JsonProperty("messagesNonLus")
    private Integer messagesNonLus;

    @Schema(description = "Date de dernière activité", example = "2025-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("derniereActivite")
    private LocalDateTime derniereActivite;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Résumé d'un message pour conversation")
    public static class MessageSummaryResponse {
        @JsonProperty("id")
        private Long id;
        @JsonProperty("contenu")
        private String contenu;
        @JsonProperty("sujet")
        private String sujet;
        @JsonProperty("type")
        private String type;
        @JsonProperty("emetteur")
        private MessageResponse.UserSummaryResponse emetteur;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @JsonProperty("dateEnvoi")
        private LocalDateTime dateEnvoi;
        @JsonProperty("hasMedia")
        private Boolean hasMedia;
    }
}
