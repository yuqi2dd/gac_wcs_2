package com.worldline.wcs.web.bizparameters.casetype.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.bizparameters.casetype.dto.CaseTypeDto;
import com.worldline.wcs.web.bizparameters.casetype.dto.CaseTypePreUpdateResponse;
import com.worldline.wcs.web.bizparameters.casetype.dto.CaseTypeQueryFilter;
import com.worldline.wcs.web.bizparameters.casetype.dto.CaseTypeQueryResponse;
import com.worldline.wcs.web.bizparameters.casetype.dto.CaseTypeSaveRequest;
import com.worldline.wcs.web.bizparameters.casetype.service.CaseTypeService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 妗堜欢绫诲瀷閰嶇疆鎺ュ彛锛屾彁渚涘垪琛ㄦ煡璇€佽鎯呫€佹柊澧炪€佺紪杈戝拰鍒犻櫎鑳藉姏銆? */
@RestController
@RequestMapping("/wcs/task/casetype")
public class CaseTypeController {

    private final CaseTypeService caseTypeService;

    public CaseTypeController(CaseTypeService caseTypeService) {
        this.caseTypeService = caseTypeService;
    }

    @GetMapping("/query")
    public ApiResponse<CaseTypeQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "caseTypeId", required = false) String caseTypeId,
            @RequestParam(value = "caseTypeNameCn", required = false) String caseTypeNameCn,
            @RequestParam(value = "caseTypeNameEn", required = false) String caseTypeNameEn,
            @RequestParam(value = "sys_query_field", required = false) String queryField,
            @RequestParam(value = "sys_query_value", required = false) String queryValue) {
        CaseTypeQueryFilter filter = new CaseTypeQueryFilter(caseTypeId, caseTypeNameCn, caseTypeNameEn, queryField, queryValue);
        return ApiResponse.ok(caseTypeService.query(page, size, filter));
    }

    @GetMapping("/preadd")
    public ApiResponse<Void> preAdd() {
        return ApiResponse.ok(caseTypeService.preAdd());
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody CaseTypeSaveRequest req) {
        caseTypeService.create(req);
        return ApiResponse.ok();
    }

    @GetMapping("/preupdate")
    public ApiResponse<CaseTypePreUpdateResponse> preUpdate(@RequestParam("caseTypeId") String caseTypeId) {
        return ApiResponse.ok(caseTypeService.preUpdate(caseTypeId));
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody CaseTypeSaveRequest req) {
        caseTypeService.update(req);
        return ApiResponse.ok();
    }

    @GetMapping("/viewdetail")
    public ApiResponse<CaseTypeDto> viewDetail(@RequestParam("caseTypeId") String caseTypeId) {
        return ApiResponse.ok(caseTypeService.detail(caseTypeId));
    }

    @DeleteMapping("/remove/{caseTypeId}")
    public ApiResponse<Void> remove(@PathVariable("caseTypeId") String caseTypeId) {
        caseTypeService.delete(caseTypeId);
        return ApiResponse.ok();
    }
}
