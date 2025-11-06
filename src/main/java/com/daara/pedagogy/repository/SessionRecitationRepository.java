package com.daara.pedagogy.repository;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import com.daara.common.entity.SessionRecitation;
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

/**
 * Repository pour la gestion des Sessions de Récitation.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@Repository
public interface SessionRecitationRepository extends JpaRepository<SessionRecitation, Long> {

    /**
     * Trouve toutes les sessions d'un Talibé
     */
    List<SessionRecitation> findByTalibeOrderByDateSessionDesc(Talibe talibe);

    /**
     * Trouve les sessions d'un Talibé avec pagination
     */
    Page<SessionRecitation> findByTalibe(Talibe talibe, Pageable pageable);

    /**
     * Trouve toutes les sessions d'un Oustaz
     */
    List<SessionRecitation> findByOustazOrderByDateSessionDesc(Oustaz oustaz);

    /**
     * Trouve les sessions d'un Oustaz avec pagination
     */
    Page<SessionRecitation> findByOustaz(Oustaz oustaz, Pageable pageable);

    /**
     * Trouve les sessions par Talibé et Sourate
     */
    List<SessionRecitation> findByTalibeAndSourateOrderByDateSessionDesc(Talibe talibe, Sourate sourate);

    /**
     * Trouve les sessions par résultat
     */
    List<SessionRecitation> findByResultatOrderByDateSessionDesc(ProgressionStatus resultat);

    /**
     * Trouve les sessions dans une période
     */
    List<SessionRecitation> findByDateSessionBetweenOrderByDateSessionDesc(LocalDateTime dateDebut, LocalDateTime dateFin);

    /**
     * Trouve les sessions ayant un audio
     */
    List<SessionRecitation> findByAudioUrlIsNotNullOrderByDateSessionDesc();

    /**
     * Trouve les sessions publiques
     */
    List<SessionRecitation> findBySessionPubliqueTrueOrderByDateSessionDesc();

    /**
     * Statistiques des sessions par jour
     */
    @Query("SELECT DATE(s.dateSession) as date, COUNT(s) FROM SessionRecitation s WHERE s.oustaz = :oustaz GROUP BY DATE(s.dateSession) ORDER BY date DESC")
    List<Object[]> getSessionsParJour(@Param("oustaz") Oustaz oustaz);

    /**
     * Statistiques par résultat pour un Oustaz
     */
    @Query("SELECT s.resultat, COUNT(s) FROM SessionRecitation s WHERE s.oustaz = :oustaz GROUP BY s.resultat")
    List<Object[]> getStatistiquesResultats(@Param("oustaz") Oustaz oustaz);

    /**
     * Moyenne des scores par Talibé
     */
    @Query("SELECT s.talibe.nom, s.talibe.prenom, AVG(s.score) FROM SessionRecitation s WHERE s.oustaz = :oustaz AND s.score IS NOT NULL GROUP BY s.talibe")
    List<Object[]> getMoyenneScores(@Param("oustaz") Oustaz oustaz);

    /**
     * Trouve les dernières sessions d'un Talibé
     */
    List<SessionRecitation> findTop5ByTalibeOrderByDateSessionDesc(Talibe talibe);

    /**
     * Compte les sessions par Talibé
     */
    @Query("SELECT COUNT(s) FROM SessionRecitation s WHERE s.talibe = :talibe")
    long countByTalibe(@Param("talibe") Talibe talibe);

    /**
     * Durée totale des sessions d'un Talibé
     */
    @Query("SELECT SUM(s.dureeSecondes) FROM SessionRecitation s WHERE s.talibe = :talibe AND s.dureeSecondes IS NOT NULL")
    Long getTempsTotalByTalibe(@Param("talibe") Talibe talibe);
}