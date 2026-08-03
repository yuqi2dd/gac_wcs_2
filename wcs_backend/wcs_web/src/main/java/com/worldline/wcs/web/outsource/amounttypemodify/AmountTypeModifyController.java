package com.worldline.wcs.web.outsource.amounttypemodify;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.InitResponse;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.ModifyRequest;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.ModifyResult;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.QueryRequest;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.Row;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 外包金额类型修改 REST 入口：初始化选项、分页查询、批量修改委外金额类型。
 */
@RestController
@RequestMapping("/outsource/amount-type-modify")
public class AmountTypeModifyController {

    private final AmountTypeModifyService amountTypeModifyService;

    public AmountTypeModifyController(AmountTypeModifyService amountTypeModifyService) {
        this.amountTypeModifyService = amountTypeModifyService;
    }

    /**
     * 装载查询页下拉与当前用户/岗位。
     */
    @GetMapping("/init")
    public ApiResponse<InitResponse> init() {
        return ApiResponse.ok(amountTypeModifyService.init());
    }

    /**
     * 按条件分页查询可修改金额类型的外包案件。
     */
    @PostMapping("/query")
    public ApiResponse<PageInfo<Row>> query(
            @RequestBody(required = false) SearchCommonVO<QueryRequest> request) {
        return ApiResponse.ok(amountTypeModifyService.query(request));
    }

    /**
     * 对本页勾选或当前筛选全部结果批量修改委外金额类型并重算金额。
     */
    @PostMapping("/modify")
    public ApiResponse<ModifyResult> modify(@RequestBody ModifyRequest request) {
        return ApiResponse.ok(amountTypeModifyService.modify(request));
    }
}
