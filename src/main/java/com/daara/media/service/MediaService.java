package com.daara.media.service;

import com.daara.common.entity.Media;
import com.daara.common.entity.User;
import com.daara.common.enums.MediaType;
import com.daara.common.enums.UserRole;
import com.daara.config.MinioConfig;
import com.daara.media.dto.*;
import com.daara.media.repository.MediaRepository;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service pour la gestion des médias.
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
public class MediaService {

    private final MediaRepository mediaRepository;
    private final MinioClient minioClient;
    private final MinioConfig.MinioProperties minioProperties;

    /**
     * Upload un nouveau média
     */
    @Transactional
    public Media uploadMedia(User proprietaire, MediaUploadRequest request) {
        log.info("Upload d'un média par {}: {}", proprietaire.getUsername(), request.getFile().getOriginalFilename());

        MultipartFile file = request.getFile();

        // Validation du fichier
        validateFile(file, proprietaire.getRole());

        // Déterminer le type de média
        MediaType mediaType = determineMediaType(file, request.getForceType());

        // Générer un nom unique pour le fichier
        String fileName = generateUniqueFileName(file.getOriginalFilename());
        String cheminFichier = buildFilePath(proprietaire, mediaType, fileName);

        try {
            // Upload vers MinIO
            uploadToMinio(file, cheminFichier);

            // Créer l'entité Media
            Media media = new Media();
            media.setNom(file.getOriginalFilename());
            media.setCheminFichier(cheminFichier);
            media.setType(mediaType);
            media.setTaille(file.getSize());
            media.setContentType(file.getContentType());
            media.setDescription(request.getDescription());
            media.setPublicAccess(request.getPublicAccess());
            media.setProprietaire(proprietaire);

            // Traitement selon le type
            processMediaByType(media, file, request);

            Media savedMedia = mediaRepository.save(media);
            log.info("Média uploadé avec succès: {}", savedMedia.getId());

            // Post-traitement asynchrone si nécessaire
            if (request.getGenerateThumbnail() && mediaType.canHaveThumbnail()) {
                generateThumbnailAsync(savedMedia);
            }

            return savedMedia;

        } catch (Exception e) {
            log.error("Erreur lors de l'upload du média: {}", e.getMessage());
            throw new RuntimeException("Échec de l'upload du média", e);
        }
    }

    /**
     * Met à jour un média
     */
    @Transactional
    public Media updateMedia(Long id, MediaUpdateRequest request, User user) {
        log.info("Mise à jour du média ID: {} par {}", id, user.getUsername());

        Media media = findById(id);

        // Vérifier les permissions
        if (!canUserAccessMedia(media, user)) {
            throw new IllegalArgumentException("Vous n'êtes pas autorisé à modifier ce média");
        }

        // Mettre à jour les champs
        if (request.getNom() != null) {
            media.setNom(request.getNom());
        }
        if (request.getDescription() != null) {
            media.setDescription(request.getDescription());
        }
        if (request.getPublicAccess() != null) {
            media.setPublicAccess(request.getPublicAccess());
        }
        if (request.getArchive() != null) {
            if (request.getArchive()) {
                media.archiverMedia();
            } else {
                media.desarchiverMedia();
            }
        }

        return mediaRepository.save(media);
    }

    /**
     * Supprime un média
     */
    @Transactional
    public void deleteMedia(Long id, User user) {
        log.info("Suppression du média ID: {} par {}", id, user.getUsername());

        Media media = findById(id);

        if (!canUserAccessMedia(media, user)) {
            throw new IllegalArgumentException("Vous n'êtes pas autorisé à supprimer ce média");
        }

        try {
            // Supprimer de MinIO
            deleteFromMinio(media.getCheminFichier());

            // Supprimer la thumbnail si elle existe
            if (media.hasThumbnail()) {
                deleteFromMinio(media.getThumbnailUrl());
            }

            // Supprimer de la base de données
            mediaRepository.delete(media);

            log.info("Média supprimé avec succès: {}", id);

        } catch (Exception e) {
            log.error("Erreur lors de la suppression du média: {}", e.getMessage());
            throw new RuntimeException("Échec de la suppression du média", e);
        }
    }

    /**
     * Trouve un média par ID
     */
    public Media findById(Long id) {
        return mediaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Média introuvable avec l'ID: " + id));
    }

    /**
     * Trouve les médias d'un utilisateur
     */
    public Page<Media> findByProprietaire(User proprietaire, Pageable pageable) {
        return mediaRepository.findByProprietaire(proprietaire, pageable);
    }

