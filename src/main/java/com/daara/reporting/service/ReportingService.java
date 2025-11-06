package com.daara.reporting.service;

import com.daara.admin.repository.DaaraRepository;
import com.daara.common.dto.PageResponse;
import com.daara.common.entity.Oustaz;
import com.daara.common.entity.Progression;
import com.daara.common.entity.SessionRecitation;
import com.daara.common.entity.Talibe;
import com.daara.common.enums.ProgressionStatus;
import com.daara.common.enums.UserStatus;
import com.daara.common.exception.ResourceNotFoundException;
import com.daara.pedagogy.repository.*;
import com.daara.pedagogy.service.ProgressionService;
import com.daara.pedagogy.service.TalibeService;
import com.daara.reporting.dto.*;
import com.daara.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service principal pour la génération de rapports et tableaux de bord.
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
public class ReportingService {

    private final ProgressionRepository progressionRepository;
    private final SessionRecitationRepository sessionRecitationRepository;
    private final TalibeRepository talibeRepository;
    private final OustazRepository oustazRepository;
    private final SourateRepository sourateRepository;
    private final DaaraRepository daaraRepository;
    private final TalibeService talibeService;
    private final ProgressionService progressionService;

    // =============================================================================
    // DASHBOARD ET VUES D'ENSEMBLE
    // =============================================================================

