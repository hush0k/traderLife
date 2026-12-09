package com.hush0k.traderlife.balance.internal.balanceHistory;

import com.hush0k.traderlife.balance.internal.balance.BalanceService;
import com.hush0k.traderlife.balance.internal.balanceHistory.dto.request.BalanceHistoryCreateDto;
import com.hush0k.traderlife.balance.internal.balanceHistory.dto.response.BalanceHistoryResponseDto;
import com.hush0k.traderlife.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BalanceHistoryService {

    private final BalanceHistoryRepository balanceHistoryRepository;
    private final BalanceHistoryMapper balanceHistoryMapper;
    private final BalanceService balanceService;

    @Transactional
    public BalanceHistoryResponseDto createBalanceHistory(BalanceHistoryCreateDto dto){
        balanceService.getBalance(dto.balance_id());
        BalanceHistory balanceHistory = balanceHistoryMapper.toBalanceHistory(dto);
        BalanceHistory saved =balanceHistoryRepository.save(balanceHistory);

        return balanceHistoryMapper.toBalanceHistoryResponseDto(saved);
    }

    @Transactional(readOnly = true)
    public Page<BalanceHistoryResponseDto> getBalanceHistory(Pageable pageable){
        Page<BalanceHistory> balances = balanceHistoryRepository.findAll(pageable);
        return balances.map(balanceHistoryMapper::toBalanceHistoryResponseDto);
    }

    @Transactional(readOnly = true)
    public BalanceHistoryResponseDto getBalanceHistoryById(UUID id){
        BalanceHistory balanceHistory = balanceHistoryRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Balance history with id " + id + " not found")
        );
        return balanceHistoryMapper.toBalanceHistoryResponseDto(balanceHistory);
    }

    @Transactional(readOnly = true)
    public Page<BalanceHistoryResponseDto> getBalanceHistoryByBalanceId(UUID balanceId, Pageable pageable){
        balanceService.getBalance(balanceId);
        Page<BalanceHistory> balances = balanceHistoryRepository.findAllByBalanceId(balanceId, pageable);
        return balances.map(balanceHistoryMapper::toBalanceHistoryResponseDto);
    }



}
