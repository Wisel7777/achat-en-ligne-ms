package com.groupeisi.company.controller;

import com.groupeisi.company.dto.VentesDto;
import com.groupeisi.company.service.VentesService;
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
 * REST Controller Ventes
 * ================================================
 * GET    /api/ventes                      → tous
 * GET    /api/ventes/{id}                 → par id
 * GET    /api/ventes/user/{userId}        → par vendeur
 * GET    /api/ventes/produit/{productId}  → par produit
 * GET    /api/ventes/periode?debut=&fin=  → par période
 * GET    /api/ventes/stats/produits       → classement ventes par produit
 * POST   /api/ventes                      → créer (décrémente stock)
 * PUT    /api/ventes/{id}                 → modifier
 * DELETE /api/ventes/{id}                 → supprimer (remet stock)
 * ================================================
 */
@RestController
@RequestMapping("/api/ventes")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "💰 Ventes", description = "Gestion des transactions de vente (gère automatiquement le stock)")
@SecurityRequirement(name = "bearerAuth")
public class VentesController {

    private final VentesService ventesService;

    // ---- GET ALL ----
    @GetMapping
    @Operation(summary = "Liste toutes les ventes")
    public ResponseEntity<List<VentesDto>> getAll() {
        log.info("[VentesController] GET /api/ventes");
        return ResponseEntity.ok(ventesService.findAll());
    }

    // ---- GET BY ID ----
    @GetMapping("/{id}")
    @Operation(
        summary = "Récupère une vente par ID",
        responses = {
            @ApiResponse(responseCode = "200", description = "Vente trouvée"),
            @ApiResponse(responseCode = "404", description = "Introuvable")
        }
    )
    public ResponseEntity<VentesDto> getById(@PathVariable Long id) {
        log.info("[VentesController] GET /api/ventes/{}", id);
        return ResponseEntity.ok(ventesService.findById(id));
    }

    // ---- GET BY USER (vendeur) ----
    @GetMapping("/user/{userId}")
    @Operation(summary = "Liste les ventes d'un vendeur")
    public ResponseEntity<List<VentesDto>> getByUser(@PathVariable Long userId) {
        log.info("[VentesController] GET /api/ventes/user/{}", userId);
        return ResponseEntity.ok(ventesService.findByUser(userId));
    }

    // ---- GET BY PRODUIT ----
    @GetMapping("/produit/{productId}")
    @Operation(summary = "Liste les ventes d'un produit")
    public ResponseEntity<List<VentesDto>> getByProduit(@PathVariable Long productId) {
        log.info("[VentesController] GET /api/ventes/produit/{}", productId);
        return ResponseEntity.ok(ventesService.findByProduct(productId));
    }

    // ---- GET BY PERIODE ----
    @GetMapping("/periode")
    @Operation(
        summary = "Liste les ventes dans une période",
        description = "Format date : yyyy-MM-dd  (ex: 2024-01-01)"
    )
    public ResponseEntity<List<VentesDto>> getByPeriode(
            @Parameter(description = "Date de début (yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date debut,
            @Parameter(description = "Date de fin (yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fin) {

        log.info("[VentesController] GET /api/ventes/periode?debut={}&fin={}", debut, fin);
        return ResponseEntity.ok(ventesService.findByPeriode(debut, fin));
    }

    // ---- STATS : classement ventes par produit ----
    @GetMapping("/stats/produits")
    @Operation(
        summary = "Classement des ventes par produit",
        description = "Retourne [nomProduit, totalQuantitéVendue] trié par quantité décroissante"
    )
    public ResponseEntity<List<Object[]>> getStatsParProduit() {
        log.info("[VentesController] GET /api/ventes/stats/produits");
        return ResponseEntity.ok(ventesService.getVentesParProduit());
    }

    // ---- POST CREATE ----
    @PostMapping
    @Operation(
        summary = "Enregistre une nouvelle vente",
        description = """
            ⚡ **Action automatique** : le stock du produit est décrémenté de la quantité vendue.
            Si le stock est insuffisant, une erreur 400 est retournée.
            """
    )
    public ResponseEntity<VentesDto> create(@Valid @RequestBody VentesDto dto) {
        log.info("[VentesController] POST /api/ventes produit={} qte={}", dto.getProductId(), dto.getQuantity());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ventesService.create(dto));
    }

    // ---- PUT UPDATE ----
    @PutMapping("/{id}")
    @Operation(
        summary = "Met à jour une vente",
        description = "Le stock est recalculé automatiquement en fonction de la différence de quantité."
    )
    public ResponseEntity<VentesDto> update(
            @PathVariable Long id,
            @Valid @RequestBody VentesDto dto) {
        log.info("[VentesController] PUT /api/ventes/{}", id);
        return ResponseEntity.ok(ventesService.update(id, dto));
    }

    // ---- DELETE ----
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Supprime une vente (ADMIN)",
        description = "⚡ Le stock est restauré automatiquement lors de la suppression."
    )
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("[VentesController] DELETE /api/ventes/{}", id);
        ventesService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
