package com.worldline.wcs.web.outsource.casetransmit.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.CheckResponse;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.OptionsResponse;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.QueryRequest;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.Row;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.TransmitRequest;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.TransmitResult;
import com.worldline.wcs.web.outsource.casetransmit.service.CaseTransmitService;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 外包案件转派 REST 入口：选项、查询、转派前校验与批量转派。
 */
@RestController
@RequestMapping("/outsource/case-transmit")
public class CaseTransmitController {

    private final CaseTransmitService caseTransmitService;

    public CaseTransmitController(CaseTransmitService caseTransmitService) {
        this.caseTransmitService = caseTransmitService;
    }

    /** 页面初始化下拉与当前用户岗位上下文。 */
    @GetMapping("/options")
    public ApiResponse<OptionsResponse> options() {
        return ApiResponse.ok(caseTransmitService.options());
    }

    /** 分页查询可转派外包案件。 */
    @PostMapping("/query")
    public ApiResponse<PageInfo<Row>> query(
            @RequestBody(required = false) SearchCommonVO<QueryRequest> request) {
        return ApiResponse.ok(caseTransmitService.query(request));
    }

    /** 转派前校验退案日期是否在外包公司合同有效期内。 */
    @PostMapping("/check")
    public ApiResponse<CheckResponse> check(@RequestBody TransmitRequest request) {
        return ApiResponse.ok(caseTransmitService.checkTransmit(request));
    }

    /** 执行批量转派。 */
    @PostMapping("/transmit")
    public ApiResponse<TransmitResult> transmit(@RequestBody TransmitRequest request) {
        return ApiResponse.ok(caseTransmitService.transmit(request));
    }
}
