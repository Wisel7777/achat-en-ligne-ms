package com.groupeisi.company.controller;

import com.groupeisi.company.dto.UserAccountDto;
import com.groupeisi.company.service.UserAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ================================================
 * REST Controller UserAccount
 * ================================================
 * GET    /api/users          → liste tous
 * GET    /api/users/{id}     → un utilisateur
 * GET    /api/users/email/{email} → par email
 * POST   /api/users          → créer
 * PUT    /api/users/{id}     → modifier
 * DELETE /api/users/{id}     → supprimer (ADMIN)
 * ================================================
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "👤 Utilisateurs", description = "Gestion des comptes utilisateurs")
@SecurityRequirement(name = "bearerAuth")
public class UserAccountController {

    private final UserAccountService userService;

    // GET ALL
    @GetMapping
    @Operation(summary = "Liste tous les utilisateurs",
               responses = @ApiResponse(responseCode = "200", description = "Liste retournée"))
    public ResponseEntity<List<UserAccountDto>> getAll() {
        log.info("[UserController] GET /api/users");
        return ResponseEntity.ok(userService.findAll());
    }

    // GET BY ID
    @GetMapping("/{id}")
    @Operation(summary = "Récupère un utilisateur par ID",
               responses = {
                   @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
                   @ApiResponse(responseCode = "404", description = "Introuvable")
               })
    public ResponseEntity<UserAccountDto> getById(
            @Parameter(description = "ID de l'utilisateur", required = true)
            @PathVariable Long id) {

        log.info("[UserController] GET /api/users/{}", id);
        return ResponseEntity.ok(userService.findById(id));
    }

    // GET BY EMAIL
    @GetMapping("/email/{email}")
    @Operation(summary = "Récupère un utilisateur par email")
    public ResponseEntity<UserAccountDto> getByEmail(@PathVariable String email) {
        log.info("[UserController] GET /api/users/email/{}", email);
        return ResponseEntity.ok(userService.findByEmail(email));
    }

    // POST CREATE
    @PostMapping
    @Operation(summary = "Crée un nouvel utilisateur",
               responses = {
                   @ApiResponse(responseCode = "201", description = "Créé"),
                   @ApiResponse(responseCode = "400", description = "Email déjà existant ou données invalides")
               })
    public ResponseEntity<UserAccountDto> create(
            @Valid @RequestBody UserAccountDto dto) {

        log.info("[UserController] POST /api/users : {}", dto.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.create(dto));
    }

    // PUT UPDATE
    @PutMapping("/{id}")
    @Operation(summary = "Met à jour un utilisateur")
    public ResponseEntity<UserAccountDto> update(
            @PathVariable Long id,
            @Valid @RequestBody UserAccountDto dto) {

        log.info("[UserController] PUT /api/users/{}", id);
        return ResponseEntity.ok(userService.update(id, dto));
    }

    // DELETE (ADMIN seulement)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprime un utilisateur (ADMIN requis)",
               responses = {
                   @ApiResponse(responseCode = "204", description = "Supprimé"),
                   @ApiResponse(responseCode = "403", description = "Accès refusé"),
                   @ApiResponse(responseCode = "404", description = "Introuvable")
               })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("[UserController] DELETE /api/users/{}", id);
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
