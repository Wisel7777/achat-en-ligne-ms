package com.groupeisi.company.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * ================================================
 * Entité Produits
 * Représente un produit disponible dans le système
 * ================================================
 */
@Entity
@Table(name = "produits",
        uniqueConstraints = @UniqueConstraint(columnNames = "ref"))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Produits {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "La référence est obligatoire")
    @Column(nullable = false, unique = true, length = 50)
    private String ref;

    @NotBlank(message = "Le nom est obligatoire")
    @Column(nullable = false, length = 200)
    private String name;

    @NotNull(message = "Le stock est obligatoire")
    @Min(value = 0, message = "Le stock ne peut pas être négatif")
    @Column(nullable = false)
    private Double stock;

    /**
     * Relation ManyToOne vers UserAccount
     * Un produit appartient à un utilisateur (vendeur)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "L'utilisateur propriétaire est obligatoire")
    private UserAccount user;
}
