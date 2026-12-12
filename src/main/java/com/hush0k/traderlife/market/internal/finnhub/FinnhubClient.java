package com.hush0k.traderlife.market.internal.finnhub;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class FinnhubClient {

    private final RestClient restClient;

    public FinnhubClient(FinnhubProperties finnhubProperties, RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl(finnhubProperties.baseUrl())
                .defaultHeader("X-Finnhub-Token",  finnhubProperties.apiKey())
                .build();
    }

    public FinnhubQuoteResponse getQuote(String symbol) {
        return restClient.get()
                .uri("/quote?symbol={symbol}", symbol)
                .retrieve()
                .body(FinnhubQuoteResponse.class);
    }


}
