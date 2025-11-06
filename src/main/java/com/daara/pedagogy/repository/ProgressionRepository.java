package com.daara.pedagogy.repository;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import com.daara.common.entity.Progression;
import com.daara.common.entity.Talibe;
import com.daara.common.entity.Sourate;
import com.daara.common.entity.Oustaz;
import com.daara.common.enums.ProgressionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des Progressions.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@Repository
public interface ProgressionRepository extends JpaRepository<Progression, Long> {

    /**
     * Trouve la progression d'un Talibé pour une Sourate
     */
    Optional<Progression> findByTalibeAndSourate(Talibe talibe, Sourate sourate);

    /**
     * Trouve toutes les progressions d'un Talibé
     */
    List<Progression> findByTalibeOrderByDateDebutDesc(Talibe talibe);

    /**
     * Trouve toutes les progressions d'un Talibé avec pagination
     */
    Page<Progression> findByTalibe(Talibe talibe, Pageable pageable);

    /**
     * Trouve les progressions par statut
     */
    List<Progression> findByStatutOrderByDateDebutDesc(ProgressionStatus statut);

    /**
     * Trouve les progressions d'un Oustaz (via ses Talibés)
     */
    @Query("SELECT p FROM Progression p WHERE p.talibe.oustaz = :oustaz ORDER BY p.dateDebut DESC")
    List<Progression> findByOustaz(@Param("oustaz") Oustaz oustaz);

    /**
     * Trouve les progressions d'un Oustaz avec pagination
     */
    @Query("SELECT p FROM Progression p WHERE p.talibe.oustaz = :oustaz")
    Page<Progression> findByOustaz(@Param("oustaz") Oustaz oustaz, Pageable pageable);

    /**
     * Trouve les progressions par pourcentage minimum
     */
    List<Progression> findByPourcentageGreaterThanEqualOrderByPourcentageDesc(Integer pourcentageMin);

    /**
     * Trouve les progressions en cours (non terminées)
     */
    @Query("SELECT p FROM Progression p WHERE p.statut != :statutComplete AND p.dateFin IS NULL")
    List<Progression> findProgressionsEnCours(@Param("statutComplete") ProgressionStatus statutComplete);

    /**
     * Trouve les progressions terminées récemment
     */
    @Query("SELECT p FROM Progression p WHERE p.statut = :statut AND p.dateFin BETWEEN :dateDebut AND :dateFin ORDER BY p.dateFin DESC")
    List<Progression> findProgressionsTerminees(@Param("statut") ProgressionStatus statut,
                                                @Param("dateDebut") LocalDateTime dateDebut,
                                                @Param("dateFin") LocalDateTime dateFin);

    /**
     * Statistiques par Sourate
     */
    @Query("SELECT p.sourate.nom, COUNT(p), AVG(p.pourcentage) FROM Progression p GROUP BY p.sourate")
    List<Object[]> getStatistiquesBySourate();

    /**
     * Statistiques par Talibé d'un Oustaz
     */
    @Query("SELECT p.talibe.nom, p.talibe.prenom, COUNT(p), AVG(p.pourcentage) FROM Progression p WHERE p.talibe.oustaz = :oustaz GROUP BY p.talibe")
    List<Object[]> getStatistiquesByTalibe(@Param("oustaz") Oustaz oustaz);

    /**
     * Compte les progressions par statut pour un Oustaz
     */
    @Query("SELECT p.statut, COUNT(p) FROM Progression p WHERE p.talibe.oustaz = :oustaz GROUP BY p.statut")
    List<Object[]> countProgressionsByStatut(@Param("oustaz") Oustaz oustaz);

    /**
     * Trouve les progressions les plus récentes
     */
    List<Progression> findTop10ByOrderByDateDebutDesc();
}
