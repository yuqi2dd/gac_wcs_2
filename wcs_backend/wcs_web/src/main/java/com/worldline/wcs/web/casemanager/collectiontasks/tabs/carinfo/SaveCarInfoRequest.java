package com.worldline.wcs.web.casemanager.collectiontasks.tabs.carinfo;

/**
 * 车辆信息保存请求。
 * 请求字段与旧 JSP 表单保持一致，便于直接对照旧页签和迁移日志排查问题。
 */
public record SaveCarInfoRequest(
        String carInfoId,
        String caseId,
        String contractNo,
        String vehicleNo,
        String carColor,
        String isStrawbuyer,
        String isGps,
        String vinNbr,
        String engineNo,
        String assetModelDsc,
        String carYear,
        String isReposs,
        String repossPerson,
        String isSell,
        String beforeRepossStatus,
        String carLocation,
        String carAppearance,
        String carStatus,
        String carStatusInfo,
        String carControlman,
        String carControlmanRel,
        String carControlmanPhone,
        String carControlmanName,
        String carControlmanAddr,
        String drivingDistance) {
}
