package com.hush0k.traderlife.user;

import com.hush0k.traderlife.shared.response.ApiResponse;
import com.hush0k.traderlife.user.dto.request.UserCreateDto;
import com.hush0k.traderlife.user.dto.request.UserEmailUpdateDto;
import com.hush0k.traderlife.user.dto.request.UserPasswordUpdateDto;
import com.hush0k.traderlife.user.dto.request.UserUpdateDto;
import com.hush0k.traderlife.user.dto.response.UserResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public ApiResponse<Page<UserResponseDto>> getAllUsers(Pageable pageable) {
        return ApiResponse.ok(userService.getAllUsers(pageable));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserResponseDto> getUserById(@PathVariable UUID id) {
        return ApiResponse.ok(userService.getUserById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserResponseDto> createUser(@Valid @RequestBody UserCreateDto dto) {
        return ApiResponse.created(userService.createUser(dto));
    }

    @PutMapping("/{id}")
    public ApiResponse<UserResponseDto> updateUser(@PathVariable UUID id,
                                                   @Valid @RequestBody UserUpdateDto dto) {
        return ApiResponse.ok(userService.updateUser(id, dto));
    }

    @PatchMapping("/{id}/email")
    public ApiResponse<UserResponseDto> changeEmail(@PathVariable UUID id,
                                                    @Valid @RequestBody UserEmailUpdateDto dto) {
        return ApiResponse.ok(userService.changeEmail(id, dto));
    }

    @PatchMapping("/{id}/password")
    public ApiResponse<Void> changePassword(@PathVariable UUID id,
                                            @Valid @RequestBody UserPasswordUpdateDto dto) {
        userService.changePassword(id, dto);
        return ApiResponse.ok("Password changed");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
        return ApiResponse.ok("User deleted");
    }
}
