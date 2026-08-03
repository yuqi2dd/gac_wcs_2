package com.worldline.wcs.web.outsource.autoassignlogs.dto;

/**
 * 外包自动派案记录查询条件。
 *
 * @param assignDateStart 派案开始日期（yyyy-MM-dd），空则后端按业务日期回落最近一个月
 * @param assignDateEnd   派案结束日期（yyyy-MM-dd），空则后端回落业务日期当天
 * @param isSuccess       是否成功：1 成功 / 0 失败 / 空表示全部
 * @param positionId      岗位 ID（可选，页面未暴露，保留后端过滤能力）
 */
public record OutAutoAssignLogFilterDto(
        String assignDateStart,
        String assignDateEnd,
        String isSuccess,
        String positionId) {
}
