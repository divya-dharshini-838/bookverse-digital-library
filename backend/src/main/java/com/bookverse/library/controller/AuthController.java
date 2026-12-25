package com.bookverse.library.controller;

import com.bookverse.library.dto.LibraryDtos.*;
import com.bookverse.library.security.BookVersePrincipal;
import com.bookverse.library.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) { return authService.login(req); }

    @PostMapping("/register")
    public ResponseEntity<MemberDto> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(req));
    }

    @GetMapping("/me")
    public MemberDto me(@AuthenticationPrincipal BookVersePrincipal principal) { return authService.getProfile(principal.getId()); }

    @PostMapping("/change-password")
    public Map<String, String> changePassword(@AuthenticationPrincipal BookVersePrincipal principal,
                                              @Valid @RequestBody PasswordChangeRequest req) {
        authService.changePassword(principal.getId(), req);
        return Map.of("message", "Password updated successfully!");
    }
}
