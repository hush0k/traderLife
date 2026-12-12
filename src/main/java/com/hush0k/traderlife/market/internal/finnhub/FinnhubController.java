package com.hush0k.traderlife.market.internal.finnhub;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class FinnhubController {

    private final FinnhubClient finnhubClient;

    @GetMapping("/{symbol}")
    public FinnhubQuoteResponse getQuote(@PathVariable String symbol) {
        return finnhubClient.getQuote(symbol);
    }

}
