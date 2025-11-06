package com.daara.pedagogy.repository;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */

import com.daara.common.entity.Talibe;
import com.daara.common.entity.Oustaz;
import com.daara.common.enums.UserStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des Talibés.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@Repository
public interface TalibeRepository extends JpaRepository<Talibe, Long> {

    /**
     * Trouve tous les Talibés d'un Oustaz
     */
    List<Talibe> findByOustazAndStatut(Oustaz oustaz, UserStatus statut);

    /**
     * Trouve tous les Talibés d'un Oustaz avec pagination
     */
    Page<Talibe> findByOustazAndStatut(Oustaz oustaz, UserStatus statut, Pageable pageable);

    /**
     * Trouve les Talibés par niveau
     */
    List<Talibe> findByNiveauAndStatut(String niveau, UserStatus statut);

    /**
     * Trouve les Talibés par tranche d'âge
     */
    List<Talibe> findByAgeBetweenAndStatut(Integer ageMin, Integer ageMax, UserStatus statut);

    /**
     * Trouve les Talibés inscrits dans une période
     */
    List<Talibe> findByDateInscriptionBetweenAndStatut(LocalDate dateDebut, LocalDate dateFin, UserStatus statut);

    /**
     * Recherche par nom, prénom ou niveau
     */
    @Query("SELECT t FROM Talibe t WHERE t.statut = :statut AND " +
            "(LOWER(t.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(t.prenom) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(t.niveau) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Talibe> searchByKeyword(@Param("keyword") String keyword,
                                 @Param("statut") UserStatus statut,
                                 Pageable pageable);

    /**
     * Compte les Talibés par Oustaz
     */
    @Query("SELECT COUNT(t) FROM Talibe t WHERE t.oustaz = :oustaz AND t.statut = :statut")
    long countByOustazAndStatut(@Param("oustaz") Oustaz oustaz, @Param("statut") UserStatus statut);

    /**
     * Trouve les Talibés les plus récents
     */
    List<Talibe> findTop10ByStatutOrderByDateInscriptionDesc(UserStatus statut);

    /**
     * Statistiques par niveau
     */
    @Query("SELECT t.niveau, COUNT(t) FROM Talibe t WHERE t.statut = :statut GROUP BY t.niveau")
    List<Object[]> getStatistiquesByNiveau(@Param("statut") UserStatus statut);

    /**
     * Trouve un Talibé par nom d'utilisateur
     */
    Optional<Talibe> findByUsernameAndStatut(String username, UserStatus statut);

    /**
     * Vérifie l'existence d'un Talibé par nom d'utilisateur
     */
    Boolean existsByUsername(@NotBlank(message = "Le nom d'utilisateur est obligatoire") String username);
}