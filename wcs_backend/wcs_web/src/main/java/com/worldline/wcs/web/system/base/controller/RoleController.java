package com.worldline.wcs.web.system.base.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.RoleAssignedModelDto;
import com.worldline.wcs.web.system.base.dto.RoleCreateRequest;
import com.worldline.wcs.web.system.base.dto.RoleDto;
import com.worldline.wcs.web.system.base.dto.RoleFilterDto;
import com.worldline.wcs.web.system.base.dto.RoleModelsUpdateRequest;
import com.worldline.wcs.web.system.base.dto.RoleUpdateRequest;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.web.system.base.service.RoleService;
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
 * 瑙掕壊绠＄悊鎺ュ彛锛屾彁渚涜鑹叉煡璇€佺淮鎶や互鍙婅鑹插叧鑱旀ā鍧楃殑瑕嗙洊淇濆瓨鑳藉姏銆? */
@RestController
@RequestMapping("/role")
@Validated
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PostMapping("/query")
    public ApiResponse<PageInfo<RoleDto>> query(@RequestBody SearchCommonVO<RoleFilterDto> req) {
        return ApiResponse.ok(roleService.query(req));
    }

    @GetMapping("/detail/{roleId}")
    public ApiResponse<RoleDto> detail(@PathVariable("roleId") @NotBlank String roleId) {
        return ApiResponse.ok(roleService.getDetail(roleId));
    }

    @PostMapping("/create")
    public ApiResponse<Void> create(@Valid @RequestBody RoleCreateRequest req) {
        roleService.create(req);
        return ApiResponse.ok();
    }

    @PutMapping("/update/{roleId}")
    public ApiResponse<Void> update(
            @PathVariable("roleId") @NotBlank String roleId,
            @Valid @RequestBody RoleUpdateRequest req) {
        roleService.update(roleId, req);
        return ApiResponse.ok();
    }

    @DeleteMapping("/delete/{roleId}")
    public ApiResponse<Void> delete(@PathVariable("roleId") @NotBlank String roleId) {
        roleService.delete(roleId);
        return ApiResponse.ok();
    }

    @GetMapping("/{roleId}/models")
    public ApiResponse<List<RoleAssignedModelDto>> models(@PathVariable("roleId") @NotBlank String roleId) {
        return ApiResponse.ok(roleService.getAssignedModels(roleId));
    }

    @PutMapping("/{roleId}/models")
    public ApiResponse<Void> updateModels(
            @PathVariable("roleId") @NotBlank String roleId,
            @RequestBody RoleModelsUpdateRequest req) {
        roleService.updateAssignedModels(roleId, req);
        return ApiResponse.ok();
    }
}
