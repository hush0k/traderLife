package com.hush0k.traderlife.balance.internal.balance.dto.request;

import com.hush0k.traderlife.balance.internal.enums.Currency;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.UUID;

public record BalanceCreateDto(

        @NotNull
        UUID userId,

        Currency currency

) {}