    /**
     * Génère le tableau de bord principal
     */
    public DashboardSummary getDashboardSummary() {
        log.debug("Génération du tableau de bord principal");

        // Appliquer les filtres de sécurité
        Long currentOustazId = SecurityUtils.isOustaz() ? SecurityUtils.getCurrentUserId().orElse(null) : null;

        // Statistiques globales
        long totalTalibes = getTotalTalibesForUser(currentOustazId);
        long totalSourates = sourateRepository.count();
        long totalSessions = getTotalSessionsForUser(currentOustazId);

        // Progressions par statut
        Map<ProgressionStatus, Long> progressionsByStatus = getProgressionsByStatusForUser(currentOustazId);

        // Activité récente
        List<DashboardSummary.RecentActivity> recentActivities = getRecentActivitiesForUser(currentOustazId);

        // Top Talibés
        List<DashboardSummary.TopPerformer> topTalibes = getTopTalibesForUser(currentOustazId);

        // Statistiques de la semaine
        DashboardSummary.WeeklyStats weeklyStats = getWeeklyStatsForUser(currentOustazId);

        return DashboardSummary.builder()
                .totalTalibes((int) totalTalibes)
                .totalSourates((int) totalSourates)
                .totalSessions((int) totalSessions)
                .progressionsByStatus(progressionsByStatus)
                .recentActivities(recentActivities)
                .topPerformers(topTalibes)
                .weeklyStats(weeklyStats)
                .generatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Génère le tableau de bord d'un Oustaz spécifique
     */
    public DashboardSummary getOustazDashboard(Long oustazId) {
        log.debug("Génération du tableau de bord pour l'Oustaz ID: {}", oustazId);

        // Vérification des permissions
        if (SecurityUtils.isOustaz() && !SecurityUtils.getCurrentUserId().equals(Optional.of(oustazId))) {
            throw new ResourceNotFoundException("Accès non autorisé à ce tableau de bord");
        }

        Oustaz oustaz = oustazRepository.findById(oustazId)
                .orElseThrow(() -> new ResourceNotFoundException("Oustaz introuvable avec l'ID: " + oustazId));

        // Génerer le dashboard en filtrant par cet Oustaz
        return getDashboardSummaryForOustaz(oustaz);
    }

    // =============================================================================
    // RAPPORTS DE PROGRESSION
    // =============================================================================

    /**
     * Génère un rapport de progression avec filtres
     */
    public PageResponse<ProgressionReport> getProgressionReport(Pageable pageable, Long oustazId,
                                                                Long sourateId, String statut, LocalDate dateDebut, LocalDate dateFin) {

        log.debug("Génération du rapport de progression avec filtres");

        // Appliquer les filtres de sécurité
        oustazId = applySecurityFilters(oustazId);

        // Récupérer les progressions filtrées
        Page<Progression> progressions = getFilteredProgressions(pageable, oustazId, sourateId, statut, dateDebut, dateFin);

        // Convertir en DTO
        List<ProgressionReport> reports = progressions.getContent().stream()
                .map(this::convertToProgressionReport)
                .collect(Collectors.toList());

        return new PageResponse<>(reports, pageable, progressions.getTotalElements());
    }

    /**
     * Récupère la progression d'un Talibé spécifique
     */
    public List<ProgressionReport> getTalibeProgression(Long talibeId) {
        log.debug("Récupération de la progression du Talibé ID: {}", talibeId);

        Talibe talibe = talibeRepository.findById(talibeId)
                .orElseThrow(() -> new ResourceNotFoundException("Talibé introuvable avec l'ID: " + talibeId));

        // Vérification des permissions
        SecurityUtils.validateTalibeAccess(talibe);

        List<Progression> progressions = progressionRepository.findByTalibeOrderByDateDebutDesc(talibe);

        return progressions.stream()
                .map(this::convertToProgressionReport)
                .collect(Collectors.toList());
    }

    /**
     * Génère les statistiques par Sourate
     */
    public List<SourateStatistics> getSourateStatistics() {
        log.debug("Génération des statistiques par Sourate");

        // Récupérer les statistiques brutes depuis le repository
        List<Object[]> rawStats = progressionRepository.getStatistiquesBySourate();

        return rawStats.stream()
                .map(this::convertToSourateStatistics)
                .collect(Collectors.toList());
    }

    // =============================================================================
    // RAPPORTS D'ACTIVITÉ
    // =============================================================================

    /**
     * Génère un rapport d'activité
     */
    public PageResponse<ActivityReport> getActivityReport(Pageable pageable, Long userId,
                                                          String action, LocalDateTime dateDebut, LocalDateTime dateFin) {

        log.debug("Génération du rapport d'activité avec filtres");

        // TODO: Implémenter la récupération depuis JournalActivite
        // Pour l'instant, retourner une liste vide
        List<ActivityReport> activities = new ArrayList<>();

        return new PageResponse<>(activities, pageable, 0L);
    }

    // =============================================================================
    // HEATMAP DES RÉCITATIONS
    // =============================================================================

    /**
     * Génère la heatmap des récitations
     */
    public RecitationHeatmapReport getRecitationHeatmap(Long oustazId, LocalDate dateDebut, LocalDate dateFin) {
        log.debug("Génération de la heatmap des récitations");

        // Appliquer les filtres de sécurité
        oustazId = applySecurityFilters(oustazId);

        // Définir la période par défaut (30 derniers jours)
        LocalDate endDate = dateFin != null ? dateFin : LocalDate.now();
        LocalDate startDate = dateDebut != null ? dateDebut : endDate.minusDays(30);

        // Récupérer les données de sessions
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        List<SessionRecitation> sessions = sessionRecitationRepository
                .findByDateSessionBetweenOrderByDateSessionDesc(startDateTime, endDateTime);

        // Filtrer par Oustaz si nécessaire
        if (oustazId != null) {
            Oustaz oustaz = oustazRepository.findById(oustazId)
                    .orElseThrow(() -> new ResourceNotFoundException("Oustaz introuvable"));
            Long finalOustazId = oustazId;
            sessions = sessions.stream()
                    .filter(session -> session.getOustaz().getId().equals(finalOustazId))
                    .collect(Collectors.toList());
        }

        // Grouper par jour et heure
        Map<String, Map<Integer, Integer>> heatmapData = generateHeatmapData(sessions, startDate, endDate);

        return RecitationHeatmapReport.builder()
                .dateDebut(startDate)
                .dateFin(endDate)
                .totalSessions(sessions.size())
                .heatmapData(heatmapData)
                .peakHour(findPeakHour(sessions))
                .averageSessionsPerDay(calculateAverageSessionsPerDay(sessions, startDate, endDate))
                .generatedAt(LocalDateTime.now())
                .build();
    }

    // =============================================================================
    // ATTESTATIONS
    // =============================================================================

    /**
     * Génère une attestation pour un Talibé
     */
    @Transactional
    public AttestationReport generateAttestation(Long talibeId, Long sourateId) {
        log.debug("Génération d'attestation pour le Talibé {} - Sourate {}", talibeId, sourateId);

        Talibe talibe = talibeRepository.findById(talibeId)
                .orElseThrow(() -> new ResourceNotFoundException("Talibé introuvable"));

        SecurityUtils.validateTalibeAccess(talibe);

        if (sourateId != null) {
            // Attestation pour une Sourate spécifique
            return generateSourateAttestation(talibe, sourateId);
        } else {
            // Attestation générale
            return generateGeneralAttestation(talibe);
        }
    }

    /**
     * Récupère les attestations d'un Talibé
     */
    public List<AttestationReport> getTalibeAttestations(Long talibeId) {
        log.debug("Récupération des attestations du Talibé {}", talibeId);

        Talibe talibe = talibeRepository.findById(talibeId)
                .orElseThrow(() -> new ResourceNotFoundException("Talibé introuvable"));

        SecurityUtils.validateTalibeAccess(talibe);

        // Récupérer toutes les progressions validées
        List<Progression> progressionsValidees = progressionRepository.findByTalibeOrderByDateDebutDesc(talibe)
                .stream()
                .filter(p -> p.getStatut() == ProgressionStatus.VALIDE && p.getPourcentage() == 100)
                .collect(Collectors.toList());

        return progressionsValidees.stream()
                .map(progression -> convertToAttestationReport(talibe, progression))
                .collect(Collectors.toList());
    }

    // =============================================================================
    // EXPORTS
    // =============================================================================

    /**
     * Exporte un rapport en PDF
     */
    public ExportResponse exportToPdf(ExportRequest request) {
        log.debug("Export PDF demandé - Type: {}", request.getType());

        try {
            byte[] pdfContent = generatePdfContent(request);
            String fileName = generateFileName(request, "pdf");

            // TODO: Sauvegarder le fichier temporairement ou utiliser un service de stockage

            return ExportResponse.builder()
                    .fileName(fileName)
                    .downloadUrl("/api/reporting/export/download/" + fileName)
                    .contentType("application/pdf")
                    .fileSize((long) pdfContent.length)
                    .generatedAt(LocalDateTime.now())
                    .expiresAt(LocalDateTime.now().plusHours(24))
                    .build();

        } catch (Exception e) {
            log.error("Erreur lors de la génération du PDF", e);
            throw new RuntimeException("Erreur lors de la génération du PDF: " + e.getMessage());
        }
    }

    /**
     * Exporte un rapport en CSV
     */
    public ExportResponse exportToCsv(ExportRequest request) {
        log.debug("Export CSV demandé - Type: {}", request.getType());

        try {
            byte[] csvContent = generateCsvContent(request);
            String fileName = generateFileName(request, "csv");

            return ExportResponse.builder()
                    .fileName(fileName)
                    .downloadUrl("/api/reporting/export/download/" + fileName)
                    .contentType("text/csv")
                    .fileSize((long) csvContent.length)
                    .generatedAt(LocalDateTime.now())
                    .expiresAt(LocalDateTime.now().plusHours(24))
                    .build();

        } catch (Exception e) {
            log.error("Erreur lors de la génération du CSV", e);
            throw new RuntimeException("Erreur lors de la génération du CSV: " + e.getMessage());
        }
    }

    /**
     * Télécharge un fichier d'export
     */
    public ExportResponse.FileDownload downloadExport(String fileName) {
        log.debug("Téléchargement du fichier: {}", fileName);

        // TODO: Récupérer le fichier depuis le stockage temporaire
        // Pour l'instant, générer un contenu de démonstration

        String contentType = fileName.endsWith(".pdf") ? "application/pdf" : "text/csv";
        byte[] content = "Contenu de démonstration".getBytes();

        return ExportResponse.FileDownload.builder()
                .content(content)
                .contentType(contentType)
                .build();
    }

    // =============================================================================
    // STATISTIQUES RAPIDES
    // =============================================================================

    /**
     * Récupère les statistiques rapides
     */
    public QuickStats getQuickStats(Long oustazId) {
        log.debug("Génération des statistiques rapides");

        oustazId = applySecurityFilters(oustazId);

        long totalTalibes = getTotalTalibesForUser(oustazId);
        long totalSessions = getTotalSessionsForUser(oustazId);
        double averageProgression = getAverageProgressionForUser(oustazId);
        long sessionsToday = getSessionsTodayForUser(oustazId);

        return QuickStats.builder()
                .totalTalibes((int) totalTalibes)
                .totalSessions((int) totalSessions)
                .averageProgression(averageProgression)
                .sessionsToday((int) sessionsToday)
                .build();
    }

    /**
     * Récupère les tendances hebdomadaires
     */
    public List<TrendData> getWeeklyTrends(Long oustazId) {
        log.debug("Génération des tendances hebdomadaires");

        oustazId = applySecurityFilters(oustazId);

        LocalDate today = LocalDate.now();
        List<TrendData> trends = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            int sessions = getSessionsForDate(oustazId, date);

            trends.add(TrendData.builder()
                    .date(date)
                    .label(date.format(DateTimeFormatter.ofPattern("dd/MM")))
                    .value(sessions)
                    .build());
        }

        return trends;
    }

