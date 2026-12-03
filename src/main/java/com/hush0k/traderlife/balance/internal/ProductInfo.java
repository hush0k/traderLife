package com.hush0k.traderlife.balance.internal;

import java.math.BigDecimal;

public record ProductInfo(
        String name,
        BigDecimal profitLoss,
        BigDecimal profitLossPercent
) {}
