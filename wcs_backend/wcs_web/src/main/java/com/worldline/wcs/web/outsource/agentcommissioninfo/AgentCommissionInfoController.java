package com.worldline.wcs.web.outsource.agentcommissioninfo;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 外包佣金查询接口。
 * <p>
 * 对外提供分页列表查询，供前端只读页面使用。
 */
@RestController
@RequestMapping("/agent-commission-info")
public class AgentCommissionInfoController {

    private final AgentCommissionInfoService agentCommissionInfoService;

    public AgentCommissionInfoController(AgentCommissionInfoService agentCommissionInfoService) {
        this.agentCommissionInfoService = agentCommissionInfoService;
    }

    /**
     * 查询页下拉：外包公司列表。
     */
    @GetMapping("/options")
    public ApiResponse<AgentCommissionInfoOptionsResponse> options() {
        return ApiResponse.ok(agentCommissionInfoService.options());
    }

    /**
     * 分页查询外包佣金列表。
     *
     * @param request 分页参数及可选的公司、结算月份条件；允许为空
     * @return 统一包装的分页数据
     */
    @PostMapping("/query")
    public ApiResponse<AgentCommissionInfoQueryResponse> query(
            @RequestBody(required = false) AgentCommissionInfoQueryRequest request) {
        return ApiResponse.ok(agentCommissionInfoService.query(request));
    }
}
