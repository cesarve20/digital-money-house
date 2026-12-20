package com.digitalmoneyhouse.account_service.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CardResponse {
    private Long id;
    private Long accountId;
    private String number;
    private String holderName;
    private String expirationDate;
    private String type;
}