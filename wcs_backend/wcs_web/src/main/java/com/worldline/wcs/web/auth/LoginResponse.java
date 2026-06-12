package com.worldline.wcs.web.auth;

import java.time.Instant;

public record LoginResponse(
        String tokenType,
        String accessToken,
        Instant issuedAt) {
}
