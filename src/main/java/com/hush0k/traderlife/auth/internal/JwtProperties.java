package com.hush0k.traderlife.auth.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(String secret, Duration accessTtl, Duration refreshTtl, String issuer) {}
