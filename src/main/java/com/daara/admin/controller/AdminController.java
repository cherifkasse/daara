package com.daara.admin.controller;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */

import com.daara.admin.dto.CreateDaaraRequest;
import com.daara.admin.dto.CreateOustazRequest;
import com.daara.admin.dto.DaaraResponse;
import com.daara.admin.service.AdminService;
import com.daara.common.dto.ApisResponse;
import com.daara.common.dto.PageResponse;
import com.daara.common.enums.UserStatus;
import com.daara.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Contrôleur d'administration pour la gestion des Daaras et des comptes Oustaz.
 * Réservé aux Super Administrateurs uniquement.
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Administration", description = "API d'administration système (Super Admin uniquement)")
@SecurityRequirement(name = "Bearer")
public class AdminController {

    private final AdminService adminService;

    // =============================================================================
    // GESTION DES DAARAS
    // =============================================================================

    @Operation(summary = "Créer un nouveau Daara", description = "Création d'un nouveau Daara dans le système")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Daara créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "403", description = "Accès refusé"),
            @ApiResponse(responseCode = "409", description = "Daara avec ce nom existe déjà")
    })
    @PostMapping("/daaras")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<DaaraResponse>> createDaara(
            @Valid @RequestBody CreateDaaraRequest request) {

        log.info("Création d'un nouveau Daara par {}: {}",
                SecurityUtils.getCurrentUsername().orElse("unknown"), request.getNom());

        DaaraResponse daara = adminService.createDaara(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApisResponse.created(daara, "Daara créé avec succès"));
    }

    @Operation(summary = "Obtenir tous les Daaras", description = "Liste paginée de tous les Daaras du système")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des Daaras récupérée"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @GetMapping("/daaras")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<PageResponse<DaaraResponse>>> getAllDaaras(
            @PageableDefault(size = 20, sort = "nom") Pageable pageable,
            @Parameter(description = "Filtrer par statut") @RequestParam(required = false) UserStatus statut,
            @Parameter(description = "Rechercher par nom") @RequestParam(required = false) String nom) {

        log.debug("Récupération des Daaras - Page: {}, Taille: {}, Statut: {}, Nom: {}",
                pageable.getPageNumber(), pageable.getPageSize(), statut, nom);

        PageResponse<DaaraResponse> daaras = adminService.getAllDaaras(pageable, statut, nom);

        return ResponseEntity.ok(ApisResponse.success(daaras, "Daaras récupérés avec succès"));
    }

    @Operation(summary = "Obtenir un Daara par ID", description = "Détails complets d'un Daara spécifique")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Daara trouvé"),
            @ApiResponse(responseCode = "404", description = "Daara non trouvé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @GetMapping("/daaras/{daaraId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<DaaraResponse>> getDaaraById(
            @Parameter(description = "ID du Daara") @PathVariable Long daaraId) {

        log.debug("Récupération du Daara ID: {}", daaraId);

        DaaraResponse daara = adminService.getDaaraById(daaraId);

        return ResponseEntity.ok(ApisResponse.success(daara, "Daara récupéré avec succès"));
    }

    @Operation(summary = "Modifier un Daara", description = "Mise à jour des informations d'un Daara")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Daara modifié avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Daara non trouvé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PutMapping("/daaras/{daaraId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<DaaraResponse>> updateDaara(
            @Parameter(description = "ID du Daara") @PathVariable Long daaraId,
            @Valid @RequestBody CreateDaaraRequest request) {

        log.info("Modification du Daara ID: {} par {}",
                daaraId, SecurityUtils.getCurrentUsername().orElse("unknown"));

        DaaraResponse daara = adminService.updateDaara(daaraId, request);

        return ResponseEntity.ok(ApisResponse.success(daara, "Daara modifié avec succès"));
    }

    @Operation(summary = "Changer le statut d'un Daara", description = "Activer, désactiver ou suspendre un Daara")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statut modifié avec succès"),
            @ApiResponse(responseCode = "404", description = "Daara non trouvé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PatchMapping("/daaras/{daaraId}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<Void>> changeDaaraStatus(
            @Parameter(description = "ID du Daara") @PathVariable Long daaraId,
            @Parameter(description = "Nouveau statut") @RequestParam UserStatus status) {

        log.info("Changement de statut du Daara ID: {} vers {} par {}",
                daaraId, status, SecurityUtils.getCurrentUsername().orElse("unknown"));

        adminService.changeDaaraStatus(daaraId, status);

        return ResponseEntity.ok(ApisResponse.success("Statut du Daara modifié avec succès"));
    }

    @Operation(summary = "Supprimer un Daara", description = "Suppression définitive d'un Daara (attention : irréversible)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Daara supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Daara non trouvé"),
            @ApiResponse(responseCode = "400", description = "Daara ne peut pas être supprimé (contient des utilisateurs)"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @DeleteMapping("/daaras/{daaraId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<Void>> deleteDaara(
            @Parameter(description = "ID du Daara") @PathVariable Long daaraId) {

        log.warn("Suppression du Daara ID: {} par {}",
                daaraId, SecurityUtils.getCurrentUsername().orElse("unknown"));

        adminService.deleteDaara(daaraId);

        return ResponseEntity.ok(ApisResponse.success("Daara supprimé avec succès"));
    }

    // =============================================================================
    // GESTION DES COMPTES OUSTAZ
    // =============================================================================

    @Operation(summary = "Créer un compte Oustaz", description = "Création d'un nouveau compte Oustaz et assignation à un Daara")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Compte Oustaz créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Daara non trouvé"),
            @ApiResponse(responseCode = "409", description = "Nom d'utilisateur ou email déjà utilisé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PostMapping("/oustazs")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<Map<String, Object>>> createOustaz(
            @Valid @RequestBody CreateOustazRequest request) {

        log.info("Création d'un compte Oustaz par {}: {} pour le Daara ID: {}",
                SecurityUtils.getCurrentUsername().orElse("unknown"),
                request.getUsername(), request.getDaaraId());

        Map<String, Object> result = adminService.createOustaz(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApisResponse.created(result, "Compte Oustaz créé avec succès"));
    }

    @Operation(summary = "Obtenir tous les Oustazs", description = "Liste paginée de tous les Oustazs du système")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des Oustazs récupérée"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @GetMapping("/oustazs")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<PageResponse<Map<String, Object>>>> getAllOustazs(
            @PageableDefault(size = 20, sort = "nom") Pageable pageable,
            @Parameter(description = "Filtrer par Daara") @RequestParam(required = false) Long daaraId,
            @Parameter(description = "Filtrer par statut") @RequestParam(required = false) UserStatus statut,
            @Parameter(description = "Rechercher par nom") @RequestParam(required = false) String nom) {

        log.debug("Récupération des Oustazs - Page: {}, Daara: {}, Statut: {}, Nom: {}",
                pageable.getPageNumber(), daaraId, statut, nom);

        PageResponse<Map<String, Object>> oustazs = adminService.getAllOustazs(pageable, daaraId, statut, nom);

        return ResponseEntity.ok(ApisResponse.success(oustazs, "Oustazs récupérés avec succès"));
    }

    @Operation(summary = "Obtenir un Oustaz par ID", description = "Détails complets d'un Oustaz spécifique")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Oustaz trouvé"),
            @ApiResponse(responseCode = "404", description = "Oustaz non trouvé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @GetMapping("/oustazs/{oustazId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<Map<String, Object>>> getOustazById(
            @Parameter(description = "ID de l'Oustaz") @PathVariable Long oustazId) {

        log.debug("Récupération de l'Oustaz ID: {}", oustazId);

        Map<String, Object> oustaz = adminService.getOustazById(oustazId);

        return ResponseEntity.ok(ApisResponse.success(oustaz, "Oustaz récupéré avec succès"));
    }

    @Operation(summary = "Réinitialiser le mot de passe d'un Oustaz", description = "Génération d'un nouveau mot de passe temporaire")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mot de passe réinitialisé"),
            @ApiResponse(responseCode = "404", description = "Oustaz non trouvé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PatchMapping("/oustazs/{oustazId}/reset-password")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<Map<String, String>>> resetOustazPassword(
            @Parameter(description = "ID de l'Oustaz") @PathVariable Long oustazId) {

        log.info("Réinitialisation du mot de passe de l'Oustaz ID: {} par {}",
                oustazId, SecurityUtils.getCurrentUsername().orElse("unknown"));

        Map<String, String> result = adminService.resetOustazPassword(oustazId);

        return ResponseEntity.ok(ApisResponse.success(result, "Mot de passe réinitialisé avec succès"));
    }

    @Operation(summary = "Suspendre/Réactiver un Oustaz", description = "Changer le statut d'un compte Oustaz")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statut modifié"),
            @ApiResponse(responseCode = "404", description = "Oustaz non trouvé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PatchMapping("/oustazs/{oustazId}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<Void>> changeOustazStatus(
            @Parameter(description = "ID de l'Oustaz") @PathVariable Long oustazId,
            @Parameter(description = "Nouveau statut") @RequestParam UserStatus status) {

        log.info("Changement de statut de l'Oustaz ID: {} vers {} par {}",
                oustazId, status, SecurityUtils.getCurrentUsername().orElse("unknown"));

        adminService.changeOustazStatus(oustazId, status);

        return ResponseEntity.ok(ApisResponse.success("Statut de l'Oustaz modifié avec succès"));
    }

    @Operation(summary = "Réassigner un Oustaz à un autre Daara", description = "Changer le Daara d'affectation d'un Oustaz")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Oustaz réassigné"),
            @ApiResponse(responseCode = "404", description = "Oustaz ou Daara non trouvé"),
            @ApiResponse(responseCode = "400", description = "L'Oustaz a des Talibés assignés"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PatchMapping("/oustazs/{oustazId}/reassign")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<Void>> reassignOustaz(
            @Parameter(description = "ID de l'Oustaz") @PathVariable Long oustazId,
            @Parameter(description = "Nouvel ID du Daara") @RequestParam Long newDaaraId) {

        log.info("Réassignation de l'Oustaz ID: {} vers le Daara ID: {} par {}",
                oustazId, newDaaraId, SecurityUtils.getCurrentUsername().orElse("unknown"));

        adminService.reassignOustaz(oustazId, newDaaraId);

        return ResponseEntity.ok(ApisResponse.success("Oustaz réassigné avec succès"));
    }

    // =============================================================================
    // STATISTIQUES ET RAPPORTS
    // =============================================================================

    @Operation(summary = "Obtenir les statistiques du système", description = "Vue d'ensemble des données du système")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statistiques récupérées"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<Map<String, Object>>> getSystemStatistics() {

        log.debug("Récupération des statistiques système par {}",
                SecurityUtils.getCurrentUsername().orElse("unknown"));

        Map<String, Object> stats = adminService.getSystemStatistics();

        return ResponseEntity.ok(ApisResponse.success(stats, "Statistiques récupérées avec succès"));
    }

    @Operation(summary = "Obtenir les statistiques d'un Daara", description = "Statistiques détaillées d'un Daara spécifique")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statistiques du Daara récupérées"),
            @ApiResponse(responseCode = "404", description = "Daara non trouvé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @GetMapping("/daaras/{daaraId}/statistics")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<Map<String, Object>>> getDaaraStatistics(
            @Parameter(description = "ID du Daara") @PathVariable Long daaraId) {

        log.debug("Récupération des statistiques du Daara ID: {} par {}",
                daaraId, SecurityUtils.getCurrentUsername().orElse("unknown"));

        Map<String, Object> stats = adminService.getDaaraStatistics(daaraId);

        return ResponseEntity.ok(ApisResponse.success(stats, "Statistiques du Daara récupérées avec succès"));
    }

    @Operation(summary = "Obtenir la liste des actions récentes", description = "Journal des dernières actions administratives")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Actions récupérées"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @GetMapping("/recent-activities")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApisResponse<PageResponse<Map<String, Object>>>> getRecentActivities(
            @PageableDefault(size = 50, sort = "timestamp") Pageable pageable,
            @Parameter(description = "Filtrer par type d'action") @RequestParam(required = false) String actionType) {

        log.debug("Récupération des activités récentes par {}",
                SecurityUtils.getCurrentUsername().orElse("unknown"));

        PageResponse<Map<String, Object>> activities = adminService.getRecentActivities(pageable, actionType);

        return ResponseEntity.ok(ApisResponse.success(activities, "Activités récupérées avec succès"));
    }
}
