package com.daara.security;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import com.daara.common.entity.User;
import com.daara.common.enums.UserRole;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Service de gestion des tokens JWT pour l'authentification.
 * Fournit les fonctionnalités de création, validation et extraction des tokens.
 */
@Slf4j
@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration:86400}") // 24h par défaut
    private Long jwtExpiration;

    @Value("${jwt.refresh-expiration:604800}") // 7 jours par défaut
    private Long refreshExpiration;

    @Value("${jwt.issuer:daara-backend}")
    private String issuer;

    private static final String AUTHORITIES_KEY = "authorities";
    private static final String USER_ID_KEY = "userId";
    private static final String USER_ROLE_KEY = "role";
    private static final String DAARA_ID_KEY = "daaraId";
    private static final String FULL_NAME_KEY = "fullName";
    private static final String TOKEN_TYPE_KEY = "tokenType";

    // =============================================================================
    // CRÉATION DE TOKENS
    // =============================================================================

    /**
     * Génère un token JWT pour un utilisateur
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * Génère un token JWT avec des claims personnalisés
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtExpiration, "access");
    }

    /**
     * Génère un token JWT à partir d'une entité User (plus de métadonnées)
     */
    public String generateToken(User user) {
        Map<String, Object> claims = buildUserClaims(user);
        return buildToken(claims, user, jwtExpiration, "access");
    }

    /**
     * Génère un refresh token
     */
    public String generateRefreshToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(TOKEN_TYPE_KEY, "refresh");
        return buildToken(claims, userDetails, refreshExpiration, "refresh");
    }

    /**
     * Génère un refresh token à partir d'une entité User
     */
    public String generateRefreshToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(TOKEN_TYPE_KEY, "refresh");
        claims.put(USER_ID_KEY, user.getId());
        claims.put(USER_ROLE_KEY, user.getRole().name());
        return buildToken(claims, user, refreshExpiration, "refresh");
    }

    /**
     * Construit un token JWT avec les paramètres donnés
     */
    private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails,
                              Long expiration, String tokenType) {

        List<String> authorities = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration * 1000);

        JwtBuilder builder = Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuer(issuer)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .claim(AUTHORITIES_KEY, authorities)
                .claim(TOKEN_TYPE_KEY, tokenType)
                .signWith(getSignInKey(), SignatureAlgorithm.HS512);

        return builder.compact();
    }

    /**
     * Construit les claims spécifiques à l'entité User
     */
    private Map<String, Object> buildUserClaims(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(USER_ID_KEY, user.getId());
        claims.put(USER_ROLE_KEY, user.getRole().name());
        claims.put(FULL_NAME_KEY, user.getFullName());

        // Ajouter l'ID du Daara si c'est un Oustaz ou Talibé
        if (user instanceof com.daara.common.entity.Oustaz oustaz) {
            claims.put(DAARA_ID_KEY, oustaz.getDaara().getId());
        } else if (user instanceof com.daara.common.entity.Talibe talibe) {
            claims.put(DAARA_ID_KEY, talibe.getOustaz().getDaara().getId());
        }

        return claims;
    }

    // =============================================================================
    // EXTRACTION D'INFORMATIONS
    // =============================================================================

    /**
     * Extrait le nom d'utilisateur du token
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extrait l'ID utilisateur du token
     */
    public Long extractUserId(String token) {
        return extractClaim(token, claims -> claims.get(USER_ID_KEY, Long.class));
    }

    /**
     * Extrait le rôle utilisateur du token
     */
    public UserRole extractUserRole(String token) {
        String roleString = extractClaim(token, claims -> claims.get(USER_ROLE_KEY, String.class));
        return roleString != null ? UserRole.valueOf(roleString) : null;
    }

    /**
     * Extrait l'ID du Daara du token
     */
    public Long extractDaaraId(String token) {
        return extractClaim(token, claims -> claims.get(DAARA_ID_KEY, Long.class));
    }

    /**
     * Extrait le nom complet de l'utilisateur
     */
    public String extractFullName(String token) {
        return extractClaim(token, claims -> claims.get(FULL_NAME_KEY, String.class));
    }

    /**
     * Extrait les autorités du token
     */
    @SuppressWarnings("unchecked")
    public List<String> extractAuthorities(String token) {
        return extractClaim(token, claims -> (List<String>) claims.get(AUTHORITIES_KEY));
    }

    /**
     * Extrait le type de token (access/refresh)
     */
    public String extractTokenType(String token) {
        return extractClaim(token, claims -> claims.get(TOKEN_TYPE_KEY, String.class));
    }

    /**
     * Extrait la date d'expiration du token
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extrait la date d'émission du token
     */
    public Date extractIssuedAt(String token) {
        return extractClaim(token, Claims::getIssuedAt);
    }

    /**
     * Extrait un claim spécifique du token
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extrait tous les claims du token
     */
    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSignInKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            log.warn("Token JWT expiré: {}", e.getMessage());
            throw e;
        } catch (MalformedJwtException e) {
            log.warn("Token JWT malformé: {}", e.getMessage());
            throw e;
        } catch (SignatureException e) {
            log.warn("Signature JWT invalide: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Erreur lors du parsing du token JWT", e);
            throw new JwtException("Erreur lors du traitement du token JWT", e);
        }
    }

    // =============================================================================
    // VALIDATION
    // =============================================================================

    /**
     * Valide un token pour un utilisateur donné
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token);
            return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (Exception e) {
            log.debug("Token invalide: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Vérifie si un token est expiré
     */
    public boolean isTokenExpired(String token) {
        try {
            return extractExpiration(token).before(new Date());
        } catch (Exception e) {
            log.debug("Erreur lors de la vérification d'expiration: {}", e.getMessage());
            return true;
        }
    }

    /**
     * Vérifie si un token est un refresh token
     */
    public boolean isRefreshToken(String token) {
        try {
            String tokenType = extractTokenType(token);
            return "refresh".equals(tokenType);
        } catch (Exception e) {
            log.debug("Erreur lors de la vérification du type de token: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Vérifie si un token est un access token
     */
    public boolean isAccessToken(String token) {
        try {
            String tokenType = extractTokenType(token);
            return "access".equals(tokenType) || tokenType == null; // null pour compatibilité
        } catch (Exception e) {
            log.debug("Erreur lors de la vérification du type de token: {}", e.getMessage());
            return false;
        }
    }

    // =============================================================================
    // UTILITAIRES
    // =============================================================================

    /**
     * Calcule le temps restant avant expiration (en secondes)
     */
    public long getTimeUntilExpiration(String token) {
        try {
            Date expiration = extractExpiration(token);
            long timeUntilExpiration = (expiration.getTime() - System.currentTimeMillis()) / 1000;
            return Math.max(0, timeUntilExpiration);
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Vérifie si le token expire bientôt (dans les 5 minutes)
     */
    public boolean isTokenExpiringSoon(String token) {
        return getTimeUntilExpiration(token) < 300; // 5 minutes
    }

    /**
     * Obtient des informations sur le token pour le debugging
     */
    public Map<String, Object> getTokenInfo(String token) {
        try {
            Claims claims = extractAllClaims(token);
            Map<String, Object> info = new HashMap<>();
            info.put("subject", claims.getSubject());
            info.put("issuer", claims.getIssuer());
            info.put("issuedAt", claims.getIssuedAt());
            info.put("expiration", claims.getExpiration());
            info.put("tokenType", claims.get(TOKEN_TYPE_KEY));
            info.put("role", claims.get(USER_ROLE_KEY));
            info.put("authorities", claims.get(AUTHORITIES_KEY));
            info.put("expired", isTokenExpired(token));
            info.put("timeUntilExpiration", getTimeUntilExpiration(token));
            return info;
        } catch (Exception e) {
            Map<String, Object> errorInfo = new HashMap<>();
            errorInfo.put("error", e.getMessage());
            errorInfo.put("valid", false);
            return errorInfo;
        }
    }

    /**
     * Obtient la clé de signature
     */
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Convertit une date en LocalDateTime
     */
    private LocalDateTime toLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}
