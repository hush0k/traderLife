package com.hush0k.traderlife.balance.internal.balance.dto.response;

import com.hush0k.traderlife.shared.enums.Currency;

import java.math.BigDecimal;
import java.util.UUID;

public record ShortBalacneResponseDto(

        UUID id,
        BigDecimal balance,
        Currency currency

) {}
