package com.worldline.wcs.web.tabpage.inforepair;

import java.util.List;

/**
 * 信息修复页签完整数据。
 */
public record InfoRepairTabDto(
        boolean smeMode,
        LoanInfoDto loanInfo,
        VehicleInfoDto vehicleInfo,
        String carRemark,
        List<PhoneRowDto> phones,
        List<AddressRowDto> addresses,
        List<OutsocRowDto> outsocs,
        List<AdminAreaRowDto> adminAreas,
        List<SecurityRowDto> securityList,
        String repairStatus) {

    public record LoanInfoDto(
            String businessPartnerName,
            String contractNo,
            String nidNbr,
            String proposalNbr,
            String cityName) {
    }

    public record VehicleInfoDto(
            String vehicleRegNbr,
            String carColour,
            String vinNbr,
            String engineNbr,
            String assetModelDsc) {
    }

    public record PhoneRowDto(
            String id,
            String role,
            String businessName,
            String phoneType,
            String phoneNbr,
            String source,
            String isValid,
            String remark,
            String updateUser,
            String updateTime) {
    }

    public record AddressRowDto(
            String id,
            String role,
            String businessName,
            String addressType,
            String addressDetail,
            String source,
            String isValid,
            String remark,
            String updateUser,
            String updateTime) {
    }

    public record OutsocRowDto(
            String id,
            String outsocName,
            String isValid,
            String remark,
            String updateUser,
            String updateTime) {
    }

    public record AdminAreaRowDto(
            String stateName,
            String cityName,
            String townArea,
            String villageStreet,
            String data) {
    }

    public record SecurityRowDto(
            String dataType,
            String stateName,
            String cityName,
            String data) {
    }

    public record RegionOptionDto(String code, String name) {
    }

    public record FeedbackDetailDto(
            String feedbackId,
            String feedbackType,
            String caseId,
            String isValid,
            String remark,
            List<FeedbackHistoryRowDto> history) {
    }

    public record FeedbackHistoryRowDto(
            String isValid,
            String remark,
            String updateUser,
            String updateTime) {
    }
}
