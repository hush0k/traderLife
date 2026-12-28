package com.hush0k.traderlife.user;

import com.hush0k.traderlife.user.internal.dto.response.UserResponseDto;

import java.util.Optional;
import java.util.UUID;

public interface UserApi {

    UserShortResponseDto createUser(UserCreateDto dto);

    UserAuthDto findOrCreateGoogleUser(String googleSub, String email, String firstName, String lastName);

    Optional<UserAuthDto> authenticate(String login, String rawPassword);

    UserResponseDto getUserById(UUID id);

}
