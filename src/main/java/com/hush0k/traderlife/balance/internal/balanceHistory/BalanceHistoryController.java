package com.hush0k.traderlife.balance.internal.balanceHistory;

import com.hush0k.traderlife.balance.internal.balanceHistory.dto.request.BalanceHistoryCreateDto;
import com.hush0k.traderlife.balance.internal.balanceHistory.dto.response.BalanceHistoryResponseDto;
import com.hush0k.traderlife.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(value = "/api/v1/balance-history", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Balance history", description = "History of balance operations")
public class BalanceHistoryController {

    private final BalanceHistoryService balanceHistoryService;

    @Operation(summary = "Create balance history record", description = "Creates a new balance history record.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201", description = "Record created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = VALIDATION_EXAMPLE))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "Balance not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<BalanceHistoryResponseDto> createBalanceHistory(
            @Valid @RequestBody BalanceHistoryCreateDto balanceCreateDto) {
        return ApiResponse.created(balanceHistoryService.createBalanceHistory(balanceCreateDto));
    }

    @Operation(
            summary = "Get all balance history",
            description = "Returns a paginated list of all history records. Supports `page`, `size` and `sort` "
                    + "query parameters."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Page of history records returned")
    })
    @GetMapping
    public ApiResponse<Page<BalanceHistoryResponseDto>> getBalanceHistories(@ParameterObject Pageable pageable) {
        return ApiResponse.ok(balanceHistoryService.getBalanceHistory(pageable));
    }

    @Operation(summary = "Get balance history record by ID", description = "Returns a single history record by its UUID.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Record found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "Record not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    })
    @GetMapping("/{id}")
    public ApiResponse<BalanceHistoryResponseDto> getBalanceHistoryById(
            @Parameter(description = "History record UUID", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id) {
        return ApiResponse.ok(balanceHistoryService.getBalanceHistoryById(id));
    }

    @Operation(
            summary = "Get balance history by balance",
            description = "Returns a paginated list of history records of the given balance. "
                    + "Supports `page`, `size` and `sort` query parameters."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Page of history records returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "Balance not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    })
    @GetMapping("/by-balance/{balanceId}")
    public ApiResponse<Page<BalanceHistoryResponseDto>> getBalanceHistoryByUserId(
            @Parameter(description = "Balance UUID", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID balanceId,
            @ParameterObject Pageable pageable) {
        return ApiResponse.ok(balanceHistoryService.getBalanceHistoryByBalanceId(balanceId, pageable));
    }

    private static final String NOT_FOUND_EXAMPLE = """
            {
              "timestamp": "2026-12-03T10:15:30Z",
              "status_code": 404,
              "error": "NOT_FOUND",
              "message": "Balance history with id 3fa85f64-5717-4562-b3fc-2c963f66afa6 not found"
            }""";

    private static final String VALIDATION_EXAMPLE = """
            {
              "timestamp": "2026-12-03T10:15:30Z",
              "status_code": 400,
              "error": "BAD_REQUEST",
              "message": "Validation failed",
              "body": { "balance_id": "must not be null" }
            }""";
}
