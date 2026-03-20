package com.groupeisi.company.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * ================================================
 * Configuration Swagger / OpenAPI 3
 * ================================================
 * Accessible sur : http://localhost:8080/swagger-ui.html
 *
 * Le schéma de sécurité "bearerAuth" permet de
 * tester les endpoints protégés directement depuis
 * l'interface Swagger en fournissant le token JWT
 * ================================================
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Achat En Ligne API")
                        .version("1.0.0")
                        .description("""
                                ## Microservice Achat En Ligne - Groupe ISI
                                
                                API REST pour la gestion des achats et ventes en ligne.
                                
                                ### Fonctionnalités :
                                - **Authentification JWT** : Login/Register avec token Bearer
                                - **Gestion des utilisateurs** : CRUD UserAccount
                                - **Gestion des produits** : CRUD Produits + gestion du stock
                                - **Achats** : Enregistrement et suivi des achats
                                - **Ventes** : Enregistrement et suivi des ventes
                                
                                ### Comment s'authentifier :
                                1. Appeler `POST /api/auth/login` avec email/password
                                2. Copier le token JWT retourné
                                3. Cliquer sur **Authorize** et coller le token
                                """)
                        .contact(new Contact()
                                .name("Groupe ISI")
                                .email("contact@groupeisi.com")
                                .url("https://www.groupeisi.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0"))
                )
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Serveur de développement"),
                        new Server().url("https://api.groupeisi.com").description("Serveur de production")
                ))
                // Schéma de sécurité JWT Bearer
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Saisir le token JWT : eyJhbGc...")
                        )
                )
                // Applique la sécurité JWT à toute l'API
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
