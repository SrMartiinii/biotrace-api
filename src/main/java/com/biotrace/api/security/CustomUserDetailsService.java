package com.biotrace.api.security;

import com.biotrace.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Puente entre tu entidad User y lo que Spring Security espera.
 *
 * Spring no conoce tu modelo: trabaja con su propia interfaz UserDetails.
 * Esta clase traduce de uno a otro.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        // Spring espera los roles con prefijo "ROLE_" para que hasRole() funcione
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),     // el hash, no la contraseña
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }
}