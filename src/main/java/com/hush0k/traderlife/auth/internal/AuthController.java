package com.hush0k.traderlife.auth.internal;

import com.hush0k.traderlife.auth.internal.dto.GoogleLoginRequest;
import com.hush0k.traderlife.auth.internal.dto.LoginRequest;
import com.hush0k.traderlife.auth.internal.dto.RefreshRequest;
import com.hush0k.traderlife.auth.internal.dto.TokenResponse;
import com.hush0k.traderlife.shared.response.ApiResponse;
import com.hush0k.traderlife.user.UserCreateDto;
import com.hush0k.traderlife.user.UserShortResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/v1/auth", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@SecurityRequirements
@Tag(name = "Auth", description = "Registration, login, token refresh and logout")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Register", description = "Creates an account. No tokens are issued; call /login afterwards.")
    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<UserShortResponseDto>> register(@Valid @RequestBody UserCreateDto dto) {
        return ResponseEntity.status(201).header("Cache-Control", "no-store")
                .body(ApiResponse.created(authService.register(dto)));
    }

    @Operation(summary = "Login", description = "Returns a 24h JWT access token and a 30d rotating refresh token.")
    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<TokenResponse>> login(@Valid @RequestBody LoginRequest request,
                                                            HttpServletRequest http) {
        return noStore(ApiResponse.ok(authService.login(request, http.getRemoteAddr())));
    }

    @Operation(summary = "Login with Google",
            description = "Exchanges a Google ID token for the same token pair as /login. Creates the account on first "
                    + "sign-in. Fails with 409 if the email is already registered with a password.")
    @PostMapping(value = "/google", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<TokenResponse>> google(@Valid @RequestBody GoogleLoginRequest request) {
        return noStore(ApiResponse.ok(authService.loginWithGoogle(request.idToken())));
    }

    @Operation(summary = "Refresh tokens",
            description = "Exchanges a refresh token for a new access + refresh pair. The old refresh token is spent; "
                    + "re-using it revokes the whole session.")
    @PostMapping(value = "/refresh", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<TokenResponse>> refresh(@Valid @RequestBody RefreshRequest request) {
        return noStore(ApiResponse.ok(authService.refresh(request.refreshToken())));
    }

    @Operation(summary = "Logout", description = "Revokes the session the refresh token belongs to. Idempotent.")
    @PostMapping(value = "/logout", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request.refreshToken());
        return noStore(ApiResponse.ok("Logged out"));
    }

    private static <T> ResponseEntity<ApiResponse<T>> noStore(ApiResponse<T> body) {
        return ResponseEntity.ok().header("Cache-Control", "no-store").body(body);
    }
}
