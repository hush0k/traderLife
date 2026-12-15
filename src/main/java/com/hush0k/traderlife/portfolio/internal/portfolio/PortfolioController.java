package com.hush0k.traderlife.portfolio.internal.portfolio;

import com.hush0k.traderlife.portfolio.internal.dto.response.PortfolioResponseDto;
import com.hush0k.traderlife.shared.response.ApiResponse;
import com.hush0k.traderlife.shared.security.CurrentUserId;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class PortfolioController {

    private final PortfolioService portfolioService;

    @GetMapping("/my")
    public ApiResponse<PortfolioResponseDto> getMyPortfolio(@CurrentUserId UUID userId) {
        return ApiResponse.ok(portfolioService.getPortfolioByUserId(userId));
    }

    @DeleteMapping
    public ApiResponse<Void> suspendPortfolio(@CurrentUserId UUID userId) {
        portfolioService.suspendPortfolio(userId);
        return ApiResponse.ok("Portfolio has been suspended");
    }

    @PatchMapping
    public ApiResponse<Void> resumePortfolio(@CurrentUserId UUID userId) {
        portfolioService.resumePortfolio(userId);
        return ApiResponse.ok("Portfolio has been resumed");
    }

}
