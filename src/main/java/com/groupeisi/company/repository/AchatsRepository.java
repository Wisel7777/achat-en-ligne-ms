package com.groupeisi.company.repository;

import com.groupeisi.company.entities.Achats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * ================================================
 * Repository Achats
 * ================================================
 */
@Repository
public interface AchatsRepository extends JpaRepository<Achats, Long> {

    /** Achats par utilisateur */
    List<Achats> findByUserId(Long userId);

    /** Achats par produit */
    List<Achats> findByProductId(Long productId);

    /** Achats dans une période */
    List<Achats> findByDatePBetween(Date debut, Date fin);

    /** Achats par utilisateur dans une période */
    List<Achats> findByUserIdAndDatePBetween(Long userId, Date debut, Date fin);

    /** Total des quantités achetées pour un produit */
    @Query("SELECT COALESCE(SUM(a.quantity), 0) FROM Achats a WHERE a.product.id = :productId")
    Double sumQuantityByProductId(@Param("productId") Long productId);
}
