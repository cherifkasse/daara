package com.daara.config;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 11/09/2025, jeudi
 */
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.Components;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration OpenAPI/Swagger pour la documentation de l'API Daara.
 * Fournit une interface interactive pour tester les endpoints.
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Value("${server.servlet.context-path:/api}")
    private String contextPath;

    /**
     * Configuration de la documentation OpenAPI
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Daara Management API")
                        .version("1.0.0")
                        .description("""
                                API pour la gestion des Daaras (écoles coraniques).
                                
                                Cette API permet de gérer :
                                - Les Daaras et leurs Oustazs
                                - Les Talibés et leur progression
                                - Le corpus coranique (Sourates et Versets)
                                - La messagerie entre Oustazs et Talibés
                                - Les médias (audio, vidéo, documents)
                                - Les rapports de progression
                                
                                **Authentification**: JWT Bearer Token requis pour la plupart des endpoints.
                                """)
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT"))
                        .contact(new Contact()
                                .name("Équipe Daara")
                                .email("support@daara.com")
                                .url("https://daara.com")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort + contextPath)
                                .description("Serveur de développement"),
                        new Server()
                                .url("https://api.daara.com")
                                .description("Serveur de production")
                ))
                .components(new Components()
                        .addSecuritySchemes("Bearer", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token JWT pour l'authentification. Format: Bearer {token}")))
                .addSecurityItem(new SecurityRequirement().addList("Bearer"));
    }
}
