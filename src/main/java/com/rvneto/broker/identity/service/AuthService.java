package com.rvneto.broker.identity.service;

import com.rvneto.broker.identity.client.WalletClient;
import com.rvneto.broker.identity.domain.User;
import com.rvneto.broker.identity.domain.UserRole;
import com.rvneto.broker.identity.domain.UserStatus;
import com.rvneto.broker.identity.dto.AuthResponseDTO;
import com.rvneto.broker.identity.dto.LoginRequestDTO;
import com.rvneto.broker.identity.dto.RegisterRequestDTO;
import com.rvneto.broker.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final WalletClient walletClient;

    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {
        log.info("Registering new user: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already in use: " + request.getEmail());
        }

        // 1. Create and persist the user
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.CLIENT)
                .status(UserStatus.ACTIVE)
                .build();

        user = userRepository.save(user);
        log.info("User {} created with ID: {}", user.getEmail(), user.getId());

        // 2. Create wallet account for the new user
        try {
            walletClient.createAccount(user.getId(), BigDecimal.ZERO);
            log.info("Wallet account created for user: {}", user.getId());
        } catch (Exception e) {
            log.warn("Failed to create wallet account for user {}: {}. " +
                    "User was created — wallet can be initialized later.", user.getId(), e.getMessage());
        }

        // 3. Generate and return JWT
        String token = jwtService.generateToken(user, user.getId());
        return buildAuthResponse(token, user);
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        log.info("Login attempt for: {}", request.getEmail());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getStatus() == UserStatus.SUSPENDED) {
            throw new RuntimeException("Account is suspended");
        }

        String token = jwtService.generateToken(user, user.getId());
        log.info("Login successful for user: {}", user.getId());
        return buildAuthResponse(token, user);
    }

    private AuthResponseDTO buildAuthResponse(String token, User user) {
        return AuthResponseDTO.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}
