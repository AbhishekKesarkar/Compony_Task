package com.storerating.app.controller;

import com.storerating.app.dto.AuthDtos.UpdatePasswordRequest;
import com.storerating.app.security.CustomUserDetails;
import com.storerating.app.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

	@Autowired
    private final AuthService authService;

    /**
     * Update the logged-in user's own password.
     * Available to all roles (Admin, Normal User, Store Owner).
     */
    @PutMapping("/password")
    public ResponseEntity<Map<String, String>> updatePassword(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody UpdatePasswordRequest request) {

        authService.updatePassword(currentUser.getId(), request);
        return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
    }

    /**
     * Returns the currently logged-in user's basic profile info.
     * Frontend can use this for "me" context after a token refresh.
     */
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(
            @AuthenticationPrincipal CustomUserDetails currentUser) {

        return ResponseEntity.ok(Map.of(
                "id", currentUser.getId(),
                "name", currentUser.getUser().getName(),
                "email", currentUser.getUsername(),
                "role", currentUser.getUser().getRole().name()
        ));
    }

    /**
     * Logout is handled client-side by discarding the JWT.
     * This endpoint exists for symmetry / future server-side token blacklisting.
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }
}
