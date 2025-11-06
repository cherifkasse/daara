package com.daara.pedagogy.repository;

/**
 * @author : Mamadou Cherif KASSE
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, samedi
 * @version : 1.0
 */
import com.daara.common.entity.Verset;
import com.daara.common.entity.Sourate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des Versets.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@Repository
public interface VersetRepository extends JpaRepository<Verset, Long> {

    /**
     * Trouve un verset par sourate et numéro
     */
    Optional<Verset> findBySourateAndNumero(Sourate sourate, Integer numero);

    /**
     * Trouve tous les versets d'une sourate
     */
    List<Verset> findBySourateOrderByNumeroAsc(Sourate sourate);

    /**
     * Trouve les versets d'une sourate avec pagination
     */
    Page<Verset> findBySourate(Sourate sourate, Pageable pageable);

    /**
     * Trouve les versets ayant un audio
     */
    List<Verset> findByAudioUrlIsNotNullOrderBySourateOrdreAscNumeroAsc();

    /**
     * Trouve les versets par plage de numéros dans une sourate
     */
    @Query("SELECT v FROM Verset v WHERE v.sourate = :sourate AND v.numero BETWEEN :numeroDebut AND :numeroFin ORDER BY v.numero ASC")
    List<Verset> findVersetsByRange(@Param("sourate") Sourate sourate,
                                    @Param("numeroDebut") Integer numeroDebut,
                                    @Param("numeroFin") Integer numeroFin);

    /**
     * Recherche de versets par contenu arabe
     */
    @Query("SELECT v FROM Verset v WHERE LOWER(v.texteArabe) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Verset> searchByTexteArabe(@Param("keyword") String keyword);

    /**
     * Recherche de versets par traduction
     */
    @Query("SELECT v FROM Verset v WHERE LOWER(v.traduction) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Verset> searchByTraduction(@Param("keyword") String keyword);

    /**
     * Compte les versets d'une sourate
     */
    @Query("SELECT COUNT(v) FROM Verset v WHERE v.sourate = :sourate")
    long countBySourate(@Param("sourate") Sourate sourate);

    /**
     * Trouve le dernier verset d'une sourate
     */
    Optional<Verset> findTopBySourateOrderByNumeroDesc(Sourate sourate);

    /**
     * Vérifie l'existence d'un verset
     */
    boolean existsBySourateAndNumero(Sourate sourate, Integer numero);
}
