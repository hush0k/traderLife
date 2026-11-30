package com.hush0k.traderlife.user.dto.response;

import com.hush0k.traderlife.user.enums.TraderRank;

import java.time.LocalDate;
import java.util.UUID;

public record UserResponseDto(

        UUID id,
        String username,
        String email,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        long experience,
        TraderRank traderRank

) {}
