package com.hush0k.traderlife.balance.internal.balance.events;

import com.hush0k.traderlife.balance.BalanceCreateDto;
import com.hush0k.traderlife.balance.internal.balance.BalanceService;
import com.hush0k.traderlife.user.UserCreatedEvent;
import com.hush0k.traderlife.user.UserDeletedEvent;
import com.hush0k.traderlife.user.UserRestoredEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BalanceUserListener {

    private final BalanceService balanceService;

    @EventListener
    public void handleUserDeletedEvent(UserDeletedEvent event){
        balanceService.suspendBalancesForEvent(event.userId());

    }

    @EventListener
    public void handleUserCreatedEvent(UserCreatedEvent event) {
        balanceService.createBalance(BalanceCreateDto.builder().userId(event.userId()).build());
    }

    @EventListener
    public void handleUserRestoredEvent(UserRestoredEvent event){
        balanceService.resumeBalancesForEvent(event.userId());
    }

}
