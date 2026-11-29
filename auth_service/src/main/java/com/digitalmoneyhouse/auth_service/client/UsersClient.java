package com.digitalmoneyhouse.auth_service.client;

import com.digitalmoneyhouse.auth_service.dto.UserCredentialsDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "users-service")
public interface UsersClient {

    @GetMapping("/users/internal/email/{email}")
    UserCredentialsDTO getCredentialsByEmail(@PathVariable("email") String email);
}
