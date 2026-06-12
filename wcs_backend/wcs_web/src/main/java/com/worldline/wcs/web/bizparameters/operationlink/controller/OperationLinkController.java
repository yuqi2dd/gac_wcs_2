package com.worldline.wcs.web.bizparameters.operationlink.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.bizparameters.operationlink.dto.OperationLinkAddRequest;
import com.worldline.wcs.web.bizparameters.operationlink.dto.OperationLinkCheckAddResponse;
import com.worldline.wcs.web.bizparameters.operationlink.dto.OperationLinkDeleteRequest;
import com.worldline.wcs.web.bizparameters.operationlink.dto.OperationLinkPreAddResponse;
import com.worldline.wcs.web.bizparameters.operationlink.dto.OperationLinkQueryFilter;
import com.worldline.wcs.web.bizparameters.operationlink.dto.OperationLinkQueryResponse;
import com.worldline.wcs.web.bizparameters.operationlink.service.OperationLinkService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 功能按钮配置接口，提供列表查询、下拉数据、新增和删除能力。
 */
@RestController
@RequestMapping("/wcs/operatetab/operatelink")
public class OperationLinkController {

    private final OperationLinkService operationLinkService;

    public OperationLinkController(OperationLinkService operationLinkService) {
        this.operationLinkService = operationLinkService;
    }

    @GetMapping("/query")
    public ApiResponse<OperationLinkQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "isSme", required = false) String isSme,
            @RequestParam(value = "caseTypeId", required = false) String caseTypeId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId,
            @RequestParam(value = "operateCode", required = false) String operateCode,
            @RequestParam(value = "position", required = false) String position) {
        OperationLinkQueryFilter filter = new OperationLinkQueryFilter(type, isSme, caseTypeId, taskCategoryId, operateCode, position);
        return ApiResponse.ok(operationLinkService.query(page, size, filter));
    }

    @GetMapping("/preadd")
    public ApiResponse<OperationLinkPreAddResponse> preAdd() {
        return ApiResponse.ok(operationLinkService.preAdd());
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody OperationLinkAddRequest req) {
        operationLinkService.create(req);
        return ApiResponse.ok();
    }

    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody OperationLinkDeleteRequest req) {
        operationLinkService.delete(req == null ? null : req.getId());
        return ApiResponse.ok();
    }

    @GetMapping("/checkadd")
    public ApiResponse<OperationLinkCheckAddResponse> checkAdd(
            @RequestParam("type") String type,
            @RequestParam(value = "isSme", required = false) String isSme,
            @RequestParam(value = "caseTypeId", required = false) String caseTypeId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId,
            @RequestParam("operateCode") String operateCode,
            @RequestParam(value = "position", required = false) String position) {
        return ApiResponse.ok(operationLinkService.checkAdd(type, isSme, caseTypeId, taskCategoryId, operateCode, position));
    }
}
