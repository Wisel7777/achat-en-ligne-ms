package com.groupeisi.company.service;

import com.groupeisi.company.config.ResourceNotFoundException;
import com.groupeisi.company.dto.VentesDto;
import com.groupeisi.company.entities.Produits;
import com.groupeisi.company.entities.UserAccount;
import com.groupeisi.company.entities.Ventes;
import com.groupeisi.company.mapper.VentesMapper;
import com.groupeisi.company.repository.ProduitsRepository;
import com.groupeisi.company.repository.UserAccountRepository;
import com.groupeisi.company.repository.VentesRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ================================================
 * Service Ventes
 * ================================================
 * Règle métier :
 * Lors d'une vente → le stock du produit est
 * décrémenté (le vendeur sort du stock)
 * ================================================
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class VentesService {

    private final VentesRepository      ventesRepository;
    private final ProduitsRepository    produitsRepository;
    private final UserAccountRepository userRepository;
    private final VentesMapper          ventesMapper;
    private final ProduitsService       produitsService;

    // ============================================================
    // CRÉER une vente
    // ============================================================
    @CacheEvict(value = "ventes", allEntries = true)
    public VentesDto create(VentesDto dto) {
        log.info("[VentesService] Création vente : produit={}, quantité={}, user={}",
                dto.getProductId(), dto.getQuantity(), dto.getUserId());

        Produits product = produitsRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Produit", dto.getProductId()));

        UserAccount user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("UserAccount", dto.getUserId()));

        // ⚡ Décrémentation du stock à la vente
        produitsService.decrementerStock(dto.getProductId(), dto.getQuantity());

        Ventes entity = ventesMapper.toEntity(dto);
        entity.setProduct(product);
        entity.setUser(user);
        entity.setDateP(new Date());

        Ventes saved = ventesRepository.save(entity);
        log.info("[VentesService] Vente enregistrée id={}", saved.getId());

        return ventesMapper.toDto(saved);
    }

    // ============================================================
    // LIRE toutes les ventes
    // ============================================================
    @Transactional(readOnly = true)
    @Cacheable("ventes")
    public List<VentesDto> findAll() {
        log.info("[VentesService] Récupération de toutes les ventes");
        return ventesRepository.findAll()
                .stream().map(ventesMapper::toDto).collect(Collectors.toList());
    }

    // ============================================================
    // LIRE une vente par id
    // ============================================================
    @Transactional(readOnly = true)
    @Cacheable(value = "ventes", key = "#id")
    public VentesDto findById(Long id) {
        log.info("[VentesService] Recherche vente id={}", id);
        return ventesMapper.toDto(
                ventesRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Vente", id))
        );
    }

    // ============================================================
    // VENTES par utilisateur
    // ============================================================
    @Transactional(readOnly = true)
    public List<VentesDto> findByUser(Long userId) {
        return ventesRepository.findByUserId(userId)
                .stream().map(ventesMapper::toDto).collect(Collectors.toList());
    }

    // ============================================================
    // VENTES par produit
    // ============================================================
    @Transactional(readOnly = true)
    public List<VentesDto> findByProduct(Long productId) {
        return ventesRepository.findByProductId(productId)
                .stream().map(ventesMapper::toDto).collect(Collectors.toList());
    }

    // ============================================================
    // VENTES dans une période
    // ============================================================
    @Transactional(readOnly = true)
    public List<VentesDto> findByPeriode(Date debut, Date fin) {
        log.info("[VentesService] Ventes entre {} et {}", debut, fin);
        return ventesRepository.findByDatePBetween(debut, fin)
                .stream().map(ventesMapper::toDto).collect(Collectors.toList());
    }

    // ============================================================
    // STATS ventes par produit
    // ============================================================
    @Transactional(readOnly = true)
    public List<Object[]> getVentesParProduit() {
        return ventesRepository.getVentesParProduit();
    }

    // ============================================================
    // METTRE À JOUR une vente
    // ============================================================
    @CacheEvict(value = "ventes", allEntries = true)
    public VentesDto update(Long id, VentesDto dto) {
        log.info("[VentesService] Mise à jour vente id={}", id);

        Ventes existing = ventesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vente", id));

        double diff = dto.getQuantity() - existing.getQuantity();
        if (diff > 0) {
            produitsService.decrementerStock(existing.getProduct().getId(), diff);
        } else if (diff < 0) {
            produitsService.incrementerStock(existing.getProduct().getId(), Math.abs(diff));
        }

        ventesMapper.updateEntityFromDto(dto, existing);

        if (dto.getProductId() != null) {
            existing.setProduct(produitsRepository.findById(dto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produit", dto.getProductId())));
        }
        if (dto.getUserId() != null) {
            existing.setUser(userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("UserAccount", dto.getUserId())));
        }

        return ventesMapper.toDto(ventesRepository.save(existing));
    }

    // ============================================================
    // SUPPRIMER une vente (remet le stock)
    // ============================================================
    @CacheEvict(value = "ventes", allEntries = true)
    public void delete(Long id) {
        log.info("[VentesService] Suppression vente id={}", id);

        Ventes vente = ventesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vente", id));

        produitsService.incrementerStock(vente.getProduct().getId(), vente.getQuantity());

        ventesRepository.deleteById(id);
        log.info("[VentesService] Vente supprimée, stock restauré");
    }
}
