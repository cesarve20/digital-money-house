package com.digitalmoneyhouse.account_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CardCreateRequest {

    private Long accountId; // Opcional en POST /accounts/{id}/cards; usado en POST /cards

    @NotBlank(message = "El número de tarjeta es obligatorio")
    @Pattern(regexp = "\\d{16}", message = "El número de tarjeta debe contener 16 dígitos")
    private String number;

    @NotBlank(message = "El nombre del titular es obligatorio")
    private String holderName;

    @NotBlank(message = "La fecha de vencimiento es obligatoria")
    @Pattern(regexp = "(0[1-9]|1[0-2])/\\d{2}", message = "El formato debe ser MM/YY")
    private String expirationDate;

    @NotBlank(message = "El CVV es obligatorio")
    @Pattern(regexp = "\\d{3,4}", message = "El CVV debe tener 3 o 4 dígitos")
    private String cvv;

    @NotBlank(message = "El tipo de tarjeta es obligatorio")
    @Pattern(regexp = "DEBIT|CREDIT", message = "El tipo debe ser DEBIT o CREDIT")
    private String type;
}