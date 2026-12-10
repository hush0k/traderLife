package com.hush0k.traderlife.market.internal.stocks.dto.response;

import com.hush0k.traderlife.market.internal.StockType;
import com.hush0k.traderlife.shared.enums.Currency;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record StockResponseDto(
        UUID id,
        String ticker,
        String name,
        StockType stockType,
        String description,
        String exchange,
        Currency currency,
        String sector,
        String industry,
        String country,
        String state,
        String city,
        String address,
        String phone,
        String webUrl,
        String logoUrl,
        String cusip,
        String sedol,
        Integer employeeTotal,
        LocalDate ipo,
        BigDecimal marketCapitalization,
        BigDecimal shareOutstanding,
        BigDecimal price,
        BigDecimal changePercent,
        BigDecimal changeMoney,
        LocalDateTime priceUpdatedAt
) {
}
