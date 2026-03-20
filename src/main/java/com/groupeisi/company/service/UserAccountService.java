package com.groupeisi.company.service;

import com.groupeisi.company.config.BusinessException;
import com.groupeisi.company.config.ResourceNotFoundException;
import com.groupeisi.company.dto.UserAccountDto;
import com.groupeisi.company.entities.UserAccount;
import com.groupeisi.company.mapper.UserAccountMapper;
import com.groupeisi.company.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * ================================================
 * Service UserAccount
 * Contient toute la logique métier des utilisateurs
 * ================================================
 * @Transactional   : gère les transactions DB
 * @Slf4j           : logger Lombok (log.info, log.warn...)
 * @Cacheable       : met en cache le résultat
 * @CacheEvict      : invalide le cache après modification
 * ================================================
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserAccountService {

    private final UserAccountRepository userRepository;
    private final UserAccountMapper     userMapper;
    private final PasswordEncoder       passwordEncoder;

    // ============================================================
    // CRÉER un utilisateur
    // ============================================================
    public UserAccountDto create(UserAccountDto dto) {
        log.info("[UserService] Création utilisateur : {}", dto.getEmail());

        // Vérification unicité de l'email
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Email déjà utilisé : " + dto.getEmail());
        }

        UserAccount entity = userMapper.toEntity(dto);

        // Hash du mot de passe avec BCrypt avant sauvegarde
        entity.setPassword(passwordEncoder.encode(dto.getPassword()));

        UserAccount saved = userRepository.save(entity);
        log.info("[UserService] Utilisateur créé avec id={}", saved.getId());

        return userMapper.toDto(saved);
    }

    // ============================================================
    // LIRE tous les utilisateurs (avec cache)
    // ============================================================
    @Transactional(readOnly = true)
    @Cacheable("userAccounts")
    public List<UserAccountDto> findAll() {
        log.info("[UserService] Récupération de tous les utilisateurs");
        return userRepository.findAll()
                .stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    // ============================================================
    // LIRE un utilisateur par id
    // ============================================================
    @Transactional(readOnly = true)
    @Cacheable(value = "userAccounts", key = "#id")
    public UserAccountDto findById(Long id) {
        log.info("[UserService] Recherche utilisateur id={}", id);
        UserAccount entity = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("UserAccount", id));
        return userMapper.toDto(entity);
    }

    // ============================================================
    // LIRE un utilisateur par email
    // ============================================================
    @Transactional(readOnly = true)
    public UserAccountDto findByEmail(String email) {
        log.info("[UserService] Recherche utilisateur email={}", email);
        UserAccount entity = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("UserAccount", "email", email));
        return userMapper.toDto(entity);
    }

    // ============================================================
    // METTRE À JOUR un utilisateur
    // ============================================================
    @CachePut(value = "userAccounts", key = "#id")
    public UserAccountDto update(Long id, UserAccountDto dto) {
        log.info("[UserService] Mise à jour utilisateur id={}", id);

        UserAccount existing = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("UserAccount", id));

        // Vérification email unique (si changé)
        if (!existing.getEmail().equals(dto.getEmail())
                && userRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Email déjà utilisé : " + dto.getEmail());
        }

        userMapper.updateEntityFromDto(dto, existing);

        // Re-hash du mot de passe si modifié
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        UserAccount updated = userRepository.save(existing);
        log.info("[UserService] Utilisateur mis à jour id={}", updated.getId());

        return userMapper.toDto(updated);
    }

    // ============================================================
    // SUPPRIMER un utilisateur
    // ============================================================
    @CacheEvict(value = "userAccounts", allEntries = true)
    public void delete(Long id) {
        log.info("[UserService] Suppression utilisateur id={}", id);
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("UserAccount", id);
        }
        userRepository.deleteById(id);
        log.info("[UserService] Utilisateur supprimé id={}", id);
    }
}
