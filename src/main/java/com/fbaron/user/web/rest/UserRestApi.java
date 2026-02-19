package com.fbaron.user.web.rest;

import com.fbaron.user.web.dto.EditUserDto;
import com.fbaron.user.web.dto.RegisterUserDto;
import com.fbaron.user.web.dto.UserDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

@Tag(name = "Users", description = "Users master data operations")
public interface UserRestApi {

    @Operation(summary = "Create user", description = "Registers a new user in the system.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created successfully",
                    content = @Content(schema = @Schema(implementation = UserDto.class))),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<UserDto> registerUser(
            @RequestBody(required = true, description = "User registration payload",
                    content = @Content(schema = @Schema(implementation = RegisterUserDto.class),
                            examples = @ExampleObject(
                                    name = "Create user example",
                                    value = """
                                            {
                                              "username": "jdoe",
                                              "email": "jdoe@example.com",
                                              "firstName": "John",
                                              "lastName": "Doe",
                                              "role": "USER"
                                            }
                                            """
                            )))
            RegisterUserDto dto);

    @Operation(summary = "Get all users", description = "Retrieves a list of all registered users.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Users retrieved successfully",
                    content = @Content(schema = @Schema(implementation = UserDto.class)))
    })
    ResponseEntity<List<UserDto>> getAllUsers();

    @Operation(summary = "Get User by id", description = "Returns User details for the provided id.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<UserDto> getById(
            @Parameter(description = "Unique user identifier", example = "0f4df2de-fffb-4a24-9891-381ecf4f0f87")
            UUID id);

    ResponseEntity<UserDto> editUser(
            @Parameter(description = "Unique user identifier",
                    example = "0f4df2de-fffb-4a24-9891-381ecf4f0f87",
                    required = true)
            UUID id,
            @RequestBody(required = true, description = "Edit User payload",
                    content = @Content(schema = @Schema(implementation = RegisterUserDto.class),
                            examples = @ExampleObject(
                                    name = "Edit user example",
                                    value = """
                                            {
                                              "email": "jdoe@jdoe.com",
                                              "firstName": "Jane",
                                              "lastName": "Doe II",
                                              "role": "ADMIN",
                                              "active": true
                                            }
                                            """
                            )))
            EditUserDto dto);

    @Operation(summary = "Delete user", description = "Soft delete a user in the system.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "User deleted successfully"),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<Void> delete(
            @Parameter(description = "Unique user identifier", example = "0f4df2de-fffb-4a24-9891-381ecf4f0f87")
            UUID id);

}
