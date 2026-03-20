package com.groupeisi.company.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.Date;

/**
 * ================================================
 * DTO Ventes
 * ================================================
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VentesDto {

    private Long id;

    /** Date auto-générée côté serveur */
    private Date dateP;

    @NotNull(message = "La quantité est obligatoire")
    @Min(value = 1, message = "La quantité doit être >= 1")
    private Double quantity;

    @NotNull(message = "L'ID produit est obligatoire")
    private Long productId;

    /** Champs lecture seule pour l'affichage */
    private String productRef;
    private String productName;

    @NotNull(message = "L'ID utilisateur est obligatoire")
    private Long userId;

    private String userEmail;
}
