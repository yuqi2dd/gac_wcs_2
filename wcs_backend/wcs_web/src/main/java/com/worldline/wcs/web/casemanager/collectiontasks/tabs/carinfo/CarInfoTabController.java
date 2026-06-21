package com.worldline.wcs.web.casemanager.collectiontasks.tabs.carinfo;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 车辆信息页签接口。
 * 该控制器只承接零售任务详情中的 `tab_carInfo`，不处理 SME 版差异口径。
 */
@RestController
@RequestMapping("/case-manager/tabs/car-info")
public class CarInfoTabController {

    private final CarInfoTabService carInfoTabService;

    public CarInfoTabController(CarInfoTabService carInfoTabService) {
        this.carInfoTabService = carInfoTabService;
    }

    /**
     * 查询车辆信息页签内容。
     *
     * @param caseId 车辆信息归属案件
     * @param contractNo 旧页签会透传合同号，这里仅用于回显兜底
     * @return 历史记录、默认表单和固定下拉选项
     */
    @GetMapping
    public ApiResponse<CarInfoTabDto> detail(
            @RequestParam("caseId") String caseId,
            @RequestParam(value = "contractNo", required = false) String contractNo) {
        return ApiResponse.ok(carInfoTabService.detail(caseId, contractNo));
    }

    /**
     * 保存车辆信息。
     *
     * @param userId 当前登录用户，仅用于保留后续扩展入口，本轮零售版不做岗位权限分支
     * @param request 前端提交的车辆信息表单
     * @return 保存后重新组装的页签数据，便于前端直接刷新列表和当前表单
     */
    @PutMapping
    public ApiResponse<CarInfoTabDto> save(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody SaveCarInfoRequest request) {
        return ApiResponse.ok(carInfoTabService.save(userId, request));
    }
}
