package com.worldline.wcs.web.casemanager.collectiontasks.tabs.carinfo;

import java.util.List;

/**
 * 车辆信息页签返回模型。
 * 这里同时返回顶部历史列表、当前编辑表单和固定下拉选项，避免前端再拼装旧 JSP 的默认值逻辑。
 */
public record CarInfoTabDto(
        List<CarInfoRow> rows,
        CarInfoForm form,
        boolean editable,
        Options options) {

    /**
     * 顶部历史记录列表行。
     * 该结构保留旧页签点击“查看”时需要的完整字段，前端可直接回填表单。
     */
    public record CarInfoRow(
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
            String drivingDistance,
            String createTime) {
    }

    /**
     * 当前表单值。
     * 前端首次进入页签时使用该对象作为默认展示内容，后续点击历史记录则用行数据覆盖。
     */
    public record CarInfoForm(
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

    public record Option(
            String value,
            String label) {
    }

    /**
     * 固定选项集合。
     * 旧页签的下拉值全部写死在 JSP 中，这里按相同编码固化为接口输出，避免前端二次维护一份魔法值。
     */
    public record Options(
            List<Option> yesNoOptions,
            List<Option> beforeRepossStatusOptions,
            List<Option> carAppearanceOptions,
            List<Option> carStatusOptions,
            List<Option> carControlmanOptions,
            List<Option> carControlmanRelOptions) {
    }
}
