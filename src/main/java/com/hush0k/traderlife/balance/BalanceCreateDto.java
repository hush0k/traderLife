package com.hush0k.traderlife.balance;

import com.hush0k.traderlife.balance.internal.enums.Currency;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

@Builder
public record BalanceCreateDto(

        @NotNull
        UUID userId,

        Currency currency

) {
    public BalanceCreateDto {
        if (currency == null) {
            currency = Currency.USD;
        }
    }
}
