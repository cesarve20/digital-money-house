package com.digitalmoneyhouse.account_service.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AccountResponse {
    private Long id;
    private Long userId;
    private String cvu;
    private String alias;
    private BigDecimal balance;
}
