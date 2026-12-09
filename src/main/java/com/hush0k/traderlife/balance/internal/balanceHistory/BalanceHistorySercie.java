package com.hush0k.traderlife.balance.internal.balanceHistory;

import com.hush0k.traderlife.balance.internal.balanceHistory.dto.request.BalanceHistoryCreateDto;
import com.hush0k.traderlife.balance.internal.balanceHistory.dto.response.BalanceHistoryResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BalanceHistorySercie {

    private final BalanceHistoryRepository balanceHistoryRepository;
    private final BalanceHistoryMapper balanceHistoryMapper;

    @Transactional
    public BalanceHistoryResponseDto createBalanceHistory(BalanceHistoryCreateDto dto){
        BalanceHistory balanceHistory = balanceHistoryMapper.toBalanceHistory(dto);
        BalanceHistory saved =  balanceHistoryRepository.save(balanceHistory);

        return balanceHistoryMapper.toBalanceHistoryResponseDto(saved);
    }



}
