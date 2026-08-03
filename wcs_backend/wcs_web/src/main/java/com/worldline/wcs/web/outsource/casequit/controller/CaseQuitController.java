package com.worldline.wcs.web.outsource.casequit.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.InitResponse;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.QuitRequest;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.QuitResult;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.QueryRequest;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.Row;
import com.worldline.wcs.web.outsource.casequit.service.CaseQuitService;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 外包案件手工退案 REST 入口：初始化选项、分页查询、批量退案。
 */
@RestController
@RequestMapping("/outsource/case-quit")
public class CaseQuitController {

    private final CaseQuitService caseQuitService;

    public CaseQuitController(CaseQuitService caseQuitService) {
        this.caseQuitService = caseQuitService;
    }

    /**
     * 装载查询页下拉与当前用户/岗位。
     */
    @GetMapping("/init")
    public ApiResponse<InitResponse> init() {
        return ApiResponse.ok(caseQuitService.init());
    }

    /**
     * 按条件分页查询可退案外包案件。
     */
    @PostMapping("/query")
    public ApiResponse<PageInfo<Row>> query(
            @RequestBody(required = false) SearchCommonVO<QueryRequest> request) {
        return ApiResponse.ok(caseQuitService.query(request));
    }

    /**
     * 对本页勾选或当前筛选全部结果执行手工退案。
     */
    @PostMapping("/quit")
    public ApiResponse<QuitResult> quit(@RequestBody QuitRequest request) {
        return ApiResponse.ok(caseQuitService.quit(request));
    }
}
