package com.daara.security;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import com.daara.common.dto.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Filtre d'authentification JWT qui intercepte les requêtes HTTP
 * et valide les tokens d'authentification.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final ObjectMapper objectMapper;

    // URLs publiques qui ne nécessitent pas d'authentification
    private static final List<String> PUBLIC_URLS = Arrays.asList(
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/refresh-token",
            "/api/auth/forgot-password",
            "/api/auth/reset-password",
            "/api/public/",
            "/v3/api-docs",
            "/swagger-ui",
            "/swagger-resources",
            "/actuator/health",
            "/actuator/info"
    );

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String requestPath = request.getRequestURI();
        final String authHeader = request.getHeader("Authorization");

        // Log de la requête pour debugging
        log.debug("Traitement de la requête: {} {}", request.getMethod(), requestPath);

        // Vérifier si l'URL est publique
        if (isPublicUrl(requestPath)) {
            log.debug("URL publique détectée: {}", requestPath);
            filterChain.doFilter(request, response);
            return;
        }

        // Vérifier la présence du header Authorization
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("Header Authorization manquant ou invalide pour: {}", requestPath);
            handleAuthenticationError(response, "Token d'authentification manquant", 401);
            return;
        }

        try {
            final String jwt = authHeader.substring(7);
            final String userEmail = jwtService.extractUsername(jwt);

            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

                if (jwtService.isTokenValid(jwt, userDetails)) {
                    // Vérifier que c'est un access token
                    if (!jwtService.isAccessToken(jwt)) {
                        log.warn("Tentative d'utilisation d'un refresh token comme access token pour: {}", userEmail);
                        handleAuthenticationError(response, "Type de token invalide", 401);
                        return;
                    }

                    // Créer le contexte d'authentification
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    // Ajouter des headers utiles pour l'application frontend
                    addUserInfoHeaders(response, jwt);

                    log.debug("Utilisateur authentifié avec succès: {}", userEmail);
                } else {
                    log.warn("Token invalide pour l'utilisateur: {}", userEmail);
                    handleAuthenticationError(response, "Token d'authentification invalide", 401);
                    return;
                }
            }

        } catch (JwtException e) {
            log.warn("Erreur JWT: {}", e.getMessage());
            handleAuthenticationError(response, "Token d'authentification invalide: " + e.getMessage(), 401);
            return;
        } catch (Exception e) {
            log.error("Erreur lors du traitement du token JWT", e);
            handleAuthenticationError(response, "Erreur d'authentification", 500);
            return;
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Vérifie si l'URL est publique (ne nécessite pas d'authentification)
     */
    private boolean isPublicUrl(String requestPath) {
        return PUBLIC_URLS.stream().anyMatch(requestPath::startsWith);
    }

    /**
     * Ajoute des headers avec les informations utilisateur pour le frontend
     */
    private void addUserInfoHeaders(HttpServletResponse response, String jwt) {
        try {
            response.setHeader("X-User-Role", jwtService.extractUserRole(jwt).name());

            Long userId = jwtService.extractUserId(jwt);
            if (userId != null) {
                response.setHeader("X-User-ID", userId.toString());
            }

            Long daaraId = jwtService.extractDaaraId(jwt);
            if (daaraId != null) {
                response.setHeader("X-Daara-ID", daaraId.toString());
            }

            String fullName = jwtService.extractFullName(jwt);
            if (fullName != null) {
                response.setHeader("X-User-Name", fullName);
            }

            // Avertir si le token expire bientôt
            if (jwtService.isTokenExpiringSoon(jwt)) {
                response.setHeader("X-Token-Expiring", "true");
                response.setHeader("X-Token-Expires-In", String.valueOf(jwtService.getTimeUntilExpiration(jwt)));
            }

        } catch (Exception e) {
            log.debug("Erreur lors de l'ajout des headers utilisateur: {}", e.getMessage());
        }
    }

    /**
     * Gère les erreurs d'authentification en renvoyant une réponse JSON appropriée
     */
    private void handleAuthenticationError(HttpServletResponse response, String message, int statusCode)
            throws IOException {

        response.setStatus(statusCode);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        ErrorResponse errorResponse = ErrorResponse.unauthorized(message);

        // Ajouter des suggestions selon le type d'erreur
        if (message.contains("manquant")) {
            errorResponse.withSuggestions(List.of(
                    "Ajoutez le header 'Authorization: Bearer <token>' à votre requête",
                    "Connectez-vous pour obtenir un token valide"
            ));
        } else if (message.contains("invalide") || message.contains("expiré")) {
            errorResponse.withSuggestions(List.of(
                    "Reconnectez-vous pour obtenir un nouveau token",
                    "Vérifiez que votre token n'est pas expiré"
            ));
        }

        String jsonResponse = objectMapper.writeValueAsString(errorResponse);
        response.getWriter().write(jsonResponse);
        response.getWriter().flush();
    }

    /**
     * Détermine si le filtre doit être appliqué à cette requête
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        // Ne pas filtrer les requêtes OPTIONS (CORS preflight)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // Ne pas filtrer les ressources statiques
        return path.startsWith("/static/") ||
                path.startsWith("/css/") ||
                path.startsWith("/js/") ||
                path.startsWith("/images/") ||
                path.endsWith(".ico");
    }
}
