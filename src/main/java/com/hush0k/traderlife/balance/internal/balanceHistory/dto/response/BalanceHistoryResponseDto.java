package com.hush0k.traderlife.balance.internal.balanceHistory.dto.response;

import com.hush0k.traderlife.balance.internal.balanceHistory.dto.request.ProductInfo;
import com.hush0k.traderlife.shared.enums.Currency;
import com.hush0k.traderlife.balance.internal.enums.OperationType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BalanceHistoryResponseDto(
        UUID id,
        UUID balanceId,
        Instant createdAt,
        OperationType operationType,
        BigDecimal price,
        Integer quantity,
        BigDecimal transferFee,
        BigDecimal totalSum,
        ProductInfo productInfo,
        Currency currency
) {}
