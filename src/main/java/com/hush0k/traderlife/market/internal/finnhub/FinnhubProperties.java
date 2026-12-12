package com.hush0k.traderlife.market.internal.finnhub;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "finnhub")
public record FinnhubProperties(
        String baseUrl,
        String apiKey
) {
}
