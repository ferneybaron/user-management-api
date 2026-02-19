package com.fbaron.user.web.rest;

import com.fbaron.user.core.usecase.EditUserUseCase;
import com.fbaron.user.core.usecase.GetUserUseCase;
import com.fbaron.user.core.usecase.RegisterUserUseCase;
import com.fbaron.user.core.usecase.RemoveUserUseCase;
import com.fbaron.user.web.dto.EditUserDto;
import com.fbaron.user.web.dto.RegisterUserDto;
import com.fbaron.user.web.dto.UserDto;
import com.fbaron.user.web.mapper.UserDtoMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
public class UserRestAdapter implements UserRestApi {

    private final RegisterUserUseCase registerUserUseCase;
    private final GetUserUseCase getUserUseCase;
    private final EditUserUseCase editUserUseCase;
    private final RemoveUserUseCase removeUserUseCase;
    private final UserDtoMapper userDtoMapper;

    @Override
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDto> registerUser(@Valid @RequestBody RegisterUserDto dto) {
        log.info("POST /api/v1/users — username={}", dto.username());
        var user = userDtoMapper.toModel(dto);
        var registeredUser = registerUserUseCase.register(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userDtoMapper.toDto(registeredUser));
    }

    @Override
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<UserDto>> getAllUsers() {
        log.info("GET /api/v1/users");
        List<UserDto> responses = getUserUseCase.findAll()
                .stream()
                .map(userDtoMapper::toDto)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @Override
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDto> getById(@PathVariable("id") UUID id) {
        log.info("GET /api/v1/users/{}", id);

        return ResponseEntity.ok(userDtoMapper.toDto(getUserUseCase.findById(id)));
    }

    @Override
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDto> editUser(@PathVariable("id") UUID id, @Valid @RequestBody EditUserDto dto) {
        log.info("PUT /api/v1/users/{}", id);
        var user = userDtoMapper.toModel(dto);
        var editedUser = editUserUseCase.edit(id, user);
        return ResponseEntity.ok(userDtoMapper.toDto(editedUser));
    }

    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(UUID id) {
        log.info("DELETE /api/v1/users/{}", id);

        removeUserUseCase.removeById(id);
        return ResponseEntity.noContent().build();
    }

}
