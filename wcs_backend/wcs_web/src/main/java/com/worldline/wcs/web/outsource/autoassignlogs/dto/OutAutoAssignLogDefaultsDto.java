package com.worldline.wcs.web.outsource.autoassignlogs.dto;

/**
 * 页面初始化默认查询条件。
 *
 * @param assignDateStart 默认派案开始日期（业务日期往前一个月）
 * @param assignDateEnd   默认派案结束日期（业务日期）
 */
public record OutAutoAssignLogDefaultsDto(String assignDateStart, String assignDateEnd) {
}