    // =============================================================================
    // MÉTHODES PRIVÉES UTILITAIRES
    // =============================================================================

    private Long applySecurityFilters(Long oustazId) {
        if (SecurityUtils.isOustaz()) {
            return SecurityUtils.getCurrentUserId().orElse(null);
        }
        return oustazId;
    }

    private long getTotalTalibesForUser(Long oustazId) {
        if (oustazId != null) {
            Oustaz oustaz = oustazRepository.findById(oustazId).orElse(null);
            return oustaz != null ? talibeRepository.countByOustazAndStatut(oustaz, UserStatus.ACTIF) : 0;
        }
        return talibeRepository.count();
    }

    private long getTotalSessionsForUser(Long oustazId) {
        if (oustazId != null) {
            Oustaz oustaz = oustazRepository.findById(oustazId).orElse(null);
            return oustaz != null ? oustaz.getSessionsRecitation().size() : 0;
        }
        return sessionRecitationRepository.count();
    }

    private ProgressionReport convertToProgressionReport(Progression progression) {
        return ProgressionReport.builder()
                .id(progression.getId())
                .talibeNom(progression.getTalibe().getFullName())
                .sourateNom(progression.getSourate().getNom())
                .statut(progression.getStatut())
                .pourcentage(progression.getPourcentage())
                .nombreSessions(progression.getNombreSessions())
                .tempsTotalMinutes(progression.getTempsTotalMinutes())
                .dateDebut(progression.getDateDebut())
                .dateFin(progression.getDateFin())
                .build();
    }

