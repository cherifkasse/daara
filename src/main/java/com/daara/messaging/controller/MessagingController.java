package com.daara.messaging.controller;

import com.daara.common.dto.ApisResponse;
import com.daara.common.entity.Groupe;
import com.daara.common.entity.Message;
import com.daara.common.entity.MessageDestinataire;
import com.daara.common.entity.Oustaz;
import com.daara.common.entity.User;
import com.daara.common.enums.MessageType;
import com.daara.messaging.dto.*;
import com.daara.messaging.repository.MessageDestinataireRepository;
import com.daara.messaging.service.MessagingService;
import com.daara.pedagogy.service.OustazService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller pour la gestion de la messagerie.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@RestController
@RequestMapping("/api/messaging")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Messaging Management", description = "APIs pour la gestion de la messagerie")
public class MessagingController {

    private final MessagingService messagingService;
    private final OustazService oustazService;
    private final MessageDestinataireRepository messageDestinataireRepository;

    // =============================================================================
    // GESTION DES MESSAGES - ENVOI ET RÉCEPTION
    // =============================================================================

    @Operation(summary = "Envoyer un nouveau message")
    @PostMapping("/messages")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<MessageResponse>> envoyerMessage(
            @Valid @RequestBody MessageRequest request,
            HttpServletRequest httpRequest) {

        User emetteur = getCurrentUser();
        log.info("Envoi d'un message par {}: {}", emetteur.getUsername(), request.getType());

        try {
            Message message = messagingService.envoyerMessage(emetteur, request);
            MessageResponse response = messagingService.toResponse(message);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApisResponse.created(response, "Message envoyé avec succès")
                            .withPath(httpRequest.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(
                            ApisResponse.<MessageResponse>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                                    .withPath(httpRequest.getRequestURI())
                    );
        }
    }

    @Operation(summary = "Obtenir un message par ID")
    @GetMapping("/messages/{messageId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<MessageResponse>> getMessage(
            @Parameter(description = "ID du message") @PathVariable Long messageId,
            HttpServletRequest request) {
        final String path = request.getRequestURI();
        try {
            Message message = messagingService.findMessageById(messageId);
            MessageResponse response = messagingService.toResponse(message);

            return ResponseEntity.ok(ApisResponse.success(response, "Message trouvé avec succès")
                    .withPath(request.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(
                            ApisResponse.<MessageResponse>notFound(e.getMessage())
                                    .withPath(path)
                    );
        }
    }

    @Operation(summary = "Marquer un message comme lu")
    @PutMapping("/messages/{messageId}/read")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<Void>> marquerCommeLu(
            @Parameter(description = "ID du message") @PathVariable Long messageId,
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();
        String path = request.getRequestURI();
        try {
            messagingService.marquerCommeLu(messageId, utilisateur);
            return ResponseEntity.ok(
                    ApisResponse.<Void>success(null, "Message marqué comme lu")
                            .withPath(path)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(
                            ApisResponse.<Void>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                                    .withPath(path)
                    );
        }
    }

    @Operation(summary = "Marquer tous les messages d'un émetteur comme lus")
    @PutMapping("/messages/mark-all-read/{emetteurId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<Integer>> marquerTousCommeLus(
            @Parameter(description = "ID de l'émetteur") @PathVariable Long emetteurId,
            HttpServletRequest request) {

        User destinataire = getCurrentUser();
        final String path = request.getRequestURI();
        try {
            int nbMarques = messagingService.marquerTousMessagesCommeLus(destinataire, emetteurId);
            return ResponseEntity.ok(ApisResponse.success(nbMarques,
                            String.format("%d message(s) marqué(s) comme lu(s)", nbMarques))
                    .withPath(request.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(
                            ApisResponse.<Integer>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                                    .withPath(path)
                    );
        }
    }

    // =============================================================================
    // CONSULTATION DES MESSAGES
    // =============================================================================

    @Operation(summary = "Obtenir mes messages envoyés")
    @GetMapping("/messages/sent")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<Page<MessageResponse>>> getMessagesEnvoyes(
            @PageableDefault(size = 20, sort = "dateEnvoi") Pageable pageable,
            HttpServletRequest request) {

        User emetteur = getCurrentUser();

        Page<Message> messages = messagingService.findMessagesEnvoyes(emetteur, pageable);
        Page<MessageResponse> responses = messages.map(messagingService::toResponse);

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("Vous avez envoyé %d message(s)", responses.getTotalElements()))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Obtenir mes messages reçus")
    @GetMapping("/messages/received")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<Page<MessageDestinataireResponse>>> getMessagesRecus(
            @PageableDefault(size = 20, sort = "dateReception") Pageable pageable,
            HttpServletRequest request) {

        User destinataire = getCurrentUser();

        Page<MessageDestinataire> messages = messagingService.findMessagesRecus(destinataire, pageable);
        Page<MessageDestinataireResponse> responses = messages.map(messagingService::toMessageDestinataireResponse);

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("Vous avez reçu %d message(s)", responses.getTotalElements()))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Obtenir les messages non lus")
    @GetMapping("/messages/unread")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<List<MessageDestinataireResponse>>> getMessagesNonLus(
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();

        List<MessageDestinataire> messages = messageDestinataireRepository.findMessagesNonLus(utilisateur);
        List<MessageDestinataireResponse> responses = messages.stream()
                .map(messagingService::toMessageDestinataireResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("%d message(s) non lu(s)", responses.size()))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Compter les messages non lus")
    @GetMapping("/messages/unread/count")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<Long>> countMessagesNonLus(
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();

        long count = messageDestinataireRepository.countMessagesNonLus(utilisateur);

        return ResponseEntity.ok(ApisResponse.success(count,
                        String.format("Vous avez %d message(s) non lu(s)", count))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Obtenir les messages urgents non lus")
    @GetMapping("/messages/urgent/unread")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<List<MessageDestinataireResponse>>> getMessagesUrgentsNonLus(
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();

        List<MessageDestinataire> messages = messageDestinataireRepository.findMessagesUrgentsNonLus(utilisateur);
        List<MessageDestinataireResponse> responses = messages.stream()
                .map(messagingService::toMessageDestinataireResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("%d message(s) urgent(s) non lu(s)", responses.size()))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Obtenir les messages par type")
    @GetMapping("/messages/type/{type}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<List<MessageDestinataireResponse>>> getMessagesByType(
            @Parameter(description = "Type de message") @PathVariable MessageType type,
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();

        List<MessageDestinataire> messages = messageDestinataireRepository.findByDestinataireAndMessageType(utilisateur, type);
        List<MessageDestinataireResponse> responses = messages.stream()
                .map(messagingService::toMessageDestinataireResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("%d message(s) de type %s", responses.size(), type))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Rechercher des messages par contenu")
    @GetMapping("/messages/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<Page<MessageResponse>>> searchMessages(
            @Parameter(description = "Mot-clé de recherche") @RequestParam String keyword,
            @PageableDefault(size = 20, sort = "dateEnvoi") Pageable pageable,
            HttpServletRequest request) {

        Page<Message> messages = messagingService.searchMessages(keyword, pageable);
        Page<MessageResponse> responses = messages.map(messagingService::toResponse);

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("%d message(s) trouvé(s) pour: %s", responses.getTotalElements(), keyword))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Obtenir les messages dans une période")
    @GetMapping("/messages/period")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<List<MessageResponse>>> getMessagesByPeriod(
            @Parameter(description = "Date de début") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateDebut,
            @Parameter(description = "Date de fin") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFin,
            HttpServletRequest request) {

        List<Message> messages = messagingService.findMessagesByPeriod(dateDebut, dateFin);
        List<MessageResponse> responses = messages.stream()
                .map(messagingService::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("%d message(s) trouvé(s) dans la période", responses.size()))
                .withPath(request.getRequestURI()));
    }

    // =============================================================================
    // GESTION DES GROUPES - CRUD
    // =============================================================================

    @Operation(summary = "Créer un nouveau groupe")
    @PostMapping("/groups")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<GroupeResponse>> creerGroupe(
            @Valid @RequestBody GroupeRequest request,
            HttpServletRequest httpRequest) {

        Oustaz oustaz = getCurrentOustaz();

        try {
            Groupe groupe = messagingService.creerGroupe(oustaz, request);
            GroupeResponse response = messagingService.toGroupeResponse(groupe);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApisResponse.created(response, "Groupe créé avec succès")
                            .withPath(httpRequest.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(
                            ApisResponse.<GroupeResponse>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                                    .withPath(httpRequest.getRequestURI())
                    );
        }
    }

    @Operation(summary = "Mettre à jour un groupe")
    @PutMapping("/groups/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<GroupeResponse>> updateGroupe(
            @Parameter(description = "ID du groupe") @PathVariable Long id,
            @Valid @RequestBody GroupeRequest request,
            HttpServletRequest httpRequest) {

        Oustaz oustaz = getCurrentOustaz();
        final String path = httpRequest.getRequestURI();
        try {
            Groupe groupe = messagingService.updateGroupe(id, request, oustaz);
            GroupeResponse response = messagingService.toGroupeResponse(groupe);

            return ResponseEntity.ok(ApisResponse.success(response, "Groupe mis à jour avec succès")
                    .withPath(httpRequest.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(
                            ApisResponse.<GroupeResponse>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                                    .withPath(path)
                    );
        }
    }

    @Operation(summary = "Supprimer un groupe")
    @DeleteMapping("/groups/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<Void>> deleteGroupe(
            @Parameter(description = "ID du groupe") @PathVariable Long id,
            HttpServletRequest request) {

        Oustaz oustaz = getCurrentOustaz();
        final String path = request.getRequestURI();
        try {
            messagingService.deleteGroupe(id, oustaz);
            return ResponseEntity.ok(
                    ApisResponse.<Void>success(null, "Groupe supprimé avec succès")
                            .withPath(path)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(
                            ApisResponse.<Void>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                                    .withPath(path)
                    );
        }
    }

    @Operation(summary = "Obtenir un groupe par ID")
    @GetMapping("/groups/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<GroupeResponse>> getGroupe(
            @Parameter(description = "ID du groupe") @PathVariable Long id,
            HttpServletRequest request) {
        final String path = request.getRequestURI();
        try {
            Groupe groupe = messagingService.findGroupeById(id);
            GroupeResponse response = messagingService.toGroupeResponse(groupe);

            return ResponseEntity.ok(ApisResponse.success(response, "Groupe trouvé avec succès")
                    .withPath(request.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(
                            ApisResponse.<GroupeResponse>notFound(
                                    e.getMessage() != null ? e.getMessage() : "Groupe introuvable avec l'ID: " + id
                            ).withPath(path)
                    );
        }
    }

    @Operation(summary = "Obtenir mes groupes")
    @GetMapping("/groups/my")
    @PreAuthorize("hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<Page<GroupeResponse>>> getMesGroupes(
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable,
            HttpServletRequest request) {

        Oustaz oustaz = getCurrentOustaz();

        Page<Groupe> groupes = messagingService.findGroupesByOustaz(oustaz, pageable);
        Page<GroupeResponse> responses = groupes.map(messagingService::toGroupeResponse);

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("Vous avez %d groupe(s)", responses.getTotalElements()))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Obtenir les groupes actifs/inactifs")
    @GetMapping("/groups/status/{actif}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<List<GroupeResponse>>> getGroupesByStatus(
            @Parameter(description = "Statut actif") @PathVariable Boolean actif,
            HttpServletRequest request) {

        List<Groupe> groupes = messagingService.findGroupesByStatus(actif);
        List<GroupeResponse> responses = groupes.stream()
                .map(messagingService::toGroupeResponse)
                .collect(Collectors.toList());

        String statusLabel = actif ? "actifs" : "inactifs";
        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("%d groupe(s) %s trouvé(s)", responses.size(), statusLabel))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Rechercher des groupes par mot-clé")
    @GetMapping("/groups/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<Page<GroupeResponse>>> searchGroupes(
            @Parameter(description = "Mot-clé de recherche") @RequestParam String keyword,
            @PageableDefault(size = 10, sort = "nom") Pageable pageable,
            HttpServletRequest request) {

        Page<Groupe> groupes = messagingService.searchGroupes(keyword, pageable);
        Page<GroupeResponse> responses = groupes.map(messagingService::toGroupeResponse);

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("%d groupe(s) trouvé(s) pour: %s", responses.getTotalElements(), keyword))
                .withPath(request.getRequestURI()));
    }

    // =============================================================================
    // GESTION DES MEMBRES DES GROUPES
    // =============================================================================

    @Operation(summary = "Ajouter un Talibé à un groupe")
    @PostMapping("/groups/{groupeId}/members/{talibeId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<GroupeResponse>> ajouterTalibeAuGroupe(
            @Parameter(description = "ID du groupe") @PathVariable Long groupeId,
            @Parameter(description = "ID du Talibé") @PathVariable Long talibeId,
            HttpServletRequest request) {

        Oustaz oustaz = getCurrentOustaz();
        final String path = request.getRequestURI();
        try {
            Groupe groupe = messagingService.ajouterTalibeAuGroupe(groupeId, talibeId, oustaz);
            GroupeResponse response = messagingService.toGroupeResponse(groupe);

            return ResponseEntity.ok(ApisResponse.success(response, "Talibé ajouté au groupe avec succès")
                    .withPath(request.getRequestURI()));

        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(
                            ApisResponse.<GroupeResponse>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                                    .withPath(path)
                    );
        }
    }

    @Operation(summary = "Retirer un Talibé d'un groupe")
    @DeleteMapping("/groups/{groupeId}/members/{talibeId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<GroupeResponse>> retirerTalibeduGroupe(
            @Parameter(description = "ID du groupe") @PathVariable Long groupeId,
            @Parameter(description = "ID du Talibé") @PathVariable Long talibeId,
            HttpServletRequest request) {

        Oustaz oustaz = getCurrentOustaz();
        final String path = request.getRequestURI();
        try {
            Groupe groupe = messagingService.retirerTalibeduGroupe(groupeId, talibeId, oustaz);
            GroupeResponse response = messagingService.toGroupeResponse(groupe);

            return ResponseEntity.ok(ApisResponse.success(response, "Talibé retiré du groupe avec succès")
                    .withPath(request.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(
                            ApisResponse.<GroupeResponse>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                                    .withPath(path)
                    );
        }
    }

    @Operation(summary = "Ajouter plusieurs Talibés à un groupe")
    @PostMapping("/groups/{groupeId}/members/batch")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<GroupeResponse>> ajouterPlusieursTalibes(
            @Parameter(description = "ID du groupe") @PathVariable Long groupeId,
            @RequestBody List<Long> talibesIds,
            HttpServletRequest request) {

        Oustaz oustaz = getCurrentOustaz();
        final String path = request.getRequestURI();
        try {
            Groupe groupe = messagingService.ajouterPlusieursTalibes(groupeId, talibesIds, oustaz);
            GroupeResponse response = messagingService.toGroupeResponse(groupe);

            return ResponseEntity.ok(ApisResponse.success(response,
                            String.format("%d Talibé(s) ajouté(s) au groupe avec succès", talibesIds.size()))
                    .withPath(request.getRequestURI()));

        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(
                            ApisResponse.<GroupeResponse>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                                    .withPath(path)
                    );
        }
    }

    @Operation(summary = "Obtenir les messages d'un groupe")
    @GetMapping("/groups/{groupeId}/messages")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<Page<MessageResponse>>> getMessagesGroupe(
            @Parameter(description = "ID du groupe") @PathVariable Long groupeId,
            @PageableDefault(size = 20, sort = "dateEnvoi") Pageable pageable,
            HttpServletRequest request) {
        final String path = request.getRequestURI();
        try {
            Page<Message> messages = messagingService.findMessagesGroupe(groupeId, pageable);
            Page<MessageResponse> responses = messages.map(messagingService::toResponse);

            return ResponseEntity.ok(ApisResponse.success(responses,
                            String.format("%d message(s) trouvé(s) dans le groupe", responses.getTotalElements()))
                    .withPath(request.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(
                            ApisResponse.<Page<MessageResponse>>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                                    .withPath(path)
                    );
        }
    }

    // =============================================================================
    // STATISTIQUES ET RAPPORTS
    // =============================================================================

    @Operation(summary = "Obtenir les statistiques de messagerie")
    @GetMapping("/stats/messages")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<MessagingStatsResponse>> getMessagingStats(
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();

        MessagingStatsResponse stats = messagingService.getMessagingStats(utilisateur);

        return ResponseEntity.ok(ApisResponse.success(stats, "Statistiques récupérées avec succès")
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Obtenir les statistiques par type de message")
    @GetMapping("/stats/types")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<List<TypeStatsResponse>>> getStatsParType(
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();

        List<TypeStatsResponse> stats = messagingService.getStatisticsByType(utilisateur);

        return ResponseEntity.ok(ApisResponse.success(stats, "Statistiques par type récupérées avec succès")
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Obtenir l'activité de messagerie par jour")
    @GetMapping("/stats/daily")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<List<DailyActivityResponse>>> getActiviteQuotidienne(
            @Parameter(description = "Nombre de jours") @RequestParam(defaultValue = "30") int nombreJours,
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();

        List<DailyActivityResponse> stats = messagingService.getDailyActivity(utilisateur, nombreJours);

        return ResponseEntity.ok(ApisResponse.success(stats,
                        String.format("Activité des %d derniers jours récupérée", nombreJours))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Obtenir les types de messages disponibles")
    @GetMapping("/types")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<List<MessageType>>> getTypesMessages(
            HttpServletRequest request) {

        List<MessageType> types = Arrays.asList(MessageType.values());

        return ResponseEntity.ok(ApisResponse.success(types, "Types de messages récupérés")
                .withPath(request.getRequestURI()));
    }

    // =============================================================================
    // MÉTHODES UTILITAIRES PRIVÉES
    // =============================================================================

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (User) auth.getPrincipal();
    }

    private Oustaz getCurrentOustaz() {
        User user = getCurrentUser();
        if (user instanceof Oustaz) {
            return (Oustaz) user;
        }

        String username = user.getUsername();
        return oustazService.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Oustaz introuvable"));
    }

    // =============================================================================
    // CLASSES INTERNES POUR LES STATISTIQUES
    // =============================================================================

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class MessagingStatsResponse {
        private Integer messagesEnvoyes;
        private Integer messagesRecus;
        private Integer messagesNonLus;
        private Integer nombreGroupes;
        private Integer nombreGroupesActifs;
        private Integer totalTalibes;
        private LocalDateTime derniereActivite;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class TypeStatsResponse {
        private MessageType type;
        private Long count;
        private Double pourcentage;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class DailyActivityResponse {
        private LocalDate date;
        private Long messagesEnvoyes;
        private Long messagesRecus;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    @Getter
    public static class MessageDestinataireResponse {
        private Long id;
        private MessageResponse message;
        private LocalDateTime dateReception;
        private LocalDateTime dateLecture;
        private Boolean lu;
        private Boolean recu;
    }



}
