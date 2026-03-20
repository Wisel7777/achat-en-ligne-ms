package com.groupeisi.company.repository;

import com.groupeisi.company.entities.Produits;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ================================================
 * Repository Produits
 * ================================================
 */
@Repository
public interface ProduitsRepository extends JpaRepository<Produits, Long> {

    /** Recherche par référence */
    Optional<Produits> findByRef(String ref);

    /** Recherche par nom (insensible à la casse) */
    List<Produits> findByNameContainingIgnoreCase(String name);

    /** Produits par utilisateur */
    List<Produits> findByUserId(Long userId);

    /** Produits avec stock suffisant */
    List<Produits> findByStockGreaterThanEqual(Double minStock);

    /** Vérifie si une ref existe */
    boolean existsByRef(String ref);

    /** JPQL - produits avec stock faible */
    @Query("SELECT p FROM Produits p WHERE p.stock < :seuil ORDER BY p.stock ASC")
    List<Produits> findProduitsAvecStockFaible(@Param("seuil") Double seuil);
}
