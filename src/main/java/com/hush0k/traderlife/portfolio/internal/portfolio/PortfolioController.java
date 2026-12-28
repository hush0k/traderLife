package com.hush0k.traderlife.portfolio.internal.portfolio;

import com.hush0k.traderlife.portfolio.internal.dto.response.PortfolioResponseDto;
import com.hush0k.traderlife.shared.response.ApiResponse;
import com.hush0k.traderlife.shared.security.CurrentUserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(value = "/api/v1/portfolio", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Portfolio", description = "Portfolio management: lookup, suspending and resuming")
public class PortfolioController {

    private final PortfolioService portfolioService;

    @Operation(summary = "Get my portfolio", description = "Returns the portfolio of the authenticated user.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Portfolio found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "Portfolio not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    })
    @GetMapping("/my")
    public ApiResponse<PortfolioResponseDto> getMyPortfolio(@CurrentUserId UUID userId) {
        return ApiResponse.ok(portfolioService.getPortfolioByUserId(userId));
    }

    @Operation(summary = "Suspend portfolio", description = "Suspends the portfolio of the authenticated user.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Portfolio suspended")
    })
    @DeleteMapping
    public ApiResponse<Void> suspendPortfolio(@CurrentUserId UUID userId) {
        portfolioService.suspendPortfolio(userId);
        return ApiResponse.ok("Portfolio has been suspended");
    }

    @Operation(summary = "Resume portfolio", description = "Resumes the previously suspended portfolio of the authenticated user.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Portfolio resumed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = USER_NOT_FOUND_EXAMPLE)))
    })
    @PatchMapping
    public ApiResponse<Void> resumePortfolio(@CurrentUserId UUID userId) {
        portfolioService.resumePortfolio(userId);
        return ApiResponse.ok("Portfolio has been resumed");
    }

    private static final String NOT_FOUND_EXAMPLE = """
            {
              "timestamp": "2026-12-03T10:15:30Z",
              "status_code": 404,
              "error": "NOT_FOUND",
              "message": "Portfolio with this user ID: 3fa85f64-5717-4562-b3fc-2c963f66afa6 not found"
            }""";

    private static final String USER_NOT_FOUND_EXAMPLE = """
            {
              "timestamp": "2026-12-03T10:15:30Z",
              "status_code": 404,
              "error": "NOT_FOUND",
              "message": "User not found: 3fa85f64-5717-4562-b3fc-2c963f66afa6"
            }""";
}
