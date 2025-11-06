package com.daara.pedagogy.controller;


import com.daara.common.dto.ApisResponse;
import com.daara.common.entity.Daara;
import com.daara.common.entity.Oustaz;
import com.daara.pedagogy.dto.OustazSummaryResponse;
import com.daara.pedagogy.service.OustazService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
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
 * Controller pour la gestion des Oustaz.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@RestController
@RequestMapping("/api/pedagogy/oustazs")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Oustaz Management", description = "APIs pour la gestion des Oustaz")
public class OustazController {

    private final OustazService oustazService;

    @Operation(summary = "Trouver un Oustaz par ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<OustazSummaryResponse>> findById(
            @Parameter(description = "ID de l'Oustaz") @PathVariable Long id,
            HttpServletRequest request) {
        var path = request.getRequestURI();
        log.debug("Recherche de l'Oustaz avec l'ID: {}", id);

        return oustazService.findById(id)
                .map(oustaz -> {
                    OustazSummaryResponse response = oustazService.toSummaryResponse(oustaz);
                    return ResponseEntity.ok(ApisResponse.success(response, "Oustaz trouvé avec succès")
                            .withPath(request.getRequestURI()));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(
                                ApisResponse.<OustazSummaryResponse>notFound("Oustaz introuvable avec l'ID: " + id)
                                        .withPath(path)
                        ));
    }

    @Operation(summary = "Trouver un Oustaz par nom d'utilisateur")
    @GetMapping("/username/{username}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<OustazSummaryResponse>> findByUsername(
            @Parameter(description = "Nom d'utilisateur") @PathVariable String username,
            HttpServletRequest request) {

        log.debug("Recherche de l'Oustaz avec le nom d'utilisateur: {}", username);
        final String path = request.getRequestURI();
        return oustazService.findByUsername(username)
                .map(oustaz -> {
                    OustazSummaryResponse response = oustazService.toSummaryResponse(oustaz);
                    return ResponseEntity.ok(ApisResponse.success(response, "Oustaz trouvé avec succès")
                            .withPath(request.getRequestURI()));
                })
                .orElseGet(() ->
                        ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(
                                        ApisResponse.<OustazSummaryResponse>notFound(
                                                        "Oustaz introuvable avec le nom d'utilisateur: " + username)
                                                .withPath(path)
                                )
                );
    }

    @Operation(summary = "Rechercher des Oustaz par mot-clé")
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OUSTAZ')")
    public ResponseEntity<ApisResponse<Page<OustazSummaryResponse>>> searchOustaz(
            @Parameter(description = "Mot-clé de recherche") @RequestParam String keyword,
            @PageableDefault(size = 10, sort = "nom") Pageable pageable,
            HttpServletRequest request) {

        log.debug("Recherche d'Oustaz avec le mot-clé: {}", keyword);

        Page<Oustaz> oustazs = oustazService.searchOustaz(keyword, pageable);
        Page<OustazSummaryResponse> responses = oustazs.map(oustazService::toSummaryResponse);

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("%d Oustaz(s) trouvé(s) pour: %s", responses.getTotalElements(), keyword))
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Vérifier l'existence d'un nom d'utilisateur")
    @GetMapping("/exists/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApisResponse<Boolean>> existsByUsername(
            @Parameter(description = "Nom d'utilisateur à vérifier") @PathVariable String username,
            HttpServletRequest request) {

        boolean exists = oustazService.existsByUsername(username);
        String message = exists ? "Le nom d'utilisateur existe déjà" : "Le nom d'utilisateur est disponible";

        return ResponseEntity.ok(ApisResponse.success(exists, message)
                .withPath(request.getRequestURI()));
    }

    @Operation(summary = "Trouver les Oustaz avec le plus de Talibés")
    @GetMapping("/top-by-talibes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApisResponse<List<OustazSummaryResponse>>> getTopOustazByNombreTalibes(
            @Parameter(description = "Nombre d'Oustaz à retourner") @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {

        log.debug("Recherche du top {} des Oustaz par nombre de Talibés", limit);

        List<Oustaz> topOustaz = oustazService.findTopOustazByNombreTalibes(
                Pageable.ofSize(limit));

        List<OustazSummaryResponse> responses = topOustaz.stream()
                .map(oustazService::toSummaryResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApisResponse.success(responses,
                        String.format("Top %d des Oustaz par nombre de Talibés", responses.size()))
                .withPath(request.getRequestURI()));
    }
}


