package com.daara.pedagogy.service;

import com.daara.common.entity.Progression;
import com.daara.common.entity.Sourate;
import com.daara.common.entity.Talibe;
import com.daara.common.enums.ProgressionStatus;
import com.daara.pedagogy.dto.ProgressionResponse;
import com.daara.pedagogy.repository.ProgressionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des Progressions.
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
public class ProgressionService {

    private final ProgressionRepository progressionRepository;
    private final TalibeService talibeService;
    private final SourateService sourateService;

    /**
     * Assigne une Sourate à un Talibé
     */
    @Transactional
    public Progression assignerSourate(Long talibeId, Long sourateId) {
        log.info("Attribution de la Sourate {} au Talibé {}", sourateId, talibeId);

        Talibe talibe = talibeService.findById(talibeId)
                .orElseThrow(() -> new IllegalArgumentException("Talibé introuvable avec l'ID: " + talibeId));

        Sourate sourate = sourateService.findById(sourateId)
                .orElseThrow(() -> new IllegalArgumentException("Sourate introuvable avec l'ID: " + sourateId));

        // Vérifier si une progression existe déjà
        Optional<Progression> existingProgression = progressionRepository.findByTalibeAndSourate(talibe, sourate);
        if (existingProgression.isPresent()) {
            throw new IllegalStateException("Une progression existe déjà pour ce Talibé et cette Sourate");
        }

        Progression progression = new Progression();
        progression.setTalibe(talibe);
        progression.setSourate(sourate);
        progression.setStatut(ProgressionStatus.NON_EVALUE);
        progression.setPourcentage(0);
        progression.setDateDebut(LocalDateTime.now());
        progression.setNombreSessions(0);
        progression.setTempsTotalMinutes(0);

        Progression savedProgression = progressionRepository.save(progression);
        log.info("Sourate assignée avec succès: progression ID {}", savedProgression.getId());

        return savedProgression;
    }

    /**
     * Met à jour le statut d'une progression
     */
    @Transactional
    public Progression updateProgressionStatus(Long progressionId, ProgressionStatus statut, String commentaire) {
        log.info("Mise à jour du statut de la progression {} vers {}", progressionId, statut);

        Progression progression = progressionRepository.findById(progressionId)
                .orElseThrow(() -> new IllegalArgumentException("Progression introuvable avec l'ID: " + progressionId));

        progression.setStatut(statut);
        progression.setCommentaire(commentaire);

        if (statut == ProgressionStatus.VALIDE && progression.getPourcentage() == 100) {
            progression.setDateFin(LocalDateTime.now());
        }

        return progressionRepository.save(progression);
    }

    /**
     * Met à jour le pourcentage de progression
     */
    @Transactional
    public Progression updateProgressionPourcentage(Long progressionId, Integer pourcentage) {
        log.info("Mise à jour du pourcentage de la progression {} à {}%", progressionId, pourcentage);

        Progression progression = progressionRepository.findById(progressionId)
                .orElseThrow(() -> new IllegalArgumentException("Progression introuvable avec l'ID: " + progressionId));

        progression.setPourcentage(pourcentage);

        // Si 100%, marquer comme validé
        if (pourcentage == 100) {
            progression.setStatut(ProgressionStatus.VALIDE);
            progression.setDateFin(LocalDateTime.now());
        }

        return progressionRepository.save(progression);
    }

    /**
     * Met à jour les versets validés
     */
    @Transactional
    public Progression updateVersetsValides(Long progressionId, String versetsValides) {
        log.debug("Mise à jour des versets validés pour la progression {}", progressionId);

        Progression progression = progressionRepository.findById(progressionId)
                .orElseThrow(() -> new IllegalArgumentException("Progression introuvable avec l'ID: " + progressionId));

        progression.setVersetsValides(versetsValides);

        return progressionRepository.save(progression);
    }

    /**
     * Incrémente le nombre de sessions et met à jour la dernière récitation
     */
    @Transactional
    public Progression incrementSessions(Long progressionId, int dureeMinutes) {
        log.debug("Incrémentation des sessions pour la progression {}", progressionId);

        Progression progression = progressionRepository.findById(progressionId)
                .orElseThrow(() -> new IllegalArgumentException("Progression introuvable avec l'ID: " + progressionId));

        progression.incrementSessions();
        progression.addTempsEtude(dureeMinutes);

        return progressionRepository.save(progression);
    }

    /**
     * Trouve une progression par ID
     */
    public Optional<Progression> findById(Long id) {
        return progressionRepository.findById(id);
    }

    /**
     * Trouve la progression d'un Talibé pour une Sourate
     */
    public Optional<Progression> findByTalibeAndSourate(Talibe talibe, Sourate sourate) {
        return progressionRepository.findByTalibeAndSourate(talibe, sourate);
    }

    /**
     * Trouve toutes les progressions d'un Talibé
     */
    public List<Progression> findByTalibe(Talibe talibe) {
        return progressionRepository.findByTalibeOrderByDateDebutDesc(talibe);
    }

    /**
     * Trouve toutes les progressions d'un Talibé avec pagination
     */
    public Page<Progression> findByTalibe(Talibe talibe, Pageable pageable) {
        return progressionRepository.findByTalibe(talibe, pageable);
    }

    /**
     * Trouve les progressions par statut
     */
    public List<Progression> findByStatut(ProgressionStatus statut) {
        return progressionRepository.findByStatutOrderByDateDebutDesc(statut);
    }

    /**
     * Trouve les progressions en cours
     */
    public List<Progression> findProgressionsEnCours() {
        return progressionRepository.findProgressionsEnCours(ProgressionStatus.VALIDE);
    }

    /**
     * Supprime une progression
     */
    @Transactional
    public void deleteProgression(Long id) {
        log.info("Suppression de la progression ID: {}", id);

        Progression progression = progressionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Progression introuvable avec l'ID: " + id));

        progressionRepository.delete(progression);
        log.info("Progression supprimée avec succès: {}", id);
    }

    /**
     * Convertit une Progression en réponse DTO
     */
    public ProgressionResponse toResponse(Progression progression) {
        if (progression == null) return null;

        return ProgressionResponse.builder()
                .id(progression.getId())
                .talibe(talibeService.toSummaryResponse(progression.getTalibe()))
                .sourate(sourateService.toSummaryResponse(progression.getSourate()))
                .versetsValides(progression.getVersetsValides())
                .statut(progression.getStatut())
                .pourcentage(progression.getPourcentage())
                .dateDebut(progression.getDateDebut())
                .dateFin(progression.getDateFin())
                .dateDerniereRecitation(progression.getDateDerniereRecitation())
                .commentaire(progression.getCommentaire())
                .nombreSessions(progression.getNombreSessions())
                .tempsTotalMinutes(progression.getTempsTotalMinutes())
                .objectifCompletion(progression.getObjectifCompletion())
                .createdAt(progression.getCreatedAt())
                .isCompleted(progression.isCompleted())
                .isInProgress(progression.isInProgress())
                .build();
    }
}