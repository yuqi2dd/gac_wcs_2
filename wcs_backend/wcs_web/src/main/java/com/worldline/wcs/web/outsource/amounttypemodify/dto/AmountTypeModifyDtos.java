package com.worldline.wcs.web.outsource.amounttypemodify.dto;

import java.util.List;

/**
 * 外包金额类型修改菜单的前后端契约 DTO。
 */
public final class AmountTypeModifyDtos {

    private AmountTypeModifyDtos() {
    }

    /** 下拉选项。 */
    public record OptionItem(String value, String label) {
    }

    /**
     * 页面初始化数据。
     *
     * @param userId 当前用户，查询条件只读回填
     * @param positionId 当前岗位，查询条件只读回填
     * @param agents 外包公司
     * @param taskCategories 任务队列
     * @param regions 当前用户岗位可管理区域（已排除未授权区域）
     * @param placTypes 委外金额类型（查询与批量修改共用）
     * @param orderSorts 排序方向
     */
    public record InitResponse(
            String userId,
            String positionId,
            List<OptionItem> agents,
            List<OptionItem> taskCategories,
            List<OptionItem> regions,
            List<OptionItem> placTypes,
            List<OptionItem> orderSorts) {
    }

    /**
     * 列表查询过滤条件。
     * 操作符留空时按字段默认语义处理。
     */
    public record QueryRequest(
            String agentId,
            String taskCategoryId,
            String dueDate1,
            String dueDate1Op,
            String dueDate2,
            String dueDate2Op,
            String caseId,
            String vehicleRegNbr,
            String vehicleRegNbrOp,
            String businessPartnerName,
            String businessPartnerNameOp,
            String contractNo,
            String contractNoOp,
            String cityName,
            String cityNameOp,
            String stateName,
            String stateNameOp,
            String regionCode,
            String placType,
            String orderSort) {
    }

    /** 查询结果行；勾选主键为 caseId。 */
    public record Row(
            String taskId,
            String caseId,
            String regionName,
            String cityName,
            String stateName,
            String businessPartnerName,
            String contractNo,
            Integer overdueDays,
            String totalOverdueAmount,
            String agentName,
            String hand,
            String placDate,
            String placType,
            String placTypeLabel,
            String dueDate,
            String placAmount,
            String taskCategoryName) {
    }

    /**
     * 批量修改请求。
     *
     * @param caseIds 本页勾选的案件 ID；selectScope=ALL 时可空
     * @param selectScope PAGE / ALL
     * @param placType 目标委外金额类型 A/O/C
     * @param filters ALL 范围下用于重放查询条件
     */
    public record ModifyRequest(
            List<String> caseIds,
            String selectScope,
            String placType,
            QueryRequest filters) {
    }

    /** 批量修改结果。 */
    public record ModifyResult(int updatedCount) {
    }
}
