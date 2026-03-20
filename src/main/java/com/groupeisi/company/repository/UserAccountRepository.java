package com.groupeisi.company.repository;

import com.groupeisi.company.entities.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * ================================================
 * Repository UserAccount
 * Spring Data JPA génère automatiquement les
 * implémentations des méthodes CRUD
 * ================================================
 */
@Repository
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    /** Recherche par email (utilisé pour l'authentification) */
    Optional<UserAccount> findByEmail(String email);

    /** Vérifie si un email existe déjà */
    boolean existsByEmail(String email);
}
