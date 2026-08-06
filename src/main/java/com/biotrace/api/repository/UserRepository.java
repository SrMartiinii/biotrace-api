package com.biotrace.api.repository;

import com.biotrace.api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Acceso a datos de usuarios.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Lo usará Spring Security para localizar al usuario en el login
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}