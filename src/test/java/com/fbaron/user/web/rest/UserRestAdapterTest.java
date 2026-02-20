package com.fbaron.user.web.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fbaron.user.config.exception.GlobalExceptionHandler;
import com.fbaron.user.core.exception.UserNotFoundException;
import com.fbaron.user.core.model.User;
import com.fbaron.user.core.model.UserRole;
import com.fbaron.user.core.usecase.EditUserUseCase;
import com.fbaron.user.core.usecase.GetUserUseCase;
import com.fbaron.user.core.usecase.RegisterUserUseCase;
import com.fbaron.user.core.usecase.RemoveUserUseCase;
import com.fbaron.user.web.dto.EditUserDto;
import com.fbaron.user.web.dto.RegisterUserDto;
import com.fbaron.user.web.mapper.UserDtoMapperImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Slice test for {@link UserRestAdapter}.
 * Loads only the web layer — use cases are mocked with Mockito.
 */
@WebMvcTest(UserRestAdapter.class)
@Import({UserDtoMapperImpl.class, GlobalExceptionHandler.class})
class UserRestAdapterTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RegisterUserUseCase registerUserUseCase;

    @MockitoBean
    private GetUserUseCase getUserUseCase;

    @MockitoBean
    private EditUserUseCase editUserUseCase;

    @MockitoBean
    private RemoveUserUseCase removeUserUseCase;

    private UUID userId;

    private User buildDomainModelUser(String username, String email) {
        userId = UUID.fromString("6ce03eb6-b421-4254-8fd8-64cd24376b4f");
        var localDateNow = LocalDateTime.now();
        return User.builder()
                .username(username)
                .email(email)
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.USER)
                .createdAt(localDateNow)
                .updatedAt(localDateNow)
                .active(true)
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/users — should return 201 with created user")
    void createUser_success() throws Exception {
        var user = buildDomainModelUser("jdoe", "john@example.com");
        user.setId(userId);
        given(registerUserUseCase.register(any())).willReturn(user);

        RegisterUserDto request = new RegisterUserDto("jdoe", "john@example.com", "John", "Doe", UserRole.USER);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.username").value("jdoe"))
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    @DisplayName("POST /api/v1/users — should return 400 when username is blank")
    void createUser_invalidRequest_returns400() throws Exception {
        RegisterUserDto request = new RegisterUserDto("", "john@example.com", "John", "Doe", UserRole.USER);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    @DisplayName("GET /api/v1/users — should return 200 with user list")
    void getAllUsers_success() throws Exception {
        var user = buildDomainModelUser("jdoe", "john@example.com");
        user.setId(userId);
        given(getUserUseCase.findAll()).willReturn(List.of(user));

        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].username").value("jdoe"));
    }

    @Test
    @DisplayName("GET /api/v1/users/{id} — should return 200 when user exists")
    void getUserById_found() throws Exception {
        var user = buildDomainModelUser("jdoe", "john@example.com");
        user.setId(userId);
        given(getUserUseCase.findById(userId)).willReturn(user);

        mockMvc.perform(get("/api/v1/users/" + userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()));
    }

    @Test
    @DisplayName("GET /api/v1/users/{id} — should return 404 when user not found")
    void getUserById_notFound() throws Exception {
        UUID userIdNotFound = UUID.randomUUID();
        given(getUserUseCase.findById(userIdNotFound)).willThrow(new UserNotFoundException(userIdNotFound));

        mockMvc.perform(get("/api/v1/users/" + userIdNotFound))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("User Not Found"))
                .andExpect(jsonPath("$.userId").value(userIdNotFound.toString()));
    }

    @Test
    @DisplayName("PUT /api/v1/users/{id} — should return 200 on successful update")
    void updateUser_success() throws Exception {
        var user = buildDomainModelUser("janedoe", "jane@example.com");
        user.setId(userId);
        given(editUserUseCase.edit(any(), any()))
                .willReturn(user);

        EditUserDto request = new EditUserDto("john@example.com", "John", "Doe", UserRole.USER, true);

        mockMvc.perform(put("/api/v1/users/" + userId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()));
    }

    @Test
    @DisplayName("DELETE /api/v1/users/{id} — should return 204 on successful delete")
    void deleteUser_success() throws Exception {
        willDoNothing().given(removeUserUseCase).removeById(userId);

        mockMvc.perform(delete("/api/v1/users/" + userId))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /api/v1/users — should return 409 when user already exists")
    void createUser_userAlreadyExists_returns409() throws Exception {
        given(registerUserUseCase.register(any()))
                .willThrow(new com.fbaron.user.core.exception.UserAlreadyExistsException("username", "jdoe"));

        RegisterUserDto request = new RegisterUserDto("jdoe", "john@example.com", "John", "Doe", UserRole.USER);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("User Already Exists"));
    }

    @Test
    @DisplayName("DELETE /api/v1/users/{id} — should return 404 when user not found")
    void deleteUser_notFound_returns404() throws Exception {
        willThrow(new UserNotFoundException(userId)).given(removeUserUseCase).removeById(userId);

        mockMvc.perform(delete("/api/v1/users/" + userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("User Not Found"));
    }

    @Test
    @DisplayName("POST /api/v1/users — should return 500 on unexpected exception")
    void createUser_genericException_returns500() throws Exception {
        given(registerUserUseCase.register(any()))
                .willThrow(new RuntimeException("Unexpected error"));

        RegisterUserDto request = new RegisterUserDto("jdoe", "john@example.com", "John", "Doe", UserRole.USER);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Internal Server Error"));
    }

}