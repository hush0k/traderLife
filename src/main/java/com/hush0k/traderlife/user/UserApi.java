package com.hush0k.traderlife.user;

import java.util.Optional;

public interface UserApi {

    UserShortResponseDto createUser(UserCreateDto dto);

    /**
     * Returns the user bound to this Google account, creating one on first sign-in.
     * Throws ConflictException if the email already belongs to an account not linked to Google.
     */
    UserAuthDto findOrCreateGoogleUser(String googleSub, String email, String firstName, String lastName);

    Optional<UserAuthDto> authenticate(String login, String rawPassword);

}
