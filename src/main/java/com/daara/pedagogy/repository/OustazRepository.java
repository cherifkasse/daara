package com.daara.pedagogy.repository;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import com.daara.common.entity.Oustaz;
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
 * Repository pour la gestion des Oustaz.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@Repository
public interface OustazRepository extends JpaRepository<Oustaz, Long> {

    /**
     * Trouve un Oustaz par son nom d'utilisateur
     */
    Optional<Oustaz> findByUsernameAndStatut(String username, UserStatus statut);

    /**
     * Trouve tous les Oustaz d'un Daara
     */
    List<Oustaz> findByDaaraAndStatut(Daara daara, UserStatus statut);

    /**
     * Trouve tous les Oustaz d'un Daara avec pagination
     */
    Page<Oustaz> findByDaaraAndStatut(Daara daara, UserStatus statut, Pageable pageable);

    /**
     * Trouve les Oustaz par spécialité
     */
    List<Oustaz> findBySpecialiteContainingIgnoreCaseAndStatut(String specialite, UserStatus statut);

    /**
     * Compte le nombre d'Oustaz actifs dans un Daara
     */
    @Query("SELECT COUNT(o) FROM Oustaz o WHERE o.daara = :daara AND o.statut = :statut")
    long countByDaaraAndStatut(@Param("daara") Daara daara, @Param("statut") UserStatus statut);

    /**
     * Trouve les Oustaz avec le plus de Talibés
     */
    @Query("SELECT o FROM Oustaz o WHERE o.statut = :statut ORDER BY SIZE(o.talibes) DESC")
    List<Oustaz> findTopOustazByNombreTalibes(@Param("statut") UserStatus statut, Pageable pageable);

    /**
     * Recherche d'Oustaz par nom, prénom ou spécialité
     */
    @Query("SELECT o FROM Oustaz o WHERE o.statut = :statut AND " +
            "(LOWER(o.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(o.prenom) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(o.specialite) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Oustaz> searchByKeyword(@Param("keyword") String keyword,
                                 @Param("statut") UserStatus statut,
                                 Pageable pageable);

    /**
     * Vérifie l'existence par nom d'utilisateur
     */
    boolean existsByUsername(String username);
}
