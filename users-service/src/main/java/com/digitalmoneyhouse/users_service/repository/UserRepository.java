package com.digitalmoneyhouse.users_service.repository;

import com.digitalmoneyhouse.users_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    boolean existsByDni(String dni);
    boolean existsByCvu(String cvu);
    boolean existsByAlias(String alias);
    Optional<User> findByEmail(String email);
}
