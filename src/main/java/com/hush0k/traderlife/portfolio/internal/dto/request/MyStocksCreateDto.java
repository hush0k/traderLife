package com.hush0k.traderlife.portfolio.internal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record MyStocksCreateDto(

        @NotBlank(message = "Ticker is required")
        String ticker,

        @Positive(message = "Quantity must be positive")
        int quantity,

        @NotNull(message = "Purchase price is required")
        @Positive(message = "Purchase price must be positive")
        BigDecimal purchasePrice

) {}