    private SourateStatistics convertToSourateStatistics(Object[] rawStat) {
        return SourateStatistics.builder()
                .sourateNom((String) rawStat[0])
                .totalTalibes(((Number) rawStat[1]).intValue())
                .progressionMoyenne(((Number) rawStat[2]).doubleValue())
                .build();
    }

    private Map<ProgressionStatus, Long> getProgressionsByStatusForUser(Long oustazId) {
        // TODO: Implémenter la logique de récupération des progressions par statut
        Map<ProgressionStatus, Long> result = new HashMap<>();
        result.put(ProgressionStatus.VALIDE, 0L);
        result.put(ProgressionStatus.A_REPRENDRE, 0L);
        result.put(ProgressionStatus.NON_EVALUE, 0L);
        return result;
    }

    private List<DashboardSummary.RecentActivity> getRecentActivitiesForUser(Long oustazId) {
        // TODO: Implémenter la récupération des activités récentes
        return new ArrayList<>();
    }

    private List<DashboardSummary.TopPerformer> getTopTalibesForUser(Long oustazId) {
        // TODO: Implémenter la récupération des top performers
        return new ArrayList<>();
    }

    private DashboardSummary.WeeklyStats getWeeklyStatsForUser(Long oustazId) {
        // TODO: Implémenter les statistiques hebdomadaires
        return DashboardSummary.WeeklyStats.builder()
                .sessionsThisWeek(0)
                .progressionsThisWeek(0)
                .averageScoreThisWeek(0.0)
                .build();
    }

    private DashboardSummary getDashboardSummaryForOustaz(Oustaz oustaz) {
        // Implémenter la logique spécifique à un Oustaz
        return getDashboardSummary(); // Simplified pour l'instant
    }

    private Page<Progression> getFilteredProgressions(Pageable pageable, Long oustazId,
                                                      Long sourateId, String statut, LocalDate dateDebut, LocalDate dateFin) {

        // TODO: Implémenter le filtrage avancé
        if (oustazId != null) {
            Oustaz oustaz = oustazRepository.findById(oustazId).orElse(null);
            if (oustaz != null) {
                return progressionRepository.findByOustaz(oustaz, pageable);
            }
        }

        return progressionRepository.findAll(pageable);
    }

