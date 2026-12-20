package com.digitalmoneyhouse.account_service.service;

import com.digitalmoneyhouse.account_service.dto.*;
import com.digitalmoneyhouse.account_service.entity.Account;
import com.digitalmoneyhouse.account_service.entity.Card;
import com.digitalmoneyhouse.account_service.entity.Transaction;
import com.digitalmoneyhouse.account_service.exception.BadRequestException;
import com.digitalmoneyhouse.account_service.exception.ConflictException;
import com.digitalmoneyhouse.account_service.exception.ResourceNotFoundException;
import com.digitalmoneyhouse.account_service.repository.AccountRepository;
import com.digitalmoneyhouse.account_service.repository.CardRepository;
import com.digitalmoneyhouse.account_service.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;

    // --- CUENTAS ---

    @Transactional
    public AccountResponse createAccount(AccountCreateRequest request) {
        if (accountRepository.existsByUserId(request.getUserId())) {
            throw new ConflictException("El usuario ya tiene una cuenta asociada");
        }
        if (accountRepository.existsByCvu(request.getCvu())) {
            throw new ConflictException("El CVU ya está registrado");
        }
        if (accountRepository.existsByAlias(request.getAlias())) {
            throw new ConflictException("El alias ya está en uso");
        }

        Account account = Account.builder()
                .userId(request.getUserId())
                .cvu(request.getCvu())
                .alias(request.getAlias())
                .balance(BigDecimal.ZERO)
                .build();

        return toAccountResponse(accountRepository.save(account));
    }

    public AccountResponse getAccountById(Long id) {
        return toAccountResponse(findAccountOrThrow(id));
    }

    public AccountResponse getAccountByUserId(Long userId) {
        Account account = accountRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada para el usuario con id: " + userId));
        return toAccountResponse(account);
    }

    @Transactional
    public AccountResponse updateAlias(Long id, AccountAliasUpdateRequest request) {
        Account account = findAccountOrThrow(id);
        String newAlias = request.getAlias().trim();

        if (!account.getAlias().equals(newAlias) && accountRepository.existsByAlias(newAlias)) {
            throw new ConflictException("El alias ya está en uso");
        }

        account.setAlias(newAlias);
        return toAccountResponse(accountRepository.save(account));
    }

    // --- MOVIMIENTOS ---

    public List<TransactionResponse> getTransactions(Long accountId, Integer limit) {
        findAccountOrThrow(accountId);
        List<Transaction> list = (limit != null && limit == 5)
                ? transactionRepository.findTop5ByAccountIdOrderByDatedDesc(accountId)
                : transactionRepository.findByAccountIdOrderByDatedDesc(accountId);
        return list.stream().map(this::toTransactionResponse).toList();
    }

    // --- TARJETAS ---

    @Transactional
    public CardResponse addCard(Long accountId, CardCreateRequest request) {
        Account account = findAccountOrThrow(accountId);

        if (cardRepository.existsByNumber(request.getNumber())) {
            throw new ConflictException("La tarjeta ya está registrada");
        }

        Card card = Card.builder()
                .account(account)
                .number(request.getNumber())
                .holderName(request.getHolderName())
                .expirationDate(request.getExpirationDate())
                .cvv(request.getCvv())
                .type(request.getType())
                .build();

        return toCardResponse(cardRepository.save(card));
    }

    @Transactional
    public CardResponse addCardFromBody(CardCreateRequest request) {
        if (request.getAccountId() == null) {
            throw new BadRequestException("El accountId es obligatorio");
        }
        return addCard(request.getAccountId(), request);
    }

    public List<CardResponse> getCards(Long accountId) {
        findAccountOrThrow(accountId);
        return cardRepository.findByAccountId(accountId).stream()
                .map(this::toCardResponse)
                .toList();
    }

    public CardResponse getCardById(Long accountId, Long cardId) {
        findAccountOrThrow(accountId);
        Card card = cardRepository.findByIdAndAccountId(cardId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarjeta no encontrada en esta cuenta"));
        return toCardResponse(card);
    }

    @Transactional
    public void deleteCard(Long accountId, Long cardId) {
        findAccountOrThrow(accountId);
        Card card = cardRepository.findByIdAndAccountId(cardId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarjeta no encontrada en esta cuenta"));
        cardRepository.delete(card);
    }

    // --- HELPERS ---

    private Account findAccountOrThrow(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con id: " + id));
    }

    private AccountResponse toAccountResponse(Account a) {
        return AccountResponse.builder()
                .id(a.getId())
                .userId(a.getUserId())
                .cvu(a.getCvu())
                .alias(a.getAlias())
                .balance(a.getBalance())
                .build();
    }

    private TransactionResponse toTransactionResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .accountId(t.getAccount().getId())
                .amount(t.getAmount())
                .type(t.getType())
                .description(t.getDescription())
                .origin(t.getOrigin())
                .destination(t.getDestination())
                .dated(t.getDated())
                .build();
    }

    private CardResponse toCardResponse(Card c) {
        return CardResponse.builder()
                .id(c.getId())
                .accountId(c.getAccount().getId())
                .number(c.getNumber())
                .holderName(c.getHolderName())
                .expirationDate(c.getExpirationDate())
                .type(c.getType())
                .build();
    }
}