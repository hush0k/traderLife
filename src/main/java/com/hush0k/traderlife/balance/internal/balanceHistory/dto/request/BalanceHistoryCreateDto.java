package com.hush0k.traderlife.balance.internal.balanceHistory.dto.request;

import com.hush0k.traderlife.shared.enums.Currency;
import com.hush0k.traderlife.balance.internal.enums.OperationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

public record BalanceHistoryCreateDto(

        @NotNull
        UUID balanceId,

        @NotNull
        OperationType operationType,

        @PositiveOrZero
        BigDecimal price,

        @Positive
        Integer quantity,

        @NotNull
        ProductInfo productInfo,

        Currency currency

) {
}
