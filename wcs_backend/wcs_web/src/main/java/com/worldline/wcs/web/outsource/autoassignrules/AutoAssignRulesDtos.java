package com.worldline.wcs.web.outsource.autoassignrules;

import java.util.List;

/**
 * 外包自动派案规则接口契约。
 */
public final class AutoAssignRulesDtos {

    private AutoAssignRulesDtos() {
    }

    /** 下拉选项。 */
    public record OptionItem(String value, String label) {
    }

    /** 规则列表/详情行。 */
    public record RuleDto(
            String id,
            Integer overdueDdStart,
            Integer overdueDdEnd,
            String placType,
            String placTypeLabel,
            String weightCondition,
            String weightConditionLabel,
            String weightScope,
            String weightScopeLabel,
            String returnDate,
            Integer assignFrequency,
            String status) {
    }

    /** 规则新增/编辑请求。 */
    public record RuleSaveRequest(
            Integer overdueDdStart,
            Integer overdueDdEnd,
            String placType,
            String weightCondition,
            String weightScope,
            String returnDate,
            Integer assignFrequency) {
    }

    /** 逾期区间重叠检查请求。 */
    public record OverlapCheckRequest(Integer overdueDdStart, Integer overdueDdEnd, String id) {
    }

    /** 逾期区间重叠检查结果；passed=true 表示可保存。 */
    public record OverlapCheckResponse(boolean passed, String message) {
    }

    /** 页面初始化选项。 */
    public record OptionsResponse(
            List<OptionItem> placTypes, List<OptionItem> weightConditions, List<OptionItem> weightScopes) {
    }

    /** OCA 明细行。 */
    public record OcaDto(String ruleId, String agentId, String agentName, String positionId, Integer weight) {
    }

    /** OCA 新增预处理响应。 */
    public record OcaPreAddResponse(String ruleId, List<OptionItem> agents) {
    }

    /** OCA 新增请求。 */
    public record OcaCreateRequest(String agentId, String positionId, Integer weight) {
    }

    /** OCA 编辑请求。 */
    public record OcaUpdateRequest(String agentId, String positionId, Integer weight) {
    }

    /** OCA 删除请求。 */
    public record OcaDeleteRequest(String agentId, String positionId) {
    }
}
