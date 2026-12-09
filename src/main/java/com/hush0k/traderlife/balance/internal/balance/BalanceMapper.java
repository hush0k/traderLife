package com.hush0k.traderlife.balance.internal.balance;

import com.hush0k.traderlife.balance.internal.balance.dto.request.BalanceCreateDto;
import com.hush0k.traderlife.balance.internal.balance.dto.response.BalanceResponseDto;
import com.hush0k.traderlife.balance.internal.balance.dto.response.ShortBalacneResponseDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BalanceMapper {

    Balance toBalance(BalanceCreateDto dto);
    BalanceResponseDto toBalanceResponseDto(Balance balance);
    List<ShortBalacneResponseDto> toShortBalancesResponseDto(List<Balance> balances);
    ShortBalacneResponseDto toShortBalacneResponseDto(Balance balance);


}
