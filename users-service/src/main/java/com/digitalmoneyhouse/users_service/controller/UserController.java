package com.digitalmoneyhouse.users_service.controller;

import com.digitalmoneyhouse.users_service.dto.UserCredentialsDTO;
import com.digitalmoneyhouse.users_service.dto.UserRegisterRequest;
import com.digitalmoneyhouse.users_service.dto.UserResponse;
import com.digitalmoneyhouse.users_service.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody UserRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    @GetMapping("/internal/email/{email}")
    public ResponseEntity<UserCredentialsDTO> getCredentialsByEmail(@PathVariable String email) {
        return ResponseEntity.ok(userService.getCredentialsByEmail(email));
    }
}
