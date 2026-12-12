package com.hush0k.traderlife.market.finnhub;

import java.math.BigDecimal;

public record FinnhubQuoteResponse(
        BigDecimal c,
        BigDecimal d,
        BigDecimal dp,
        BigDecimal h,
        BigDecimal l,
        BigDecimal o,
        BigDecimal pc,
        long t
) {
}
