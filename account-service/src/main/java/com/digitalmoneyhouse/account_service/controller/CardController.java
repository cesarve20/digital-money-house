package com.digitalmoneyhouse.account_service.controller;

import com.digitalmoneyhouse.account_service.dto.CardCreateRequest;
import com.digitalmoneyhouse.account_service.dto.CardResponse;
import com.digitalmoneyhouse.account_service.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cards")
@RequiredArgsConstructor
public class CardController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<CardResponse> createCard(@Valid @RequestBody CardCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.addCardFromBody(request));
    }
}