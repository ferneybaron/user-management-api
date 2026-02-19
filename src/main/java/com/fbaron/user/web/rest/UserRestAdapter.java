package com.fbaron.user.web.rest;

import com.fbaron.user.core.usecase.GetUserUseCase;
import com.fbaron.user.core.usecase.RegisterUserUseCase;
import com.fbaron.user.web.dto.RegisterUserDto;
import com.fbaron.user.web.dto.UserDto;
import com.fbaron.user.web.mapper.UserDtoMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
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
    public ResponseEntity<List<UserDto>> getAllUsers() {
        log.info("GET /api/v1/users");
        List<UserDto> responses = getUserUseCase.findAll()
                .stream()
                .map(userDtoMapper::toDto)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @Override
    public ResponseEntity<UserDto> getById(UUID id) {
        log.info("GET /api/v1/users/{}", id);

        return ResponseEntity.ok(userDtoMapper.toDto(getUserUseCase.findById(id)));
    }

}
