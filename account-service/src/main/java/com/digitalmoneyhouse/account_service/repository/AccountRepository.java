package com.digitalmoneyhouse.account_service.repository;

import com.digitalmoneyhouse.account_service.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
    boolean existsByAlias(String alias);
    boolean existsByCvu(String cvu);
}