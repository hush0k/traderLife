package com.hush0k.traderlife.balance.internal.balanceHistory.dto.response;

import com.hush0k.traderlife.balance.internal.balance.Balance;
import com.hush0k.traderlife.balance.internal.balanceHistory.dto.request.ProductInfo;
import com.hush0k.traderlife.balance.internal.enums.Currency;
import com.hush0k.traderlife.balance.internal.enums.OperationType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BalanceHistoryResponseDto(
        UUID id,
        Balance balance,
        Instant createdAt,
        OperationType operationType,
        BigDecimal price,
        Integer quality,
        BigDecimal transferFee,
        BigDecimal totalSum,
        ProductInfo productInfo,
        Currency currency
) {}
