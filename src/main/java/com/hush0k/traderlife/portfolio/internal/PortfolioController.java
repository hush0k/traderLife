package com.hush0k.traderlife.portfolio.internal;

import com.hush0k.traderlife.portfolio.internal.dto.response.PortfolioResponseDto;
import com.hush0k.traderlife.shared.response.ApiResponse;
import com.hush0k.traderlife.shared.security.CurrentUserId;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PortfolioController {

    private final PortfolioService portfolioService;

    @GetMapping("/my")
    public ApiResponse<PortfolioResponseDto> getMyPortfolio(
            @CurrentUserId
    ) {}


}
