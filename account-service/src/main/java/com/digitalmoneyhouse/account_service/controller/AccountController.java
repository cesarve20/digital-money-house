package com.digitalmoneyhouse.account_service.controller;

import com.digitalmoneyhouse.account_service.dto.*;
import com.digitalmoneyhouse.account_service.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody AccountCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createAccount(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<AccountResponse> getAccountByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(accountService.getAccountByUserId(userId));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<AccountResponse> updateAlias(
            @PathVariable Long id,
            @Valid @RequestBody AccountAliasUpdateRequest request) {
        return ResponseEntity.ok(accountService.updateAlias(id, request));
    }

    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<TransactionResponse>> getTransactions(
            @PathVariable Long id,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(accountService.getTransactions(id, limit));
    }

    @PostMapping("/{id}/cards")
    public ResponseEntity<CardResponse> addCard(
            @PathVariable Long id,
            @Valid @RequestBody CardCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.addCard(id, request));
    }

    @GetMapping("/{id}/cards")
    public ResponseEntity<List<CardResponse>> getCards(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getCards(id));
    }

    @GetMapping("/{id}/cards/{cardId}")
    public ResponseEntity<CardResponse> getCard(
            @PathVariable Long id,
            @PathVariable Long cardId) {
        return ResponseEntity.ok(accountService.getCardById(id, cardId));
    }

    @DeleteMapping("/{id}/cards/{cardId}")
    public ResponseEntity<Void> deleteCard(
            @PathVariable Long id,
            @PathVariable Long cardId) {
        accountService.deleteCard(id, cardId);
        return ResponseEntity.noContent().build();
    }
}