package com.hush0k.traderlife.balance.internal.balanceHistory.dto.request;

import com.hush0k.traderlife.shared.enums.Currency;
import com.hush0k.traderlife.balance.internal.enums.OperationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

public record BalanceHistoryCreateDto(

        @NotNull(message = "Balance id is required")
        UUID balanceId,

        @NotNull(message = "Operation type is required")
        OperationType operationType,

        @PositiveOrZero(message = "Price must be zero or positive")
        BigDecimal price,

        @Positive(message = "Quantity must be positive")
        Integer quantity,

        @NotNull(message = "Product info is required")
        ProductInfo productInfo,

        Currency currency

) {
}
