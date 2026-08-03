package com.worldline.wcs.web.outsource.autoassignrules;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OcaCreateRequest;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OcaDeleteRequest;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OcaDto;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OcaPreAddResponse;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OcaUpdateRequest;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OptionsResponse;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OverlapCheckRequest;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OverlapCheckResponse;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.RuleDto;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.RuleSaveRequest;
import java.util.List;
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
 * 外包自动派案规则 REST 入口。
 * <p>覆盖规则主表 CRUD、逾期重叠检查，以及规则下 OCA 子表维护。</p>
 */
@RestController
@RequestMapping("/outsource/auto-assign-rules")
public class AutoAssignRulesController {

    private final AutoAssignRulesService autoAssignRulesService;

    public AutoAssignRulesController(AutoAssignRulesService autoAssignRulesService) {
        this.autoAssignRulesService = autoAssignRulesService;
    }

    /**
     * 查询规则列表。
     *
     * @return 全部规则
     */
    @PostMapping("/query")
    public ApiResponse<List<RuleDto>> query() {
        return ApiResponse.ok(autoAssignRulesService.query());
    }

    /**
     * 获取表单下拉选项。
     *
     * @return 外包方式、权重条件、权重口径
     */
    @GetMapping("/options")
    public ApiResponse<OptionsResponse> options() {
        return ApiResponse.ok(autoAssignRulesService.options());
    }

    /**
     * 查询规则详情。
     *
     * @param id 规则编号
     * @return 规则详情
     */
    @GetMapping("/detail/{id}")
    public ApiResponse<RuleDto> detail(@PathVariable("id") String id) {
        return ApiResponse.ok(autoAssignRulesService.detail(id));
    }

    /**
     * 检查逾期区间是否与已启用规则重叠。
     *
     * @param request 区间与可选排除 ID
     * @return 检查结果
     */
    @PostMapping("/check-overdue-overlap")
    public ApiResponse<OverlapCheckResponse> checkOverdueOverlap(@RequestBody OverlapCheckRequest request) {
        return ApiResponse.ok(autoAssignRulesService.checkOverdueOverlap(request));
    }

    /**
     * 新增规则。
     *
     * @param request 规则字段
     * @return 空成功响应
     */
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody RuleSaveRequest request) {
        autoAssignRulesService.create(request);
        return ApiResponse.ok();
    }

    /**
     * 更新规则。
     *
     * @param id 规则编号
     * @param request 规则字段
     * @return 空成功响应
     */
    @PutMapping("/update/{id}")
    public ApiResponse<Void> update(@PathVariable("id") String id, @RequestBody RuleSaveRequest request) {
        autoAssignRulesService.update(id, request);
        return ApiResponse.ok();
    }

    /**
     * 删除规则及其 OCA 明细。
     *
     * @param id 规则编号
     * @return 空成功响应
     */
    @DeleteMapping("/delete/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") String id) {
        autoAssignRulesService.delete(id);
        return ApiResponse.ok();
    }

    /**
     * 查询规则下 OCA 明细。
     *
     * @param ruleId 规则编号
     * @return OCA 列表
     */
    @GetMapping("/{ruleId}/oca/query")
    public ApiResponse<List<OcaDto>> queryOca(@PathVariable("ruleId") String ruleId) {
        return ApiResponse.ok(autoAssignRulesService.queryOca(ruleId));
    }

    /**
     * OCA 新增预处理。
     *
     * @param ruleId 规则编号
     * @return 可选外包公司岗位
     */
    @GetMapping("/{ruleId}/oca/preadd")
    public ApiResponse<OcaPreAddResponse> preAddOca(@PathVariable("ruleId") String ruleId) {
        return ApiResponse.ok(autoAssignRulesService.preAddOca(ruleId));
    }

    /**
     * 新增 OCA 明细。
     *
     * @param ruleId 规则编号
     * @param request 公司、岗位与权重
     * @return 空成功响应
     */
    @PostMapping("/{ruleId}/oca/create")
    public ApiResponse<Void> createOca(
            @PathVariable("ruleId") String ruleId, @RequestBody OcaCreateRequest request) {
        autoAssignRulesService.createOca(ruleId, request);
        return ApiResponse.ok();
    }

    /**
     * 更新 OCA 权重。
     *
     * @param ruleId 规则编号
     * @param request 公司、岗位与权重
     * @return 空成功响应
     */
    @PutMapping("/{ruleId}/oca/update")
    public ApiResponse<Void> updateOca(
            @PathVariable("ruleId") String ruleId, @RequestBody OcaUpdateRequest request) {
        autoAssignRulesService.updateOca(ruleId, request);
        return ApiResponse.ok();
    }

    /**
     * 删除 OCA 明细。
     *
     * @param ruleId 规则编号
     * @param agentId OCA 公司编号
     * @param positionId 岗位编号
     * @return 空成功响应
     */
    @DeleteMapping("/{ruleId}/oca/delete")
    public ApiResponse<Void> deleteOca(
            @PathVariable("ruleId") String ruleId,
            @RequestParam("agentId") String agentId,
            @RequestParam("positionId") String positionId) {
        autoAssignRulesService.deleteOca(ruleId, new OcaDeleteRequest(agentId, positionId));
        return ApiResponse.ok();
    }
}
