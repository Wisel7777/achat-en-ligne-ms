package com.groupeisi.company.controller;

import com.groupeisi.company.dto.ProduitsDto;
import com.groupeisi.company.service.ProduitsService;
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
 * REST Controller Produits
 * ================================================
 * GET    /api/produits                 → tous
 * GET    /api/produits/{id}            → par id
 * GET    /api/produits/ref/{ref}       → par référence
 * GET    /api/produits/search?name=    → recherche nom
 * GET    /api/produits/user/{userId}   → par utilisateur
 * GET    /api/produits/stock-faible?seuil= → stock bas
 * POST   /api/produits                 → créer
 * PUT    /api/produits/{id}            → modifier
 * DELETE /api/produits/{id}            → supprimer (ADMIN)
 * ================================================
 */
@RestController
@RequestMapping("/api/produits")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "📦 Produits", description = "Gestion du catalogue produits et stocks")
@SecurityRequirement(name = "bearerAuth")
public class ProduitsController {

    private final ProduitsService produitsService;

    @GetMapping
    @Operation(summary = "Liste tous les produits")
    public ResponseEntity<List<ProduitsDto>> getAll() {
        return ResponseEntity.ok(produitsService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupère un produit par ID")
    public ResponseEntity<ProduitsDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(produitsService.findById(id));
    }

    @GetMapping("/ref/{ref}")
    @Operation(summary = "Récupère un produit par référence")
    public ResponseEntity<ProduitsDto> getByRef(@PathVariable String ref) {
        return ResponseEntity.ok(produitsService.findByRef(ref));
    }

    @GetMapping("/search")
    @Operation(summary = "Recherche des produits par nom")
    public ResponseEntity<List<ProduitsDto>> search(
            @Parameter(description = "Terme de recherche")
            @RequestParam String name) {
        return ResponseEntity.ok(produitsService.searchByName(name));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Liste les produits d'un utilisateur")
    public ResponseEntity<List<ProduitsDto>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(produitsService.findByUser(userId));
    }

    @GetMapping("/stock-faible")
    @Operation(summary = "Produits avec stock inférieur au seuil donné",
               description = "Utile pour les alertes de réapprovisionnement")
    public ResponseEntity<List<ProduitsDto>> getStockFaible(
            @Parameter(description = "Seuil minimal de stock")
            @RequestParam(defaultValue = "10") Double seuil) {
        return ResponseEntity.ok(produitsService.findStockFaible(seuil));
    }

    @PostMapping
    @Operation(summary = "Crée un nouveau produit",
               responses = {
                   @ApiResponse(responseCode = "201", description = "Produit créé"),
                   @ApiResponse(responseCode = "400", description = "Référence déjà existante")
               })
    public ResponseEntity<ProduitsDto> create(@Valid @RequestBody ProduitsDto dto) {
        log.info("[ProduitsController] POST /api/produits ref={}", dto.getRef());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(produitsService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Met à jour un produit")
    public ResponseEntity<ProduitsDto> update(
            @PathVariable Long id,
            @Valid @RequestBody ProduitsDto dto) {
        log.info("[ProduitsController] PUT /api/produits/{}", id);
        return ResponseEntity.ok(produitsService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprime un produit (ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("[ProduitsController] DELETE /api/produits/{}", id);
        produitsService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
