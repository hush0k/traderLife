package com.hush0k.traderlife.auth.internal;

import com.hush0k.traderlife.user.UserDeletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
class UserDeletedListener {

    private final RefreshTokenRepository refreshTokenRepository;

    @EventListener
    void onUserDeleted(UserDeletedEvent event) {
        refreshTokenRepository.revokeAllByUserId(event.userId(), Instant.now());
    }
}
