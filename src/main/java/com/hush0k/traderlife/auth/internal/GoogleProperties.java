package com.hush0k.traderlife.auth.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/** OAuth client IDs (web / android / ios) whose ID tokens are accepted. */
@ConfigurationProperties(prefix = "app.security.google")
public record GoogleProperties(List<String> clientIds) {

    public GoogleProperties {
        clientIds = clientIds == null ? List.of() : clientIds.stream().map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
