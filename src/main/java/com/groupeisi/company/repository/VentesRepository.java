package com.groupeisi.company.repository;

import com.groupeisi.company.entities.Ventes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * ================================================
 * Repository Ventes
 * ================================================
 */
@Repository
public interface VentesRepository extends JpaRepository<Ventes, Long> {

    /** Ventes par utilisateur (vendeur) */
    List<Ventes> findByUserId(Long userId);

    /** Ventes par produit */
    List<Ventes> findByProductId(Long productId);

    /** Ventes dans une période */
    List<Ventes> findByDatePBetween(Date debut, Date fin);

    /** Ventes par utilisateur dans une période */
    List<Ventes> findByUserIdAndDatePBetween(Long userId, Date debut, Date fin);

    /** Total des quantités vendues pour un produit */
    @Query("SELECT COALESCE(SUM(v.quantity), 0) FROM Ventes v WHERE v.product.id = :productId")
    Double sumQuantityByProductId(@Param("productId") Long productId);

    /** Chiffre d'affaires (stats) - jointure produit */
    @Query("SELECT v.product.name, SUM(v.quantity) FROM Ventes v GROUP BY v.product.name ORDER BY SUM(v.quantity) DESC")
    List<Object[]> getVentesParProduit();
}
