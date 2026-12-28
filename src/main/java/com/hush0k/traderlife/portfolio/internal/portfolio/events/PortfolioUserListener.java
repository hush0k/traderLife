package com.hush0k.traderlife.portfolio.internal.portfolio.events;

import com.hush0k.traderlife.portfolio.internal.portfolio.PortfolioService;
import com.hush0k.traderlife.user.UserCreatedEvent;
import com.hush0k.traderlife.user.UserDeletedEvent;
import com.hush0k.traderlife.user.UserRestoredEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PortfolioUserListener {

    private final PortfolioService portfolioService;

    @EventListener
    public void handleUserCreatedEvent(UserCreatedEvent event){
        portfolioService.createPortfolio(event.userId());
    }

    @EventListener
    public void handleUserDeletedEvent(UserDeletedEvent event){
        portfolioService.suspendPortfolio(event.userId());
    }

    @EventListener
    public void handleUserRestoredEvent(UserRestoredEvent event){
        portfolioService.resumePortfolio(event.userId());
    }

}
