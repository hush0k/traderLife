package com.hush0k.traderlife.balance.internal.balanceHistory;

import com.hush0k.traderlife.balance.internal.balanceHistory.dto.request.BalanceHistoryCreateDto;
import com.hush0k.traderlife.balance.internal.balanceHistory.dto.response.BalanceHistoryResponseDto;
import com.hush0k.traderlife.balance.internal.balance.Balance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BalanceHistoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "balance", source = "balance")
    @Mapping(target = "operationType", source = "dto.operationType")
    @Mapping(target = "price", source = "dto.price")
    @Mapping(target = "quantity", source = "dto.quantity")
    @Mapping(target = "productInfo", source = "dto.productInfo")
    @Mapping(target = "currency",
            expression = "java(dto.currency() != null ? dto.currency() : balance.getCurrency())")
    @Mapping(target = "transferFee", ignore = true)
    @Mapping(target = "totalSum", ignore = true)
    BalanceHistory toBalanceHistory(BalanceHistoryCreateDto dto, Balance balance);

    @Mapping(target = "balanceId", source = "balance.id")
    BalanceHistoryResponseDto toBalanceHistoryResponseDto(BalanceHistory balanceHistory);

}
