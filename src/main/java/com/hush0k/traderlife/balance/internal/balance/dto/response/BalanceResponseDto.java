package com.hush0k.traderlife.balance.internal.balance.dto.response;

import com.hush0k.traderlife.balance.internal.enums.BalanceStatus;
import com.hush0k.traderlife.balance.internal.enums.Currency;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BalanceResponseDto(

        UUID id,
        UUID userId,
        BigDecimal balance,
        BalanceStatus balanceStatus,
        Currency currency,
        Instant deletedAt,
        Instant createdAt,
        Instant updatedAt

) {}
