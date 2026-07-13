package com.worldline.wcs.web.desensitization.auth.dto;

import java.util.List;

/**
 * 脱敏授权接口的请求和响应契约，供案件查询、任务处理等页面复用。
 */
public final class DesensitizationAuthDtos {

    private DesensitizationAuthDtos() {
    }

    /**
     * 白名单校验结果，result 保留 Y/N 便于页面做轻量判断。
     */
    public record WhiteListResponse(boolean whiteList, String result) {
    }

    /**
     * 脱敏开关结果，result 保留 Y/N 便于页面做轻量判断。
     */
    public record EnabledResponse(boolean open, String result) {
    }

    /**
     * 审批状态结果，status 是结构化状态，result 是页面可直接消费的状态字符串。
     */
    public record ApprovalStatusResponse(String status, String result, Long remainingSeconds) {
    }

    /**
     * 单合同申请请求。userId 为空时使用当前登录用户，contractNo 为待查看脱敏信息的合同号。
     */
    public record ApplyRequest(String userId, String contractNo) {
    }

    /**
     * 单合同申请结果。success=false 表示业务上未提交成功，但 HTTP 仍按正常响应返回。
     */
    public record ApplyResponse(boolean success, String result, String message) {
    }

    /**
     * 开始查看请求。userId 为空时使用当前登录用户，contractNo 为已审批合同号。
     */
    public record StartViewingRequest(String userId, String contractNo) {
    }

    /**
     * 开始查看结果。成功后后端会写入本次查看的有效起止时间。
     */
    public record StartViewingResponse(boolean success, String result) {
    }

    /**
     * 批量申请请求，contractNos 会在服务层去空、去重后逐条提交。
     */
    public record BatchApplyRequest(List<String> contractNos) {
    }

    /**
     * 批量申请结果，失败项保留合同号和失败原因，便于页面直接展示。
     */
    public record BatchApplyResponse(int successCount, int failCount, List<String> failMessages) {
    }
}
