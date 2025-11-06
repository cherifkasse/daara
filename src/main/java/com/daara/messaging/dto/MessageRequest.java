package com.daara.messaging.dto;

import com.daara.common.enums.MessageType;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO pour les requêtes d'envoi de messages.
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
@Schema(description = "Données pour envoyer un message")
public class MessageRequest {

    @Schema(description = "Contenu du message", example = "Assalamu alaikum, comment allez-vous ?")
    @Size(max = 5000, message = "Le contenu ne peut dépasser 5000 caractères")
    @JsonProperty("contenu")
    private String contenu;

    @Schema(description = "Sujet du message", example = "Horaires de récitation")
    @Size(max = 200, message = "Le sujet ne peut dépasser 200 caractères")
    @JsonProperty("sujet")
    private String sujet;

    @Schema(description = "Type de message")
    @NotNull(message = "Le type de message est obligatoire")
    @JsonProperty("type")
    private MessageType type;

    @Schema(description = "Liste des IDs des destinataires")
    @JsonProperty("destinatairesIds")
    private List<Long> destinatairesIds;

    @Schema(description = "ID du groupe (pour message de groupe)", example = "1")
    @JsonProperty("groupeId")
    private Long groupeId;

    @Schema(description = "ID du média joint", example = "1")
    @JsonProperty("mediaId")
    private Long mediaId;

    @Schema(description = "Message urgent", example = "false")
    @JsonProperty("messageUrgent")
    @Builder.Default
    private Boolean messageUrgent = false;

    @Schema(description = "Accusé de réception demandé", example = "false")
    @JsonProperty("accuseReception")
    @Builder.Default
    private Boolean accuseReception = false;

    @Schema(description = "Date d'expiration du message")
    @JsonProperty("expireAt")
    private LocalDateTime expireAt;

    // Validation personnalisée
    public boolean hasValidDestination() {
        return groupeId != null || (destinatairesIds != null && !destinatairesIds.isEmpty());
    }

    public boolean hasContent() {
        return (contenu != null && !contenu.trim().isEmpty()) || mediaId != null;
    }
}
