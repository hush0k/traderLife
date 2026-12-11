package com.hush0k.traderlife.market.internal.stocks;

import com.hush0k.traderlife.market.internal.stocks.dto.response.StockMarket;
import com.hush0k.traderlife.market.internal.stocks.dto.response.StockResponseDto;
import com.hush0k.traderlife.market.internal.stocks.dto.response.StockShortResponseDto;
import com.hush0k.traderlife.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/stocks", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Stocks", description = "Market data: stock lookup by ticker, popular stocks and ETFs, search")
public class StockController {

    private final StockService stockService;

    @Operation(summary = "Get stock by ticker",
            description = "Returns a stock with its current price. The price is cached for about one minute.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Stock found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "Stock not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    })
    @GetMapping("/{ticker}")
    public ApiResponse<StockResponseDto> getStock(
            @Parameter(description = "Stock ticker symbol", example = "AAPL")
            @PathVariable String ticker) {
        return ApiResponse.ok(stockService.getStockByTicker(ticker));
    }

    @Operation(summary = "Get stock market",
            description = "Returns popular stocks and ETFs ordered by popularity rank.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Stock market returned")
    })
    @GetMapping("/market")
    public ApiResponse<StockMarket> getStockMarket() {
        return ApiResponse.ok(stockService.getStockMarket());
    }

    @Operation(summary = "Search stocks",
            description = "Searches stocks and ETFs by ticker or name. Returns at most 10 results.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Search results returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "Missing query parameter",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = BAD_REQUEST_EXAMPLE)))
    })
    @GetMapping("/search")
    public ApiResponse<List<StockShortResponseDto>> searchStocks(
            @Parameter(description = "Ticker or company name fragment", example = "app")
            @RequestParam String query) {
        return ApiResponse.ok(stockService.searchStock(query));
    }

    private static final String NOT_FOUND_EXAMPLE = """
            {
              "timestamp": "2026-12-03T10:15:30Z",
              "status_code": 404,
              "error": "NOT_FOUND",
              "message": "Stock with ticker AAPL not found"
            }""";

    private static final String BAD_REQUEST_EXAMPLE = """
            {
              "timestamp": "2026-12-03T10:15:30Z",
              "status_code": 400,
              "error": "BAD_REQUEST",
              "message": "Required parameter 'query' is missing"
            }""";
}
