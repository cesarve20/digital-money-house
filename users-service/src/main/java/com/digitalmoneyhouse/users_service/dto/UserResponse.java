package com.digitalmoneyhouse.users_service.dto;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class UserResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String dni;
    private String email;
    private String phone;
    private String cvu;
    private String alias;
    private String role;
}