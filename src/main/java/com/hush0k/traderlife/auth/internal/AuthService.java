package com.hush0k.traderlife.auth.internal;

import com.hush0k.traderlife.auth.internal.dto.LoginRequest;
import com.hush0k.traderlife.auth.internal.dto.TokenResponse;
import com.hush0k.traderlife.shared.exception.UnauthorizedException;
import com.hush0k.traderlife.user.UserApi;
import com.hush0k.traderlife.user.UserAuthDto;
import com.hush0k.traderlife.user.UserCreateDto;
import com.hush0k.traderlife.user.UserShortResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String INVALID_CREDENTIALS = "Invalid login or password";
    private static final String INVALID_REFRESH = "Invalid or expired refresh token";

    private final UserApi userApi;
    private final JwtService jwtService;
    private final JwtProperties props;
    private final RefreshTokenRepository refreshTokenRepository;
    private final LoginAttemptLimiter loginAttemptLimiter;
    private final GoogleTokenVerifier googleTokenVerifier;

    private final SecureRandom secureRandom = new SecureRandom();

    public UserShortResponseDto register(UserCreateDto dto) {
        return userApi.createUser(dto);
    }

    @Transactional
    public TokenResponse login(LoginRequest request, String clientIp) {
        String key = request.login().trim().toLowerCase(Locale.ROOT) + "|" + clientIp;
        loginAttemptLimiter.checkAllowed(key);

        UserAuthDto user = userApi.authenticate(request.login().trim(), request.password())
                .orElseGet(() -> {
                    loginAttemptLimiter.recordFailure(key);
                    throw new UnauthorizedException(INVALID_CREDENTIALS);
                });

        loginAttemptLimiter.reset(key);
        return issue(user.id(), UUID.randomUUID());
    }

    @Transactional
    public TokenResponse loginWithGoogle(String idToken) {
        GoogleIdentity identity = googleTokenVerifier.verify(idToken);
        UserAuthDto user = userApi.findOrCreateGoogleUser(
                identity.sub(), identity.email(), identity.givenName(), identity.familyName());
        return issue(user.id(), UUID.randomUUID());
    }

    @Transactional(noRollbackFor = UnauthorizedException.class)
    public TokenResponse refresh(String rawRefreshToken) {
        Instant now = Instant.now();
        RefreshToken token = refreshTokenRepository.findByTokenHash(hash(rawRefreshToken))
                .orElseThrow(() -> new UnauthorizedException(INVALID_REFRESH));

        if (token.getRevokedAt() != null || token.getExpiresAt().isBefore(now)) {
            throw new UnauthorizedException(INVALID_REFRESH);
        }
        if (token.getUsedAt() != null) {
            refreshTokenRepository.revokeFamily(token.getFamilyId(), now);
            log.warn("Refresh token reuse detected, family {} revoked (user {})", token.getFamilyId(), token.getUserId());
            throw new UnauthorizedException(INVALID_REFRESH);
        }

        token.setUsedAt(now);
        return issue(token.getUserId(), token.getFamilyId());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenRepository.findByTokenHash(hash(rawRefreshToken))
                .ifPresent(t -> refreshTokenRepository.revokeFamily(t.getFamilyId(), Instant.now()));
    }

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    void purgeExpired() {
        int removed = refreshTokenRepository.deleteExpired(Instant.now());
        if (removed > 0) {
            log.info("Purged {} expired refresh tokens", removed);
        }
    }

    private TokenResponse issue(UUID userId, UUID familyId) {
        Instant now = Instant.now();
        String raw = newRawToken();
        refreshTokenRepository.save(new RefreshToken(userId, familyId, hash(raw), now, now.plus(props.refreshTtl())));
        return new TokenResponse(
                jwtService.generateAccessToken(userId),
                raw,
                "Bearer",
                jwtService.accessTtlSeconds(),
                jwtService.refreshTtlSeconds());
    }

    private String newRawToken() {
        byte[] b = new byte[16];
        secureRandom.nextBytes(b);
        b[6] = (byte) ((b[6] & 0x0f) | 0x40);
        b[8] = (byte) ((b[8] & 0x3f) | 0x80);
        long msb = 0, lsb = 0;
        for (int i = 0; i < 8; i++) msb = (msb << 8) | (b[i] & 0xff);
        for (int i = 8; i < 16; i++) lsb = (lsb << 8) | (b[i] & 0xff);
        return new UUID(msb, lsb).toString();
    }

    private static String hash(String raw) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
