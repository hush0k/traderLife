package com.hush0k.traderlife.portfolio.internal.portfolio;

import com.hush0k.traderlife.portfolio.PortfolioApi;
import com.hush0k.traderlife.portfolio.internal.dto.response.PortfolioResponseDto;
import com.hush0k.traderlife.portfolio.internal.enums.PortfolioStatus;
import com.hush0k.traderlife.shared.exception.BadRequestException;
import com.hush0k.traderlife.shared.exception.NotFoundException;
import com.hush0k.traderlife.user.UserApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PortfolioService implements PortfolioApi {

    private final PortfolioMapper portfolioMapper;
    private final PortfolioRepository portfolioRepository;
    private final UserApi userApi;

    @Override
    @Transactional
    public PortfolioResponseDto createPortfolio(UUID userId){
        userApi.getUserById(userId);

        Portfolio portfolio = Portfolio.builder()
                .userId(userId)
                .build();

        return portfolioMapper.toPortfolioResponseDto(portfolioRepository.save(portfolio));
    }

    @Transactional(readOnly = true)
    public PortfolioResponseDto getPortfolioByUserId(UUID userId){
        return portfolioMapper.toPortfolioResponseDto(findPortfolioByUserIdOrThrow(userId));
    }

    @Transactional
    public void suspendPortfolio(UUID userId){
        userApi.getUserById(userId);
        Portfolio portfolio = findPortfolioByUserIdOrThrow(userId);

        if (portfolio.getPortfolioStatus() == PortfolioStatus.SUSPENDED){
            throw new BadRequestException("Portfolio of user with ID" + userId + "already suspended");
        }
        portfolio.setPortfolioStatus(PortfolioStatus.SUSPENDED);
    }

    @Transactional
    public void resumePortfolio(UUID userId){
        userApi.getUserById(userId);
        Portfolio portfolio = findPortfolioByUserIdOrThrow(userId);

        if (portfolio.getPortfolioStatus() == PortfolioStatus.ACTIVE){
            throw new BadRequestException("Portfolio of user with ID" + userId + "already active");
        }

        portfolio.setPortfolioStatus(PortfolioStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public UUID getPorfolioIdByUserId(UUID userId){
        return portfolioRepository.findPortfolioIdByUserId(userId).orElseThrow(
                () -> new NotFoundException("Portfolio of user with ID" + userId + "not found")
        );
    }

    private Portfolio findPortfolioByUserIdOrThrow(UUID userId){
        return portfolioRepository.findByUserId(userId).orElseThrow(
                () -> new NotFoundException("Portfolio with this user ID: " + userId + " not found")
        );
    }



}