    private Map<String, Map<Integer, Integer>> generateHeatmapData(List<SessionRecitation> sessions,
                                                                   LocalDate startDate, LocalDate endDate) {

        Map<String, Map<Integer, Integer>> heatmap = new LinkedHashMap<>();

        // Initialiser avec tous les jours de la période
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            String dateKey = current.format(DateTimeFormatter.ISO_LOCAL_DATE);
            Map<Integer, Integer> hourlyData = new HashMap<>();
            for (int hour = 0; hour < 24; hour++) {
                hourlyData.put(hour, 0);
            }
            heatmap.put(dateKey, hourlyData);
            current = current.plusDays(1);
        }

        // Remplir avec les données réelles
        sessions.forEach(session -> {
            String dateKey = session.getDateSession().toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
            int hour = session.getDateSession().getHour();

            if (heatmap.containsKey(dateKey)) {
                Map<Integer, Integer> hourlyData = heatmap.get(dateKey);
                hourlyData.put(hour, hourlyData.get(hour) + 1);
            }
        });

        return heatmap;
    }

    private Integer findPeakHour(List<SessionRecitation> sessions) {
        Map<Integer, Long> hourCounts = sessions.stream()
                .collect(Collectors.groupingBy(
                        session -> session.getDateSession().getHour(),
                        Collectors.counting()
                ));

        return hourCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(0);
    }

    private double calculateAverageSessionsPerDay(List<SessionRecitation> sessions, LocalDate startDate, LocalDate endDate) {
        long totalDays = startDate.datesUntil(endDate.plusDays(1)).count();
        return totalDays > 0 ? (double) sessions.size() / totalDays : 0.0;
    }

    private AttestationReport generateSourateAttestation(Talibe talibe, Long sourateId) {
        // TODO: Implémenter la génération d'attestation pour une Sourate spécifique
        return AttestationReport.builder()
                .talibeNom(talibe.getFullName())
                .type("SOURATE")
                .generatedAt(LocalDateTime.now())
                .build();
    }

    private AttestationReport generateGeneralAttestation(Talibe talibe) {
        // TODO: Implémenter la génération d'attestation générale
        return AttestationReport.builder()
                .talibeNom(talibe.getFullName())
                .type("GENERAL")
                .generatedAt(LocalDateTime.now())
                .build();
    }

    private AttestationReport convertToAttestationReport(Talibe talibe, Progression progression) {
        return AttestationReport.builder()
                .talibeNom(talibe.getFullName())
                .sourateNom(progression.getSourate().getNom())
                .type("SOURATE")
                .dateCompletion(progression.getDateFin())
                .pourcentage(progression.getPourcentage())
                .nombreSessions(progression.getNombreSessions())
                .tempsTotalMinutes(progression.getTempsTotalMinutes())
                .generatedAt(LocalDateTime.now())
                .build();
    }

    private byte[] generatePdfContent(ExportRequest request) throws IOException {
        // TODO: Implémenter la génération PDF réelle avec iText ou similaire
        return "Contenu PDF de démonstration".getBytes();
    }

    private byte[] generateCsvContent(ExportRequest request) throws IOException {
        // TODO: Implémenter la génération CSV réelle
        return "Contenu CSV de démonstration".getBytes();
    }

    private String generateFileName(ExportRequest request, String extension) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return String.format("%s_export_%s.%s", request.getType().toLowerCase(), timestamp, extension);
    }

    private double getAverageProgressionForUser(Long oustazId) {
        // TODO: Implémenter le calcul de progression moyenne
        return 0.0;
    }

    private long getSessionsTodayForUser(Long oustazId) {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        List<SessionRecitation> todaySessions = sessionRecitationRepository
                .findByDateSessionBetweenOrderByDateSessionDesc(startOfDay, endOfDay);

        if (oustazId != null) {
            return todaySessions.stream()
                    .filter(session -> session.getOustaz().getId().equals(oustazId))
                    .count();
        }

        return todaySessions.size();
    }

    private int getSessionsForDate(Long oustazId, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        List<SessionRecitation> sessions = sessionRecitationRepository
                .findByDateSessionBetweenOrderByDateSessionDesc(startOfDay, endOfDay);

        if (oustazId != null) {
            return (int) sessions.stream()
                    .filter(session -> session.getOustaz().getId().equals(oustazId))
                    .count();
        }

        return sessions.size();
    }
}
