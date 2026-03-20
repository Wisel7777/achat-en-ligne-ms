package com.groupeisi.company.service;

import com.groupeisi.company.config.ResourceNotFoundException;
import com.groupeisi.company.dto.AchatsDto;
import com.groupeisi.company.entities.Achats;
import com.groupeisi.company.entities.Produits;
import com.groupeisi.company.entities.UserAccount;
import com.groupeisi.company.mapper.AchatsMapper;
import com.groupeisi.company.repository.AchatsRepository;
import com.groupeisi.company.repository.ProduitsRepository;
import com.groupeisi.company.repository.UserAccountRepository;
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
 * Service Achats
 * ================================================
 * Règle métier importante :
 * Lors d'un achat → le stock du produit est
 * automatiquement décrémenté via ProduitsService
 * ================================================
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AchatsService {

    private final AchatsRepository      achatsRepository;
    private final ProduitsRepository    produitsRepository;
    private final UserAccountRepository userRepository;
    private final AchatsMapper          achatsMapper;
    private final ProduitsService       produitsService;

    // ============================================================
    // CRÉER un achat (décrémente le stock automatiquement)
    // ============================================================
    @CacheEvict(value = "achats", allEntries = true)
    public AchatsDto create(AchatsDto dto) {
        log.info("[AchatsService] Création achat : produit={}, quantité={}, user={}",
                dto.getProductId(), dto.getQuantity(), dto.getUserId());

        Produits product = produitsRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Produit", dto.getProductId()));

        UserAccount user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("UserAccount", dto.getUserId()));

        // ⚡ Règle métier : vérification et décrémentation du stock
        produitsService.decrementerStock(dto.getProductId(), dto.getQuantity());

        Achats entity = achatsMapper.toEntity(dto);
        entity.setProduct(product);
        entity.setUser(user);
        entity.setDateP(new Date()); // date de l'achat = maintenant

        Achats saved = achatsRepository.save(entity);
        log.info("[AchatsService] Achat enregistré id={}", saved.getId());

        return achatsMapper.toDto(saved);
    }

    // ============================================================
    // LIRE tous les achats
    // ============================================================
    @Transactional(readOnly = true)
    @Cacheable("achats")
    public List<AchatsDto> findAll() {
        log.info("[AchatsService] Récupération de tous les achats");
        return achatsRepository.findAll()
                .stream().map(achatsMapper::toDto).collect(Collectors.toList());
    }

    // ============================================================
    // LIRE un achat par id
    // ============================================================
    @Transactional(readOnly = true)
    @Cacheable(value = "achats", key = "#id")
    public AchatsDto findById(Long id) {
        log.info("[AchatsService] Recherche achat id={}", id);
        return achatsMapper.toDto(
                achatsRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Achat", id))
        );
    }

    // ============================================================
    // ACHATS par utilisateur
    // ============================================================
    @Transactional(readOnly = true)
    public List<AchatsDto> findByUser(Long userId) {
        log.info("[AchatsService] Achats de l'utilisateur id={}", userId);
        return achatsRepository.findByUserId(userId)
                .stream().map(achatsMapper::toDto).collect(Collectors.toList());
    }

    // ============================================================
    // ACHATS par produit
    // ============================================================
    @Transactional(readOnly = true)
    public List<AchatsDto> findByProduct(Long productId) {
        log.info("[AchatsService] Achats du produit id={}", productId);
        return achatsRepository.findByProductId(productId)
                .stream().map(achatsMapper::toDto).collect(Collectors.toList());
    }

    // ============================================================
    // ACHATS dans une période
    // ============================================================
    @Transactional(readOnly = true)
    public List<AchatsDto> findByPeriode(Date debut, Date fin) {
        log.info("[AchatsService] Achats entre {} et {}", debut, fin);
        return achatsRepository.findByDatePBetween(debut, fin)
                .stream().map(achatsMapper::toDto).collect(Collectors.toList());
    }

    // ============================================================
    // TOTAL quantités achetées pour un produit
    // ============================================================
    @Transactional(readOnly = true)
    public Double totalQuantiteByProduct(Long productId) {
        return achatsRepository.sumQuantityByProductId(productId);
    }

    // ============================================================
    // METTRE À JOUR un achat
    // ============================================================
    @CacheEvict(value = "achats", allEntries = true)
    public AchatsDto update(Long id, AchatsDto dto) {
        log.info("[AchatsService] Mise à jour achat id={}", id);

        Achats existing = achatsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Achat", id));

        // Recalcul du stock si la quantité change
        double ancienneQte = existing.getQuantity();
        double nouvelleQte = dto.getQuantity();
        double diff        = nouvelleQte - ancienneQte;

        if (diff > 0) {
            // Besoin de plus de stock
            produitsService.decrementerStock(existing.getProduct().getId(), diff);
        } else if (diff < 0) {
            // On remet du stock
            produitsService.incrementerStock(existing.getProduct().getId(), Math.abs(diff));
        }

        achatsMapper.updateEntityFromDto(dto, existing);

        if (dto.getProductId() != null) {
            Produits product = produitsRepository.findById(dto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produit", dto.getProductId()));
            existing.setProduct(product);
        }
        if (dto.getUserId() != null) {
            UserAccount user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("UserAccount", dto.getUserId()));
            existing.setUser(user);
        }

        return achatsMapper.toDto(achatsRepository.save(existing));
    }

    // ============================================================
    // SUPPRIMER un achat (remet le stock)
    // ============================================================
    @CacheEvict(value = "achats", allEntries = true)
    public void delete(Long id) {
        log.info("[AchatsService] Suppression achat id={}", id);

        Achats achat = achatsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Achat", id));

        // On remet le stock lors de la suppression
        produitsService.incrementerStock(achat.getProduct().getId(), achat.getQuantity());

        achatsRepository.deleteById(id);
        log.info("[AchatsService] Achat supprimé, stock restauré");
    }
}
