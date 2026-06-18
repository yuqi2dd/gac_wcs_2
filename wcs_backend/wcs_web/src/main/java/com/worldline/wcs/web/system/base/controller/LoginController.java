package com.worldline.wcs.web.system.base.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.base.security.UserPrincipal;
import com.worldline.wcs.web.system.base.dto.LoginPublicKeyDto;
import com.worldline.wcs.web.system.base.dto.QuietLoginRequest;
import com.worldline.wcs.web.system.base.dto.QuietLoginResultDto;
import com.worldline.wcs.web.system.base.dto.VerificationCodeFlagDto;
import com.worldline.wcs.web.system.base.service.LoginCredentialCryptoService;
import com.worldline.wcs.web.system.base.service.LoginService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 鐧诲綍鎺ュ彛锛屾彁渚涚櫥褰曞叕閽ャ€侀潤榛樼櫥褰曘€侀獙璇佺爜寮€鍏虫煡璇㈠拰閫€鍑虹櫥褰曡兘鍔涖€? */
@RestController
@RequestMapping("/login")
public class LoginController {

    private final LoginService loginService;
    private final LoginCredentialCryptoService cryptoService;

    public LoginController(LoginService loginService, LoginCredentialCryptoService cryptoService) {
        this.loginService = loginService;
        this.cryptoService = cryptoService;
    }

    @GetMapping("/public-key")
    public ApiResponse<LoginPublicKeyDto> getLoginPublicKey() {
        return ApiResponse.ok(cryptoService.getPublicKeyDto());
    }

    @PostMapping("/quiet-logon")
    public ApiResponse<QuietLoginResultDto> quietLogon(
            @RequestBody QuietLoginRequest request,
            @RequestHeader(value = HttpHeaders.HOST, required = false) String requestHost,
            HttpServletRequest httpServletRequest) {
        return ApiResponse.ok(loginService.quietLogon(request, requestHost, httpServletRequest.getRemoteAddr()));
    }

    @PostMapping("/verification-code/flag")
    public ApiResponse<VerificationCodeFlagDto> getVerificationCodeFlag() {
        return ApiResponse.ok(loginService.getVerificationCodeFlag());
    }

    @PostMapping("/verification-code/remove")
    public ApiResponse<Void> removeVerificationCode() {
        return ApiResponse.ok();
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            Object principal = authentication.getPrincipal();
            if (principal instanceof UserPrincipal userPrincipal) {
                loginService.logout(userPrincipal.userId());
            } else {
                loginService.logout(authentication.getName());
            }
        }
        return ApiResponse.ok();
    }
}
