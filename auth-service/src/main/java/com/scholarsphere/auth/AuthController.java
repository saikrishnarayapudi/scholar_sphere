package com.scholarsphere.auth;

import com.scholarsphere.auth.AuthDtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service) { this.service = service; }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegisterRequest r) { service.register(r); }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest r) { return service.login(r); }
}
