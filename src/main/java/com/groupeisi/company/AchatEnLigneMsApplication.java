package com.groupeisi.company;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * ================================================
 * Point d'entrée principal du microservice
 * Achat En Ligne - Groupe ISI
 * ================================================
 * @EnableCaching : Active le système de cache Spring
 */
@SpringBootApplication
@EnableCaching
public class AchatEnLigneMsApplication {

    public static void main(String[] args) {
        SpringApplication.run(AchatEnLigneMsApplication.class, args);
    }
}
