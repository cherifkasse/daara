package com.daara.pedagogy.service;

import com.daara.common.entity.Daara;
import com.daara.common.entity.Oustaz;
import com.daara.common.enums.UserStatus;
import com.daara.pedagogy.dto.OustazSummaryResponse;
import com.daara.pedagogy.repository.OustazRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des Oustaz.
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
public class OustazService {

    private final OustazRepository oustazRepository;

    /**
     * Trouve un Oustaz par ID
     */
    public Optional<Oustaz> findById(Long id) {
        log.debug("Recherche de l'Oustaz avec l'ID: {}", id);
        return oustazRepository.findById(id);
    }

    /**
     * Trouve un Oustaz actif par nom d'utilisateur
     */
    public Optional<Oustaz> findByUsername(String username) {
        log.debug("Recherche de l'Oustaz avec le nom d'utilisateur: {}", username);
        return oustazRepository.findByUsernameAndStatut(username, UserStatus.ACTIF);
    }

    /**
     * Trouve tous les Oustaz actifs d'un Daara
     */
    public List<Oustaz> findByDaara(Daara daara) {
        log.debug("Recherche des Oustaz du Daara: {}", daara.getNom());
        return oustazRepository.findByDaaraAndStatut(daara, UserStatus.ACTIF);
    }

    /**
     * Trouve tous les Oustaz actifs d'un Daara avec pagination
     */
    public Page<Oustaz> findByDaara(Daara daara, Pageable pageable) {
        log.debug("Recherche paginée des Oustaz du Daara: {}", daara.getNom());
        return oustazRepository.findByDaaraAndStatut(daara, UserStatus.ACTIF, pageable);
    }

    /**
     * Recherche d'Oustaz par mot-clé
     */
    public Page<Oustaz> searchOustaz(String keyword, Pageable pageable) {
        log.debug("Recherche d'Oustaz avec le mot-clé: {}", keyword);
        return oustazRepository.searchByKeyword(keyword, UserStatus.ACTIF, pageable);
    }

    /**
     * Compte le nombre d'Oustaz actifs dans un Daara
     */
    public long countByDaara(Daara daara) {
        return oustazRepository.countByDaaraAndStatut(daara, UserStatus.ACTIF);
    }

    /**
     * Vérifie si un nom d'utilisateur existe déjà
     */
    public boolean existsByUsername(String username) {
        return oustazRepository.existsByUsername(username);
    }

    /**
     * Trouve les Oustaz avec le plus de Talibés
     */
    public List<Oustaz> findTopOustazByNombreTalibes(Pageable pageable) {
        log.debug("Recherche des Oustaz avec le plus de Talibés");
        return oustazRepository.findTopOustazByNombreTalibes(UserStatus.ACTIF, pageable);
    }

    /**
     * Convertit un Oustaz en DTO résumé
     */
    public OustazSummaryResponse toSummaryResponse(Oustaz oustaz) {
        if (oustaz == null) return null;

        return OustazSummaryResponse.builder()
                .id(oustaz.getId())
                .nomComplet(oustaz.getFullName())
                .specialite(oustaz.getSpecialite())
                .email(oustaz.getEmail())
                .telephone(oustaz.getTelephone())
                .build();
    }
}

