package com.worldline.wcs.web.bizparameters.dealer;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.bizparameters.dealer.DealerDtos.DealerDto;
import com.worldline.wcs.web.bizparameters.dealer.DealerDtos.DealerPreUpdateResponse;
import com.worldline.wcs.web.bizparameters.dealer.DealerDtos.DealerQueryResponse;
import com.worldline.wcs.web.bizparameters.dealer.DealerDtos.DealerSaveRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 经销商信息维护 REST 入口：查询、详情、编辑前装载与更新。
 */
@RestController
@RequestMapping("/dealer")
public class DealerController {

    private final DealerService dealerService;

    public DealerController(DealerService dealerService) {
        this.dealerService = dealerService;
    }

    /**
     * 分页查询经销商列表，支持按名称模糊筛选。
     */
    @GetMapping("/query")
    public ApiResponse<DealerQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "dealerName", required = false) String dealerName) {
        return ApiResponse.ok(dealerService.query(page, size, dealerName));
    }

    /**
     * 按主键查看经销商详情。
     */
    @GetMapping("/detail")
    public ApiResponse<DealerDto> detail(@RequestParam("id") String id) {
        return ApiResponse.ok(dealerService.detail(id));
    }

    /**
     * 编辑前装载记录与枚举选项。
     */
    @GetMapping("/preupdate")
    public ApiResponse<DealerPreUpdateResponse> preUpdate(@RequestParam("id") String id) {
        return ApiResponse.ok(dealerService.preUpdate(id));
    }

    /**
     * 保存经销商编辑结果，并同步案件汇总经销商名称。
     */
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody DealerSaveRequest request) {
        dealerService.update(request);
        return ApiResponse.ok();
    }
}
