package com.daara.pedagogy.service;

import com.daara.common.entity.Sourate;
import com.daara.pedagogy.dto.SourateRequest;
import com.daara.pedagogy.dto.SourateSummaryResponse;
import com.daara.pedagogy.repository.SourateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des Sourates.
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
public class SourateService {

    private final SourateRepository sourateRepository;

    /**
     * Crée une nouvelle Sourate
     */
    @Transactional
    public Sourate createSourate(SourateRequest request) {
        log.info("Création d'une nouvelle Sourate: {}", request.getNom());

        // Vérifier l'unicité de l'ordre
        if (sourateRepository.existsByOrdre(request.getOrdre())) {
            throw new IllegalArgumentException("Une sourate avec cet ordre existe déjà: " + request.getOrdre());
        }

        // Vérifier l'unicité du nom
        if (sourateRepository.existsByNomIgnoreCase(request.getNom())) {
            throw new IllegalArgumentException("Une sourate avec ce nom existe déjà: " + request.getNom());
        }

        Sourate sourate = new Sourate();
        sourate.setNom(request.getNom());
        sourate.setNomArabe(request.getNomArabe());
        sourate.setOrdre(request.getOrdre());
        sourate.setNombreVersets(request.getNombreVersets());
        sourate.setDescription(request.getDescription());
        sourate.setLieuRevelation(request.getLieuRevelation());
        sourate.setOrdreRevelation(request.getOrdreRevelation());

        Sourate savedSourate = sourateRepository.save(sourate);
        log.info("Sourate créée avec succès: {}", savedSourate.getId());

        return savedSourate;
    }

    /**
     * Met à jour une Sourate
     */
    @Transactional
    public Sourate updateSourate(Long id, SourateRequest request) {
        log.info("Mise à jour de la Sourate ID: {}", id);

        Sourate sourate = sourateRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sourate introuvable avec l'ID: " + id));

        // Vérifier l'unicité de l'ordre si modifié
        if (!sourate.getOrdre().equals(request.getOrdre()) &&
                sourateRepository.existsByOrdre(request.getOrdre())) {
            throw new IllegalArgumentException("Une sourate avec cet ordre existe déjà: " + request.getOrdre());
        }

        // Vérifier l'unicité du nom si modifié
        if (!sourate.getNom().equalsIgnoreCase(request.getNom()) &&
                sourateRepository.existsByNomIgnoreCase(request.getNom())) {
            throw new IllegalArgumentException("Une sourate avec ce nom existe déjà: " + request.getNom());
        }

        sourate.setNom(request.getNom());
        sourate.setNomArabe(request.getNomArabe());
        sourate.setOrdre(request.getOrdre());
        sourate.setNombreVersets(request.getNombreVersets());
        sourate.setDescription(request.getDescription());
        sourate.setLieuRevelation(request.getLieuRevelation());
        sourate.setOrdreRevelation(request.getOrdreRevelation());

        return sourateRepository.save(sourate);
    }

    /**
     * Supprime une Sourate
     */
    @Transactional
    public void deleteSourate(Long id) {
        log.info("Suppression de la Sourate ID: {}", id);

        Sourate sourate = sourateRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sourate introuvable avec l'ID: " + id));

        // Vérifier qu'elle n'est pas utilisée dans des progressions
        if (!sourate.getProgressions().isEmpty()) {
            throw new IllegalStateException("Impossible de supprimer la sourate car elle est utilisée dans des progressions");
        }

        sourateRepository.delete(sourate);
        log.info("Sourate supprimée avec succès: {}", id);
    }

    /**
     * Trouve une Sourate par ID
     */
    public Optional<Sourate> findById(Long id) {
        return sourateRepository.findById(id);
    }

    /**
     * Trouve toutes les Sourates ordonnées
     */
    public List<Sourate> findAllOrdered() {
        return sourateRepository.findAllByOrderByOrdreAsc();
    }

    /**
     * Trouve une Sourate par ordre
     */
    public Optional<Sourate> findByOrdre(Integer ordre) {
        return sourateRepository.findByOrdre(ordre);
    }

    /**
     * Trouve une Sourate par nom
     */
    public Optional<Sourate> findByNom(String nom) {
        return sourateRepository.findByNomIgnoreCase(nom);
    }

    /**
     * Recherche de Sourates par mot-clé
     */
    public List<Sourate> searchSourates(String keyword) {
        return sourateRepository.searchByKeyword(keyword);
    }

    /**
     * Trouve les Sourates courtes
     */
    public List<Sourate> findSouratesCourtes(Integer maxVersets) {
        return sourateRepository.findSourateCourtes(maxVersets);
    }

    /**
     * Trouve les Sourates par lieu de révélation
     */
    public List<Sourate> findByLieuRevelation(String lieu) {
        return sourateRepository.findByLieuRevelationIgnoreCase(lieu, Sort.by("ordre"));
    }

    /**
     * Convertit une Sourate en DTO résumé
     */
    public SourateSummaryResponse toSummaryResponse(Sourate sourate) {
        if (sourate == null) return null;

        return SourateSummaryResponse.builder()
                .id(sourate.getId())
                .nom(sourate.getNom())
                .nomArabe(sourate.getNomArabe())
                .ordre(sourate.getOrdre())
                .nombreVersets(sourate.getNombreVersets())
                .build();
    }
}
