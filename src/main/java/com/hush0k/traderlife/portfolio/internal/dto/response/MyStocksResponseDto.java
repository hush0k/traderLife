package com.hush0k.traderlife.portfolio.internal.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record MyStocksResponseDto(

        UUID id,
        UUID portfolioId,
        String ticker,
        int quantity,
        BigDecimal purchasePrice

) {
}
