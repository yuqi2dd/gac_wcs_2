package com.worldline.wcs.web.auth;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.security.UserPrincipal;
import com.worldline.wcs.web.security.BootstrapUserProperties;
import com.worldline.wcs.web.security.JwtService;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final BootstrapUserProperties bootstrapUserProperties;
    private final JwtService jwtService;

    public AuthController(BootstrapUserProperties bootstrapUserProperties, JwtService jwtService) {
        this.bootstrapUserProperties = bootstrapUserProperties;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        if (!StringUtils.hasText(bootstrapUserProperties.getUsername())
                || !StringUtils.hasText(bootstrapUserProperties.getPassword())) {
            throw new WcsException("AUTH_BOOTSTRAP_DISABLED", "bootstrap admin user is not configured");
        }
        if (!bootstrapUserProperties.getUsername().equals(request.username())
                || !bootstrapUserProperties.getPassword().equals(request.password())) {
            throw new WcsException("AUTH_BAD_CREDENTIALS", "invalid username or password");
        }

        UserPrincipal principal = new UserPrincipal(
                bootstrapUserProperties.getUserId(),
                bootstrapUserProperties.getUsername(),
                List.of("ADMIN"));
        LoginResponse response = new LoginResponse("Bearer", jwtService.issue(principal), Instant.now());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
}
