package com.digitalmoneyhouse.auth_service.service;

import com.digitalmoneyhouse.auth_service.client.UsersClient;
import com.digitalmoneyhouse.auth_service.dto.AuthResponseDTO;
import com.digitalmoneyhouse.auth_service.dto.LoginRequestDTO;
import com.digitalmoneyhouse.auth_service.dto.UserCredentialsDTO;
import com.digitalmoneyhouse.auth_service.entity.InvalidatedToken;
import com.digitalmoneyhouse.auth_service.repository.InvalidatedTokenRepository;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UsersClient usersClient;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final InvalidatedTokenRepository invalidatedTokenRepository;

    public AuthService(UsersClient usersClient,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       InvalidatedTokenRepository invalidatedTokenRepository) {
        this.usersClient = usersClient;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.invalidatedTokenRepository = invalidatedTokenRepository;
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        UserCredentialsDTO user;
        try {
            user = usersClient.getCredentialsByEmail(request.getEmail());
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario inexistente");
        }

        boolean validPassword = user.getPassword().startsWith("$2")
                ? passwordEncoder.matches(request.getPassword(), user.getPassword())
                : user.getPassword().equals(request.getPassword());

        if (!validPassword) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Contraseña incorrecta");
        }

        return new AuthResponseDTO(jwtService.generateToken(user));
    }

    public void logout(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Header Authorization inválido");
        }
        String token = authHeader.substring(7);
        if (!invalidatedTokenRepository.existsByToken(token)) {
            invalidatedTokenRepository.save(new InvalidatedToken(token, LocalDateTime.now()));
        }
    }

    public boolean validateToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return false;
        }
        String token = authHeader.substring(7);
        return jwtService.isTokenSignatureValid(token)
                && !invalidatedTokenRepository.existsByToken(token);
    }
}