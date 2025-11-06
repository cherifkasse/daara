package com.daara.messaging.dto;

import com.daara.common.enums.MessageType;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO pour les réponses contenant les données d'un message.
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
@Schema(description = "Données d'un message")
public class MessageResponse {

    @Schema(description = "ID unique du message", example = "1")
    @JsonProperty("id")
    private Long id;

    @Schema(description = "Contenu du message", example = "Assalamu alaikum, comment allez-vous ?")
    @JsonProperty("contenu")
    private String contenu;

    @Schema(description = "Sujet du message", example = "Horaires de récitation")
    @JsonProperty("sujet")
    private String sujet;

    @Schema(description = "Type de message")
    @JsonProperty("type")
    private MessageType type;

    @Schema(description = "Informations sur l'émetteur")
    @JsonProperty("emetteur")
    private UserSummaryResponse emetteur;

    @Schema(description = "Liste des destinataires")
    @JsonProperty("destinataires")
    private List<DestinataireResponse> destinataires;

    @Schema(description = "Informations sur le groupe")
    @JsonProperty("groupe")
    private GroupeSummaryResponse groupe;

    @Schema(description = "Informations sur le média joint")
    @JsonProperty("media")
    private MediaSummaryResponse media;

    @Schema(description = "Date et heure d'envoi", example = "2025-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("dateEnvoi")
    private LocalDateTime dateEnvoi;

    @Schema(description = "Message urgent", example = "false")
    @JsonProperty("messageUrgent")
    private Boolean messageUrgent;

    @Schema(description = "Accusé de réception demandé", example = "false")
    @JsonProperty("accuseReception")
    private Boolean accuseReception;

    @Schema(description = "Date d'expiration", example = "2025-01-20T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("expireAt")
    private LocalDateTime expireAt;

    @Schema(description = "Message expiré", example = "false")
    @JsonProperty("expired")
    private Boolean expired;

    @Schema(description = "Nombre de destinataires", example = "5")
    @JsonProperty("nombreDestinataires")
    private Integer nombreDestinataires;

    @Schema(description = "Nombre de destinataires qui ont lu", example = "3")
    @JsonProperty("nombreLus")
    private Long nombreLus;

    @Schema(description = "Date de création", example = "2025-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    // Classes internes pour éviter les références circulaires
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Résumé d'un utilisateur")
    public static class UserSummaryResponse {
        @JsonProperty("id")
        private Long id;
        @JsonProperty("nomComplet")
        private String nomComplet;
        @JsonProperty("username")
        private String username;
        @JsonProperty("role")
        private String role;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Informations sur un destinataire")
    public static class DestinataireResponse {
        @JsonProperty("destinataire")
        private UserSummaryResponse destinataire;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @JsonProperty("dateReception")
        private LocalDateTime dateReception;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @JsonProperty("dateLecture")
        private LocalDateTime dateLecture;
        @JsonProperty("lu")
        private Boolean lu;
        @JsonProperty("recu")
        private Boolean recu;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Résumé d'un média")
    public static class MediaSummaryResponse {
        @JsonProperty("id")
        private Long id;
        @JsonProperty("type")
        private String type;
        @JsonProperty("url")
        private String url;
        @JsonProperty("taille")
        private Long taille;
        @JsonProperty("nomFichier")
        private String nomFichier;
    }
}