    /**
     * Recherche de médias
     */
    public Page<Media> searchMedias(MediaSearchRequest request, Pageable pageable) {
        // Implémentation simplifiée - peut être étendue avec Specification
        if (request.getKeyword() != null) {
            return mediaRepository.searchByKeyword(request.getKeyword(), pageable);
        }
        if (request.getType() != null) {
            return mediaRepository.findByType(request.getType(), pageable);
        }
        return mediaRepository.findAll(pageable);
    }

    /**
     * Génère une URL de téléchargement temporaire
     */
    public String generateDownloadUrl(Long id, User user) {
        Media media = findById(id);

        if (!canUserAccessMedia(media, user)) {
            throw new IllegalArgumentException("Accès non autorisé à ce média");
        }

        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(minioProperties.getBucketName())
                            .object(media.getCheminFichier())
                            .expiry(3600) // 1 heure
                            .build()
            );
        } catch (Exception e) {
            log.error("Erreur lors de la génération de l'URL: {}", e.getMessage());
            throw new RuntimeException("Impossible de générer l'URL de téléchargement", e);
        }
    }

    /**
     * Archive plusieurs médias
     */
    @Transactional
    public int archiverMedias(List<Long> ids, User user) {
        log.info("Archivage de {} médias par {}", ids.size(), user.getUsername());

        // Vérifier les permissions pour chaque média
        List<Media> medias = mediaRepository.findAllById(ids);
        for (Media media : medias) {
            if (!canUserAccessMedia(media, user)) {
                throw new IllegalArgumentException("Accès non autorisé au média: " + media.getNom());
            }
        }

        return mediaRepository.archiverMedias(ids);
    }

    /**
     * Obtient les statistiques des médias
     */
    public MediaStatsResponse getMediaStats(User user) {
        log.debug("Récupération des statistiques pour {}", user.getUsername());

        // Statistiques générales
        long totalMedias = mediaRepository.countByProprietaire(user);
        Long tailleTotale = mediaRepository.getTailleTotaleByProprietaire(user);

        // Statistiques par type
        Map<String, MediaStatsResponse.TypeStatsResponse> repartitionParType = new HashMap<>();
        for (MediaType type : MediaType.values()) {
            long count = mediaRepository.countByTypeAndProprietaire(type, user);
            Long taille = mediaRepository.getTailleTotaleByType(type);

            if (count > 0) {
                MediaStatsResponse.TypeStatsResponse typeStats = MediaStatsResponse.TypeStatsResponse.builder()
                        .count(count)
                        .taille(taille != null ? taille : 0L)
                        .tailleFormatee(formatFileSize(taille != null ? taille : 0L))
                        .pourcentage(totalMedias > 0 ? (count * 100.0 / totalMedias) : 0.0)
                        .build();
                repartitionParType.put(type.name(), typeStats);
            }
        }

        // Activité récente
        LocalDateTime startOfWeek = LocalDateTime.now().minusDays(7);
        List<Media> mediasCetteSemaine = mediaRepository.findMediasCetteSemaine(startOfWeek);
        List<Media> mediasAujourdhui = mediaRepository.findMediasAujourdhui();

        return MediaStatsResponse.builder()
                .totalMedias(totalMedias)
                .tailleTotale(tailleTotale != null ? tailleTotale : 0L)
                .tailleTotaleFormatee(formatFileSize(tailleTotale != null ? tailleTotale : 0L))
                .repartitionParType(repartitionParType)
                .uploadsCetteSemaine((long) mediasCetteSemaine.size())
                .uploadsAujourdhui((long) mediasAujourdhui.size())
                .build();
    }

    /**
     * Convertit un Media en MediaResponse
     */
    public MediaResponse toResponse(Media media) {
        if (media == null) return null;

        return MediaResponse.builder()
                .id(media.getId())
                .nom(media.getNom())
                .type(media.getType())
                .taille(media.getTaille())
                .tailleFormatee(media.getTailleFormatee())
                .contentType(media.getContentType())
                .description(media.getDescription())
                .publicAccess(media.getPublicAccess())
                .dureeSecondes(media.getDureeSecondes())
                .dureeFormatee(media.getDureeFormatee())
                .largeur(media.getLargeur())
                .hauteur(media.getHauteur())
                .thumbnailUrl(media.getThumbnailUrl())
                .archive(media.getArchive())
                .dateUpload(media.getDateUpload())
                .proprietaire(toProprietaireResponse(media.getProprietaire()))
                .createdAt(media.getCreatedAt())
                .isImage(media.isImage())
                .isAudio(media.isAudio())
                .isVideo(media.isVideo())
                .isDocument(media.isDocument())
                .hasThumbnail(media.hasThumbnail())
                .isStreamable(media.getType().isStreamable())
                .build();
    }

    // Méthodes utilitaires privées

    private void validateFile(MultipartFile file, UserRole userRole) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Le fichier est vide");
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("Nom de fichier invalide");
        }

        // Déterminer le type
        MediaType mediaType = MediaType.fromFileName(fileName);
        if (mediaType == null) {
            throw new IllegalArgumentException("Type de fichier non supporté");
        }

        // Vérifier les permissions par rôle
        if (!mediaType.isAllowedForRole(userRole)) {
            throw new IllegalArgumentException("Ce type de fichier n'est pas autorisé pour votre rôle");
        }

        // Vérifier la taille
        if (!mediaType.isValidFileSize(file.getSize())) {
            throw new IllegalArgumentException(
                    String.format("Fichier trop volumineux. Taille maximum: %s",
                            mediaType.getTailleMaxFormatee()));
        }

        // Vérifier le type MIME
        String contentType = file.getContentType();
        if (contentType != null && !mediaType.supportsMimeType(contentType)) {
            throw new IllegalArgumentException("Type MIME non supporté: " + contentType);
        }
    }

    private MediaType determineMediaType(MultipartFile file, MediaType forceType) {
        if (forceType != null) {
            return forceType;
        }

        MediaType fromFileName = MediaType.fromFileName(file.getOriginalFilename());
        MediaType fromMimeType = MediaType.fromMimeType(file.getContentType());

        return fromFileName != null ? fromFileName : fromMimeType;
    }

    private String generateUniqueFileName(String originalFileName) {
        String extension = "";
        int lastDotIndex = originalFileName.lastIndexOf('.');
        if (lastDotIndex > 0) {
            extension = originalFileName.substring(lastDotIndex);
        }

        return UUID.randomUUID().toString() + extension;
    }

    private String buildFilePath(User proprietaire, MediaType mediaType, String fileName) {
        return String.format("%s/%s/%d/%s",
                mediaType.name().toLowerCase(),
                proprietaire.getRole().name().toLowerCase(),
                proprietaire.getId(),
                fileName);
    }

    private void uploadToMinio(MultipartFile file, String cheminFichier) throws Exception {
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(minioProperties.getBucketName())
                        .object(cheminFichier)
                        .stream(file.getInputStream(), file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build()
        );
    }

    private void deleteFromMinio(String cheminFichier) throws Exception {
        minioClient.removeObject(
                RemoveObjectArgs.builder()
                        .bucket(minioProperties.getBucketName())
                        .object(cheminFichier)
                        .build()
        );
    }

    private void processMediaByType(Media media, MultipartFile file, MediaUploadRequest request) {
        // Traitement spécifique selon le type de média
        // Pour l'instant, traitement basique - peut être étendu
        switch (media.getType()) {
            case IMAGE -> processImage(media, file);
            case AUDIO -> processAudio(media, file);
            case VIDEO -> processVideo(media, file);
            case DOCUMENT -> processDocument(media, file);
        }
    }

    private void processImage(Media media, MultipartFile file) {
        // Traitement des images (extraction dimensions, etc.)
        // Implémentation simplifiée
        log.debug("Traitement de l'image: {}", media.getNom());
    }

    private void processAudio(Media media, MultipartFile file) {
        // Traitement des fichiers audio (extraction durée, etc.)
        log.debug("Traitement de l'audio: {}", media.getNom());
    }

    private void processVideo(Media media, MultipartFile file) {
        // Traitement des vidéos (extraction métadonnées, etc.)
        log.debug("Traitement de la vidéo: {}", media.getNom());
    }

    private void processDocument(Media media, MultipartFile file) {
        // Traitement des documents
        log.debug("Traitement du document: {}", media.getNom());
    }

    private void generateThumbnailAsync(Media media) {
        // Génération asynchrone des thumbnails
        // Implémentation à faire selon les besoins
        log.debug("Génération de thumbnail pour: {}", media.getNom());
    }

    private boolean canUserAccessMedia(Media media, User user) {
        // Super admin peut tout
        if (user.getRole() == UserRole.SUPER_ADMIN) {
            return true;
        }

        // Propriétaire peut accéder à ses médias
        if (media.getProprietaire().getId().equals(user.getId())) {
            return true;
        }

        // Média public accessible à tous
        return media.getPublicAccess();
    }

    private MediaResponse.ProprietaireResponse toProprietaireResponse(User proprietaire) {
        if (proprietaire == null) return null;

        return MediaResponse.ProprietaireResponse.builder()
                .id(proprietaire.getId())
                .nomComplet(proprietaire.getFullName())
                .username(proprietaire.getUsername())
                .role(proprietaire.getRole().name())
                .build();
    }

    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.1f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.1f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }
}
