package com.daara.messaging.repository;

import com.daara.common.entity.Groupe;
import com.daara.common.entity.Oustaz;
import com.daara.common.entity.Talibe;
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
 * Repository pour la gestion des Groupes.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@Repository
public interface GroupeRepository extends JpaRepository<Groupe, Long> {

    /**
     * Trouve tous les groupes créés par un Oustaz
     */
    List<Groupe> findByOustazOrderByCreatedAtDesc(Oustaz oustaz);

    /**
     * Trouve tous les groupes créés par un Oustaz avec pagination
     */
    Page<Groupe> findByOustaz(Oustaz oustaz, Pageable pageable);

    /**
     * Trouve un groupe par nom (insensible à la casse)
     */
    Optional<Groupe> findByNomIgnoreCase(String nom);

    /**
     * Trouve les groupes contenant un Talibé spécifique
     */
    @Query("SELECT g FROM Groupe g JOIN g.talibes t WHERE t = :talibe ORDER BY g.createdAt DESC")
    List<Groupe> findGroupesByTalibe(@Param("talibe") Talibe talibe);

    /**
     * Trouve les groupes d'un Talibé avec pagination
     */
    @Query("SELECT g FROM Groupe g JOIN g.talibes t WHERE t = :talibe ORDER BY g.createdAt DESC")
    Page<Groupe> findGroupesByTalibe(@Param("talibe") Talibe talibe, Pageable pageable);

    /**
     * Recherche de groupes par nom
     */
    @Query("SELECT g FROM Groupe g WHERE LOWER(g.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(g.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "ORDER BY g.nom ASC")
    List<Groupe> searchByKeyword(@Param("keyword") String keyword);

    /**
     * Recherche de groupes par nom avec pagination
     */
    @Query("SELECT g FROM Groupe g WHERE LOWER(g.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(g.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "ORDER BY g.nom ASC")
    Page<Groupe> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * Trouve les groupes actifs
     */
    @Query("SELECT g FROM Groupe g WHERE g.actif = true ORDER BY g.createdAt DESC")
    List<Groupe> findGroupesActifs();

    /**
     * Trouve les groupes inactifs
     */
    @Query("SELECT g FROM Groupe g WHERE g.actif = false ORDER BY g.createdAt DESC")
    List<Groupe> findGroupesInactifs();

    /**
     * Trouve les groupes par niveau
     */
    List<Groupe> findByNiveauIgnoreCaseOrderByCreatedAtDesc(String niveau);

    /**
     * Compte le nombre de Talibés dans un groupe
     */
    @Query("SELECT COUNT(t) FROM Groupe g JOIN g.talibes t WHERE g = :groupe")
    long countTalibesInGroupe(@Param("groupe") Groupe groupe);

    /**
     * Trouve les groupes par nombre de membres
     */
    @Query("SELECT g FROM Groupe g WHERE SIZE(g.talibes) >= :minMembers ORDER BY SIZE(g.talibes) DESC")
    List<Groupe> findGroupesByMinMembers(@Param("minMembers") int minMembers);

    /**
     * Trouve les groupes complets
     */
    @Query("SELECT g FROM Groupe g WHERE g.nombreMaxTalibes IS NOT NULL " +
            "AND SIZE(g.talibes) >= g.nombreMaxTalibes ORDER BY g.createdAt DESC")
    List<Groupe> findGroupesComplets();

    /**
     * Trouve les groupes non complets
     */
    @Query("SELECT g FROM Groupe g WHERE g.nombreMaxTalibes IS NULL " +
            "OR SIZE(g.talibes) < g.nombreMaxTalibes ORDER BY g.createdAt DESC")
    List<Groupe> findGroupesNonComplets();

    /**
     * Trouve les groupes les plus récents
     */
    List<Groupe> findTop10ByOrderByCreatedAtDesc();

    /**
     * Vérifier si un nom de groupe existe déjà pour un Oustaz
     */
    @Query("SELECT COUNT(g) > 0 FROM Groupe g WHERE g.oustaz = :oustaz AND LOWER(g.nom) = LOWER(:nom)")
    boolean existsByOustazAndNom(@Param("oustaz") Oustaz oustaz, @Param("nom") String nom);

    /**
     * Vérifier si un nom de groupe existe déjà pour un Oustaz (excluant un ID)
     */
    @Query("SELECT COUNT(g) > 0 FROM Groupe g WHERE g.oustaz = :oustaz AND LOWER(g.nom) = LOWER(:nom) AND g.id != :excludeId")
    boolean existsByOustazAndNomAndIdNot(@Param("oustaz") Oustaz oustaz, @Param("nom") String nom, @Param("excludeId") Long excludeId);

    /**
     * Statistiques des groupes par Oustaz
     */
    @Query("SELECT g.oustaz.nom, g.oustaz.prenom, COUNT(g), AVG(SIZE(g.talibes)) " +
            "FROM Groupe g GROUP BY g.oustaz ORDER BY COUNT(g) DESC")
    List<Object[]> getStatistiquesGroupesParOustaz();

    /**
     * Trouve les groupes avec le plus de messages
     */
    @Query("SELECT g FROM Groupe g ORDER BY SIZE(g.messages) DESC")
    List<Groupe> findGroupesByNombreMessages(Pageable pageable);

    /**
     * Trouve les groupes sans activité récente
     */
    @Query("SELECT g FROM Groupe g WHERE g.id NOT IN (" +
            "SELECT DISTINCT m.groupe.id FROM Message m WHERE m.groupe IS NOT NULL AND m.dateEnvoi > :dateLimit" +
            ") ORDER BY g.createdAt DESC")
    List<Groupe> findGroupesSansActiviteRecente(@Param("dateLimit") LocalDateTime dateLimit);

    /**
     * Groupes d'un Oustaz par statut
     */
    List<Groupe> findByOustazAndActifOrderByCreatedAtDesc(Oustaz oustaz, Boolean actif);

    /**
     * Compte les groupes d'un Oustaz
     */
    long countByOustaz(Oustaz oustaz);

    /**
     * Compte les groupes actifs d'un Oustaz
     */
    long countByOustazAndActif(Oustaz oustaz, Boolean actif);

    /**
     * Groupes avec une couleur spécifique
     */
    List<Groupe> findByCouleurGroupeOrderByCreatedAtDesc(String couleurGroupe);

    /**
     * Total des Talibés dans tous les groupes d'un Oustaz
     */
    @Query("SELECT SUM(SIZE(g.talibes)) FROM Groupe g WHERE g.oustaz = :oustaz")
    Long getTotalTalibesInGroupes(@Param("oustaz") Oustaz oustaz);

    /**
     * Recherche de groupes par nom (alias pour compatibilité)
     */
    @Query("SELECT g FROM Groupe g WHERE LOWER(g.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(g.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "ORDER BY g.nom ASC")
    List<Groupe> searchByNom(@Param("keyword") String keyword);

    /**
     * Recherche de groupes par nom avec pagination (alias pour compatibilité)
     */
    @Query("SELECT g FROM Groupe g WHERE LOWER(g.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(g.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "ORDER BY g.nom ASC")
    Page<Groupe> searchByNom(@Param("keyword") String keyword, Pageable pageable);
}

