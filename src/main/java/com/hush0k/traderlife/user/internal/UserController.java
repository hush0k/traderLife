package com.hush0k.traderlife.user.internal;

import com.hush0k.traderlife.shared.response.ApiResponse;
import com.hush0k.traderlife.user.UserCreateDto;
import com.hush0k.traderlife.user.UserShortResponseDto;
import com.hush0k.traderlife.user.internal.dto.request.UserEmailUpdateDto;
import com.hush0k.traderlife.user.internal.dto.request.UserPasswordUpdateDto;
import com.hush0k.traderlife.user.internal.dto.request.UserUpdateDto;
import com.hush0k.traderlife.user.internal.dto.response.DeletedUserResponseDto;
import com.hush0k.traderlife.user.internal.dto.response.UserResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(value = "/api/v1/users", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management: registration, profile, email, password and deletion")
public class UserController {

    private final UserService userService;

    @Operation(
            summary = "Get all users",
            description = "Returns a paginated list of users. Supports `page`, `size` and `sort` "
                    + "(e.g. `sort=username,asc`) query parameters."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Page of users returned")
    })
    @GetMapping
    public ApiResponse<Page<UserResponseDto>> getAllUsers(@ParameterObject Pageable pageable) {
        return ApiResponse.ok(userService.getAllUsers(pageable));
    }

    @Operation(
            summary = "Get deleted users",
            description = "Returns a paginated list of soft-deleted users. Supports `page`, `size` and `sort` "
                    + "query parameters."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Page of deleted users returned")
    })
    @GetMapping("/deleted")
    public ApiResponse<Page<DeletedUserResponseDto>> getDeletedUsers(@ParameterObject Pageable pageable) {
        return ApiResponse.ok(userService.getDeletedUsers(pageable));
    }

    @Operation(summary = "Get user by ID",description = "Returns a single user by their UUID.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "User found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    })
    @GetMapping("/{id}")
    public ApiResponse<UserResponseDto> getUserById(
            @Parameter(description = "User UUID", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id) {
        return ApiResponse.ok(userService.getUserById(id));
    }

    @Operation(
            summary = "Create user",
            description = "Registers a new user. Username and email must be unique (email is case-insensitive)."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201", description = "User created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = VALIDATION_EXAMPLE))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409", description = "Username or email already in use",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = CONFLICT_EXAMPLE)))
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserShortResponseDto> createUser(@Valid @RequestBody UserCreateDto dto) {
        return ApiResponse.created(userService.createUser(dto));
    }

    @Operation(
            summary = "Update user profile",
            description = "Updates username, first name, last name and date of birth. "
                    + "Email and password have their own endpoints."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "User updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = VALIDATION_EXAMPLE))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409", description = "Username already taken",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = CONFLICT_EXAMPLE)))
    })
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<UserResponseDto> updateUser(
            @Parameter(description = "User UUID", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id,
            @Valid @RequestBody UserUpdateDto dto) {
        return ApiResponse.ok(userService.updateUser(id, dto));
    }

    @Operation(summary = "Change email", description = "Changes the user's email. Must be unique (case-insensitive).")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Email changed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = VALIDATION_EXAMPLE))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409", description = "Email already registered",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = CONFLICT_EXAMPLE)))
    })
    @PatchMapping(value = "/{id}/email", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<UserResponseDto> changeEmail(
            @Parameter(description = "User UUID", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id,
            @Valid @RequestBody UserEmailUpdateDto dto) {
        return ApiResponse.ok(userService.changeEmail(id, dto));
    }

    @Operation(
            summary = "Change password",
            description = "Changes the password. Requires the current password; the new password must differ "
                    + "from the old one and match its confirmation."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Password changed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "Validation failed or old password is incorrect",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = VALIDATION_EXAMPLE))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    })
    @PatchMapping(value = "/{id}/password", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<Void> changePassword(
            @Parameter(description = "User UUID", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id,
            @Valid @RequestBody UserPasswordUpdateDto dto) {
        userService.changePassword(id, dto);
        return ApiResponse.ok("Password changed");
    }

    @Operation(summary = "Delete user", description = "Soft-deletes the user: the account is marked as deleted and can be restored later.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "User deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409", description = "User is already deleted (code USER_ALREADY_DELETED)",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(
            @Parameter(description = "User UUID", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id) {
        userService.deleteUser(id);
        return ApiResponse.ok("User deleted");
    }

    @Operation(summary = "Restore user", description = "Restores a previously deleted (soft-deleted) user.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "User restored"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409", description = "User is not deleted (code USER_NOT_DELETED)",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @PostMapping("/{id}/restore")
    public ApiResponse<UserResponseDto> restoreUser(
            @Parameter(description = "User UUID", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id) {
        return ApiResponse.ok("User restored", userService.restoreUser(id));
    }

    private static final String NOT_FOUND_EXAMPLE = """
            {
              "timestamp": "2026-12-03T10:15:30Z",
              "status_code": 404,
              "error": "NOT_FOUND",
              "message": "User not found: 3fa85f64-5717-4562-b3fc-2c963f66afa6"
            }""";

    private static final String CONFLICT_EXAMPLE = """
            {
              "timestamp": "2026-12-03T10:15:30Z",
              "status_code": 409,
              "error": "CONFLICT",
              "message": "Email is already registered"
            }""";

    private static final String VALIDATION_EXAMPLE = """
            {
              "timestamp": "2026-12-03T10:15:30Z",
              "status_code": 400,
              "error": "BAD_REQUEST",
              "message": "Validation failed",
              "body": { "email": "Email must be a valid email address" }
            }""";
}
