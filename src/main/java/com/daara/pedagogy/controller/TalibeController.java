package com.daara.pedagogy.controller;

import com.daara.common.dto.ApisResponse;
import com.daara.common.entity.Oustaz;
import com.daara.common.entity.Talibe;
import com.daara.pedagogy.dto.TalibeRequest;
import com.daara.pedagogy.dto.TalibeResponse;
import com.daara.pedagogy.service.OustazService;
import com.daara.pedagogy.service.TalibeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller pour la gestion des Talibés.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@RestController
@RequestMapping("/api/pedagogy/talibes")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Talibe Management", description = "APIs pour la gestion des Talibés")
public class TalibeController {

    private final TalibeService talibeService;
    private final OustazService oustazService;

    @Operation(summary = "Créer un nouveau Talibé")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<TalibeResponse>> createTalibe(
            @Valid @RequestBody TalibeRequest request,
            HttpServletRequest httpRequest) {

        log.info("Création d'un nouveau Talibé: {}", request.getUsername());

        try {
            Talibe talibe = talibeService.createTalibe(request);
            TalibeResponse response = talibeService.toResponse(talibe);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApisResponse.created(response, "Talibé créé avec succès")
                            .withPath(httpRequest.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(
                            ApisResponse.<TalibeResponse>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                                    .withPath(httpRequest.getRequestURI())
                    );
        }
    }
    @Operation(summary = "Mettre à jour un Talibé")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<TalibeResponse>> updateTalibe(
            @Parameter(description = "ID du Talibé") @PathVariable Long id,
            @Valid @RequestBody TalibeRequest request,
            HttpServletRequest httpRequest) {

        log.info("Mise à jour du Talibé ID: {}", id);

        try {
            Talibe talibe = talibeService.updateTalibe(id, request);
            TalibeResponse response = talibeService.toResponse(talibe);

            return ResponseEntity.ok(ApisResponse.success(response, "Talibé mis à jour avec succès")
                    .withPath(httpRequest.getRequestURI()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(
                            ApisResponse.<TalibeResponse>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                                    .withPath(httpRequest.getRequestURI())
                    );

        }
    }

    @Operation(summary = "Supprimer un Talibé")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<Void>> deleteTalibe(
            @Parameter(description = "ID du Talibé") @PathVariable Long id,
            HttpServletRequest request) {

        log.info("Suppression du Talibé ID: {}", id);
        final String path = request.getRequestURI();
        try {
            talibeService.deleteTalibe(id);
            return ResponseEntity.ok( // 200 avec message
                    ApisResponse.<Void>success("Talibé supprimé avec succès")
                            .withPath(path)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    ApisResponse.<Void>error(e.getMessage(), HttpStatus.BAD_REQUEST.value())
                            .withPath(path)
            );
        }
    }

    @Operation(summary = "Trouver un Talibé par ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ') or hasRole('TALIBE')")
    public ResponseEntity<ApisResponse<TalibeResponse>> findById(
            @Parameter(description = "ID du Talibé") @PathVariable Long id,
            HttpServletRequest request) {

        log.debug("Recherche du Talibé avec l'ID: {}", id);

        return talibeService.findById(id)
                .map(talibe -> {
                    TalibeResponse response = talibeService.toResponse(talibe);
                    return ResponseEntity.ok(ApisResponse.success(response, "Talibé trouvé avec succès")
                            .withPath(request.getRequestURI()));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        ApisResponse.<TalibeResponse>notFound("Talibé introuvable avec l'ID: " + id)
                                .withPath(request.getRequestURI())
                ));
    }

    @Operation(summary = "Trouver les Talibés d'un Oustaz")
    @GetMapping("/oustaz/{oustazId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<Page<TalibeResponse>>> findByOustaz(
            @Parameter(description = "ID de l'Oustaz") @PathVariable Long oustazId,
            @PageableDefault(size = 20, sort = "nom") Pageable pageable,
            HttpServletRequest request) {

        log.debug("Recherche des Talibés de l'Oustaz ID: {}", oustazId);
        final String path = request.getRequestURI();
        return oustazService.findById(oustazId)
                .map(oustaz -> {
                    Page<Talibe> talibes = talibeService.findByOustaz(oustaz, pageable);
                    Page<TalibeResponse> responses = talibes.map(talibeService::toResponse);

                    return ResponseEntity.ok(ApisResponse.success(responses,
                                    String.format("%d Talibé(s) trouvé(s) pour l'Oustaz %s",
                                            responses.getTotalElements(), oustaz.getFullName()))
                            .withPath(request.getRequestURI()));
                })
                .orElseGet(() ->
                        ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(
                                        ApisResponse.<Page<TalibeResponse>>notFound(
                                                        "Oustaz introuvable avec l'ID: " + oustazId)
                                                .withPath(path)
                                )
                );
    }

    @Operation(summary = "Rechercher des Talibés par mot-clé")
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<Page<TalibeResponse>>> searchTalibes(
            @Parameter(description = "Mot-clé de recherche") @RequestParam String keyword,
            @PageableDefault(size = 20, sort = "nom") Pageable pageable,
            HttpServletRequest request) {

        log.debug("Recherche de Talibés avec le mot-clé: {}", keyword);

        Page<Talibe> talibes = talibeService.searchTalibes(keyword, pageable);
        Page<TalibeResponse> responses = talibes.map(talibeService::toResponse);

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("%d Talibé(s) trouvé(s) pour: %s", responses.getTotalElements(), keyword))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Trouver les Talibés par niveau")
    @GetMapping("/niveau/{niveau}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<List<TalibeResponse>>> findByNiveau(
            @Parameter(description = "Niveau des Talibés") @PathVariable String niveau,
            HttpServletRequest request) {

        log.debug("Recherche des Talibés de niveau: {}", niveau);

        List<Talibe> talibes = talibeService.findByNiveau(niveau);
        List<TalibeResponse> responses = talibes.stream()
                .map(talibeService::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("%d Talibé(s) trouvé(s) pour le niveau: %s", responses.size(), niveau))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Compter les Talibés d'un Oustaz")
    @GetMapping("/count/oustaz/{oustazId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<Long>> countByOustaz(
            @Parameter(description = "ID de l'Oustaz") @PathVariable Long oustazId,
            HttpServletRequest request) {
        final String path = request.getRequestURI();
        return oustazService.findById(oustazId)
                .map(oustaz -> {
                    long count = talibeService.countByOustaz(oustaz);
                    return ResponseEntity.ok(ApisResponse.success(count,
                                    String.format("L'Oustaz %s a %d Talibé(s)", oustaz.getFullName(), count))
                            .withPath(request.getRequestURI()));
                })
                .orElseGet(() ->
                        ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(
                                        ApisResponse.<Long>notFound(
                                                        "Oustaz introuvable avec l'ID: " + oustazId)
                                                .withPath(path)
                                )
                );
    }
}
