package com.digitalmoneyhouse.account_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AccountAliasUpdateRequest {

    @NotBlank(message = "El alias no puede estar vacío")
    private String alias;
}