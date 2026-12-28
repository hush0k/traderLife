package com.hush0k.traderlife.portfolio.internal.dto.response;

import com.hush0k.traderlife.shared.enums.Currency;

import java.math.BigDecimal;
import java.util.UUID;

public record PortfolioResponseDto(

        UUID id,
        UUID user_id,
        BigDecimal totalPrice,
        BigDecimal entireChange,
        BigDecimal entireChangePercentage,
        Currency currency

) {
}
