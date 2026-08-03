package com.worldline.wcs.web.outsource.casequit.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 外包案件手工退案接口契约。
 */
public final class CaseQuitDtos {

    private CaseQuitDtos() {
    }

    /** 下拉选项。 */
    public record OptionItem(String value, String label) {
    }

    /**
     * 页面初始化数据：当前用户岗位、可选区域/外包公司/任务队列。
     */
    public record InitResponse(
            String userId,
            String positionId,
            List<OptionItem> agents,
            List<OptionItem> taskCategories,
            List<OptionItem> regions) {
    }

    /**
     * 查询条件。运算符为空时按字段默认语义处理。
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

    /** 列表行。 */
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
     * 批量退案请求。
     * selectScope=PAGE 使用 taskIds；selectScope=ALL 按 filters 全量命中。
     */
    public record QuitRequest(
            List<String> taskIds,
            String selectScope,
            QueryRequest filters) {
    }

    /** 批量退案结果。 */
    public record QuitResult(int quitCount) {
    }
}
