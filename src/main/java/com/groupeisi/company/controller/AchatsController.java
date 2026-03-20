package com.groupeisi.company.controller;

import com.groupeisi.company.dto.AchatsDto;
import com.groupeisi.company.service.AchatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * ================================================
 * REST Controller Achats
 * ================================================
 * GET    /api/achats                      → tous
 * GET    /api/achats/{id}                 → par id
 * GET    /api/achats/user/{userId}        → par utilisateur
 * GET    /api/achats/produit/{productId}  → par produit
 * GET    /api/achats/periode?debut=&fin=  → par période
 * GET    /api/achats/stats/{productId}    → total qté achetée
 * POST   /api/achats                      → créer (décrémente stock)
 * PUT    /api/achats/{id}                 → modifier
 * DELETE /api/achats/{id}                 → supprimer (remet stock)
 * ================================================
 */
@RestController
@RequestMapping("/api/achats")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "🛒 Achats", description = "Gestion des transactions d'achat (gère automatiquement le stock)")
@SecurityRequirement(name = "bearerAuth")
public class AchatsController {

    private final AchatsService achatsService;

    // ---- GET ALL ----
    @GetMapping
    @Operation(summary = "Liste tous les achats")
    public ResponseEntity<List<AchatsDto>> getAll() {
        log.info("[AchatsController] GET /api/achats");
        return ResponseEntity.ok(achatsService.findAll());
    }

    // ---- GET BY ID ----
    @GetMapping("/{id}")
    @Operation(
        summary = "Récupère un achat par ID",
        responses = {
            @ApiResponse(responseCode = "200", description = "Achat trouvé"),
            @ApiResponse(responseCode = "404", description = "Introuvable")
        }
    )
    public ResponseEntity<AchatsDto> getById(@PathVariable Long id) {
        log.info("[AchatsController] GET /api/achats/{}", id);
        return ResponseEntity.ok(achatsService.findById(id));
    }

    // ---- GET BY USER ----
    @GetMapping("/user/{userId}")
    @Operation(summary = "Liste les achats d'un utilisateur")
    public ResponseEntity<List<AchatsDto>> getByUser(@PathVariable Long userId) {
        log.info("[AchatsController] GET /api/achats/user/{}", userId);
        return ResponseEntity.ok(achatsService.findByUser(userId));
    }

    // ---- GET BY PRODUIT ----
    @GetMapping("/produit/{productId}")
    @Operation(summary = "Liste les achats d'un produit")
    public ResponseEntity<List<AchatsDto>> getByProduit(@PathVariable Long productId) {
        log.info("[AchatsController] GET /api/achats/produit/{}", productId);
        return ResponseEntity.ok(achatsService.findByProduct(productId));
    }

    // ---- GET BY PERIODE ----
    @GetMapping("/periode")
    @Operation(
        summary = "Liste les achats dans une période",
        description = "Format date : yyyy-MM-dd  (ex: 2024-01-01)"
    )
    public ResponseEntity<List<AchatsDto>> getByPeriode(
            @Parameter(description = "Date de début (yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date debut,
            @Parameter(description = "Date de fin (yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fin) {

        log.info("[AchatsController] GET /api/achats/periode?debut={}&fin={}", debut, fin);
        return ResponseEntity.ok(achatsService.findByPeriode(debut, fin));
    }

    // ---- STATS : total quantité achetée d'un produit ----
    @GetMapping("/stats/{productId}")
    @Operation(summary = "Total des quantités achetées pour un produit")
    public ResponseEntity<Double> getTotalQuantite(@PathVariable Long productId) {
        log.info("[AchatsController] GET /api/achats/stats/{}", productId);
        return ResponseEntity.ok(achatsService.totalQuantiteByProduct(productId));
    }

    // ---- POST CREATE ----
    @PostMapping
    @Operation(
        summary = "Enregistre un nouvel achat",
        description = """
            ⚡ **Action automatique** : le stock du produit est décrémenté de la quantité achetée.
            Si le stock est insuffisant, une erreur 400 est retournée.
            """
    )
    public ResponseEntity<AchatsDto> create(@Valid @RequestBody AchatsDto dto) {
        log.info("[AchatsController] POST /api/achats produit={} qte={}", dto.getProductId(), dto.getQuantity());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(achatsService.create(dto));
    }

    // ---- PUT UPDATE ----
    @PutMapping("/{id}")
    @Operation(
        summary = "Met à jour un achat",
        description = "Le stock est recalculé automatiquement en fonction de la différence de quantité."
    )
    public ResponseEntity<AchatsDto> update(
            @PathVariable Long id,
            @Valid @RequestBody AchatsDto dto) {
        log.info("[AchatsController] PUT /api/achats/{}", id);
        return ResponseEntity.ok(achatsService.update(id, dto));
    }

    // ---- DELETE ----
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Supprime un achat (ADMIN)",
        description = "⚡ Le stock est restauré automatiquement lors de la suppression."
    )
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("[AchatsController] DELETE /api/achats/{}", id);
        achatsService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
