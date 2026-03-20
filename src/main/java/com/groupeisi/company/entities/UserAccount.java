package com.groupeisi.company.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * ================================================
 * Entité UserAccount
 * Représente un utilisateur du système
 * ================================================
 */
@Entity
@Table(name = "user_accounts",
        uniqueConstraints = @UniqueConstraint(columnNames = "email"))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format email invalide")
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit avoir au moins 6 caractères")
    @Column(nullable = false)
    private String password;

    /**
     * Rôle de l'utilisateur (USER / ADMIN)
     * Utilisé pour l'authentification JWT
     */
    @Column(nullable = false)
    @Builder.Default
    private String role = "USER";
}
