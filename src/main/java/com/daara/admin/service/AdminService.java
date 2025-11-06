package com.daara.admin.service;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import com.daara.admin.dto.CreateDaaraRequest;
import com.daara.admin.dto.CreateOustazRequest;
import com.daara.admin.dto.DaaraResponse;
import com.daara.admin.repository.DaaraRepository;
import com.daara.common.dto.PageResponse;
import com.daara.common.entity.*;
import com.daara.common.enums.UserRole;
import com.daara.common.enums.UserStatus;
import com.daara.common.exception.BadRequestException;
import com.daara.common.exception.ResourceNotFoundException;
import com.daara.security.CustomUserDetailsService;
import com.daara.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service d'administration pour la gestion des Daaras et comptes Oustaz.
 * Implémente toutes les fonctionnalités réservées aux Super Administrateurs.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AdminService {

    private final DaaraRepository daaraRepository;
    private final PasswordEncoder passwordEncoder;
    private final CustomUserDetailsService userDetailsService;

    @PersistenceContext
    private EntityManager entityManager;

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    // =============================================================================
    // GESTION DES DAARAS
    // =============================================================================

    /**
     * Crée un nouveau Daara
     */
    public DaaraResponse createDaara(CreateDaaraRequest request) {
        log.info("Création d'un nouveau Daara: {}", request.getNom());

        // Vérifier que le nom n'existe pas déjà
        if (daaraRepository.existsByNomIgnoreCase(request.getNom())) {
            throw BadRequestException.invalidData("Un Daara avec ce nom existe déjà");
        }

        Daara daara = new Daara();
        daara.setNom(request.getNom());
        daara.setLocalisation(request.getLocalisation());
        daara.setDescription(request.getDescription());
        daara.setTelephone(request.getTelephone());
        daara.setEmail(request.getEmail());
        daara.setNombreMaxTalibes(request.getNombreMaxTalibes());
        daara.setStatut(UserStatus.ACTIF);

        Daara savedDaara = daaraRepository.save(daara);

        // Journaliser l'action
        logAdminActivity("CREATION_DAARA", String.format("Création du Daara '%s'", savedDaara.getNom()));

        log.info("Daara créé avec succès: ID {}, Nom '{}'", savedDaara.getId(), savedDaara.getNom());

        return mapToResponse(savedDaara);
    }

    /**
     * Récupère tous les Daaras avec filtres optionnels
     */
    @Transactional(readOnly = true)
    public PageResponse<DaaraResponse> getAllDaaras(Pageable pageable, UserStatus statut, String nom) {
        log.debug("Récupération des Daaras - Statut: {}, Nom: {}", statut, nom);

        Page<Daara> daaras = daaraRepository.findAllWithFilters(statut, nom, pageable);

        List<DaaraResponse> responses = daaras.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return new PageResponse<>(responses, pageable, daaras.getTotalElements());
    }

    /**
     * Récupère un Daara par son ID
     */
    @Transactional(readOnly = true)
    public DaaraResponse getDaaraById(Long daaraId) {
        log.debug("Récupération du Daara ID: {}", daaraId);

        Daara daara = daaraRepository.findById(daaraId)
                .orElseThrow(() -> ResourceNotFoundException.daaraNotFound(daaraId));

        return mapToResponse(daara);
    }

    /**
     * Met à jour un Daara
     */
    public DaaraResponse updateDaara(Long daaraId, CreateDaaraRequest request) {
        log.info("Mise à jour du Daara ID: {}", daaraId);

        Daara daara = daaraRepository.findById(daaraId)
                .orElseThrow(() -> ResourceNotFoundException.daaraNotFound(daaraId));

        // Vérifier l'unicité du nom si changé
        if (!daara.getNom().equalsIgnoreCase(request.getNom()) &&
                daaraRepository.existsByNomIgnoreCase(request.getNom())) {
            throw BadRequestException.invalidData("Un Daara avec ce nom existe déjà");
        }

        String oldName = daara.getNom();
        daara.setNom(request.getNom());
        daara.setLocalisation(request.getLocalisation());
        daara.setDescription(request.getDescription());
        daara.setTelephone(request.getTelephone());
        daara.setEmail(request.getEmail());
        daara.setNombreMaxTalibes(request.getNombreMaxTalibes());

        Daara savedDaara = daaraRepository.save(daara);

        // Journaliser l'action
        logAdminActivity("MODIFICATION_DAARA",
                String.format("Modification du Daara '%s' (ancien nom: '%s')", savedDaara.getNom(), oldName));

        log.info("Daara mis à jour avec succès: ID {}", savedDaara.getId());

        return mapToResponse(savedDaara);
    }

    /**
     * Change le statut d'un Daara
     */
    public void changeDaaraStatus(Long daaraId, UserStatus newStatus) {
        log.info("Changement de statut du Daara ID: {} vers {}", daaraId, newStatus);

        Daara daara = daaraRepository.findById(daaraId)
                .orElseThrow(() -> ResourceNotFoundException.daaraNotFound(daaraId));

        UserStatus oldStatus = daara.getStatut();
        daara.setStatut(newStatus);
        daaraRepository.save(daara);

        // Journaliser l'action
        logAdminActivity("CHANGEMENT_STATUT_DAARA",
                String.format("Changement de statut du Daara '%s': %s → %s",
                        daara.getNom(), oldStatus, newStatus));

        log.info("Statut du Daara '{}' changé de {} à {}", daara.getNom(), oldStatus, newStatus);
    }

    /**
     * Supprime un Daara (avec vérifications)
     */
    public void deleteDaara(Long daaraId) {
        log.warn("Tentative de suppression du Daara ID: {}", daaraId);

        Daara daara = daaraRepository.findById(daaraId)
                .orElseThrow(() -> ResourceNotFoundException.daaraNotFound(daaraId));

        // Vérifier qu'il n'y a pas d'Oustazs associés
        long oustazCount = entityManager.createQuery(
                        "SELECT COUNT(o) FROM Oustaz o WHERE o.daara.id = :daaraId", Long.class)
                .setParameter("daaraId", daaraId)
                .getSingleResult();

        if (oustazCount > 0) {
            throw BadRequestException.invalidData(
                    String.format("Impossible de supprimer le Daara '%s': %d Oustaz(s) y sont assignés",
                            daara.getNom(), oustazCount));
        }

        String daaraName = daara.getNom();
        daaraRepository.delete(daara);

        // Journaliser l'action
        logAdminActivity("SUPPRESSION_DAARA", String.format("Suppression du Daara '%s'", daaraName));

        log.warn("Daara '{}' supprimé définitivement", daaraName);
    }

    // =============================================================================
    // GESTION DES COMPTES OUSTAZ
    // =============================================================================

    /**
     * Crée un nouveau compte Oustaz
     */
    public Map<String, Object> createOustaz(CreateOustazRequest request) {
        log.info("Création d'un compte Oustaz: {} pour le Daara ID: {}",
                request.getUsername(), request.getDaaraId());

        // Vérifier que le Daara existe
        Daara daara = daaraRepository.findById(request.getDaaraId())
                .orElseThrow(() -> ResourceNotFoundException.daaraNotFound(request.getDaaraId()));

        // Vérifier l'unicité du username et email
        if (userDetailsService.existsByUsername(request.getUsername())) {
            throw BadRequestException.invalidData("Ce nom d'utilisateur est déjà utilisé");
        }

        if (request.getEmail() != null && userDetailsService.existsByEmail(request.getEmail())) {
            throw BadRequestException.invalidData("Cette adresse email est déjà utilisée");
        }

        // Générer un mot de passe temporaire
        String temporaryPassword = generateTemporaryPassword();

        // Créer l'Oustaz
        Oustaz oustaz = new Oustaz();
        oustaz.setUsername(request.getUsername());
        oustaz.setPassword(passwordEncoder.encode(temporaryPassword));
        oustaz.setNom(request.getNom());
        oustaz.setPrenom(request.getPrenom());
        oustaz.setEmail(request.getEmail());
        oustaz.setTelephone(request.getTelephone());
        oustaz.setRole(UserRole.OUSTAZ);
        oustaz.setStatut(UserStatus.ACTIF);
        oustaz.setDaara(daara);
        oustaz.setSpecialite(request.getSpecialite());
        oustaz.setBiographie(request.getBiographie());
        oustaz.setAnneesExperience(request.getAnneesExperience());
        oustaz.setEnabled(true);
        oustaz.setAccountNonExpired(true);
        oustaz.setAccountNonLocked(true);
        oustaz.setCredentialsNonExpired(false); // Forcer le changement au premier login

        Oustaz savedOustaz = entityManager.merge(oustaz);
        entityManager.flush();

        // Journaliser l'action
        logAdminActivity("CREATION_OUSTAZ",
                String.format("Création du compte Oustaz '%s' pour le Daara '%s'",
                        savedOustaz.getUsername(), daara.getNom()));

        log.info("Compte Oustaz créé avec succès: ID {}, Username '{}'",
                savedOustaz.getId(), savedOustaz.getUsername());

        // Retourner les informations importantes
        Map<String, Object> result = new HashMap<>();
        result.put("oustaz", mapOustazToResponse(savedOustaz));
        result.put("temporaryPassword", temporaryPassword);
        result.put("mustChangePassword", true);

        return result;
    }

    /**
     * Récupère tous les Oustazs avec filtres
     */
    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getAllOustazs(Pageable pageable, Long daaraId,
                                                           UserStatus statut, String nom) {
        log.debug("Récupération des Oustazs - Daara: {}, Statut: {}, Nom: {}", daaraId, statut, nom);

        StringBuilder jpql = new StringBuilder("SELECT o FROM Oustaz o WHERE 1=1");
        Map<String, Object> parameters = new HashMap<>();

        if (daaraId != null) {
            jpql.append(" AND o.daara.id = :daaraId");
            parameters.put("daaraId", daaraId);
        }

        if (statut != null) {
            jpql.append(" AND o.statut = :statut");
            parameters.put("statut", statut);
        }

        if (nom != null && !nom.trim().isEmpty()) {
            jpql.append(" AND (LOWER(o.nom) LIKE LOWER(:nom) OR LOWER(o.prenom) LIKE LOWER(:nom) OR LOWER(o.username) LIKE LOWER(:nom))");
            parameters.put("nom", "%" + nom.trim() + "%");
        }

        jpql.append(" ORDER BY o.nom, o.prenom");

        var query = entityManager.createQuery(jpql.toString(), Oustaz.class);
        parameters.forEach(query::setParameter);

        // Pagination manuelle
        List<Oustaz> allOustazs = query.getResultList();
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allOustazs.size());
        List<Oustaz> pagedOustazs = allOustazs.subList(start, end);

        List<Map<String, Object>> responses = pagedOustazs.stream()
                .map(this::mapOustazToResponse)
                .collect(Collectors.toList());

        return new PageResponse<>(responses, pageable, allOustazs.size());
    }

    /**
     * Récupère un Oustaz par son ID
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getOustazById(Long oustazId) {
        log.debug("Récupération de l'Oustaz ID: {}", oustazId);

        Oustaz oustaz = entityManager.find(Oustaz.class, oustazId);
        if (oustaz == null) {
            throw ResourceNotFoundException.oustazNotFound(oustazId);
        }

        return mapOustazToResponse(oustaz);
    }

    /**
     * Réinitialise le mot de passe d'un Oustaz
     */
    public Map<String, String> resetOustazPassword(Long oustazId) {
        log.info("Réinitialisation du mot de passe de l'Oustaz ID: {}", oustazId);

        Oustaz oustaz = entityManager.find(Oustaz.class, oustazId);
        if (oustaz == null) {
            throw ResourceNotFoundException.oustazNotFound(oustazId);
        }

        String newPassword = generateTemporaryPassword();
        oustaz.setPassword(passwordEncoder.encode(newPassword));
        oustaz.setCredentialsNonExpired(false); // Forcer le changement
        oustaz.resetFailedLoginAttempts(); // Réinitialiser les tentatives échouées

        entityManager.merge(oustaz);

        // Journaliser l'action
        logAdminActivity("RESET_PASSWORD_OUSTAZ",
                String.format("Réinitialisation du mot de passe de l'Oustaz '%s'", oustaz.getUsername()));

        log.info("Mot de passe réinitialisé pour l'Oustaz '{}'", oustaz.getUsername());

        Map<String, String> result = new HashMap<>();
        result.put("newPassword", newPassword);
        result.put("username", oustaz.getUsername());
        result.put("mustChangePassword", "true");

        return result;
    }

    /**
     * Change le statut d'un Oustaz
     */
    public void changeOustazStatus(Long oustazId, UserStatus newStatus) {
        log.info("Changement de statut de l'Oustaz ID: {} vers {}", oustazId, newStatus);

        Oustaz oustaz = entityManager.find(Oustaz.class, oustazId);
        if (oustaz == null) {
            throw ResourceNotFoundException.oustazNotFound(oustazId);
        }

        UserStatus oldStatus = oustaz.getStatut();
        oustaz.setStatut(newStatus);

        // Désactiver le compte si suspendu
        if (newStatus == UserStatus.SUSPENDU) {
            oustaz.setEnabled(false);
        } else if (newStatus == UserStatus.ACTIF) {
            oustaz.setEnabled(true);
        }

        entityManager.merge(oustaz);

        // Journaliser l'action
        logAdminActivity("CHANGEMENT_STATUT_OUSTAZ",
                String.format("Changement de statut de l'Oustaz '%s': %s → %s",
                        oustaz.getUsername(), oldStatus, newStatus));

        log.info("Statut de l'Oustaz '{}' changé de {} à {}", oustaz.getUsername(), oldStatus, newStatus);
    }

    /**
     * Réassigne un Oustaz à un autre Daara
     */
    public void reassignOustaz(Long oustazId, Long newDaaraId) {
        log.info("Réassignation de l'Oustaz ID: {} vers le Daara ID: {}", oustazId, newDaaraId);

        Oustaz oustaz = entityManager.find(Oustaz.class, oustazId);
        if (oustaz == null) {
            throw ResourceNotFoundException.oustazNotFound(oustazId);
        }

        Daara newDaara = daaraRepository.findById(newDaaraId)
                .orElseThrow(() -> ResourceNotFoundException.daaraNotFound(newDaaraId));

        // Vérifier qu'il n'a pas de Talibés assignés
        long talibeCount = entityManager.createQuery(
                        "SELECT COUNT(t) FROM Talibe t WHERE t.oustaz.id = :oustazId", Long.class)
                .setParameter("oustazId", oustazId)
                .getSingleResult();

        if (talibeCount > 0) {
            throw BadRequestException.invalidData(
                    String.format("Impossible de réassigner l'Oustaz '%s': %d Talibé(s) lui sont assignés",
                            oustaz.getUsername(), talibeCount));
        }

        String oldDaaraName = oustaz.getDaara().getNom();
        oustaz.setDaara(newDaara);
        entityManager.merge(oustaz);

        // Journaliser l'action
        logAdminActivity("REASSIGNATION_OUSTAZ",
                String.format("Réassignation de l'Oustaz '%s': '%s' → '%s'",
                        oustaz.getUsername(), oldDaaraName, newDaara.getNom()));

        log.info("Oustaz '{}' réassigné de '{}' vers '{}'",
                oustaz.getUsername(), oldDaaraName, newDaara.getNom());
    }

    // =============================================================================
    // STATISTIQUES ET RAPPORTS
    // =============================================================================

    /**
     * Récupère les statistiques globales du système
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getSystemStatistics() {
        log.debug("Génération des statistiques système");

        Map<String, Object> stats = new HashMap<>();

        // Statistiques des Daaras
        stats.put("totalDaaras", daaraRepository.count());
        stats.put("daarasActifs", daaraRepository.countByStatut(UserStatus.ACTIF));

        // Statistiques des Oustazs
        Long totalOustazs = entityManager.createQuery(
                        "SELECT COUNT(o) FROM Oustaz o", Long.class)
                .getSingleResult();
        stats.put("totalOustazs", totalOustazs);

        Long oustazActifs = entityManager.createQuery(
                        "SELECT COUNT(o) FROM Oustaz o WHERE o.statut = :statut", Long.class)
                .setParameter("statut", UserStatus.ACTIF)
                .getSingleResult();
        stats.put("oustazActifs", oustazActifs);

        // Statistiques des Talibés
        Long totalTalibes = entityManager.createQuery(
                        "SELECT COUNT(t) FROM Talibe t", Long.class)
                .getSingleResult();
        stats.put("totalTalibes", totalTalibes);

        Long talibesActifs = entityManager.createQuery(
                        "SELECT COUNT(t) FROM Talibe t WHERE t.statut = :statut", Long.class)
                .setParameter("statut", UserStatus.ACTIF)
                .getSingleResult();
        stats.put("talibesActifs", talibesActifs);

        // Statistiques des progressions
        Long totalProgressions = entityManager.createQuery(
                        "SELECT COUNT(p) FROM Progression p", Long.class)
                .getSingleResult();
        stats.put("totalProgressions", totalProgressions);

        // Top 5 des Daaras par nombre d'Oustazs
        List<Object[]> topDaaras = entityManager.createQuery(
                        "SELECT d.nom, COUNT(o) as count FROM Daara d LEFT JOIN d.oustazs o " +
                                "GROUP BY d.id, d.nom ORDER BY count DESC", Object[].class)
                .setMaxResults(5)
                .getResultList();

        List<Map<String, Object>> daaraStats = topDaaras.stream()
                .map(row -> Map.of("nom", row[0], "nombreOustazs", row[1]))
                .collect(Collectors.toList());
        stats.put("topDaarasByOustazs", daaraStats);

        stats.put("dateGeneration", LocalDateTime.now());

        return stats;
    }

    /**
     * Récupère les statistiques d'un Daara spécifique
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getDaaraStatistics(Long daaraId) {
        log.debug("Génération des statistiques du Daara ID: {}", daaraId);

        Daara daara = daaraRepository.findById(daaraId)
                .orElseThrow(() -> ResourceNotFoundException.daaraNotFound(daaraId));

        Map<String, Object> stats = new HashMap<>();
        stats.put("daara", mapToResponse(daara));

        // Nombre d'Oustazs
        Long nombreOustazs = entityManager.createQuery(
                        "SELECT COUNT(o) FROM Oustaz o WHERE o.daara.id = :daaraId", Long.class)
                .setParameter("daaraId", daaraId)
                .getSingleResult();
        stats.put("nombreOustazs", nombreOustazs);

        // Nombre de Talibés
        Long nombreTalibes = entityManager.createQuery(
                        "SELECT COUNT(t) FROM Talibe t WHERE t.oustaz.daara.id = :daaraId", Long.class)
                .setParameter("daaraId", daaraId)
                .getSingleResult();
        stats.put("nombreTalibes", nombreTalibes);

        // Nombre de progressions
        Long nombreProgressions = entityManager.createQuery(
                        "SELECT COUNT(p) FROM Progression p WHERE p.talibe.oustaz.daara.id = :daaraId", Long.class)
                .setParameter("daaraId", daaraId)
                .getSingleResult();
        stats.put("nombreProgressions", nombreProgressions);

        stats.put("dateGeneration", LocalDateTime.now());

        return stats;
    }

    /**
     * Récupère les activités récentes
     */
    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getRecentActivities(Pageable pageable, String actionType) {
        log.debug("Récupération des activités récentes - Type: {}", actionType);

        StringBuilder jpql = new StringBuilder("SELECT j FROM JournalActivite j WHERE 1=1");
        Map<String, Object> parameters = new HashMap<>();

        if (actionType != null && !actionType.trim().isEmpty()) {
            jpql.append(" AND j.action LIKE :actionType");
            parameters.put("actionType", "%" + actionType.trim() + "%");
        }

        jpql.append(" ORDER BY j.timestamp DESC");

        var query = entityManager.createQuery(jpql.toString(), JournalActivite.class);
        parameters.forEach(query::setParameter);

        // Pagination manuelle
        List<JournalActivite> allActivities = query.setMaxResults(1000).getResultList(); // Limiter à 1000
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allActivities.size());
        List<JournalActivite> pagedActivities = allActivities.subList(start, end);

        List<Map<String, Object>> responses = pagedActivities.stream()
                .map(this::mapActivityToResponse)
                .collect(Collectors.toList());

        return new PageResponse<>(responses, pageable, allActivities.size());
    }

    // =============================================================================
    // MÉTHODES UTILITAIRES
    // =============================================================================

    /**
     * Génère un mot de passe temporaire sécurisé
     */
    private String generateTemporaryPassword() {
        StringBuilder password = new StringBuilder(12);
        for (int i = 0; i < 12; i++) {
            password.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }
        return password.toString();
    }

    /**
     * Journalise une action administrative
     */
    private void logAdminActivity(String action, String details) {
        User currentUser = SecurityUtils.getCurrentUserOrThrow();

        JournalActivite activity = new JournalActivite();
        activity.setUtilisateur(currentUser);
        activity.setAction(action);
        activity.setDetails(details);
        activity.setTimestamp(LocalDateTime.now());

        entityManager.persist(activity);
    }

    /**
     * Mappe un Daara vers DaaraResponse
     */
    private DaaraResponse mapToResponse(Daara daara) {
        DaaraResponse response = new DaaraResponse();
        response.setId(daara.getId());
        response.setNom(daara.getNom());
        response.setLocalisation(daara.getLocalisation());
        response.setDescription(daara.getDescription());
        response.setTelephone(daara.getTelephone());
        response.setEmail(daara.getEmail());
        response.setNombreMaxTalibes(daara.getNombreMaxTalibes());
        response.setStatut(daara.getStatut());
        response.setCreatedAt(daara.getCreatedAt());
        response.setUpdatedAt(daara.getUpdatedAt());

        // Compter les Oustazs
        if (daara.getOustazs() != null) {
            response.setNombreOustazs(daara.getOustazs().size());
        } else {
            Long count = entityManager.createQuery(
                            "SELECT COUNT(o) FROM Oustaz o WHERE o.daara.id = :daaraId", Long.class)
                    .setParameter("daaraId", daara.getId())
                    .getSingleResult();
            response.setNombreOustazs(count.intValue());
        }

        return response;
    }

    /**
     * Mappe un Oustaz vers Map
     */
    private Map<String, Object> mapOustazToResponse(Oustaz oustaz) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", oustaz.getId());
        response.put("username", oustaz.getUsername());
        response.put("nom", oustaz.getNom());
        response.put("prenom", oustaz.getPrenom());
        response.put("fullName", oustaz.getFullName());
        response.put("email", oustaz.getEmail());
        response.put("telephone", oustaz.getTelephone());
        response.put("statut", oustaz.getStatut());
        response.put("specialite", oustaz.getSpecialite());
        response.put("biographie", oustaz.getBiographie());
        response.put("anneesExperience", oustaz.getAnneesExperience());
        response.put("lastLogin", oustaz.getLastLogin());
        response.put("createdAt", oustaz.getCreatedAt());
        response.put("enabled", oustaz.getEnabled());

        if (oustaz.getDaara() != null) {
            Map<String, Object> daaraInfo = new HashMap<>();
            daaraInfo.put("id", oustaz.getDaara().getId());
            daaraInfo.put("nom", oustaz.getDaara().getNom());
            daaraInfo.put("localisation", oustaz.getDaara().getLocalisation());
            response.put("daara", daaraInfo);
        }

        // Compter les Talibés
        Long talibeCount = entityManager.createQuery(
                        "SELECT COUNT(t) FROM Talibe t WHERE t.oustaz.id = :oustazId", Long.class)
                .setParameter("oustazId", oustaz.getId())
                .getSingleResult();
        response.put("nombreTalibes", talibeCount);

        return response;
    }

    /**
     * Mappe une activité vers Map
     */
    private Map<String, Object> mapActivityToResponse(JournalActivite activity) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", activity.getId());
        response.put("action", activity.getAction());
        response.put("details", activity.getDetails());
        response.put("timestamp", activity.getTimestamp());

        if (activity.getUtilisateur() != null) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", activity.getUtilisateur().getId());
            userInfo.put("username", activity.getUtilisateur().getUsername());
            userInfo.put("nom", activity.getUtilisateur().getFullName());
            userInfo.put("role", activity.getUtilisateur().getRole());
            response.put("utilisateur", userInfo);
        }

        return response;
    }
}
