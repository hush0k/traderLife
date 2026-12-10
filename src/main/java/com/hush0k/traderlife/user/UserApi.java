package com.hush0k.traderlife.user;

import java.util.Optional;

public interface UserApi {

    UserShortResponseDto createUser(UserCreateDto dto);

    UserAuthDto findOrCreateGoogleUser(String googleSub, String email, String firstName, String lastName);

    Optional<UserAuthDto> authenticate(String login, String rawPassword);

}
