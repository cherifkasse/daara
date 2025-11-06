package com.daara.pedagogy.repository;

/**
 * @author : Mamadou Cherif KASSE
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, samedi
 * @version : 1.0
 */

import com.daara.common.entity.Sourate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des Sourates.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@Repository
public interface SourateRepository extends JpaRepository<Sourate, Long> {

    /**
     * Trouve une sourate par son ordre
     */
    Optional<Sourate> findByOrdre(Integer ordre);

    /**
     * Trouve une sourate par son nom
     */
    Optional<Sourate> findByNomIgnoreCase(String nom);

    /**
     * Trouve une sourate par son nom arabe
     */
    Optional<Sourate> findByNomArabeIgnoreCase(String nomArabe);

    /**
     * Trouve toutes les sourates ordonnées
     */
    List<Sourate> findAllByOrderByOrdreAsc();

    /**
     * Trouve les sourates par nombre de versets
     */
    List<Sourate> findByNombreVersetsLessThanEqual(Integer maxVersets, Sort sort);

    /**
     * Trouve les sourates par lieu de révélation
     */
    List<Sourate> findByLieuRevelationIgnoreCase(String lieuRevelation, Sort sort);

    /**
     * Recherche de sourates par mot-clé
     */
    @Query("SELECT s FROM Sourate s WHERE " +
            "LOWER(s.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(s.nomArabe) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(s.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Sourate> searchByKeyword(@Param("keyword") String keyword);

    /**
     * Trouve les sourates courtes (moins de X versets)
     */
    @Query("SELECT s FROM Sourate s WHERE s.nombreVersets <= :maxVersets ORDER BY s.ordre ASC")
    List<Sourate> findSourateCourtes(@Param("maxVersets") Integer maxVersets);

    /**
     * Compte le nombre total de versets
     */
    @Query("SELECT SUM(s.nombreVersets) FROM Sourate s")
    Long getTotalVersets();

    /**
     * Vérifie l'existence par ordre
     */
    boolean existsByOrdre(Integer ordre);

    /**
     * Vérifie l'existence par nom
     */
    boolean existsByNomIgnoreCase(String nom);
}

