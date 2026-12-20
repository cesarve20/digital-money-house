package com.digitalmoneyhouse.users_service.dto;

import jakarta.validation.constraints.Email;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserUpdateRequest {
    private String firstName;
    private String lastName;
    private String dni;

    @Email(message = "El formato del email no es válido")
    private String email;

    private String phone;
    private String password;
    private String alias;
}