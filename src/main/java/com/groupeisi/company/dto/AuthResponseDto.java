package com.groupeisi.company.dto;

import lombok.*;

/**
 * ================================================
 * DTO pour la réponse d'authentification
 * Contient le token JWT retourné au client
 * ================================================
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponseDto {

    private String token;
    private String tokenType = "Bearer";
    private Long expiresIn;
    private String email;
    private String role;
}
