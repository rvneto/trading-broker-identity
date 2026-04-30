package com.rvneto.broker.identity.controller;

import com.rvneto.broker.identity.domain.UserStatus;
import com.rvneto.broker.identity.dto.UserResponseDTO;
import com.rvneto.broker.identity.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile and management endpoints")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Get current user profile",
               description = "Returns the profile of the authenticated user",
               security = @SecurityRequirement(name = "Bearer Authentication"))
    @GetMapping("/auth/me")
    public ResponseEntity<UserResponseDTO> getMe() {
        return ResponseEntity.ok(userService.getMe());
    }

    @Operation(summary = "Get user by ID",
               description = "Returns user details by ID. Requires ADMIN role.",
               security = @SecurityRequirement(name = "Bearer Authentication"))
    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(
            @Parameter(description = "User ID (UUID)") @PathVariable String id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @Operation(summary = "Update user status",
               description = "Activates, deactivates or suspends a user. Requires ADMIN role.",
               security = @SecurityRequirement(name = "Bearer Authentication"))
    @PatchMapping("/users/{id}/status")
    public ResponseEntity<UserResponseDTO> updateStatus(
            @Parameter(description = "User ID (UUID)") @PathVariable String id,
            @Parameter(description = "New status: ACTIVE, INACTIVE or SUSPENDED")
            @RequestParam UserStatus status) {
        return ResponseEntity.ok(userService.updateStatus(id, status));
    }
}
