package com.example.microservice.user.controller;

import com.example.microservice.user.dto.UserRequest;
import com.example.microservice.user.dto.UserResponse;
import com.example.microservice.user.entity.User;
import com.example.microservice.user.exception.DuplicateEmailException;
import com.example.microservice.user.repository.UserRepository;
import com.example.microservice.user.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
class UserServiceIntegrationTest {
    @Autowired
    private UserService userService;

    @MockitoBean
    private UserRepository repository;

    @Test
    @DisplayName("Should successfully create user when email is unique")
    void createUser_Success() {
        UserRequest request = new UserRequest("Carlos", "password", "carlos@real.com", "34567890");
        User savedUser = new User("Carlos", "password", "carlos@real.com", "34567890");
        savedUser.setId(1L);

        when(repository.existsByEmail("carlos@real.com")).thenReturn(false);
        when(repository.save(any(User.class))).thenReturn(savedUser);

        UserResponse response =  userService.createUser(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.email()).isEqualTo("carlos@real.com");
    }

    @Test
    @DisplayName("Should throw DuplicateEmailException when email already exists")
    void createUser_ThrowsException() {
        UserRequest request = new UserRequest("Carlos", "password", "carlos@real.com", "34567890");
        when(repository.existsByEmail("carlos@real.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessageContaining("already exists");
    }
}
