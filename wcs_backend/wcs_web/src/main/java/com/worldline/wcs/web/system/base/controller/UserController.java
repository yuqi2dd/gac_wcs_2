package com.worldline.wcs.web.system.base.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.security.UserPrincipal;
import com.worldline.wcs.web.system.base.dto.LegacyUserDto;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.web.system.base.dto.UserCreateRequest;
import com.worldline.wcs.web.system.base.dto.UserFilterDto;
import com.worldline.wcs.web.system.base.dto.UserPasswordCheckRequest;
import com.worldline.wcs.web.system.base.dto.UserPasswordUpdateRequest;
import com.worldline.wcs.web.system.base.dto.UserPositionDto;
import com.worldline.wcs.web.system.base.dto.UserRoleDto;
import com.worldline.wcs.web.system.base.dto.UserUpdateRequest;
import com.worldline.wcs.web.system.base.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 鐢ㄦ埛绠＄悊鎺ュ彛锛屾彁渚涚敤鎴锋煡璇€佺淮鎶ゃ€佸矖浣嶈鑹插叧绯绘煡璇㈠拰褰撳墠鐢ㄦ埛瀵嗙爜淇敼鑳藉姏銆? */
@RestController
@RequestMapping("/user")
@Validated
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/query")
    public ApiResponse<PageInfo<LegacyUserDto>> query(@RequestBody SearchCommonVO<UserFilterDto> req) {
        return ApiResponse.ok(userService.query(req));
    }

    @GetMapping("/detail/{userId}")
    public ApiResponse<LegacyUserDto> detail(@PathVariable("userId") @NotBlank String userId) {
        return ApiResponse.ok(userService.getDetail(userId));
    }

    @PostMapping("/create")
    public ApiResponse<Void> create(@Valid @RequestBody UserCreateRequest req) {
        userService.create(req);
        return ApiResponse.ok();
    }

    @PutMapping("/update/{userId}")
    public ApiResponse<Void> update(@PathVariable("userId") @NotBlank String userId, @RequestBody UserUpdateRequest req) {
        userService.update(userId, req);
        return ApiResponse.ok();
    }

    @DeleteMapping("/delete/{userId}")
    public ApiResponse<Void> delete(@PathVariable("userId") @NotBlank String userId) {
        userService.delete(userId);
        return ApiResponse.ok();
    }

    @GetMapping("/positions/{userId}")
    public ApiResponse<List<UserPositionDto>> positions(@PathVariable("userId") @NotBlank String userId) {
        return ApiResponse.ok(userService.getPositionsByUser(userId));
    }

    @GetMapping("/roles/{userId}")
    public ApiResponse<List<UserRoleDto>> roles(@PathVariable("userId") @NotBlank String userId) {
        return ApiResponse.ok(userService.getRolesByUser(userId));
    }

    @PostMapping("/password/check-history/{userId}")
    public ApiResponse<String> checkPasswordHistory(
            @PathVariable("userId") @NotBlank String userId,
            @Valid @RequestBody UserPasswordCheckRequest req) {
        return ApiResponse.ok(userService.isPasswordAllowed(userId, req.getPassword()) ? "Y" : "N");
    }

    /**
     * 淇敼褰撳墠鐧诲綍鐢ㄦ埛瀵嗙爜锛涜璇佷俊鎭己澶辨椂浣跨敤璇锋眰浣撲腑鐨勭敤鎴风紪鍙蜂綔涓哄厹搴曞叆鍙ｃ€?     */
    @PutMapping("/psd")
    public ApiResponse<Void> updatePassword(
            @Valid @RequestBody UserPasswordUpdateRequest req,
            Authentication authentication) {
        userService.changePassword(resolveCurrentUserId(req, authentication), req.getOldPassword(), req.getNewPassword());
        return ApiResponse.ok();
    }

    private String resolveCurrentUserId(UserPasswordUpdateRequest req, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            Object principal = authentication.getPrincipal();
            if (principal instanceof UserPrincipal) {
                UserPrincipal userPrincipal = (UserPrincipal) principal;
                return userPrincipal.userId();
            }
            if (authentication.getName() != null && !authentication.getName().isBlank()) {
                return authentication.getName();
            }
        }
        if (req.getId() != null && !req.getId().isBlank()) {
            return req.getId();
        }
        throw new WcsException("AUTH_REQUIRED", "当前用户不能为空");
    }
}
