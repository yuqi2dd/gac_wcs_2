package com.worldline.wcs.web.outsource.agentinfo;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.outsource.agentinfo.AgentInfoService.ExportResult;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.AgentInfoDto;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.AgentInfoOptionsResponse;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.AgentInfoQueryRequest;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.AgentInfoQueryResponse;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.AgentInfoSaveRequest;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.PositionCheckResponse;
import com.worldline.wcs.web.support.HttpContentDispositions;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 外包公司信息管理 REST 入口：查询、详情、选项、岗位校验、增删改与导出。
 */
@RestController
@RequestMapping("/outsource/agent-info")
public class AgentInfoController {

    private final AgentInfoService agentInfoService;

    public AgentInfoController(AgentInfoService agentInfoService) {
        this.agentInfoService = agentInfoService;
    }

    /**
     * 分页查询外包公司列表。
     */
    @PostMapping("/query")
    public ApiResponse<AgentInfoQueryResponse> query(@RequestBody(required = false) AgentInfoQueryRequest request) {
        return ApiResponse.ok(agentInfoService.query(request));
    }

    /**
     * 加载表单下拉；编辑时可传 agentId 回填。
     */
    @GetMapping("/options")
    public ApiResponse<AgentInfoOptionsResponse> options(
            @RequestParam(value = "agentId", required = false) String agentId) {
        return ApiResponse.ok(agentInfoService.options(agentId));
    }

    /**
     * 查看外包公司详情。
     */
    @GetMapping("/detail/{agentId}")
    public ApiResponse<AgentInfoDto> detail(@PathVariable("agentId") String agentId) {
        return ApiResponse.ok(agentInfoService.detail(agentId));
    }

    /**
     * 校验外包岗位是否可用。
     */
    @GetMapping("/check-position")
    public ApiResponse<PositionCheckResponse> checkPosition(
            @RequestParam("positionId") String positionId,
            @RequestParam(value = "agentId", required = false) String agentId) {
        return ApiResponse.ok(agentInfoService.checkPosition(positionId, agentId));
    }

    /**
     * 新增外包公司。
     */
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody AgentInfoSaveRequest request) {
        agentInfoService.create(request);
        return ApiResponse.ok();
    }

    /**
     * 更新外包公司。
     */
    @PutMapping("/update/{agentId}")
    public ApiResponse<Void> update(
            @PathVariable("agentId") String agentId,
            @RequestBody AgentInfoSaveRequest request) {
        agentInfoService.update(agentId, request);
        return ApiResponse.ok();
    }

    /**
     * 删除外包公司。
     */
    @DeleteMapping("/delete/{agentId}")
    public ApiResponse<Void> delete(@PathVariable("agentId") String agentId) {
        agentInfoService.delete(agentId);
        return ApiResponse.ok();
    }

    /**
     * 按筛选条件导出 xls。
     */
    @PostMapping("/export")
    public ResponseEntity<byte[]> export(@RequestBody(required = false) AgentInfoQueryRequest request) {
        ExportResult result = agentInfoService.export(request);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, HttpContentDispositions.attachment(result.fileName()))
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                .body(result.content());
    }
}
