package com.digitalmoneyhouse.account_service.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionResponse {
    private Long id;
    private Long accountId;
    private BigDecimal amount;
    private String type;
    private String description;
    private String origin;
    private String destination;
    private LocalDateTime dated;
}