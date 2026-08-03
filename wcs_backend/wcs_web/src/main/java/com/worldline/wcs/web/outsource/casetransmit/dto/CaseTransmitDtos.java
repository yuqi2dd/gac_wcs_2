package com.worldline.wcs.web.outsource.casetransmit.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 外包案件转派菜单前后端契约。
 */
public final class CaseTransmitDtos {

    private CaseTransmitDtos() {
    }

    /** 下拉选项。 */
    public record OptionItem(String value, String label) {
    }

    /**
     * 页面初始化：当前登录用户/岗位、不可选区域、查询与转派下拉。
     */
    public record OptionsResponse(
            String userId,
            String positionId,
            List<String> excludedRegionCodes,
            List<OptionItem> agents,
            List<OptionItem> taskCategories,
            List<OptionItem> regions,
            List<OptionItem> transmitTaskTypes,
            List<OptionItem> transmitAgents) {
    }

    /**
     * 查询条件。运算符为空时按字段默认语义处理（日期默认 &gt;= / &lt;=，文本默认 =）。
     */
    public record QueryRequest(
            String agentId,
            String agentIdOp,
            String taskCategoryId,
            String taskCategoryIdOp,
            String dueDate1,
            String dueDate1Op,
            String dueDate2,
            String dueDate2Op,
            String caseId,
            String caseIdOp,
            String vehicleRegNbr,
            String vehicleRegNbrOp,
            String bpName,
            String bpNameOp,
            String contractNo,
            String contractNoOp,
            String cityNme,
            String cityNmeOp,
            String stateNme,
            String stateNmeOp,
            String regionCde,
            String regionCdeOp,
            String orderBy,
            String orderSort) {
    }

    /** 列表行；勾选主键为 taskId。 */
    public record Row(
            String taskId,
            String caseId,
            String regionName,
            String cityName,
            String stateName,
            String businessPartnerName,
            String contractNo,
            Integer overdueDays,
            BigDecimal totalOdAmt,
            String agentName,
            String hand,
            String placDate,
            String dueDate,
            BigDecimal placAmount,
            String taskCategoryName) {
    }

    /**
     * 转派前校验 / 执行转派公共请求。
     * selectScope=PAGE 使用 taskIds；selectScope=ALL 按 filters 全量命中。
     * agentPosition 格式为 positionId:agentId。
     */
    public record TransmitRequest(
            List<String> taskIds,
            String selectScope,
            QueryRequest filters,
            String taskTypeId,
            String agentPosition) {
    }

    /** CheckTransmit 结果：passed=true 时可继续提交转派。 */
    public record CheckResponse(boolean passed, String message) {
    }

    /** 转派结果。 */
    public record TransmitResult(int transmitCount) {
    }
}
