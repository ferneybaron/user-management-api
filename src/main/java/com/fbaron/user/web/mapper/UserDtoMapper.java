package com.fbaron.user.web.mapper;

import com.fbaron.user.core.model.User;
import com.fbaron.user.web.dto.EditUserDto;
import com.fbaron.user.web.dto.RegisterUserDto;
import com.fbaron.user.web.dto.UserDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper that converts between the {@link User} domain model and
 * web-layer DTOs. Declared as a Spring component so it can be injected into adapters.
 *
 * <p>The {@code componentModel = "spring"} attribute instructs MapStruct to generate
 * a Spring-managed implementation at compile time — zero reflection overhead.
 */
@Mapper(componentModel = "spring")
public interface UserDtoMapper {

    /**
     * Converts a domain model {@link User} to a {@link UserDto} suitable for serialisation.
     * MapStruct resolves field names automatically; explicit {@code @Mapping} entries
     * handle the camelCase ↔ record component name alignment.
     */
    UserDto toDto(User source);

    /**
     * Converts a {@link RegisterUserDto} from the registration request to a domain {@link User} model.
     * Used during user creation to map incoming registration data to the core domain entity.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "active", ignore = true)
    User toModel(RegisterUserDto source);

    /**
     * Converts a {@link EditUserDto} from the registration request to a domain {@link User} model.
     * Used during user creation to map incoming registration data to the core domain entity.
     * Username is intentionally excluded from updates to preserve referential integrity.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "username", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "active", ignore = true)
    User toModel(EditUserDto source);

    /**
     * Converts a {@link UserDto} back to a domain {@link User} model.
     * Used when updating existing users to map the incoming DTO to the domain entity.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toModel(UserDto source);
}
