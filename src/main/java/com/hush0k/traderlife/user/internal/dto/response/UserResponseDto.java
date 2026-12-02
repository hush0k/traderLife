package com.hush0k.traderlife.user.internal.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hush0k.traderlife.user.internal.enums.TraderRank;

import java.time.LocalDate;
import java.util.UUID;

public record UserResponseDto(

        @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6") UUID id,
        @Schema(example = "hush0k") String username,
        @Schema(example = "trader@example.com") String email,
        @Schema(example = "John", nullable = true) String firstName,
        @Schema(example = "Doe", nullable = true) String lastName,
        @Schema(example = "1995-04-21", nullable = true) LocalDate dateOfBirth,
        @Schema(description = "Accumulated experience points", example = "0") long experience,
        @Schema(description = "Current trader rank") TraderRank traderRank

) {}
