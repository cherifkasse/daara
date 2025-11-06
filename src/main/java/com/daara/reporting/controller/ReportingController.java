package com.daara.reporting.controller;

import com.daara.common.dto.ApisResponse;
import com.daara.common.dto.PageResponse;
import com.daara.reporting.dto.*;
import com.daara.reporting.service.ReportingService;
import com.daara.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Contrôleur pour la gestion des rapports et tableaux de bord.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@RestController
@RequestMapping("/api/reporting")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Reporting", description = "API pour les rapports et tableaux de bord")
public class ReportingController {

    private final ReportingService reportingService;

    // =============================================================================
    // DASHBOARD ET VUES D'ENSEMBLE
    // =============================================================================

    @Operation(summary = "Tableau de bord général", description = "Récupère un résumé des statistiques principales")
    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'OUSTAZ')")
    public ResponseEntity<ApisResponse<DashboardSummary>> getDashboard() {
        log.info("Demande de tableau de bord par l'utilisateur: {}", SecurityUtils.getCurrentUsername().orElse("Inconnu"));

        DashboardSummary dashboard = reportingService.getDashboardSummary();
        return ResponseEntity.ok(ApisResponse.success(dashboard, "Tableau de bord récupéré avec succès"));
    }

    @Operation(summary = "Tableau de bord d'un Oustaz", description = "Statistiques spécifiques à un Oustaz")
    @GetMapping("/dashboard/oustaz/{oustazId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('OUSTAZ') and @securityUtils.getCurrentUserId().orElse(-1L) == #oustazId)")
    public ResponseEntity<ApisResponse<DashboardSummary>> getOustazDashboard(
            @Parameter(description = "ID de l'Oustaz") @PathVariable Long oustazId) {

        log.info("Demande de tableau de bord Oustaz {} par: {}", oustazId, SecurityUtils.getCurrentUsername().orElse("Inconnu"));

        DashboardSummary dashboard = reportingService.getOustazDashboard(oustazId);
        return ResponseEntity.ok(ApisResponse.success(dashboard, "Tableau de bord Oustaz récupéré avec succès"));
    }

    // =============================================================================
    // RAPPORTS DE PROGRESSION
    // =============================================================================

    @Operation(summary = "Rapport de progression général", description = "Statistiques de progression de tous les Talibés")
    @GetMapping("/progression")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'OUSTAZ')")
    public ResponseEntity<ApisResponse<PageResponse<ProgressionReport>>> getProgressionReport(
            @PageableDefault(size = 20) Pageable pageable,
            @Parameter(description = "Filtrer par Oustaz") @RequestParam(required = false) Long oustazId,
            @Parameter(description = "Filtrer par Sourate") @RequestParam(required = false) Long sourateId,
            @Parameter(description = "Filtrer par statut") @RequestParam(required = false) String statut,
            @Parameter(description = "Date de début") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {

        log.info("Demande de rapport de progression avec filtres - Oustaz: {}, Sourate: {}, Statut: {}",
                oustazId, sourateId, statut);

        PageResponse<ProgressionReport> report = reportingService.getProgressionReport(
                pageable, oustazId, sourateId, statut, dateDebut, dateFin);

        return ResponseEntity.ok(ApisResponse.success(report, "Rapport de progression récupéré avec succès"));
    }

    @Operation(summary = "Progression d'un Talibé", description = "Détail de la progression d'un Talibé spécifique")
    @GetMapping("/progression/talibe/{talibeId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('OUSTAZ') and @securityUtils.canAccessTalibe(@talibeRepository.findById(#talibeId).orElse(null))) or (hasRole('TALIBE') and @securityUtils.getCurrentUserId().orElse(-1L) == #talibeId)")
    public ResponseEntity<ApisResponse<List<ProgressionReport>>> getTalibeProgression(
            @Parameter(description = "ID du Talibé") @PathVariable Long talibeId) {

        log.info("Demande de progression du Talibé {} par: {}", talibeId, SecurityUtils.getCurrentUsername().orElse("Inconnu"));

        List<ProgressionReport> progression = reportingService.getTalibeProgression(talibeId);
        return ResponseEntity.ok(ApisResponse.success(progression, "Progression du Talibé récupérée avec succès"));
    }

    @Operation(summary = "Statistiques par Sourate", description = "Performance des Talibés par Sourate")
    @GetMapping("/progression/sourate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'OUSTAZ')")
    public ResponseEntity<ApisResponse<List<SourateStatistics>>> getSourateStatistics() {
        log.info("Demande de statistiques par Sourate");

        List<SourateStatistics> stats = reportingService.getSourateStatistics();
        return ResponseEntity.ok(ApisResponse.success(stats, "Statistiques par Sourate récupérées avec succès"));
    }

    // =============================================================================
    // RAPPORTS D'ACTIVITÉ
    // =============================================================================

    @Operation(summary = "Rapport d'activité", description = "Journal des activités du système")
    @GetMapping("/activity")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<PageResponse<ActivityReport>>> getActivityReport(
            @PageableDefault(size = 50) Pageable pageable,
            @Parameter(description = "Filtrer par utilisateur") @RequestParam(required = false) Long userId,
            @Parameter(description = "Filtrer par action") @RequestParam(required = false) String action,
            @Parameter(description = "Date de début") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateDebut,
            @Parameter(description = "Date de fin") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFin) {

        log.info("Demande de rapport d'activité avec filtres - Utilisateur: {}, Action: {}", userId, action);

        PageResponse<ActivityReport> report = reportingService.getActivityReport(
                pageable, userId, action, dateDebut, dateFin);

        return ResponseEntity.ok(ApisResponse.success(report, "Rapport d'activité récupéré avec succès"));
    }

    // =============================================================================
    // HEATMAP DES RÉCITATIONS
    // =============================================================================

    @Operation(summary = "Heatmap des récitations", description = "Visualisation temporelle des sessions de récitation")
    @GetMapping("/heatmap")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'OUSTAZ')")
    public ResponseEntity<ApisResponse<RecitationHeatmapReport>> getRecitationHeatmap(
            @Parameter(description = "ID de l'Oustaz (optionnel)") @RequestParam(required = false) Long oustazId,
            @Parameter(description = "Date de début") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {

        log.info("Demande de heatmap des récitations - Oustaz: {}, Période: {} à {}", oustazId, dateDebut, dateFin);

        RecitationHeatmapReport heatmap = reportingService.getRecitationHeatmap(oustazId, dateDebut, dateFin);
        return ResponseEntity.ok(ApisResponse.success(heatmap, "Heatmap des récitations récupérée avec succès"));
    }

    // =============================================================================
    // ATTESTATIONS
    // =============================================================================

    @Operation(summary = "Générer une attestation", description = "Génère une attestation de progression pour un Talibé")
    @PostMapping("/attestation")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'OUSTAZ')")
    public ResponseEntity<ApisResponse<AttestationReport>> generateAttestation(
            @Parameter(description = "ID du Talibé") @RequestParam Long talibeId,
            @Parameter(description = "ID de la Sourate (optionnel)") @RequestParam(required = false) Long sourateId) {

        log.info("Génération d'attestation pour le Talibé {} - Sourate: {}", talibeId, sourateId);

        AttestationReport attestation = reportingService.generateAttestation(talibeId, sourateId);
        return ResponseEntity.ok(ApisResponse.success(attestation, "Attestation générée avec succès"));
    }

    @Operation(summary = "Attestations d'un Talibé", description = "Liste des attestations d'un Talibé")
    @GetMapping("/attestation/talibe/{talibeId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('OUSTAZ') and @securityUtils.canAccessTalibe(@talibeRepository.findById(#talibeId).orElse(null))) or (hasRole('TALIBE') and @securityUtils.getCurrentUserId().orElse(-1L) == #talibeId)")
    public ResponseEntity<ApisResponse<List<AttestationReport>>> getTalibeAttestations(
            @Parameter(description = "ID du Talibé") @PathVariable Long talibeId) {

        log.info("Demande d'attestations du Talibé {}", talibeId);

        List<AttestationReport> attestations = reportingService.getTalibeAttestations(talibeId);
        return ResponseEntity.ok(ApisResponse.success(attestations, "Attestations récupérées avec succès"));
    }

    // =============================================================================
    // EXPORTS
    // =============================================================================

    @Operation(summary = "Export PDF", description = "Exporte un rapport en format PDF")
    @PostMapping("/export/pdf")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'OUSTAZ')")
    public ResponseEntity<ApisResponse<ExportResponse>> exportToPdf(
            @Valid @RequestBody ExportRequest request) {

        log.info("Demande d'export PDF - Type: {}, Filtres: {}", request.getType(), request.getFilters());

        ExportResponse export = reportingService.exportToPdf(request);
        return ResponseEntity.ok(ApisResponse.success(export, "Export PDF généré avec succès"));
    }

    @Operation(summary = "Export CSV", description = "Exporte un rapport en format CSV")
    @PostMapping("/export/csv")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'OUSTAZ')")
    public ResponseEntity<ApisResponse<ExportResponse>> exportToCsv(
            @Valid @RequestBody ExportRequest request) {

        log.info("Demande d'export CSV - Type: {}, Filtres: {}", request.getType(), request.getFilters());

        ExportResponse export = reportingService.exportToCsv(request);
        return ResponseEntity.ok(ApisResponse.success(export, "Export CSV généré avec succès"));
    }

    @Operation(summary = "Télécharger un export", description = "Télécharge un fichier d'export généré")
    @GetMapping("/export/download/{fileName}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'OUSTAZ')")
    public ResponseEntity<byte[]> downloadExport(
            @Parameter(description = "Nom du fichier à télécharger") @PathVariable String fileName) {

        log.info("Téléchargement du fichier d'export: {}", fileName);

        ExportResponse.FileDownload download = reportingService.downloadExport(fileName);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType(download.getContentType()))
                .body(download.getContent());
    }

    // =============================================================================
    // STATISTIQUES RAPIDES
    // =============================================================================

    @Operation(summary = "Statistiques rapides", description = "KPIs et métriques essentielles")
    @GetMapping("/stats/quick")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'OUSTAZ')")
    public ResponseEntity<ApisResponse<QuickStats>> getQuickStats(
            @Parameter(description = "ID de l'Oustaz (optionnel)") @RequestParam(required = false) Long oustazId) {

        log.info("Demande de statistiques rapides - Oustaz: {}", oustazId);

        QuickStats stats = reportingService.getQuickStats(oustazId);
        return ResponseEntity.ok(ApisResponse.success(stats, "Statistiques rapides récupérées avec succès"));
    }

    @Operation(summary = "Tendances hebdomadaires", description = "Évolution des métriques sur 7 jours")
    @GetMapping("/stats/trends")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'OUSTAZ')")
    public ResponseEntity<ApisResponse<List<TrendData>>> getWeeklyTrends(
            @Parameter(description = "ID de l'Oustaz (optionnel)") @RequestParam(required = false) Long oustazId) {

        log.info("Demande de tendances hebdomadaires - Oustaz: {}", oustazId);

        List<TrendData> trends = reportingService.getWeeklyTrends(oustazId);
        return ResponseEntity.ok(ApisResponse.success(trends, "Tendances récupérées avec succès"));
    }
}
