package com.hush0k.traderlife.market.internal.stocks.dto.response;

import java.util.List;

public record StockMarket(
        List<StockShortResponseDto> stockList,
        List<StockShortResponseDto> etfList
) {}
