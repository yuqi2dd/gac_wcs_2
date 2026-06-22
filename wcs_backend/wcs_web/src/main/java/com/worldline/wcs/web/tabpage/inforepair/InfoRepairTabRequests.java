package com.worldline.wcs.web.tabpage.inforepair;

/**
 * 信息修复页签写操作请求体。
 */
public final class InfoRepairTabRequests {

    private InfoRepairTabRequests() {
    }

    public record CarRemarkRequest(String caseId, String contractNo, String carRemark) {
    }

    public record PhoneSaveRequest(
            String caseId,
            String contractNo,
            String role,
            String businessName,
            String phoneType,
            String phoneNbr,
            String source,
            String isValid,
            String remark) {
    }

    public record AddressSaveRequest(
            String caseId,
            String contractNo,
            String role,
            String businessName,
            String addressType,
            String addressDetail,
            String source,
            String isValid,
            String remark) {
    }

    public record OutsocSaveRequest(
            String caseId,
            String contractNo,
            String outsocName,
            String isValid,
            String remark) {
    }

    public record FeedbackSaveRequest(
            String caseId,
            String feedbackId,
            String feedbackType,
            String isValid,
            String remark) {
    }

    public record StatusSaveRequest(String caseId, String contractNo, String status) {
    }
}
