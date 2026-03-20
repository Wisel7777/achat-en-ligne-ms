package com.groupeisi.company.security;

import com.groupeisi.company.entities.UserAccount;
import com.groupeisi.company.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * ================================================
 * Implémentation de UserDetailsService
 * Spring Security appelle loadUserByUsername()
 * pour récupérer les infos de l'utilisateur
 * lors de l'authentification
 * ================================================
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserAccountRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("[SECURITY] Chargement utilisateur : {}", email);

        UserAccount user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("[SECURITY] Utilisateur non trouvé : {}", email);
                    return new UsernameNotFoundException("Utilisateur non trouvé : " + email);
                });

        // Conversion du rôle en GrantedAuthority Spring Security
        // "ADMIN" → "ROLE_ADMIN", "USER" → "ROLE_USER"
        return User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole())))
                .build();
    }
}
