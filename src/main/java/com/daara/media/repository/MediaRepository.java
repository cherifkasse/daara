package com.daara.media.repository;

import com.daara.common.entity.Media;
import com.daara.common.entity.User;
import com.daara.common.enums.MediaType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des médias.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@Repository
public interface MediaRepository extends JpaRepository<Media, Long> {

    /**
     * Trouve un média par son nom
     */
    Optional<Media> findByNom(String nom);

    /**
     * Trouve tous les médias d'un propriétaire
     */
    List<Media> findByProprietaireOrderByDateUploadDesc(User proprietaire);

    /**
     * Trouve tous les médias d'un propriétaire avec pagination
     */
    Page<Media> findByProprietaire(User proprietaire, Pageable pageable);

    /**
     * Trouve les médias par type
     */
    List<Media> findByTypeOrderByDateUploadDesc(MediaType type);

    /**
     * Trouve les médias par type avec pagination
     */
    Page<Media> findByType(MediaType type, Pageable pageable);

    /**
     * Trouve les médias par type et propriétaire
     */
    List<Media> findByTypeAndProprietaireOrderByDateUploadDesc(MediaType type, User proprietaire);

    /**
     * Trouve les médias par type et propriétaire avec pagination
     */
    Page<Media> findByTypeAndProprietaire(MediaType type, User proprietaire, Pageable pageable);

    /**
     * Trouve les médias publics
     */
    @Query("SELECT m FROM Media m WHERE m.publicAccess = true AND m.archive = false ORDER BY m.dateUpload DESC")
    List<Media> findMediasPublics();

    /**
     * Trouve les médias publics avec pagination
     */
    @Query("SELECT m FROM Media m WHERE m.publicAccess = true AND m.archive = false ORDER BY m.dateUpload DESC")
    Page<Media> findMediasPublics(Pageable pageable);

    /**
     * Trouve les médias archivés
     */
    @Query("SELECT m FROM Media m WHERE m.archive = true ORDER BY m.dateUpload DESC")
    List<Media> findMediasArchives();

    /**
     * Trouve les médias non archivés
     */
    @Query("SELECT m FROM Media m WHERE m.archive = false ORDER BY m.dateUpload DESC")
    List<Media> findMediasNonArchives();

    /**
     * Recherche de médias par nom
     */
    @Query("SELECT m FROM Media m WHERE LOWER(m.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(m.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "ORDER BY m.dateUpload DESC")
    List<Media> searchByKeyword(@Param("keyword") String keyword);

    /**
     * Recherche de médias par nom avec pagination
     */
    @Query("SELECT m FROM Media m WHERE LOWER(m.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(m.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "ORDER BY m.dateUpload DESC")
    Page<Media> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * Trouve les médias dans une plage de taille
     */
    @Query("SELECT m FROM Media m WHERE m.taille BETWEEN :tailleMin AND :tailleMax ORDER BY m.dateUpload DESC")
    List<Media> findByTailleBetween(@Param("tailleMin") Long tailleMin, @Param("tailleMax") Long tailleMax);

    /**
     * Trouve les médias uploadés dans une période
     */
    List<Media> findByDateUploadBetweenOrderByDateUploadDesc(LocalDateTime dateDebut, LocalDateTime dateFin);

    /**
     * Trouve les médias ayant une thumbnail
     */
    List<Media> findByThumbnailUrlIsNotNullOrderByDateUploadDesc();

    /**
     * Trouve les médias par content type
     */
    List<Media> findByContentTypeOrderByDateUploadDesc(String contentType);

    /**
     * Compte les médias par propriétaire
     */
    long countByProprietaire(User proprietaire);

    /**
     * Compte les médias par type
     */
    long countByType(MediaType type);

    /**
     * Compte les médias par type et propriétaire
     */
    long countByTypeAndProprietaire(MediaType type, User proprietaire);

    /**
     * Calcule la taille totale des médias d'un propriétaire
     */
    @Query("SELECT SUM(m.taille) FROM Media m WHERE m.proprietaire = :proprietaire")
    Long getTailleTotaleByProprietaire(@Param("proprietaire") User proprietaire);

    /**
     * Calcule la taille totale des médias par type
     */
    @Query("SELECT SUM(m.taille) FROM Media m WHERE m.type = :type")
    Long getTailleTotaleByType(@Param("type") MediaType type);

    /**
     * Trouve les médias les plus volumineux
     */
    List<Media> findTop10ByOrderByTailleDesc();

    /**
     * Trouve les médias les plus récents
     */
    List<Media> findTop10ByOrderByDateUploadDesc();

    /**
     * Statistiques des uploads par jour
     */
    @Query("SELECT CAST(m.dateUpload AS date) as date, COUNT(m) " +
            "FROM Media m WHERE m.proprietaire = :proprietaire " +
            "GROUP BY CAST(m.dateUpload AS date) " +
            "ORDER BY date DESC")
    List<Object[]> getStatistiquesUploadsParJour(@Param("proprietaire") User proprietaire);

    /**
     * Statistiques par type de média
     */
    @Query("SELECT m.type, COUNT(m), SUM(m.taille) " +
            "FROM Media m WHERE m.proprietaire = :proprietaire " +
            "GROUP BY m.type")
    List<Object[]> getStatistiquesParType(@Param("proprietaire") User proprietaire);

    /**
     * Vérifie l'existence d'un fichier par chemin
     */
    boolean existsByCheminFichier(String cheminFichier);

    /**
     * Trouve les médias orphelins (sans propriétaire)
     */
    @Query("SELECT m FROM Media m WHERE m.proprietaire IS NULL ORDER BY m.dateUpload DESC")
    List<Media> findMediasOrphelins();

    /**
     * Marque les médias comme archivés
     */
    @Modifying
    @Query("UPDATE Media m SET m.archive = true WHERE m.id IN :ids")
    int archiverMedias(@Param("ids") List<Long> ids);

    /**
     * Supprime les médias archivés anciens
     */
    @Modifying
    @Query("DELETE FROM Media m WHERE m.archive = true AND m.dateUpload < :dateLimit")
    int supprimerAnciennesArchives(@Param("dateLimit") LocalDateTime dateLimit);

    /**
     * Trouve les gros fichiers (supérieurs à une taille donnée)
     */
    @Query("SELECT m FROM Media m WHERE m.taille > :tailleMin ORDER BY m.taille DESC")
    List<Media> findGrosFichiers(@Param("tailleMin") Long tailleMin);

    /**
     * Médias utilisés dans les messages
     */
    @Query("SELECT DISTINCT m FROM Media m JOIN Message msg ON msg.media = m")
    List<Media> findMediasUtilises();

    /**
     * Médias non utilisés (orphelins au niveau relations)
     */
    @Query("SELECT m FROM Media m WHERE m.id NOT IN (" +
            "SELECT DISTINCT msg.media.id FROM Message msg WHERE msg.media IS NOT NULL" +
            ") ORDER BY m.dateUpload DESC")
    List<Media> findMediasNonUtilises();

    /**
     * Médias d'aujourd'hui
     */
    @Query("SELECT m FROM Media m WHERE CAST(m.dateUpload AS date) = CAST(CURRENT_DATE AS date) " +
            "ORDER BY m.dateUpload DESC")
    List<Media> findMediasAujourdhui();

    /**
     * Médias de cette semaine
     */
    @Query("SELECT m FROM Media m WHERE m.dateUpload >= :startOfWeek ORDER BY m.dateUpload DESC")
    List<Media> findMediasCetteSemaine(@Param("startOfWeek") LocalDateTime startOfWeek);
}
