package com.hush0k.traderlife.balance;

import com.hush0k.traderlife.balance.internal.balance.dto.response.BalanceResponseDto;

public interface BalanceApi {

    BalanceResponseDto createBalance(BalanceCreateDto dto);

}
