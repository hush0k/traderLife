package com.hush0k.traderlife.market.internal.stocks.dto.response;

import com.hush0k.traderlife.market.internal.StockType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record StockShortResponseDto(
        UUID id,
        String ticker,
        String name,
        StockType stockType,
        String logoUrl,
        BigDecimal price,
        BigDecimal changePercent,
        BigDecimal changeMoney,
        LocalDateTime priceUpdatedAt
) {
}
