package com.worldline.wcs.web.casemanager.straw.dto;

/**
 * 任务详情「代购信息」弹窗初始化数据。
 */
public record StrawOptionsResponse(
        String taskId,
        String caseId,
        String contractNo,
        String hasStrawbuyer,
        String strawbuyerName,
        String strawbuyerIdNumber,
        String strawbuyerContactPhone,
        String strawbuyerResidentialAddress,
        String strawbuyerWorkAddress,
        String strawbuyerUnitAddress) {}
