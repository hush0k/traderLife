package com.hush0k.traderlife.portfolio;

import com.hush0k.traderlife.portfolio.internal.dto.response.PortfolioResponseDto;

import java.util.UUID;

public interface PortfolioApi {
    public PortfolioResponseDto createPortfolio(UUID userId);
}
