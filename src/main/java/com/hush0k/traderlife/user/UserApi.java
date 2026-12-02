package com.hush0k.traderlife.user;

import java.util.Optional;

public interface UserApi {

    UserShortResponseDto createUser(UserCreateDto dto);

    Optional<UserAuthDto> authenticate(String login, String rawPassword);

}
