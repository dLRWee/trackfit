package io.dlrwee.trackfit.auth.controller;

import io.dlrwee.trackfit.auth.dto.RegisterRequest;
import io.dlrwee.trackfit.auth.dto.UpdateAccountRequest;
import io.dlrwee.trackfit.auth.dto.UserResponse;
import io.dlrwee.trackfit.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/v1/auth")
public class AuthController {

    private final AuthService service;

    @PostMapping(path = "/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return service.register(request);
    }

    @GetMapping(path = "/me")
    public UserResponse currentUser() {
        return service.currentUser();
    }

    @GetMapping(path = "/csrf")
    public Map<String, String> csrf(CsrfToken csrfToken) {
        return Map.of("token", csrfToken.getToken());
    }

    @PutMapping(path = "/account")
    public UserResponse updateAccount(@Valid @RequestBody UpdateAccountRequest request) {
        return service.updateAccount(request);
    }
}
