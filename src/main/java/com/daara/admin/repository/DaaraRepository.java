package com.daara.admin.repository;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import com.daara.common.entity.Daara;
import com.daara.common.enums.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des Daaras.
 * Fournit les opérations de base de données pour les Daaras.
 */
@Repository
public interface DaaraRepository extends JpaRepository<Daara, Long> {

    /**
     * Vérifie si un Daara existe avec le nom donné (insensible à la casse)
     */
    boolean existsByNomIgnoreCase(String nom);

    /**
     * Trouve un Daara par nom (insensible à la casse)
     */
    Optional<Daara> findByNomIgnoreCase(String nom);

    /**
     * Trouve tous les Daaras par statut
     */
    List<Daara> findByStatut(UserStatus statut);

    /**
     * Compte les Daaras par statut
     */
    long countByStatut(UserStatus statut);

    /**
     * Trouve les Daaras par localisation
     */
    List<Daara> findByLocalisationContainingIgnoreCase(String localisation);

    /**
     * Trouve tous les Daaras avec leurs Oustazs (eager loading)
     */
    @Query("SELECT d FROM Daara d LEFT JOIN FETCH d.oustazs WHERE d.id = :id")
    Optional<Daara> findByIdWithOustazs(@Param("id") Long id);

    /**
     * Trouve les Daaras avec filtres
     */
    @Query("SELECT d FROM Daara d WHERE " +
            "(:statut IS NULL OR d.statut = :statut) AND " +
            "(:nom IS NULL OR LOWER(d.nom) LIKE LOWER(CONCAT('%', :nom, '%')))")
    Page<Daara> findAllWithFilters(@Param("statut") UserStatus statut,
                                   @Param("nom") String nom,
                                   Pageable pageable);

    /**
     * Compte les Daaras avec filtres
     */
    @Query("SELECT COUNT(d) FROM Daara d WHERE " +
            "(:statut IS NULL OR d.statut = :statut) AND " +
            "(:nom IS NULL OR LOWER(d.nom) LIKE LOWER(CONCAT('%', :nom, '%')))")
    long countWithFilters(@Param("statut") UserStatus statut,
                          @Param("nom") String nom);

    /**
     * Trouve les Daaras les plus actifs (avec le plus d'Oustazs)
     */
    @Query("SELECT d FROM Daara d LEFT JOIN d.oustazs o " +
            "GROUP BY d ORDER BY COUNT(o) DESC")
    List<Daara> findMostActiveDaaras(Pageable pageable);

    /**
     * Trouve les statistiques des Daaras
     */
    @Query("SELECT d.statut as statut, COUNT(d) as count FROM Daara d GROUP BY d.statut")
    List<Object[]> findDaaraStatisticsByStatus();

    /**
     * Trouve les Daaras créés récemment
     */
    @Query("SELECT d FROM Daara d WHERE d.createdAt >= :since ORDER BY d.createdAt DESC")
    List<Daara> findRecentDaaras(@Param("since") java.time.LocalDateTime since);

    /**
     * Recherche textuelle dans les Daaras
     */
    @Query("SELECT d FROM Daara d WHERE " +
            "LOWER(d.nom) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(d.localisation) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(d.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Daara> searchDaaras(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Trouve les Daaras avec capacité disponible
     */
    @Query("SELECT d FROM Daara d WHERE d.nombreMaxTalibes IS NULL OR " +
            "(SELECT COUNT(t) FROM Talibe t WHERE t.oustaz.daara = d) < d.nombreMaxTalibes")
    List<Daara> findDaarasWithAvailableCapacity();

    /**
     * Vérifie si un Daara peut être supprimé (pas d'Oustazs)
     */
    @Query("SELECT CASE WHEN COUNT(o) > 0 THEN false ELSE true END FROM Oustaz o WHERE o.daara.id = :daaraId")
    boolean canBeDeleted(@Param("daaraId") Long daaraId);
}
