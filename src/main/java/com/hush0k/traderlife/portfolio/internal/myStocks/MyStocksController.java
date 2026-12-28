package com.hush0k.traderlife.portfolio.internal.myStocks;

import com.hush0k.traderlife.portfolio.internal.dto.response.MyStocksResponseDto;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/v1/my-stocks", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "My stocks", description = "Stocks held in the portfolio")
public class MyStocksController {

    private final MyStocksService myStocksService;

    @Operation(summary = "Get my stocks", description = "Returns all stocks held in the portfolio of the authenticated user.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Stocks returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "Portfolio not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    })
    @GetMapping
    public ApiResponse<List<MyStocksResponseDto>> getMyStocks(@CurrentUserId UUID userId) {
        return ApiResponse.ok(myStocksService.getMyStocks(userId));
    }

    private static final String NOT_FOUND_EXAMPLE = """
            {
              "timestamp": "2026-12-03T10:15:30Z",
              "status_code": 404,
              "error": "NOT_FOUND",
              "message": "Portfolio with this user ID: 3fa85f64-5717-4562-b3fc-2c963f66afa6 not found"
            }""";
}
