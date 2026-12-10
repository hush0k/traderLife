package com.hush0k.traderlife.balance.internal.balanceHistory;

import com.hush0k.traderlife.balance.internal.balance.Balance;
import com.hush0k.traderlife.balance.internal.balance.BalanceRepository;
import com.hush0k.traderlife.balance.internal.balance.BalanceService;
import com.hush0k.traderlife.balance.internal.balanceHistory.dto.request.BalanceHistoryCreateDto;
import com.hush0k.traderlife.balance.internal.balanceHistory.dto.response.BalanceHistoryResponseDto;
import com.hush0k.traderlife.shared.exception.ForbiddenException;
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
    private final BalanceRepository balanceRepository;

    @Transactional
    public BalanceHistoryResponseDto createBalanceHistory(BalanceHistoryCreateDto dto, UUID userId){
        balanceService.getBalance(dto.balanceId(), userId);
        Balance balance = balanceRepository.getReferenceById(dto.balanceId());
        BalanceHistory balanceHistory = balanceHistoryMapper.toBalanceHistory(dto, balance);
        BalanceHistory saved =balanceHistoryRepository.save(balanceHistory);

        return balanceHistoryMapper.toBalanceHistoryResponseDto(saved);
    }

    @Transactional(readOnly = true)
    public BalanceHistoryResponseDto getBalanceHistoryById(UUID id, UUID userId){
        BalanceHistory balanceHistory = balanceHistoryRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Balance history with id " + id + " not found")
        );

        if (!userId.equals(balanceHistory.getBalance().getUserId())){
            throw new ForbiddenException("You do not have access to this balance history");
        }

        return balanceHistoryMapper.toBalanceHistoryResponseDto(balanceHistory);
    }

    @Transactional(readOnly = true)
    public Page<BalanceHistoryResponseDto> getBalanceHistoryByBalanceId(UUID balanceId, Pageable pageable,  UUID userId){
        balanceService.getBalance(balanceId, userId);

        Page<BalanceHistory> balances = balanceHistoryRepository.findAllByBalanceId(balanceId, pageable);
        return balances.map(balanceHistoryMapper::toBalanceHistoryResponseDto);
    }



}
