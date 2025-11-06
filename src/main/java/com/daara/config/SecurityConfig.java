package com.daara.config;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 11/09/2025, jeudi
 */
import com.daara.security.JwtAuthenticationFilter;
import com.daara.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Configuration de sécurité Spring Security pour l'application Daara.
 * Gère l'authentification JWT, l'autorisation par rôles et la protection des endpoints.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthFilter;

    /**
     * Configuration de la chaîne de filtres de sécurité
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // Endpoints publics
                        .requestMatchers(
                                new AntPathRequestMatcher("/api/auth/**"),
                                new AntPathRequestMatcher("/api/public/**"),
                                new AntPathRequestMatcher("/v3/api-docs/**"),
                                new AntPathRequestMatcher("/swagger-ui/**"),
                                new AntPathRequestMatcher("/swagger-ui.html"),
                                new AntPathRequestMatcher("/actuator/health"),
                                new AntPathRequestMatcher("/actuator/info")
                        ).permitAll()

                        // Endpoints administrateur (SuperAdmin uniquement)
                        .requestMatchers(new AntPathRequestMatcher("/api/admin/**"))
                        .hasRole("SUPER_ADMIN")

                        // Endpoints Oustaz (SuperAdmin et Oustaz)
                        .requestMatchers(new AntPathRequestMatcher("/api/oustaz/**"))
                        .hasAnyRole("SUPER_ADMIN", "OUSTAZ")

                        // Endpoints Talibé (tous les rôles)
                        .requestMatchers(new AntPathRequestMatcher("/api/talibe/**"))
                        .hasAnyRole("SUPER_ADMIN", "OUSTAZ", "TALIBE")

                        // Endpoints de messaging (Oustaz et Talibé)
                        .requestMatchers(new AntPathRequestMatcher("/api/messaging/**"))
                        .hasAnyRole("SUPER_ADMIN", "OUSTAZ", "TALIBE")

                        // Endpoints de média (tous les utilisateurs connectés)
                        .requestMatchers(new AntPathRequestMatcher("/api/media/**"))
                        .authenticated()

                        // Endpoints de rapport (SuperAdmin et Oustaz)
                        .requestMatchers(new AntPathRequestMatcher("/api/reporting/**"))
                        .hasAnyRole("SUPER_ADMIN", "OUSTAZ")

                        // Tous les autres endpoints nécessitent une authentification
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Fournisseur d'authentification utilisant BCrypt pour le hashage des mots de passe
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Gestionnaire d'authentification
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Encodeur de mot de passe BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
