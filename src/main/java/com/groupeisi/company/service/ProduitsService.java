package com.groupeisi.company.service;

import com.groupeisi.company.config.BusinessException;
import com.groupeisi.company.config.ResourceNotFoundException;
import com.groupeisi.company.dto.ProduitsDto;
import com.groupeisi.company.entities.Produits;
import com.groupeisi.company.entities.UserAccount;
import com.groupeisi.company.mapper.ProduitsMapper;
import com.groupeisi.company.repository.ProduitsRepository;
import com.groupeisi.company.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * ================================================
 * Service Produits
 * Gère la logique métier des produits
 * ================================================
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProduitsService {

    private final ProduitsRepository    produitsRepository;
    private final UserAccountRepository userRepository;
    private final ProduitsMapper        produitsMapper;

    // ============================================================
    // CRÉER un produit
    // ============================================================
    @CacheEvict(value = "produits", allEntries = true)
    public ProduitsDto create(ProduitsDto dto) {
        log.info("[ProduitsService] Création produit ref={}", dto.getRef());

        if (produitsRepository.existsByRef(dto.getRef())) {
            throw new BusinessException("Référence produit déjà existante : " + dto.getRef());
        }

        UserAccount user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("UserAccount", dto.getUserId()));

        Produits entity = produitsMapper.toEntity(dto);
        entity.setUser(user);

        Produits saved = produitsRepository.save(entity);
        log.info("[ProduitsService] Produit créé id={}", saved.getId());

        return produitsMapper.toDto(saved);
    }

    // ============================================================
    // LIRE tous les produits
    // ============================================================
    @Transactional(readOnly = true)
    @Cacheable("produits")
    public List<ProduitsDto> findAll() {
        log.info("[ProduitsService] Récupération de tous les produits");
        return produitsRepository.findAll()
                .stream()
                .map(produitsMapper::toDto)
                .collect(Collectors.toList());
    }

    // ============================================================
    // LIRE un produit par id
    // ============================================================
    @Transactional(readOnly = true)
    @Cacheable(value = "produits", key = "#id")
    public ProduitsDto findById(Long id) {
        log.info("[ProduitsService] Recherche produit id={}", id);
        return produitsMapper.toDto(
                produitsRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Produit", id))
        );
    }

    // ============================================================
    // LIRE un produit par référence
    // ============================================================
    @Transactional(readOnly = true)
    public ProduitsDto findByRef(String ref) {
        log.info("[ProduitsService] Recherche produit ref={}", ref);
        return produitsMapper.toDto(
                produitsRepository.findByRef(ref)
                        .orElseThrow(() -> new ResourceNotFoundException("Produit", "ref", ref))
        );
    }

    // ============================================================
    // RECHERCHE par nom
    // ============================================================
    @Transactional(readOnly = true)
    public List<ProduitsDto> searchByName(String name) {
        log.info("[ProduitsService] Recherche produits nom contient '{}'", name);
        return produitsRepository.findByNameContainingIgnoreCase(name)
                .stream().map(produitsMapper::toDto).collect(Collectors.toList());
    }

    // ============================================================
    // PRODUITS par utilisateur
    // ============================================================
    @Transactional(readOnly = true)
    public List<ProduitsDto> findByUser(Long userId) {
        log.info("[ProduitsService] Produits de l'utilisateur id={}", userId);
        return produitsRepository.findByUserId(userId)
                .stream().map(produitsMapper::toDto).collect(Collectors.toList());
    }

    // ============================================================
    // PRODUITS avec stock faible
    // ============================================================
    @Transactional(readOnly = true)
    public List<ProduitsDto> findStockFaible(Double seuil) {
        log.info("[ProduitsService] Produits avec stock < {}", seuil);
        return produitsRepository.findProduitsAvecStockFaible(seuil)
                .stream().map(produitsMapper::toDto).collect(Collectors.toList());
    }

    // ============================================================
    // METTRE À JOUR un produit
    // ============================================================
    @CachePut(value = "produits", key = "#id")
    public ProduitsDto update(Long id, ProduitsDto dto) {
        log.info("[ProduitsService] Mise à jour produit id={}", id);

        Produits existing = produitsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit", id));

        // Vérif unicité ref si changée
        if (!existing.getRef().equals(dto.getRef())
                && produitsRepository.existsByRef(dto.getRef())) {
            throw new BusinessException("Référence déjà utilisée : " + dto.getRef());
        }

        produitsMapper.updateEntityFromDto(dto, existing);

        if (dto.getUserId() != null) {
            UserAccount user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("UserAccount", dto.getUserId()));
            existing.setUser(user);
        }

        return produitsMapper.toDto(produitsRepository.save(existing));
    }

    // ============================================================
    // SUPPRIMER un produit
    // ============================================================
    @CacheEvict(value = "produits", allEntries = true)
    public void delete(Long id) {
        log.info("[ProduitsService] Suppression produit id={}", id);
        if (!produitsRepository.existsById(id)) {
            throw new ResourceNotFoundException("Produit", id);
        }
        produitsRepository.deleteById(id);
    }

    // ============================================================
    // DÉCRÉMENTER le stock (utilisé par les services Achats/Ventes)
    // ============================================================
    public void decrementerStock(Long productId, Double quantite) {
        Produits produit = produitsRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Produit", productId));

        if (produit.getStock() < quantite) {
            throw new BusinessException(
                    "Stock insuffisant pour '" + produit.getName() +
                    "'. Disponible : " + produit.getStock() + ", demandé : " + quantite
            );
        }

        produit.setStock(produit.getStock() - quantite);
        produitsRepository.save(produit);
        log.info("[ProduitsService] Stock décrémenté : produit={}, -{}. Nouveau stock={}",
                produit.getName(), quantite, produit.getStock());
    }

    // ============================================================
    // INCRÉMENTER le stock (utilisé lors d'annulations)
    // ============================================================
    public void incrementerStock(Long productId, Double quantite) {
        Produits produit = produitsRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Produit", productId));

        produit.setStock(produit.getStock() + quantite);
        produitsRepository.save(produit);
        log.info("[ProduitsService] Stock incrémenté : produit={}, +{}. Nouveau stock={}",
                produit.getName(), quantite, produit.getStock());
    }
}
