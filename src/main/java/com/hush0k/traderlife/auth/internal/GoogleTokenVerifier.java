package com.hush0k.traderlife.auth.internal;

import com.hush0k.traderlife.shared.exception.UnauthorizedException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.proc.DefaultJWTClaimsVerifier;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.HashSet;
import java.util.Set;

/** Verifies a Google ID token: signature (Google JWKS, cached), expiry, issuer, audience, verified email. */
@Slf4j
@Component
class GoogleTokenVerifier {

    private static final String JWKS_URL = "https://www.googleapis.com/oauth2/v3/certs";
    private static final Set<String> ISSUERS = Set.of("https://accounts.google.com", "accounts.google.com");
    private static final String INVALID = "Invalid Google token";

    private final boolean configured;
    private final DefaultJWTProcessor<SecurityContext> processor = new DefaultJWTProcessor<>();

    GoogleTokenVerifier(GoogleProperties props) {
        this.configured = !props.clientIds().isEmpty();
        if (!configured) {
            log.warn("GOOGLE_CLIENT_IDS is not set: Google sign-in is disabled");
            return;
        }
        try {
            JWKSource<SecurityContext> jwks = JWKSourceBuilder.create(URI.create(JWKS_URL).toURL()).build();
            processor.setJWSKeySelector(new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, jwks));
            processor.setJWTClaimsSetVerifier(new DefaultJWTClaimsVerifier<>(
                    new HashSet<>(props.clientIds()), null, Set.of("sub", "iss", "exp", "iat"), null));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialise Google token verifier", e);
        }
    }

    GoogleIdentity verify(String idToken) {
        if (!configured) {
            throw new UnauthorizedException("Google sign-in is not available");
        }
        try {
            JWTClaimsSet claims = processor.process(idToken, null);
            String email = claims.getStringClaim("email");
            if (!ISSUERS.contains(claims.getIssuer())
                    || email == null || email.isBlank()
                    || !Boolean.TRUE.equals(claims.getBooleanClaim("email_verified"))) {
                throw new UnauthorizedException(INVALID);
            }
            return new GoogleIdentity(claims.getSubject(), email,
                    claims.getStringClaim("given_name"), claims.getStringClaim("family_name"));
        } catch (UnauthorizedException e) {
            throw e;
        } catch (Exception e) {
            log.debug("Google token rejected: {}", e.getMessage());
            throw new UnauthorizedException(INVALID);
        }
    }
}
