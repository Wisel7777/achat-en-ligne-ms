package com.groupeisi.company.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * ================================================
 * DTO UserAccount
 * Transfert des données utilisateur sans exposer
 * le mot de passe dans les réponses
 * ================================================
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAccountDto {

    private Long id;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format email invalide")
    private String email;

    /**
     * @JsonProperty(access = WRITE_ONLY) :
     * Le mot de passe est accepté en entrée (POST/PUT)
     * mais JAMAIS retourné dans les réponses GET
     */
    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private String role;
}
