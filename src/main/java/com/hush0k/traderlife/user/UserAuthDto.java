package com.hush0k.traderlife.user;

import java.util.UUID;

public record UserAuthDto(UUID id, String username, String email) {}
