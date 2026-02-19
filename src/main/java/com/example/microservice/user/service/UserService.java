package com.example.microservice.user.service;

import com.example.microservice.user.dto.UserRequest;
import com.example.microservice.user.dto.UserResponse;
import com.example.microservice.user.entity.User;
import com.example.microservice.user.exception.DuplicateEmailException;
import com.example.microservice.user.exception.UserNotFoundException;
import com.example.microservice.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;

    @Transactional
    public UserResponse createUser(UserRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new DuplicateEmailException("Email already registered");
        }
        User user = new User(request.username(), request.password(), request.email(), request.phone());
        User saved = repository.save(user);

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public @Nullable UserResponse getUserById(Long id) {
        return repository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> searchUserByUsername(String username) {
        if(username == null || username.trim().isEmpty()) {
            return List.of();
        }

        return repository.searchByUsername(username.trim()).stream()
                .map(this::mapToResponse)
                .toList();
    }

    private UserResponse mapToResponse(User user) {
        if (user == null) {
            return null;
        }

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPhone()
        );
    }
}
