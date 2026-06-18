package com.worldline.wcs.web.tabpage.caseinfo;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.tabpage.caseinfo.CaseInfoDetailResponse.CaseInfoVirtualAccountDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/tab-page/case-info")
public class CaseInfoController {

    private final CaseInfoService caseInfoService;

    public CaseInfoController(CaseInfoService caseInfoService) {
        this.caseInfoService = caseInfoService;
    }

    @GetMapping("/detail")
    public ApiResponse<CaseInfoDetailResponse> detail(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestParam("caseId") String caseId,
            @RequestParam(value = "taskId", required = false) String taskId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId,
            @RequestParam(value = "contractNo", required = false) String contractNo,
            @RequestParam(value = "isCaseView", required = false) String isCaseView) {
        return ApiResponse.ok(caseInfoService.detail(userId, positionId, caseId, taskId, taskCategoryId, contractNo, isCaseView));
    }

    @PostMapping("/tel-memo")
    public ApiResponse<Void> saveTelMemo(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody CaseInfoTelMemoRequest request) {
        caseInfoService.saveTelMemo(userId, request);
        return ApiResponse.ok();
    }

    @GetMapping("/virtual-account")
    public ApiResponse<CaseInfoVirtualAccountDto> virtualAccount(
            @RequestParam("caseId") String caseId) {
        return ApiResponse.ok(caseInfoService.virtualAccount(caseId));
    }
}
