package com.daara.pedagogy.service;

import com.daara.common.entity.Oustaz;
import com.daara.common.entity.Talibe;
import com.daara.common.entity.User;
import com.daara.common.enums.UserRole;
import com.daara.common.enums.UserStatus;
import com.daara.pedagogy.dto.TalibeRequest;
import com.daara.pedagogy.dto.TalibeResponse;
import com.daara.pedagogy.dto.TalibeSummaryResponse;
import com.daara.pedagogy.repository.OustazRepository;
import com.daara.pedagogy.repository.ProgressionRepository;
import com.daara.pedagogy.repository.SessionRecitationRepository;
import com.daara.pedagogy.repository.TalibeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des Talibés.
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
public class TalibeService {

    private final TalibeRepository talibeRepository;
    private final OustazRepository oustazRepository;
    private final ProgressionRepository progressionRepository;
    private final SessionRecitationRepository sessionRecitationRepository;
    private final PasswordEncoder passwordEncoder;
    private final OustazService oustazService;

    /**
     * Crée un nouveau Talibé
     */
    @Transactional
    public Talibe createTalibe(TalibeRequest request) {
        log.info("Création d'un nouveau Talibé: {}", request.getUsername());

        // Vérifier que l'Oustaz existe
        Oustaz oustaz = oustazRepository.findById(request.getOustazId())
                .orElseThrow(() -> new IllegalArgumentException("Oustaz introuvable avec l'ID: " + request.getOustazId()));

        // Vérifier l'unicité du nom d'utilisateur
        if (talibeRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Le nom d'utilisateur existe déjà: " + request.getUsername());
        }

        Talibe talibe = new Talibe();
        talibe.setUsername(request.getUsername());
        talibe.setPassword(passwordEncoder.encode(request.getPassword()));
        talibe.setNom(request.getNom());
        talibe.setPrenom(request.getPrenom());
        talibe.setEmail(request.getEmail());
        talibe.setTelephone(request.getTelephone());
        talibe.setAge(request.getAge());
        talibe.setDateNaissance(request.getDateNaissance());
        talibe.setNiveau(request.getNiveau());
        talibe.setContactParent(request.getContactParent());
        talibe.setAdresse(request.getAdresse());
        talibe.setOustaz(oustaz);
        talibe.setRole(UserRole.TALIBE);
        talibe.setStatut(UserStatus.ACTIF);

        Talibe savedTalibe = talibeRepository.save(talibe);
        log.info("Talibé créé avec succès: {}", savedTalibe.getId());

        return savedTalibe;
    }

    /**
     * Met à jour un Talibé
     */
    @Transactional
    public Talibe updateTalibe(Long id, TalibeRequest request) {
        log.info("Mise à jour du Talibé ID: {}", id);

        Talibe talibe = talibeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Talibé introuvable avec l'ID: " + id));

        // Vérifier l'unicité du nom d'utilisateur si modifié
        if (!talibe.getUsername().equals(request.getUsername()) &&
                talibeRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Le nom d'utilisateur existe déjà: " + request.getUsername());
        }

        // Vérifier que l'Oustaz existe si modifié
        if (!talibe.getOustaz().getId().equals(request.getOustazId())) {
            Oustaz oustaz = oustazRepository.findById(request.getOustazId())
                    .orElseThrow(() -> new IllegalArgumentException("Oustaz introuvable avec l'ID: " + request.getOustazId()));
            talibe.setOustaz(oustaz);
        }

        talibe.setUsername(request.getUsername());
        talibe.setNom(request.getNom());
        talibe.setPrenom(request.getPrenom());
        talibe.setEmail(request.getEmail());
        talibe.setTelephone(request.getTelephone());
        talibe.setAge(request.getAge());
        talibe.setDateNaissance(request.getDateNaissance());
        talibe.setNiveau(request.getNiveau());
        talibe.setContactParent(request.getContactParent());
        talibe.setAdresse(request.getAdresse());

        // Mettre à jour le mot de passe si fourni
        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            talibe.setPassword(passwordEncoder.encode(request.getPassword()));
            talibe.setPasswordChangedAt(LocalDateTime.now());
        }

