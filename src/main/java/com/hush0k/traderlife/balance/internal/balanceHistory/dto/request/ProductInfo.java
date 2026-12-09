package com.hush0k.traderlife.balance.internal.balanceHistory.dto.request;

import java.math.BigDecimal;

public record ProductInfo(
        String name,
        BigDecimal profitLoss,
        BigDecimal profitLossPercent
) {}
