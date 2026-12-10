package com.hush0k.traderlife.balance.internal.balance;

import com.hush0k.traderlife.balance.BalanceCreateDto;
import com.hush0k.traderlife.balance.internal.balance.dto.response.BalanceResponseDto;
import com.hush0k.traderlife.balance.internal.balance.dto.response.ShortBalacneResponseDto;
import com.hush0k.traderlife.balance.internal.balance.dto.request.BalanceCreateRequest;
import com.hush0k.traderlife.shared.enums.Currency;
import com.hush0k.traderlife.shared.response.ApiResponse;
import com.hush0k.traderlife.shared.security.CurrentUserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/v1/balance", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Balances", description = "Balance management: creation, lookup, closing, suspending and resuming")
public class BalanceController {

    private final BalanceService balanceService;

    @Operation(summary = "Create balance", description = "Creates a new balance for the authenticated user.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201", description = "Balance created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = VALIDATION_EXAMPLE))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<BalanceResponseDto> createBalance(
            @Valid @RequestBody(required = false) BalanceCreateRequest request,
            @CurrentUserId UUID userId) {
        Currency currency = request == null ? null : request.currency();
        BalanceCreateDto dto = BalanceCreateDto.builder().userId(userId).currency(currency).build();
        return ApiResponse.created(balanceService.createBalance(dto));
    }

    @Operation(summary = "Get balance by ID", description = "Returns a single balance by its UUID.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Balance found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "Balance not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    })
    @GetMapping("/{id}")
    public ApiResponse<BalanceResponseDto> getBalance(
            @Parameter(description = "Balance UUID", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id,
            @CurrentUserId UUID userId) {
        return ApiResponse.ok(balanceService.getBalance(id, userId));
    }

    @Operation(summary = "Get my balances", description = "Returns a short list of all balances of the authenticated user.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "List of balances returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    })
    @GetMapping("/my")
    public ApiResponse<List<ShortBalacneResponseDto>> getAllBalances(@CurrentUserId UUID userId) {
        return ApiResponse.ok(balanceService.getBalancesByUserId(userId));
    }

    @Operation(summary = "Close balance", description = "Closes the balance.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Balance closed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "Balance not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    })
    @DeleteMapping("/{id}")
    public ApiResponse<Void> closeBalance(
            @Parameter(description = "Balance UUID", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id,
            @CurrentUserId UUID userId) {
        balanceService.closeBalance(id, userId);
        return ApiResponse.ok("Balance is closed");
    }

    @Operation(summary = "Suspend balance", description = "Suspends the balance. It can be resumed later.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Balance suspended"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "Balance not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    })
    @DeleteMapping("/suspend/{id}")
    public ApiResponse<Void> suspendBalance(
            @Parameter(description = "Balance UUID", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id,
            @CurrentUserId UUID userId) {
        balanceService.suspendBalance(id, userId);
        return ApiResponse.ok("Balance is suspended");
    }

    @Operation(summary = "Resume balance", description = "Resumes a previously suspended balance.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Balance resumed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "Balance not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    })
    @PatchMapping("/resume/{id}")
    public ApiResponse<BalanceResponseDto> resumeBalance(
            @Parameter(description = "Balance UUID", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id,
            @CurrentUserId UUID userId) {
        return ApiResponse.ok(balanceService.resumeBalance(id, userId));
    }

    private static final String NOT_FOUND_EXAMPLE = """
            {
              "timestamp": "2026-12-03T10:15:30Z",
              "status_code": 404,
              "error": "NOT_FOUND",
              "message": "Balance not found: 3fa85f64-5717-4562-b3fc-2c963f66afa6"
            }""";

    private static final String VALIDATION_EXAMPLE = """
            {
              "timestamp": "2026-12-03T10:15:30Z",
              "status_code": 400,
              "error": "BAD_REQUEST",
              "message": "Validation failed",
              "body": { "currency": "invalid value" }
            }""";
}