        return talibeRepository.save(talibe);
    }

    /**
     * Supprime un Talibé (soft delete)
     */
    @Transactional
    public void deleteTalibe(Long id) {
        log.info("Suppression du Talibé ID: {}", id);

        Talibe talibe = talibeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Talibé introuvable avec l'ID: " + id));

        talibe.setStatut(UserStatus.ARCHIVE);
        talibeRepository.save(talibe);

        log.info("Talibé supprimé avec succès: {}", id);
    }

    /**
     * Trouve un Talibé par ID
     */
    public Optional<Talibe> findById(Long id) {
        return talibeRepository.findById(id);
    }

    /**
     * Trouve tous les Talibés d'un Oustaz
     */
    public List<Talibe> findByOustaz(Oustaz oustaz) {
        return talibeRepository.findByOustazAndStatut(oustaz, UserStatus.ACTIF);
    }

    /**
     * Trouve tous les Talibés d'un Oustaz avec pagination
     */
    public Page<Talibe> findByOustaz(Oustaz oustaz, Pageable pageable) {
        return talibeRepository.findByOustazAndStatut(oustaz, UserStatus.ACTIF, pageable);
    }

    /**
     * Recherche de Talibés par mot-clé
     */
    public Page<Talibe> searchTalibes(String keyword, Pageable pageable) {
        return talibeRepository.searchByKeyword(keyword, UserStatus.ACTIF, pageable);
    }

    /**
     * Trouve les Talibés par niveau
     */
    public List<Talibe> findByNiveau(String niveau) {
        return talibeRepository.findByNiveauAndStatut(niveau, UserStatus.ACTIF);
    }

    /**
     * Compte les Talibés d'un Oustaz
     */
    public long countByOustaz(Oustaz oustaz) {
        return talibeRepository.countByOustazAndStatut(oustaz, UserStatus.ACTIF);
    }

    /**
     * Convertit un Talibé en réponse complète
     */
    public TalibeResponse toResponse(Talibe talibe) {
        if (talibe == null) return null;

        TalibeResponse.TalibeStatsResponse stats = buildTalibeStats(talibe);

        return TalibeResponse.builder()
                .id(talibe.getId())
                .username(talibe.getUsername())
                .nomComplet(talibe.getFullName())
                .nom(talibe.getNom())
                .prenom(talibe.getPrenom())
                .email(talibe.getEmail())
                .telephone(talibe.getTelephone())
                .age(talibe.getAge())
                .dateNaissance(talibe.getDateNaissance())
                .niveau(talibe.getNiveau())
                .contactParent(talibe.getContactParent())
                .adresse(talibe.getAdresse())
                .dateInscription(talibe.getDateInscription())
                .statut(talibe.getStatut())
                .oustaz(oustazService.toSummaryResponse(talibe.getOustaz()))
                .statistiques(stats)
                .createdAt(talibe.getCreatedAt())
                .updatedAt(talibe.getUpdatedAt())
                .build();
    }

    /**
     * Convertit un Talibé en DTO résumé
     */
    public TalibeSummaryResponse toSummaryResponse(Talibe talibe) {
        if (talibe == null) return null;

        return TalibeSummaryResponse.builder()
                .id(talibe.getId())
                .nomComplet(talibe.getFullName())
                .niveau(talibe.getNiveau())
                .age(talibe.getAge())
                .build();
    }

    /**
     * Construit les statistiques d'un Talibé
     */
    private TalibeResponse.TalibeStatsResponse buildTalibeStats(Talibe talibe) {
        // Statistiques des progressions
        List<Object[]> progressionStats = progressionRepository.getStatistiquesByTalibe(talibe.getOustaz())
                .stream()
                .filter(stat -> stat[0].equals(talibe.getNom()) && stat[1].equals(talibe.getPrenom()))
                .toList();

        // Statistiques des sessions
        long totalSessions = sessionRecitationRepository.countByTalibe(talibe);
        Long tempsTotalMinutes = sessionRecitationRepository.getTempsTotalByTalibe(talibe);

        // Dernière activité
        LocalDateTime derniereActivite = talibe.getSessionsRecitation().stream()
                .map(session -> session.getDateSession())
                .max(LocalDateTime::compareTo)
                .orElse(null);

        Integer souratesAssignees = talibe.getProgressions().size();
        Long souratesCompletees = talibe.getProgressions().stream()
                .filter(p -> p.getPourcentage() == 100)
                .count();

        Double progressionMoyenne = talibe.getProgressions().stream()
                .mapToInt(p -> p.getPourcentage())
                .average()
                .orElse(0.0);

        return TalibeResponse.TalibeStatsResponse.builder()
                .souratesAssignees(souratesAssignees)
                .souratesCompletees(souratesCompletees.intValue())
                .totalSessions((int) totalSessions)
                .tempsTotalMinutes(tempsTotalMinutes != null ? tempsTotalMinutes.intValue() : 0)
                .progressionMoyenne(progressionMoyenne)
                .derniereActivite(derniereActivite)
                .build();
    }
}
