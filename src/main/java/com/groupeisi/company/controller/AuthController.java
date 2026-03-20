package com.groupeisi.company.controller;

import com.groupeisi.company.dto.AuthRequestDto;
import com.groupeisi.company.dto.AuthResponseDto;
import com.groupeisi.company.dto.UserAccountDto;
import com.groupeisi.company.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * ================================================
 * Controller Authentification
 * Routes publiques (sans token JWT requis)
 * ================================================
 * POST /api/auth/login    → connexion
 * POST /api/auth/register → inscription
 * ================================================
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "🔐 Authentification", description = "Login et inscription utilisateur")
public class AuthController {

    private final AuthService authService;

    // ---- LOGIN ----
    @PostMapping("/login")
    @Operation(
        summary = "Connexion utilisateur",
        description = "Retourne un token JWT Bearer à utiliser dans les headers des autres requêtes",
        responses = {
            @ApiResponse(responseCode = "200", description = "Connexion réussie"),
            @ApiResponse(responseCode = "401", description = "Identifiants incorrects")
        }
    )
    public ResponseEntity<AuthResponseDto> login(
            @Valid @RequestBody AuthRequestDto request) {

        log.info("[AuthController] POST /api/auth/login : {}", request.getEmail());
        return ResponseEntity.ok(authService.login(request));
    }

    // ---- REGISTER ----
    @PostMapping("/register")
    @Operation(
        summary = "Inscription d'un nouvel utilisateur",
        description = "Crée un compte et retourne immédiatement un token JWT",
        responses = {
            @ApiResponse(responseCode = "201", description = "Compte créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Email déjà utilisé ou données invalides")
        }
    )
    public ResponseEntity<AuthResponseDto> register(
            @Valid @RequestBody UserAccountDto dto) {

        log.info("[AuthController] POST /api/auth/register : {}", dto.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.register(dto));
    }
}
