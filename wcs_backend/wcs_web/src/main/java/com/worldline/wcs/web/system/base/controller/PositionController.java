package com.worldline.wcs.web.system.base.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.system.base.dto.PositionAssignedRoleDto;
import com.worldline.wcs.web.system.base.dto.PositionCreateRequest;
import com.worldline.wcs.web.system.base.dto.PositionAssignedUserDto;
import com.worldline.wcs.web.system.base.dto.PositionDetailDto;
import com.worldline.wcs.web.system.base.dto.PositionRolesUpdateRequest;
import com.worldline.wcs.web.system.base.dto.PositionTreeNodeDto;
import com.worldline.wcs.web.system.base.dto.PositionUpdateRequest;
import com.worldline.wcs.web.system.base.dto.PositionUserPowerUpdateRequest;
import com.worldline.wcs.web.system.base.dto.PositionUsersAddRequest;
import com.worldline.wcs.web.system.base.dto.PositionUsersUpdateRequest;
import com.worldline.wcs.web.system.base.service.PositionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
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
 * 宀椾綅绠＄悊鎺ュ彛锛屾彁渚涘矖浣嶆爲銆佸矖浣嶈鎯呬互鍙婂矖浣嶅叧鑱旂敤鎴峰拰瑙掕壊鐨勭淮鎶よ兘鍔涖€? */
@RestController
@RequestMapping("/position")
@Validated
public class PositionController {

    private final PositionService positionService;

    public PositionController(PositionService positionService) {
        this.positionService = positionService;
    }

    @GetMapping("/tree")
    public ApiResponse<List<PositionTreeNodeDto>> tree() {
        return ApiResponse.ok(positionService.getTree());
    }

    @GetMapping("/detail/{positionId}")
    public ApiResponse<PositionDetailDto> detail(@PathVariable("positionId") @NotBlank String positionId) {
        return ApiResponse.ok(positionService.getDetail(positionId));
    }

    @PostMapping("/create")
    public ApiResponse<Void> create(@Valid @RequestBody PositionCreateRequest req) {
        positionService.create(req);
        return ApiResponse.ok();
    }

    @PutMapping("/update/{positionId}")
    public ApiResponse<Void> update(
            @PathVariable("positionId") @NotBlank String positionId,
            @Valid @RequestBody PositionUpdateRequest req) {
        positionService.update(positionId, req);
        return ApiResponse.ok();
    }

    @DeleteMapping("/delete/{positionId}")
    public ApiResponse<Void> delete(@PathVariable("positionId") @NotBlank String positionId) {
        positionService.delete(positionId);
        return ApiResponse.ok();
    }

    @GetMapping("/{positionId}/users")
    public ApiResponse<List<PositionAssignedUserDto>> users(@PathVariable("positionId") @NotBlank String positionId) {
        return ApiResponse.ok(positionService.getAssignedUsers(positionId));
    }

    @PutMapping("/{positionId}/users")
    public ApiResponse<Void> updateUsers(
            @PathVariable("positionId") @NotBlank String positionId,
            @Valid @RequestBody PositionUsersUpdateRequest req) {
        positionService.updateAssignedUsers(positionId, req);
        return ApiResponse.ok();
    }

    @PostMapping("/{positionId}/users/add")
    public ApiResponse<Void> addUsers(
            @PathVariable("positionId") @NotBlank String positionId,
            @Valid @RequestBody PositionUsersAddRequest req) {
        positionService.addAssignedUsers(positionId, req);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{positionId}/users/delete/{userId}")
    public ApiResponse<Void> deleteUser(
            @PathVariable("positionId") @NotBlank String positionId,
            @PathVariable("userId") @NotBlank String userId) {
        positionService.removeAssignedUser(positionId, userId);
        return ApiResponse.ok();
    }

    @PutMapping("/{positionId}/users/update-power/{userId}")
    public ApiResponse<Void> updateUserPower(
            @PathVariable("positionId") @NotBlank String positionId,
            @PathVariable("userId") @NotBlank String userId,
            @Valid @RequestBody PositionUserPowerUpdateRequest req) {
        positionService.updateAssignedUserPower(positionId, userId, req);
        return ApiResponse.ok();
    }

    @GetMapping("/{positionId}/roles")
    public ApiResponse<List<PositionAssignedRoleDto>> roles(@PathVariable("positionId") @NotBlank String positionId) {
        return ApiResponse.ok(positionService.getAssignedRoles(positionId));
    }

    @PutMapping("/{positionId}/roles")
    public ApiResponse<Void> updateRoles(
            @PathVariable("positionId") @NotBlank String positionId,
            @RequestBody PositionRolesUpdateRequest req) {
        positionService.updateAssignedRoles(positionId, req);
        return ApiResponse.ok();
    }
}
