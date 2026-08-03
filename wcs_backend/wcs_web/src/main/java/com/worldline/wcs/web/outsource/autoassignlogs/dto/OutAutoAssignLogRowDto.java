package com.worldline.wcs.web.outsource.autoassignlogs.dto;

import java.math.BigDecimal;

/**
 * 外包自动派案记录列表行。
 * 枚举类字段返回原始码值，由前端或导出层做展示映射。
 */
public record OutAutoAssignLogRowDto(
        String id,
        String assignDate,
        String contractNo,
        Integer overdueDd,
        String proposalNbr,
        String stateNme,
        String placType,
        BigDecimal placAmount,
        String positionId,
        String agentName,
        String hand,
        Integer hitLevel,
        String remark,
        String isSuccess,
        String failReason,
        String dueDate,
        String assignPerson) {
}
