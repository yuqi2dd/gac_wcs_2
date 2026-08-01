package com.worldline.wcs.web.casemanager.stageTransfer.dto;

/**
 * 任务详情提交转阶段申请请求。
 * 对齐旧 StageTransfer.StageTransfer（expectedTo / approver / comment）。
 */
public class StageTransferRequest {

    /** 目标阶段码：FIELD_COLL / OUTSR_COLL / LITIG_COLL / PRE-WRTOFF / INF_REPAIR */
    private String expectedTo;

    private String approver;

    private String comment;

    public String getExpectedTo() {
        return expectedTo;
    }

    public void setExpectedTo(String expectedTo) {
        this.expectedTo = expectedTo;
    }

    public String getApprover() {
        return approver;
    }

    public void setApprover(String approver) {
        this.approver = approver;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
