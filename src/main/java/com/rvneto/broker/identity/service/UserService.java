package com.rvneto.broker.identity.service;

import com.rvneto.broker.identity.domain.User;
import com.rvneto.broker.identity.domain.UserStatus;
import com.rvneto.broker.identity.dto.UserResponseDTO;
import com.rvneto.broker.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserResponseDTO getMe() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return UserResponseDTO.fromEntity(user);
    }

    public UserResponseDTO findById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
        return UserResponseDTO.fromEntity(user);
    }

    @Transactional
    public UserResponseDTO updateStatus(String id, UserStatus newStatus) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
        log.info("Updating status for user {} from {} to {}", id, user.getStatus(), newStatus);
        user.setStatus(newStatus);
        return UserResponseDTO.fromEntity(userRepository.save(user));
    }
}
