package com.groupeisi.company.service;

import com.groupeisi.company.config.BusinessException;
import com.groupeisi.company.dto.AuthRequestDto;
import com.groupeisi.company.dto.AuthResponseDto;
import com.groupeisi.company.dto.UserAccountDto;
import com.groupeisi.company.entities.UserAccount;
import com.groupeisi.company.repository.UserAccountRepository;
import com.groupeisi.company.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ================================================
 * Service d'Authentification
 * ================================================
 * Gère :
 *  - register : création d'un compte + génération token
 *  - login    : authentification + génération token JWT
 * ================================================
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthService {

    private final AuthenticationManager    authManager;
    private final UserDetailsService       userDetailsService;
    private final UserAccountRepository    userRepository;
    private final PasswordEncoder          passwordEncoder;
    private final JwtUtils                 jwtUtils;

    @Value("${app.jwt.expiration}")
    private Long jwtExpiration;

    // ============================================================
    // LOGIN : Authentification et génération du token JWT
    // ============================================================
    public AuthResponseDto login(AuthRequestDto request) {
        log.info("[AuthService] Tentative de connexion : {}", request.getEmail());

        // Spring Security vérifie email + mot de passe hashé
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        String token = jwtUtils.generateToken(userDetails);

        UserAccount user = userRepository.findByEmail(request.getEmail()).orElseThrow();

        log.info("[AuthService] Connexion réussie : {}", request.getEmail());

        return AuthResponseDto.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    // ============================================================
    // REGISTER : Création de compte + token immédiat
    // ============================================================
    public AuthResponseDto register(UserAccountDto dto) {
        log.info("[AuthService] Inscription : {}", dto.getEmail());

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Email déjà utilisé : " + dto.getEmail());
        }

        UserAccount newUser = UserAccount.builder()
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(dto.getRole() != null ? dto.getRole() : "USER")
                .build();

        userRepository.save(newUser);
        log.info("[AuthService] Compte créé pour : {}", dto.getEmail());

        // Connexion automatique après inscription
        UserDetails userDetails = userDetailsService.loadUserByUsername(dto.getEmail());
        String token = jwtUtils.generateToken(userDetails);

        return AuthResponseDto.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .email(newUser.getEmail())
                .role(newUser.getRole())
                .build();
    }
}
