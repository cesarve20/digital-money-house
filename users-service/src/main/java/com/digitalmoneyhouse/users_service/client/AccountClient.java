package com.digitalmoneyhouse.users_service.client;

import com.digitalmoneyhouse.users_service.dto.AccountCreateRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ACCOUNT-SERVICE")
public interface AccountClient {

    @PostMapping("/accounts")
    void createAccount(@RequestBody AccountCreateRequest request);
}