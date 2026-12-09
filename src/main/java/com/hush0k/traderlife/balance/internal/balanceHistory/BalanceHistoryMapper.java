package com.hush0k.traderlife.balance.internal.balanceHistory;

import com.hush0k.traderlife.balance.internal.balanceHistory.dto.request.BalanceHistoryCreateDto;
import com.hush0k.traderlife.balance.internal.balanceHistory.dto.response.BalanceHistoryResponseDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BalanceHistoryMapper {

    BalanceHistory toBalanceHistory(BalanceHistoryCreateDto dto);
    BalanceHistoryResponseDto toBalanceHistoryResponseDto(BalanceHistory balanceHistory);

}
