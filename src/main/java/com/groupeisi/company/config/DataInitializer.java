package com.groupeisi.company.config;

import com.groupeisi.company.entities.Achats;
import com.groupeisi.company.entities.Produits;
import com.groupeisi.company.entities.UserAccount;
import com.groupeisi.company.entities.Ventes;
import com.groupeisi.company.repository.AchatsRepository;
import com.groupeisi.company.repository.ProduitsRepository;
import com.groupeisi.company.repository.UserAccountRepository;
import com.groupeisi.company.repository.VentesRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * ================================================
 * Initialisation des données de démonstration
 * S'exécute au démarrage de l'application
 * ================================================
 * Crée :
 *  - 1 admin + 2 utilisateurs standards
 *  - 4 produits avec stocks variés
 *  - 3 achats de démonstration
 *  - 2 ventes de démonstration
 * ================================================
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserAccountRepository userRepo;
    private final ProduitsRepository    produitRepo;
    private final AchatsRepository      achatsRepo;
    private final VentesRepository      ventesRepo;
    private final PasswordEncoder       passwordEncoder;

    @Override
    public void run(String... args) {
        log.info("========================================");
        log.info("  INITIALISATION DES DONNÉES DE DÉMO");
        log.info("========================================");

        // ---- UTILISATEURS ----
        UserAccount admin = userRepo.save(UserAccount.builder()
                .email("admin@groupeisi.com")
                .password(passwordEncoder.encode("admin123"))
                .role("ADMIN")
                .build());

        UserAccount user1 = userRepo.save(UserAccount.builder()
                .email("alice@groupeisi.com")
                .password(passwordEncoder.encode("alice123"))
                .role("USER")
                .build());

        UserAccount user2 = userRepo.save(UserAccount.builder()
                .email("bob@groupeisi.com")
                .password(passwordEncoder.encode("bob123"))
                .role("USER")
                .build());

        log.info("✅ Utilisateurs créés : admin, alice, bob");

        // ---- PRODUITS ----
        Produits laptop = produitRepo.save(Produits.builder()
                .ref("TECH-001")
                .name("Laptop Dell XPS 15")
                .stock(50.0)
                .user(admin)
                .build());

        Produits phone = produitRepo.save(Produits.builder()
                .ref("TECH-002")
                .name("Samsung Galaxy S24")
                .stock(120.0)
                .user(admin)
                .build());

        Produits chaise = produitRepo.save(Produits.builder()
                .ref("MEUBL-001")
                .name("Chaise Ergonomique Pro")
                .stock(8.0)          // stock faible intentionnel
                .user(user1)
                .build());

        Produits bureau = produitRepo.save(Produits.builder()
                .ref("MEUBL-002")
                .name("Bureau Ajustable")
                .stock(200.0)
                .user(user1)
                .build());

        log.info("✅ Produits créés : Laptop, Phone, Chaise, Bureau");

        // ---- ACHATS (décrémente le stock manuellement ici car on insère directement) ----
        achatsRepo.save(Achats.builder()
                .dateP(new Date())
                .quantity(2.0)
                .product(laptop)
                .user(user1)
                .build());
        laptop.setStock(laptop.getStock() - 2);
        produitRepo.save(laptop);

        achatsRepo.save(Achats.builder()
                .dateP(new Date())
                .quantity(5.0)
                .product(phone)
                .user(user2)
                .build());
        phone.setStock(phone.getStock() - 5);
        produitRepo.save(phone);

        achatsRepo.save(Achats.builder()
                .dateP(new Date())
                .quantity(1.0)
                .product(bureau)
                .user(user1)
                .build());
        bureau.setStock(bureau.getStock() - 1);
        produitRepo.save(bureau);

        log.info("✅ Achats de démo créés");

        // ---- VENTES ----
        ventesRepo.save(Ventes.builder()
                .dateP(new Date())
                .quantity(3.0)
                .product(phone)
                .user(admin)
                .build());
        phone.setStock(phone.getStock() - 3);
        produitRepo.save(phone);

        ventesRepo.save(Ventes.builder()
                .dateP(new Date())
                .quantity(10.0)
                .product(bureau)
                .user(user1)
                .build());
        bureau.setStock(bureau.getStock() - 10);
        produitRepo.save(bureau);

        log.info("✅ Ventes de démo créées");

        log.info("========================================");
        log.info("  DONNÉES INITIALISÉES AVEC SUCCÈS");
        log.info("  Swagger  : http://localhost:8080/swagger-ui.html");
        log.info("  H2 Console : http://localhost:8080/h2-console");
        log.info("  Login admin  : admin@groupeisi.com / admin123");
        log.info("  Login user   : alice@groupeisi.com / alice123");
        log.info("========================================");
    }
}
