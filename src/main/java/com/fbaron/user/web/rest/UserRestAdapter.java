package com.fbaron.user.web.rest;

import com.fbaron.user.core.usecase.RegisterUserUseCase;
import com.fbaron.user.web.dto.RegisterUserDto;
import com.fbaron.user.web.dto.UserDto;
import com.fbaron.user.web.mapper.UserDtoMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
public class UserRestAdapter implements UserRestApi {

    private final RegisterUserUseCase registerUserUseCase;
    private final UserDtoMapper userDtoMapper;

    @Override
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDto> registerUser(@Valid @RequestBody RegisterUserDto dto) {
        var user = userDtoMapper.toModel(dto);
        var registeredUser = registerUserUseCase.register(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userDtoMapper.toDto(registeredUser));
    }

}
