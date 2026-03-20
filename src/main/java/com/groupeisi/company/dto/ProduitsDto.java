package com.groupeisi.company.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * ================================================
 * DTO Produits
 * On expose userId pour ne pas sérialiser
 * tout l'objet UserAccount dans la réponse
 * ================================================
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProduitsDto {

    private Long id;

    @NotBlank(message = "La référence est obligatoire")
    private String ref;

    @NotBlank(message = "Le nom est obligatoire")
    private String name;

    @NotNull(message = "Le stock est obligatoire")
    @Min(value = 0, message = "Le stock ne peut pas être négatif")
    private Double stock;

    /**
     * On transmet seulement l'ID de l'utilisateur
     * plutôt que l'objet complet (évite les cycles JSON)
     */
    @NotNull(message = "L'ID utilisateur est obligatoire")
    private Long userId;

    // Champ lecture seule pour afficher l'email du propriétaire
    private String userEmail;
}
