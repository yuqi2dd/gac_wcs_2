package com.worldline.wcs.web.bizparameters.agentrate;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/agentrate")
public class AgentRateController {

    private final AgentRateService agentRateService;

    public AgentRateController(AgentRateService agentRateService) {
        this.agentRateService = agentRateService;
    }

    @GetMapping("/query")
    public ApiResponse<AgentRateQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(agentRateService.query(page, size));
    }

    @GetMapping("/view")
    public ApiResponse<AgentRateViewResponse> view(@RequestParam("agentId") String agentId) {
        return ApiResponse.ok(agentRateService.view(agentId));
    }

    @GetMapping("/preadd")
    public ApiResponse<AgentRatePreAddResponse> preAdd() {
        return ApiResponse.ok(agentRateService.preAdd());
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody AgentRateSaveRequest request) {
        agentRateService.add(request);
        return ApiResponse.ok();
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody AgentRateSaveRequest request) {
        agentRateService.update(request);
        return ApiResponse.ok();
    }

    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody AgentRateDeleteRequest request) {
        agentRateService.delete(request);
        return ApiResponse.ok();
    }
}
