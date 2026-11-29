package com.digitalmoneyhouse.auth_service.repository;

import com.digitalmoneyhouse.auth_service.entity.InvalidatedToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvalidatedTokenRepository extends JpaRepository<InvalidatedToken, Long> {
    boolean existsByToken(String token);
}