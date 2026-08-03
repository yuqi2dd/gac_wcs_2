package com.worldline.wcs.web.outsource.assignbatch;

import java.math.BigDecimal;
import java.util.List;

/**
 * 批量外包派案接口契约。
 */
public final class AssignBatchDtos {

    private AssignBatchDtos() {
    }

    /** 下拉选项。 */
    public record OptionItem(String value, String label) {
    }

    /** 城市选项（含所属省份，供前端联动）。 */
    public record CityOption(String stateCode, String value, String label) {
    }

    /**
     * 区域汇总页初始化：可派区域列表与当前预派案数量。
     */
    public record RegionQueryResponse(
            List<RegionRow> regions,
            int preAssignedCount) {
    }

    /** 区域汇总行。 */
    public record RegionRow(
            String regionCode,
            long count,
            BigDecimal amount) {
    }

    /**
     * 预派案请求：勾选区域 + 统一退案日期。
     */
    public record PreAssignRequest(
            String regionCode,
            String dueDate) {
    }

    /**
     * 预派案结果：错误清单 + 跳转结果页所需摘要。
     */
    public record PreAssignResponse(
            List<AssignErrorItem> errors,
            int preAssignedCount) {
    }

    /** 预派案失败项。 */
    public record AssignErrorItem(String errorCode, String errorData) {
    }

    /**
     * 结果页筛选条件（与旧 getConditionClause 对齐）。
     */
    public record ResultQueryRequest(
            Integer page,
            Integer size,
            String regionCde,
            String state,
            String city,
            String lastHand,
            String placType,
            String overdueDD1,
            String overdueDD2,
            String placAmount1,
            String placAmount2,
            String fraudCode,
            String writeOffFlag,
            String vpsFlag,
            String absFlag,
            String repossStatus,
            String mortageFlag,
            String riskLevel) {
    }

    /** 结果页初始化选项。 */
    public record ResultOptionsResponse(
            List<OptionItem> regions,
            List<OptionItem> states,
            List<CityOption> cities,
            List<OptionItem> placTypes,
            List<OptionItem> positions) {
    }

    /** 预派案结果分页。 */
    public record ResultQueryResponse(
            List<ResultRow> list,
            long total,
            int page,
            int size) {
    }

    /**
     * 预派案结果行。
     *
     * @param absFlag ABS 标识；Y 时前端高亮并进入 ABS 列表
     */
    public record ResultRow(
            String caseId,
            String contractNo,
            String stateName,
            String customerName,
            String taskCategoryId,
            String taskCategoryName,
            Integer overdueDD,
            String placType,
            String placTypeName,
            BigDecimal placAmount,
            String positionId,
            String positionName,
            String absFlag,
            String dueDate,
            String hand) {
    }

    /** 单笔改岗位。 */
    public record UpdatePositionRequest(String caseId, String positionId) {
    }

    /** 批量改岗位。 */
    public record UpdatePositionBatchRequest(
            List<String> caseIds,
            String positionId) {
    }

    /**
     * 批量改岗位响应：跳过与上次同公司重复的合同号。
     */
    public record UpdatePositionBatchResponse(
            List<String> repeatedContractNos,
            List<String> updatedCaseIds) {
    }

    /** 单笔改退案日期。 */
    public record UpdateDueDateRequest(String caseId, String dueDate) {
    }

    /** 批量改退案日期。 */
    public record UpdateDueDateBatchRequest(
            List<String> caseIds,
            String dueDate) {
    }

    /** 单笔改外包类型；成功时返回重算后的外包金额。 */
    public record UpdatePlacTypeRequest(String caseId, String placType) {
    }

    public record UpdatePlacTypeResponse(boolean success, BigDecimal placAmount, String message) {
    }

    /** 批量改外包类型。 */
    public record UpdatePlacTypeBatchRequest(
            List<String> caseIds,
            String placType) {
    }

    /**
     * 派案前合同有效期检查。
     *
     * @param type ALL=全部预派案，PART=勾选 caseIds
     */
    public record CheckAssignRequest(String type, List<String> caseIds) {
    }

    public record CheckAssignResponse(boolean ok, String message) {
    }

    /**
     * 确认派案。
     *
     * @param type ALL / PART
     */
    public record AssignRequest(String type, List<String> caseIds) {
    }

    /** 派案结果页数据（含下载用 caseIds）。 */
    public record AssignResponse(
            List<AssignResultRow> list,
            List<String> caseIds) {
    }

    public record AssignResultRow(
            String caseId,
            String contractNo,
            String stateName,
            String customerName,
            String taskCategoryName,
            String placTypeName,
            BigDecimal placAmount,
            String positionName,
            boolean success) {
    }

    /** 取消预派案。 */
    public record CancelAssignRequest(List<String> caseIds) {
    }

    /** 下载派案结果：传入 Assign 返回的 caseIds。 */
    public record DownloadRequest(List<String> caseIds) {
    }
}
