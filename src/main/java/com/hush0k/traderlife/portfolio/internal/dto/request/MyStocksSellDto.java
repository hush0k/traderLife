package com.hush0k.traderlife.portfolio.internal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record MyStocksSellDto(

        @NotBlank(message = "Ticker is required")
        String ticker,

        @Positive(message = "Quantity must be positive")
        int quantity

) {
}
