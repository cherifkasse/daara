package com.daara.messaging.service;

import com.daara.common.entity.*;
import com.daara.common.enums.MessageType;
import com.daara.messaging.controller.MessagingController;
import com.daara.messaging.dto.*;
import com.daara.messaging.repository.GroupeRepository;
import com.daara.messaging.repository.MessageDestinataireRepository;
import com.daara.messaging.repository.MessageRepository;
import com.daara.pedagogy.repository.TalibeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service pour la gestion de la messagerie.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class MessagingService {

    private final MessageRepository messageRepository;
    private final GroupeRepository groupeRepository;
    private final TalibeRepository talibeRepository;
    private final MessageDestinataireRepository messageDestinataireRepository;

    /**
     * Envoie un nouveau message
     */
    @Transactional
    public Message envoyerMessage(User emetteur, MessageRequest request) {
        log.info("Envoi d'un message par {}: {}", emetteur.getUsername(), request.getType());

        // Validation
        if (!request.hasValidDestination()) {
            throw new IllegalArgumentException("Aucune destination spécifiée pour le message");
        }

        if (!request.hasContent()) {
            throw new IllegalArgumentException("Le message doit avoir un contenu ou un média");
        }

        Message message = new Message();
        message.setEmetteur(emetteur);
        message.setType(request.getType());
        message.setContenu(request.getContenu());
        message.setSujet(request.getSujet());
        message.setMessageUrgent(request.getMessageUrgent());
        message.setAccuseReception(request.getAccuseReception());
        message.setExpireAt(request.getExpireAt());

        // Gestion du média (si implémenté)
        if (request.getMediaId() != null) {
            // À implémenter selon votre logique de gestion des médias
            // Media media = mediaService.findById(request.getMediaId());
            // message.setMedia(media);
        }

        // Gestion des destinataires
        if (request.getGroupeId() != null) {
            // Message de groupe
            Groupe groupe = groupeRepository.findById(request.getGroupeId())
                    .orElseThrow(() -> new IllegalArgumentException("Groupe introuvable: " + request.getGroupeId()));
            message.setGroupe(groupe);
        } else if (request.getDestinatairesIds() != null && !request.getDestinatairesIds().isEmpty()) {
            // Messages individuels multiples
            for (Long destinataireId : request.getDestinatairesIds()) {
                User destinataire = talibeRepository.findById(destinataireId)
                        .map(t -> (User) t)
                        .orElseThrow(() -> new IllegalArgumentException("Destinataire introuvable: " + destinataireId));
                message.addDestinataire(destinataire);
            }
        }

        Message savedMessage = messageRepository.save(message);
        log.info("Message envoyé avec succès: {}", savedMessage.getId());

        return savedMessage;
    }

    /**
     * Marque un message comme lu par un utilisateur
     */
    @Transactional
    public void marquerCommeLu(Long messageId, User utilisateur) {
        log.debug("Marquage du message {} comme lu par {}", messageId, utilisateur.getUsername());

        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message introuvable: " + messageId));

        // Trouver le MessageDestinataire correspondant
        message.getDestinataires().stream()
                .filter(md -> md.getDestinataire().getId().equals(utilisateur.getId()))
                .findFirst()
                .ifPresent(md -> {
                    md.setLu(true);
                    md.setDateLecture(LocalDateTime.now());
                });

        messageRepository.save(message);
    }

    /**
     * Trouve les messages envoyés par un utilisateur
     */
    public Page<Message> findMessagesEnvoyes(User emetteur, Pageable pageable) {
        return messageRepository.findByEmetteur(emetteur, pageable);
    }
    /**
     * Trouve les messages recus par un utilisateur
     */
    public Page<MessageDestinataire> findMessagesRecus(User destinataire, Pageable pageable) {
        return messageDestinataireRepository.findByDestinataire(destinataire, pageable);
    }

    /**
     * Trouve les messages non lus d'un utilisateur
     */
    public List<Message> findMessagesNonLus(User utilisateur) {
        return messageRepository.findMessagesNonLus(utilisateur);
    }

    public MessagingController.MessageDestinataireResponse toMessageDestinataireResponse(MessageDestinataire messageDestinataire) {
        return MessagingController.MessageDestinataireResponse.builder()
                .message(toResponse(messageDestinataire.getMessage()))
                .dateReception(messageDestinataire.getDateReception())
                .dateLecture(messageDestinataire.getDateLecture())
                .lu(messageDestinataire.getLu())
                .build();
    }

    /**
     * Compte les messages non lus d'un utilisateur
     */
    public long countMessagesNonLus(User utilisateur) {
        return messageRepository.countMessagesNonLus(utilisateur);
    }

    /**
     * Trouve les messages d'un groupe
     */
    public Page<Message> findMessagesGroupe(Long groupeId, Pageable pageable) {
        Groupe groupe = groupeRepository.findById(groupeId)
                .orElseThrow(() -> new IllegalArgumentException("Groupe introuvable: " + groupeId));
        return messageRepository.findByGroupe(groupe, pageable);
    }

    /**
     * Marque tous les messages d'un émetteur comme lus pour un destinataire
     */
    @Transactional
    public int marquerTousMessagesCommeLus(User destinataire, Long emetteurId) {
        log.debug("Marquage de tous les messages de l'émetteur {} comme lus pour {}", emetteurId, destinataire.getUsername());

        // Récupérer l'émetteur
        User emetteur = talibeRepository.findById(emetteurId)
                .map(t -> (User) t)
                .orElseThrow(() -> new IllegalArgumentException("Émetteur introuvable: " + emetteurId));

        // Utiliser le repository MessageDestinataire pour marquer tous les messages comme lus
        return messageDestinataireRepository.marquerMessagesCommeLus(destinataire, emetteur, LocalDateTime.now());
    }
    /**
     * Trouve un message par ID
     */
    public Message findMessageById(Long messageId) {
        return messageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message introuvable avec l'ID: " + messageId));
    }
    /**
     * Recherche de messages par contenu
     */
    public List<Message> searchMessages(String keyword) {
        return messageRepository.searchByContenu(keyword);
    }

    /**
     * Chercher dans les messages
     */
    public Page<Message> searchMessages(String keyword, Pageable pageable) {
        return messageRepository.searchByContenu(keyword, pageable);
    }

    /**
     * Trouve les groupes par statut (actif/inactif)
     */
    public List<Groupe> findGroupesByStatus(Boolean actif) {
        if (actif) {
            return groupeRepository.findGroupesActifs();
        } else {
            return groupeRepository.findGroupesInactifs();
        }
    }

    /**
     * Trouve les messages dans une période donnée
     */
    public List<Message> findMessagesByPeriod(LocalDateTime dateDebut, LocalDateTime dateFin) {
        return messageRepository.findByDateEnvoiBetweenOrderByDateEnvoiDesc(dateDebut, dateFin);
    }

    /**
     * Trouve la conversation entre deux utilisateurs
     */
    public Page<Message> findConversation(User user1, User user2, Pageable pageable) {
        return messageRepository.findConversation(user1, user2, pageable);
    }

    /**
     * Trouve les derniers messages de chaque conversation d'un utilisateur
     */
    public List<ConversationResponse> findConversationsUtilisateur(User utilisateur) {
        List<Message> dernierMessages = messageRepository.findDerniersMessagesConversations(utilisateur.getId());

        return dernierMessages.stream()
                .map(message -> {
                    User interlocuteur = message.getEmetteur().getId().equals(utilisateur.getId())
                            ? getFirstDestinataire(message)
                            : message.getEmetteur();

                    return ConversationResponse.builder()
                            .interlocuteur(toUserSummaryResponse(interlocuteur))
                            .dernierMessage(toConversationMessageSummary(message))
                            .messagesNonLus(0) // À calculer si nécessaire
                            .derniereActivite(message.getDateEnvoi())
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * Crée un nouveau groupe de discussion
     */
    @Transactional
    public Groupe creerGroupe(Oustaz oustaz, GroupeRequest request) {
        log.info("Création d'un groupe par {}: {}", oustaz.getUsername(), request.getNom());

        // Vérifier l'unicité du nom pour cet Oustaz
        if (groupeRepository.existsByOustazAndNom(oustaz, request.getNom())) {
            throw new IllegalArgumentException("Un groupe avec ce nom existe déjà pour cet Oustaz");
        }

        Groupe groupe = new Groupe();
        groupe.setNom(request.getNom());
        groupe.setDescription(request.getDescription());
        groupe.setNiveau(request.getNiveau());
        groupe.setCouleurGroupe(request.getCouleurGroupe());
        groupe.setOustaz(oustaz);
        groupe.setActif(request.getActif());
        groupe.setNombreMaxTalibes(request.getNombreMaxTalibes());

        // Ajouter les Talibés
        if (request.getTalibesIds() != null && !request.getTalibesIds().isEmpty()) {
            List<Talibe> talibes = talibeRepository.findAllById(request.getTalibesIds());

            // Vérifier que tous les Talibés appartiennent à cet Oustaz
            for (Talibe talibe : talibes) {
                if (!talibe.getOustaz().getId().equals(oustaz.getId())) {
                    throw new IllegalArgumentException("Le Talibé " + talibe.getFullName() + " n'appartient pas à cet Oustaz");
                }
                groupe.addTalibe(talibe);
            }
        }

        Groupe savedGroupe = groupeRepository.save(groupe);
        log.info("Groupe créé avec succès: {}", savedGroupe.getId());

        return savedGroupe;
    }

    /**
     * Met à jour un groupe
     */
    @Transactional
    public Groupe updateGroupe(Long id, GroupeRequest request, Oustaz oustaz) {
        log.info("Mise à jour du groupe ID: {}", id);

        Groupe groupe = groupeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Groupe introuvable: " + id));

        // Vérifier que l'Oustaz est bien le propriétaire du groupe
        if (!groupe.getOustaz().getId().equals(oustaz.getId())) {
            throw new IllegalArgumentException("Vous n'êtes pas autorisé à modifier ce groupe");
        }

        // Vérifier l'unicité du nom si modifié
        if (!groupe.getNom().equalsIgnoreCase(request.getNom()) &&
                groupeRepository.existsByOustazAndNom(oustaz, request.getNom())) {
            throw new IllegalArgumentException("Un groupe avec ce nom existe déjà");
        }

        groupe.setNom(request.getNom());
        groupe.setDescription(request.getDescription());
        groupe.setNiveau(request.getNiveau());
        groupe.setCouleurGroupe(request.getCouleurGroupe());
        groupe.setActif(request.getActif());
        groupe.setNombreMaxTalibes(request.getNombreMaxTalibes());

        // Mettre à jour les Talibés si nécessaire
        if (request.getTalibesIds() != null) {
            // Retirer tous les Talibés actuels
            List<Talibe> currentTalibes = new ArrayList<>(groupe.getTalibes());
            for (Talibe talibe : currentTalibes) {
                groupe.removeTalibe(talibe);
            }

            // Ajouter les nouveaux Talibés
            List<Talibe> newTalibes = talibeRepository.findAllById(request.getTalibesIds());
            for (Talibe talibe : newTalibes) {
                if (!talibe.getOustaz().getId().equals(oustaz.getId())) {
                    throw new IllegalArgumentException("Le Talibé " + talibe.getFullName() + " n'appartient pas à cet Oustaz");
                }
                groupe.addTalibe(talibe);
            }
        }

        return groupeRepository.save(groupe);
    }

    /**
     * Supprime un groupe
     */
    @Transactional
    public void deleteGroupe(Long id, Oustaz oustaz) {
        log.info("Suppression du groupe ID: {}", id);

        Groupe groupe = groupeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Groupe introuvable: " + id));

        if (!groupe.getOustaz().getId().equals(oustaz.getId())) {
            throw new IllegalArgumentException("Vous n'êtes pas autorisé à supprimer ce groupe");
        }

        groupeRepository.delete(groupe);
        log.info("Groupe supprimé avec succès: {}", id);
    }

    /**
     * Ajoute un Talibé à un groupe
     */
    @Transactional
    public Groupe ajouterTalibeAuGroupe(Long groupeId, Long talibeId, Oustaz oustaz) {
        log.info("Ajout du Talibé {} au groupe {}", talibeId, groupeId);

        Groupe groupe = groupeRepository.findById(groupeId)
                .orElseThrow(() -> new IllegalArgumentException("Groupe introuvable: " + groupeId));

        if (!groupe.getOustaz().getId().equals(oustaz.getId())) {
            throw new IllegalArgumentException("Vous n'êtes pas autorisé à modifier ce groupe");
        }

        if (!groupe.canAddTalibe()) {
            throw new IllegalStateException("Le groupe est inactif ou complet");
        }

        Talibe talibe = talibeRepository.findById(talibeId)
                .orElseThrow(() -> new IllegalArgumentException("Talibé introuvable: " + talibeId));

        if (!talibe.getOustaz().getId().equals(oustaz.getId())) {
            throw new IllegalArgumentException("Ce Talibé n'appartient pas à cet Oustaz");
        }

        groupe.addTalibe(talibe);
        return groupeRepository.save(groupe);
    }


    /**
     * Retire un Talibé d'un groupe
     */
    @Transactional
    public Groupe retirerTalibeduGroupe(Long groupeId, Long talibeId, Oustaz oustaz) {
        log.info("Retrait du Talibé {} du groupe {}", talibeId, groupeId);

        Groupe groupe = groupeRepository.findById(groupeId)
                .orElseThrow(() -> new IllegalArgumentException("Groupe introuvable: " + groupeId));

        if (!groupe.getOustaz().getId().equals(oustaz.getId())) {
            throw new IllegalArgumentException("Vous n'êtes pas autorisé à modifier ce groupe");
        }

        Talibe talibe = talibeRepository.findById(talibeId)
                .orElseThrow(() -> new IllegalArgumentException("Talibé introuvable: " + talibeId));

        groupe.removeTalibe(talibe);
        return groupeRepository.save(groupe);  // ✅ Retourne le groupe maintenant
    }

    /**
     * Ajoute plusieurs Talibés à un groupe
     */
    @Transactional
    public Groupe ajouterPlusieursTalibes(Long groupeId, List<Long> talibesIds, Oustaz oustaz) {
        log.info("Ajout de {} Talibé(s) au groupe {}", talibesIds.size(), groupeId);

        Groupe groupe = groupeRepository.findById(groupeId)
                .orElseThrow(() -> new IllegalArgumentException("Groupe introuvable: " + groupeId));

        if (!groupe.getOustaz().getId().equals(oustaz.getId())) {
            throw new IllegalArgumentException("Vous n'êtes pas autorisé à modifier ce groupe");
        }

        if (!groupe.getActif()) {
            throw new IllegalStateException("Le groupe est inactif");
        }

        // Vérifier la capacité du groupe
        if (groupe.getNombreMaxTalibes() != null &&
                (groupe.getNombreTalibes() + talibesIds.size()) > groupe.getNombreMaxTalibes()) {
            throw new IllegalStateException("Le groupe n'a pas assez de place pour tous ces Talibés");
        }

        // Ajouter chaque Talibé
        for (Long talibeId : talibesIds) {
            Talibe talibe = talibeRepository.findById(talibeId)
                    .orElseThrow(() -> new IllegalArgumentException("Talibé introuvable: " + talibeId));

            if (!talibe.getOustaz().getId().equals(oustaz.getId())) {
                throw new IllegalArgumentException("Le Talibé " + talibe.getFullName() + " n'appartient pas à cet Oustaz");
            }

            // Vérifier si le Talibé n'est pas déjà dans le groupe
            if (!groupe.getTalibes().contains(talibe)) {
                groupe.addTalibe(talibe);
            }
        }

        return groupeRepository.save(groupe);
    }
    /**
     * Obtient les statistiques de messagerie pour un utilisateur
     */
    public MessagingController.MessagingStatsResponse getMessagingStats(User utilisateur) {
        log.debug("Récupération des statistiques de messagerie pour {}", utilisateur.getUsername());

        // Statistiques des messages
        long messagesEnvoyes = messageRepository.countByEmetteur(utilisateur);
        long messagesRecus = messageDestinataireRepository.countByDestinataire(utilisateur);
        long messagesNonLus = messageDestinataireRepository.countMessagesNonLus(utilisateur);

        // Statistiques des groupes (si c'est un Oustaz)
        int nombreGroupes = 0;
        int nombreGroupesActifs = 0;
        int totalTalibes = 0;
        LocalDateTime derniereActivite = null;

        if (utilisateur instanceof Oustaz) {
            Oustaz oustaz = (Oustaz) utilisateur;
            nombreGroupes = (int) groupeRepository.countByOustaz(oustaz);
            nombreGroupesActifs = (int) groupeRepository.countByOustazAndActif(oustaz, true);
            Long totalTalibesLong = groupeRepository.getTotalTalibesInGroupes(oustaz);
            totalTalibes = totalTalibesLong != null ? totalTalibesLong.intValue() : 0;

            // Dernière activité = dernier message envoyé
            List<Message> dernierMessages = messageRepository.findTop10ByOrderByDateEnvoiDesc();
            derniereActivite = dernierMessages.stream()
                    .filter(m -> m.getEmetteur().equals(utilisateur))
                    .findFirst()
                    .map(Message::getDateEnvoi)
                    .orElse(null);
        }

        return MessagingController.MessagingStatsResponse.builder()
                .messagesEnvoyes((int) messagesEnvoyes)
                .messagesRecus((int) messagesRecus)
                .messagesNonLus((int) messagesNonLus)
                .nombreGroupes(nombreGroupes)
                .nombreGroupesActifs(nombreGroupesActifs)
                .totalTalibes(totalTalibes)
                .derniereActivite(derniereActivite)
                .build();
    }

    /**
     * Obtient les statistiques par type de message
     */
    public List<MessagingController.TypeStatsResponse> getStatisticsByType(User utilisateur) {
        List<Object[]> stats = messageRepository.getStatistiquesParType(utilisateur);
        long totalMessages = messageRepository.countByEmetteur(utilisateur);

        return stats.stream()
                .map(stat -> {
                    MessageType type = (MessageType) stat[0];
                    Long count = (Long) stat[1];
                    Double pourcentage = totalMessages > 0 ? (count.doubleValue() / totalMessages * 100) : 0.0;

                    return MessagingController.TypeStatsResponse.builder()
                            .type(type)
                            .count(count)
                            .pourcentage(Math.round(pourcentage * 100.0) / 100.0)
                            .build();
                })
                .collect(Collectors.toList());
    }
    /**
     * Obtient l'activité quotidienne sur N jours
     */
    public List<MessagingController.DailyActivityResponse> getDailyActivity(User utilisateur, int nombreJours) {
        List<Object[]> dailyStats = messageRepository.getStatistiquesMessagesParJour(utilisateur);

        return dailyStats.stream()
                .limit(nombreJours)
                .map(stat -> {
                    LocalDate date = ((java.sql.Date) stat[0]).toLocalDate();
                    Long messagesEnvoyes = (Long) stat[1];

                    // Pour les messages reçus, on pourrait avoir une autre requête
                    // Pour l'instant, on met 0 ou on peut calculer différemment
                    Long messagesRecus = 0L;

                    return MessagingController.DailyActivityResponse.builder()
                            .date(date)
                            .messagesEnvoyes(messagesEnvoyes)
                            .messagesRecus(messagesRecus)
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * Trouve tous les groupes d'un Oustaz
     */
    public List<Groupe> findGroupesByOustaz(Oustaz oustaz) {
        return groupeRepository.findByOustazOrderByCreatedAtDesc(oustaz);
    }

    /**
     * Trouve tous les groupes d'un Oustaz avec pagination
     */
    public Page<Groupe> findGroupesByOustaz(Oustaz oustaz, Pageable pageable) {
        return groupeRepository.findByOustaz(oustaz, pageable);
    }

    /**
     * Recherche de groupes par nom
     */
    public List<Groupe> searchGroupes(String keyword) {
        return groupeRepository.searchByNom(keyword);
    }
    /**
     * Recherche de groupes par nom avec pagination
     */
    public Page<Groupe> searchGroupes(String keyword, Pageable pageable) {
        return groupeRepository.searchByNom(keyword, pageable);
    }

    /**
     * Trouve un groupe par ID
     */
    public Groupe findGroupeById(Long id) {
        return groupeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Groupe introuvable: " + id));
    }

    /**
     * Convertit un Message en MessageResponse
     */
    public MessageResponse toResponse(Message message) {
        if (message == null) return null;

        // Conversion des destinataires
        List<MessageResponse.DestinataireResponse> destinataires = message.getDestinataires().stream()
                .map(this::toDestinataireResponse)
                .collect(Collectors.toList());

        return MessageResponse.builder()
                .id(message.getId())
                .contenu(message.getContenu())
                .sujet(message.getSujet())
                .type(message.getType())
                .emetteur(toUserSummaryResponse(message.getEmetteur()))
                .destinataires(destinataires)
                .groupe(message.getGroupe() != null ? toGroupeSummaryResponse(message.getGroupe()) : null)
                .media(message.getMedia() != null ? toMediaSummaryResponse(message.getMedia()) : null)
                .dateEnvoi(message.getDateEnvoi())
                .messageUrgent(message.getMessageUrgent())
                .accuseReception(message.getAccuseReception())
                .expireAt(message.getExpireAt())
                .expired(message.isExpired())
                .nombreDestinataires(message.getNombreDestinaires())
                .nombreLus(message.getNombreLus())
                .createdAt(message.getCreatedAt())
                .build();
    }

    /**
     * Convertit un Groupe en GroupeResponse
     */
    public GroupeResponse toGroupeResponse(Groupe groupe) {
        if (groupe == null) return null;

        // Calcul des statistiques
        GroupeResponse.GroupeStatsResponse stats = buildGroupeStats(groupe);

        return GroupeResponse.builder()
                .id(groupe.getId())
                .nom(groupe.getNom())
                .description(groupe.getDescription())
                .niveau(groupe.getNiveau())
                .couleurGroupe(groupe.getCouleurGroupe())
                .oustaz(toOustazSummaryResponse(groupe.getOustaz()))
                .talibes(groupe.getTalibes().stream()
                        .map(this::toTalibeSummaryResponse)
                        .collect(Collectors.toList()))
                .nombreTalibes(groupe.getNombreTalibes())
                .nombreMaxTalibes(groupe.getNombreMaxTalibes())
                .actif(groupe.getActif())
                .complet(groupe.isFull())
                .peutAjouter(groupe.canAddTalibe())
                .createdAt(groupe.getCreatedAt())
                .updatedAt(groupe.getUpdatedAt())
                .statistiques(stats)
                .build();
    }

    // Méthodes utilitaires privées
    private MessageResponse.DestinataireResponse toDestinataireResponse(MessageDestinataire md) {
        return MessageResponse.DestinataireResponse.builder()
                .destinataire(toUserSummaryResponse(md.getDestinataire()))
                .dateReception(md.getDateReception())
                .dateLecture(md.getDateLecture())
                .lu(md.getLu())
                .build();
    }

    private MessageResponse.UserSummaryResponse toUserSummaryResponse(User user) {
        if (user == null) return null;
        return MessageResponse.UserSummaryResponse.builder()
                .id(user.getId())
                .nomComplet(user.getFullName())
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }

    private GroupeSummaryResponse toGroupeSummaryResponse(Groupe groupe) {
        if (groupe == null) return null;
        return GroupeSummaryResponse.builder()
                .id(groupe.getId())
                .nom(groupe.getNom())
                .niveau(groupe.getNiveau())
                .nombreMembers(groupe.getNombreTalibes())
                .couleurGroupe(groupe.getCouleurGroupe())
                .actif(groupe.getActif())
                .build();
    }

    private MessageResponse.MediaSummaryResponse toMediaSummaryResponse(Media media) {
        if (media == null) return null;
        return MessageResponse.MediaSummaryResponse.builder()
                .id(media.getId())
                .type(media.getType().getLibelle())
                .url(media.getThumbnailUrl())
                .taille(media.getTaille())
                .nomFichier(media.getNom())
                .build();
    }

    private com.daara.pedagogy.dto.OustazSummaryResponse toOustazSummaryResponse(Oustaz oustaz) {
        if (oustaz == null) return null;
        return com.daara.pedagogy.dto.OustazSummaryResponse.builder()
                .id(oustaz.getId())
                .nomComplet(oustaz.getFullName())
                .specialite(oustaz.getSpecialite())
                .email(oustaz.getEmail())
                .telephone(oustaz.getTelephone())
                .build();
    }

    private com.daara.pedagogy.dto.TalibeSummaryResponse toTalibeSummaryResponse(Talibe talibe) {
        if (talibe == null) return null;
        return com.daara.pedagogy.dto.TalibeSummaryResponse.builder()
                .id(talibe.getId())
                .nomComplet(talibe.getFullName())
                .niveau(talibe.getNiveau())
                .age(talibe.getAge())
                .build();
    }

    private ConversationResponse.MessageSummaryResponse toConversationMessageSummary(Message message) {
        if (message == null) return null;
        return ConversationResponse.MessageSummaryResponse.builder()
                .id(message.getId())
                .contenu(message.getContenu())
                .sujet(message.getSujet())
                .type(message.getType().name())
                .emetteur(toUserSummaryResponse(message.getEmetteur()))
                .dateEnvoi(message.getDateEnvoi())
                .hasMedia(message.hasMedia())
                .build();
    }

    private User getFirstDestinataire(Message message) {
        return message.getDestinataires().isEmpty() ? null :
                message.getDestinataires().get(0).getDestinataire();
    }

    private GroupeResponse.GroupeStatsResponse buildGroupeStats(Groupe groupe) {
        int totalMessages = groupe.getMessages() != null ? groupe.getMessages().size() : 0;

        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime debutJour = maintenant.toLocalDate().atStartOfDay();
        LocalDateTime debutSemaine = maintenant.minusDays(7);

        long messagesAujourdhui = 0;
        long messagesSemaine = 0;
        LocalDateTime dernierMessage = null;

        if (groupe.getMessages() != null) {
            messagesAujourdhui = groupe.getMessages().stream()
                    .filter(m -> m.getDateEnvoi().isAfter(debutJour))
                    .count();

            messagesSemaine = groupe.getMessages().stream()
                    .filter(m -> m.getDateEnvoi().isAfter(debutSemaine))
                    .count();

            dernierMessage = groupe.getMessages().stream()
                    .map(Message::getDateEnvoi)
                    .max(LocalDateTime::compareTo)
                    .orElse(null);
        }

        return GroupeResponse.GroupeStatsResponse.builder()
                .totalMessages(totalMessages)
                .messagesAujourdhui((int) messagesAujourdhui)
                .messagesSemaine((int) messagesSemaine)
                .dernierMessage(dernierMessage)
                .build();
    }
}
