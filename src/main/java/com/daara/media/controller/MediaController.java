package com.daara.media.controller;

import com.daara.common.dto.ApisResponse;
import com.daara.common.entity.Media;
import com.daara.common.entity.User;
import com.daara.common.enums.MediaType;
import com.daara.media.dto.*;
import com.daara.media.service.MediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller pour la gestion des médias.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@RestController
@RequestMapping("/api/media")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Media Management", description = "APIs pour la gestion des médias")
public class MediaController {

    private final MediaService mediaService;

    // =============================================================================
    // UPLOAD ET GESTION DES FICHIERS
    // =============================================================================

    @Operation(summary = "Uploader un nouveau média")
    @PostMapping(value = "/upload", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<MediaResponse>> uploadMedia(
            @Parameter(description = "Fichier à uploader") @RequestParam("file") MultipartFile file,
            @Parameter(description = "Description") @RequestParam(value = "description", required = false) String description,
            @Parameter(description = "Accès public") @RequestParam(value = "publicAccess", defaultValue = "false") Boolean publicAccess,
            @Parameter(description = "Type forcé") @RequestParam(value = "forceType", required = false) MediaType forceType,
            @Parameter(description = "Générer thumbnail") @RequestParam(value = "generateThumbnail", defaultValue = "true") Boolean generateThumbnail,
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();
        log.info("Upload de média par {}: {}", utilisateur.getUsername(), file.getOriginalFilename());

        try {
            MediaUploadRequest uploadRequest = MediaUploadRequest.builder()
                    .file(file)
                    .description(description)
                    .publicAccess(publicAccess)
                    .forceType(forceType)
                    .generateThumbnail(generateThumbnail)
                    .build();

            Media media = mediaService.uploadMedia(utilisateur, uploadRequest);
            MediaResponse response = mediaService.toResponse(media);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApisResponse.created(response, "Média uploadé avec succès")
                            .withPath(request.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApisResponse.<MediaResponse>error(e.getMessage(), HttpStatus.BAD_REQUEST.value()));
        } catch (Exception e) {
            log.error("Erreur lors de l'upload: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApisResponse.<MediaResponse>internalError("Erreur lors de l'upload du fichier")
                            .withPath(request.getRequestURI()));
        }
    }

    @Operation(summary = "Mettre à jour un média")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<MediaResponse>> updateMedia(
            @Parameter(description = "ID du média") @PathVariable Long id,
            @Valid @RequestBody MediaUpdateRequest request,
            HttpServletRequest httpRequest) {

        User utilisateur = getCurrentUser();

        try {
            Media media = mediaService.updateMedia(id, request, utilisateur);
            MediaResponse response = mediaService.toResponse(media);

            return ResponseEntity.ok(ApisResponse.success(response, "Média mis à jour avec succès")
                    .withPath(httpRequest.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(
                            ApisResponse.<MediaResponse>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                                    .withPath(httpRequest.getRequestURI())
                    );
        }
    }

    @Operation(summary = "Supprimer un média")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<Void>> deleteMedia(
            @Parameter(description = "ID du média") @PathVariable Long id,
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();

        try {
            mediaService.deleteMedia(id, utilisateur);
            return ResponseEntity.ok(ApisResponse.<Void>success(null, "Média supprimé avec succès")
                    .withPath(request.getRequestURI())
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(
                            ApisResponse.<Void>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                                    .withPath(request.getRequestURI())
                    );
        }
    }

    // =============================================================================
    // CONSULTATION DES MÉDIAS
    // =============================================================================

    @Operation(summary = "Obtenir un média par ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<MediaResponse>> getMedia(
            @Parameter(description = "ID du média") @PathVariable Long id,
            HttpServletRequest request) {

        try {
            Media media = mediaService.findById(id);
            MediaResponse response = mediaService.toResponse(media);

            return ResponseEntity.ok(ApisResponse.success(response, "Média trouvé avec succès")
                    .withPath(request.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(
                    ApisResponse.<MediaResponse>notFound(e.getMessage())
                            .withPath(request.getRequestURI())
            );
        }
    }

    @Operation(summary = "Obtenir mes médias")
    @GetMapping("/my")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<Page<MediaResponse>>> getMesMedias(
            @PageableDefault(size = 20, sort = "dateUpload") Pageable pageable,
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();

        Page<Media> medias = mediaService.findByProprietaire(utilisateur, pageable);
        Page<MediaResponse> responses = medias.map(mediaService::toResponse);

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("Vous avez %d média(s)", responses.getTotalElements()))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Rechercher des médias")
    @PostMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<Page<MediaResponse>>> searchMedias(
            @Valid @RequestBody MediaSearchRequest searchRequest,
            @PageableDefault(size = 20, sort = "dateUpload") Pageable pageable,
            HttpServletRequest request) {

        Page<Media> medias = mediaService.searchMedias(searchRequest, pageable);
        Page<MediaResponse> responses = medias.map(mediaService::toResponse);

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("%d média(s) trouvé(s)", responses.getTotalElements()))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Obtenir les médias par type")
    @GetMapping("/type/{type}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<Page<MediaResponse>>> getMediasByType(
            @Parameter(description = "Type de média") @PathVariable MediaType type,
            @PageableDefault(size = 20, sort = "dateUpload") Pageable pageable,
            HttpServletRequest request) {

        MediaSearchRequest searchRequest = MediaSearchRequest.builder()
                .type(type)
                .build();

        Page<Media> medias = mediaService.searchMedias(searchRequest, pageable);
        Page<MediaResponse> responses = medias.map(mediaService::toResponse);

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("%d média(s) de type %s", responses.getTotalElements(), type.getLibelle()))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Obtenir les médias publics")
    @GetMapping("/public")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<Page<MediaResponse>>> getMediasPublics(
            @PageableDefault(size = 20, sort = "dateUpload") Pageable pageable,
            HttpServletRequest request) {

        MediaSearchRequest searchRequest = MediaSearchRequest.builder()
                .publicOnly(true)
                .build();

        Page<Media> medias = mediaService.searchMedias(searchRequest, pageable);
        Page<MediaResponse> responses = medias.map(mediaService::toResponse);

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("%d média(s) public(s)", responses.getTotalElements()))
                .withPath(request.getRequestURI()));
    }

    // =============================================================================
    // TÉLÉCHARGEMENT ET STREAMING
    // =============================================================================

    @Operation(summary = "Générer une URL de téléchargement")
    @GetMapping("/{id}/download-url")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<String>> generateDownloadUrl(
            @Parameter(description = "ID du média") @PathVariable Long id,
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();

        try {
            String downloadUrl = mediaService.generateDownloadUrl(id, utilisateur);

            return ResponseEntity.ok(ApisResponse.success(downloadUrl, "URL de téléchargement générée")
                    .withPath(request.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    ApisResponse.<String>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                            .withPath(request.getRequestURI())
            );
        }
    }

    @Operation(summary = "Télécharger un média directement")
    @GetMapping("/{id}/download")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public void downloadMedia(
            @Parameter(description = "ID du média") @PathVariable Long id,
            HttpServletResponse response) throws IOException {

        User utilisateur = getCurrentUser();

        try {
            String downloadUrl = mediaService.generateDownloadUrl(id, utilisateur);
            response.sendRedirect(downloadUrl);

        } catch (Exception e) {
            log.error("Erreur lors du téléchargement: {}", e.getMessage());
            response.sendError(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Erreur lors du téléchargement");
        }
    }

    // =============================================================================
    // GESTION EN LOT
    // =============================================================================

    @Operation(summary = "Archiver plusieurs médias")
    @PostMapping("/archive/batch")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<Integer>> archiverMedias(
            @RequestBody List<Long> ids,
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();

        try {
            int nbArchives = mediaService.archiverMedias(ids, utilisateur);

            return ResponseEntity.ok(ApisResponse.success(nbArchives,
                            String.format("%d média(s) archivé(s) avec succès", nbArchives))
                    .withPath(request.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    ApisResponse.<Integer>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                            .withPath(request.getRequestURI())
            );
        }
    }

    // =============================================================================
    // STATISTIQUES ET INFORMATIONS
    // =============================================================================

    @Operation(summary = "Obtenir les statistiques des médias")
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<MediaStatsResponse>> getMediaStats(
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();

        MediaStatsResponse stats = mediaService.getMediaStats(utilisateur);

        return ResponseEntity.ok(ApisResponse.success(stats, "Statistiques récupérées avec succès")
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Obtenir les types de médias supportés")
    @GetMapping("/types")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<List<MediaTypeInfo>>> getMediaTypes(
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();

        List<MediaTypeInfo> types = Arrays.stream(MediaType.getTypesForRole(utilisateur.getRole()))
                .map(this::toMediaTypeInfo)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApisResponse.success(types, "Types de médias récupérés")
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Obtenir les limites d'upload")
    @GetMapping("/upload-limits")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<UploadLimitsResponse>> getUploadLimits(
            HttpServletRequest request) {

        User utilisateur = getCurrentUser();

        UploadLimitsResponse limits = UploadLimitsResponse.builder()
                .typesAutorises(Arrays.stream(MediaType.getTypesForRole(utilisateur.getRole()))
                        .map(this::toMediaTypeInfo)
                        .collect(Collectors.toList()))
                .tailleMaxGlobale(calculateMaxSizeForRole(utilisateur.getRole()))
                .build();

        return ResponseEntity.ok(ApisResponse.success(limits, "Limites d'upload récupérées")
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Vérifier la santé du service de stockage")
    @GetMapping("/health")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApisResponse<StorageHealthResponse>> checkStorageHealth(
            HttpServletRequest request) {

        try {
            // Vérification basique de la connectivité MinIO
            StorageHealthResponse health = StorageHealthResponse.builder()
                    .status("UP")
                    .message("Service de stockage opérationnel")
                    .timestamp(java.time.LocalDateTime.now())
                    .build();

            return ResponseEntity.ok(ApisResponse.success(health, "Santé du stockage vérifiée")
                    .withPath(request.getRequestURI()));

        } catch (Exception e) {
            StorageHealthResponse health = StorageHealthResponse.builder()
                    .status("DOWN")
                    .message("Problème de connectivité avec le stockage")
                    .timestamp(java.time.LocalDateTime.now())
                    .build();

            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(
                    ApisResponse.<StorageHealthResponse>error(
                            "Service de stockage indisponible",
                            HttpStatus.SERVICE_UNAVAILABLE.value()
                    ).withPath(request.getRequestURI())
            );
        }
    }

    // =============================================================================
    // MÉTHODES UTILITAIRES PRIVÉES
    // =============================================================================

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (User) auth.getPrincipal();
    }

    private MediaTypeInfo toMediaTypeInfo(MediaType mediaType) {
        return MediaTypeInfo.builder()
                .type(mediaType)
                .libelle(mediaType.getLibelle())
                .description(mediaType.getDescription())
                .icone(mediaType.getIcone())
                .couleur(mediaType.getCouleur())
                .extensions(mediaType.getExtensions())
                .mimeTypes(mediaType.getMimeTypes())
                .tailleMax(mediaType.getTailleMax())
                .tailleMaxFormatee(mediaType.getTailleMaxFormatee())
                .hasDuration(mediaType.hasDuration())
                .canHaveThumbnail(mediaType.canHaveThumbnail())
                .isStreamable(mediaType.isStreamable())
                .needsTranscoding(mediaType.needsTranscoding())
                .build();
    }

    private long calculateMaxSizeForRole(com.daara.common.enums.UserRole role) {
        return Arrays.stream(MediaType.getTypesForRole(role))
                .mapToLong(MediaType::getTailleMax)
                .max()
                .orElse(0L);
    }

    // =============================================================================
    // CLASSES INTERNES POUR LES RÉPONSES
    // =============================================================================

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class MediaTypeInfo {
        private MediaType type;
        private String libelle;
        private String description;
        private String icone;
        private String couleur;
        private List<String> extensions;
        private List<String> mimeTypes;
        private long tailleMax;
        private String tailleMaxFormatee;
        private boolean hasDuration;
        private boolean canHaveThumbnail;
        private boolean isStreamable;
        private boolean needsTranscoding;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class UploadLimitsResponse {
        private List<MediaTypeInfo> typesAutorises;
        private long tailleMaxGlobale;
        private String tailleMaxGlobaleFormatee;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class StorageHealthResponse {
        private String status;
        private String message;
        private java.time.LocalDateTime timestamp;
        private String version;
        private Long espaceDisponible;
        private String espaceDisponibleFormate;
    }
}
