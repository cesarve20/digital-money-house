package com.digitalmoneyhouse.users_service.service;

import com.digitalmoneyhouse.users_service.client.AccountClient;
import com.digitalmoneyhouse.users_service.dto.AccountCreateRequest;
import com.digitalmoneyhouse.users_service.dto.UserCredentialsDTO;
import com.digitalmoneyhouse.users_service.dto.UserRegisterRequest;
import com.digitalmoneyhouse.users_service.dto.UserResponse;
import com.digitalmoneyhouse.users_service.dto.UserUpdateRequest;
import com.digitalmoneyhouse.users_service.entity.Role;
import com.digitalmoneyhouse.users_service.entity.User;
import com.digitalmoneyhouse.users_service.exception.BadRequestException;
import com.digitalmoneyhouse.users_service.exception.ResourceNotFoundException;
import com.digitalmoneyhouse.users_service.repository.RoleRepository;
import com.digitalmoneyhouse.users_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AccountClient accountClient;
    private final SecureRandom random = new SecureRandom();

    @Transactional
    public UserResponse register(UserRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("El email ya se encuentra registrado");
        }
        if (userRepository.existsByDni(request.getDni())) {
            throw new BadRequestException("El DNI ya se encuentra registrado");
        }

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .dni(request.getDni())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(request.getPassword())
                .cvu(generateUniqueCvu())
                .alias(generateUniqueAlias())
                .role(userRole)
                .build();

        User saved = userRepository.save(user);

        AccountCreateRequest accountRequest = AccountCreateRequest.builder()
                .userId(saved.getId())
                .cvu(saved.getCvu())
                .alias(saved.getAlias())
                .build();
        accountClient.createAccount(accountRequest);

        return mapToResponse(saved);
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));
        return mapToResponse(user);
    }

    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));

        if (request.getFirstName() != null && !request.getFirstName().isBlank()) {
            user.setFirstName(request.getFirstName().trim());
        }
        if (request.getLastName() != null && !request.getLastName().isBlank()) {
            user.setLastName(request.getLastName().trim());
        }
        if (request.getDni() != null && !request.getDni().isBlank()) {
            String newDni = request.getDni().trim();
            if (!newDni.equals(user.getDni()) && userRepository.existsByDni(newDni)) {
                throw new BadRequestException("El DNI ya se encuentra registrado por otro usuario");
            }
            user.setDni(newDni);
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String newEmail = request.getEmail().trim();
            if (!newEmail.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmail(newEmail)) {
                throw new BadRequestException("El email ya se encuentra registrado por otro usuario");
            }
            user.setEmail(newEmail);
        }
        if (request.getPhone() != null && !request.getPhone().isBlank()) {
            user.setPhone(request.getPhone().trim());
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(request.getPassword());
        }
        if (request.getAlias() != null && !request.getAlias().isBlank()) {
            String newAlias = request.getAlias().trim().toLowerCase();
            if (!newAlias.equals(user.getAlias()) && userRepository.existsByAlias(newAlias)) {
                throw new BadRequestException("El alias ya se encuentra en uso");
            }
            user.setAlias(newAlias);
        }

        User updated = userRepository.save(user);
        return mapToResponse(updated);
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .dni(user.getDni())
                .email(user.getEmail())
                .phone(user.getPhone())
                .cvu(user.getCvu())
                .alias(user.getAlias())
                .role(user.getRole().getName())
                .build();
    }

    private String generateUniqueCvu() {
        String cvu;
        do {
            StringBuilder sb = new StringBuilder(22);
            for (int i = 0; i < 22; i++) {
                sb.append(random.nextInt(10));
            }
            cvu = sb.toString();
        } while (userRepository.existsByCvu(cvu));
        return cvu;
    }

    private String generateUniqueAlias() {
        List<String> words;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new ClassPathResource("palabras.txt").getInputStream(), StandardCharsets.UTF_8))) {
            words = reader.lines().map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException("No se pudo leer el archivo palabras.txt", e);
        }

        String alias;
        do {
            String w1 = words.get(random.nextInt(words.size()));
            String w2 = words.get(random.nextInt(words.size()));
            String w3 = words.get(random.nextInt(words.size()));
            alias = (w1 + "." + w2 + "." + w3).toLowerCase();
        } while (userRepository.existsByAlias(alias));
        return alias;
    }

    public UserCredentialsDTO getCredentialsByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con email: " + email));
        return new UserCredentialsDTO(
                user.getId(),
                user.getEmail(),
                user.getPassword(),
                user.getRole().getName()
        );
    }
}