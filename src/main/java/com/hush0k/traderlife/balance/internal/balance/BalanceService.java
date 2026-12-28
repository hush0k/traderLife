package com.hush0k.traderlife.balance.internal.balance;

import com.hush0k.traderlife.balance.BalanceApi;
import com.hush0k.traderlife.balance.BalanceCreateDto;
import com.hush0k.traderlife.balance.internal.balance.dto.response.BalanceResponseDto;
import com.hush0k.traderlife.balance.internal.balance.dto.response.ShortBalacneResponseDto;
import com.hush0k.traderlife.balance.internal.enums.BalanceStatus;
import com.hush0k.traderlife.shared.exception.BadRequestException;
import com.hush0k.traderlife.shared.exception.ConflictException;
import com.hush0k.traderlife.shared.exception.ForbiddenException;
import com.hush0k.traderlife.shared.exception.InsufficientFundsException;
import com.hush0k.traderlife.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BalanceService implements BalanceApi {

    private final BalanceRepository balanceRepository;
    private final BalanceMapper balanceMapper;

    @Override
    @Transactional
    public BalanceResponseDto createBalance(BalanceCreateDto dto) {

        Balance balance = balanceMapper.toBalance(dto);
        Balance saved = balanceRepository.save(balance);

        return balanceMapper.toBalanceResponseDto(saved);
    }


    @Transactional
    public void closeBalance(UUID balanceId, UUID userId) {

        Balance balance = findOwnedBalanceOrThrow(balanceId, userId);

        checkBalanceRoots(balance);

        balance.setBalanceStatus(BalanceStatus.CLOSED);
        balance.setDeletedAt(Instant.now());
        balanceRepository.save(balance);
    }

    @Transactional
    public ShortBalacneResponseDto debit(UUID balanceId, BigDecimal amount) {
        Balance balance = findBalanceOrThrow(balanceId);

        if (balance.getBalanceStatus() != BalanceStatus.ACTIVE) {
            throw new ConflictException("Balance with id: " + balanceId + " is not active");
        }

        int updated = balanceRepository.debit(balanceId, amount);
        if (updated == 0) {
            throw new InsufficientFundsException("Insufficient funds on balance with id: " + balanceId);
        }

        return balanceMapper.toShortBalacneResponseDto(findBalanceOrThrow(balanceId));
    }

    @Transactional
    public ShortBalacneResponseDto credit(UUID balanceId, BigDecimal amount) {
        Balance balance = findBalanceOrThrow(balanceId);
        if (balance.getBalanceStatus() != BalanceStatus.ACTIVE) {
            throw new ConflictException("Balance with id: " + balanceId + " is not active");
        }

        int updated = balanceRepository.credit(balanceId, amount);
        if (updated == 0) {
            throw new IllegalStateException("Failed to credit balance with id: " + balanceId);
        }

        return balanceMapper.toShortBalacneResponseDto(findBalanceOrThrow(balanceId));
    }


    @Transactional
    public BalanceResponseDto resumeBalance(UUID balanceId, UUID userId) {
        Balance balance = findOwnedBalanceOrThrow(balanceId, userId);

        switch(balance.getBalanceStatus()) {
            case CLOSED: throw new ConflictException("Balance with id: " + balanceId + " is closed");
            case ACTIVE: throw new BadRequestException("Balance with id: " + balanceId + " is already active");
        }

        balance.setBalanceStatus(BalanceStatus.ACTIVE);
        Balance saved = balanceRepository.save(balance);

        return balanceMapper.toBalanceResponseDto(saved);
    }

    @Transactional
    public void suspendBalance(UUID balanceId, UUID userId) {
        Balance balance = findOwnedBalanceOrThrow(balanceId, userId);

        checkBalanceRoots(balance);

        if (!balance.getBalanceStatus().equals(BalanceStatus.CLOSED)) {
            balance.setBalanceStatus(BalanceStatus.SUSPENDED);
            balanceRepository.save(balance);
        }
    }

    @Transactional
    public void suspendBalancesForEvent(UUID userId) {
        balanceRepository.findAllByUserId(userId).stream()
                .filter(balance -> balance.getBalanceStatus() == BalanceStatus.ACTIVE)
                .forEach(balance -> balance.setBalanceStatus(BalanceStatus.SUSPENDED));
    }

    @Transactional
    public void resumeBalancesForEvent(UUID userId) {
        balanceRepository.findAllByUserId(userId).stream()
                .filter(balance -> balance.getBalanceStatus().equals(BalanceStatus.SUSPENDED))
                .forEach(balance -> balance.setBalanceStatus(BalanceStatus.ACTIVE));
    }

    @Transactional(readOnly = true)
    public List<ShortBalacneResponseDto> getBalancesByUserId(UUID userId) {
        return balanceMapper.toShortBalancesResponseDto(balanceRepository.findAllByUserId(userId));
    }


    @Transactional(readOnly = true)
    public BalanceResponseDto getBalance(UUID balanceId, UUID userId) {
        Balance balance = findOwnedBalanceOrThrow(balanceId, userId);
        return balanceMapper.toBalanceResponseDto(balance);
    }


    private Balance findBalanceOrThrow(UUID balanceId) {
        return balanceRepository.findById(balanceId).orElseThrow(
                () -> new NotFoundException("Balance with id: " + balanceId + " not found")
        );
    }

    private Balance findOwnedBalanceOrThrow(UUID balanceId, UUID userId) {
        Balance balance = findBalanceOrThrow(balanceId);
        if (!balance.getUserId().equals(userId)) {
            throw new ForbiddenException("You do not have access to this balance");
        }
        return balance;
    }

    private void checkBalanceRoots(Balance balance) {

        if (balance.getBalanceStatus() == BalanceStatus.SUSPENDED) {
            throw new ConflictException("Balance with id: " + balance.getId() + " is already suspended");
        }

        if (balance.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new BadRequestException("Balance with id: " + balance.getId() + " not equal to zero");
        }

    }
}
