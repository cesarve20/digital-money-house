package com.digitalmoneyhouse.account_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AccountCreateRequest {

    @NotNull(message = "El userId es obligatorio")
    private Long userId;

    @NotBlank(message = "El CVU es obligatorio")
    @Size(min = 22, max = 22, message = "El CVU debe tener 22 dígitos")
    private String cvu;

    @NotBlank(message = "El alias es obligatorio")
    private String alias;
}