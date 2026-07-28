package com.worldline.wcs.web.casemanager.collectiontasks.dto;

/**
 * 保存催收行动请求。
 */
public class CollectionActionRequest {

    /** 行动代码主键 */
    private String collectionCodeId;
    /** 是否 PTP 行动：Y/N */
    private String ptpFlag;
    /** 承诺金额（PTP=Y 时必填） */
    private String ptpAmount;
    /** 承诺日期时间 yyyy-MM-dd HH:mm:ss（PTP=Y 时必填） */
    private String ptpDate;
    /** 联系人编码 */
    private String linkMan;
    /** 联系方式编码 */
    private String linkMethod;
    /** 约会/提醒时间 yyyy-MM-dd HH:mm:ss */
    private String notifyDate;
    /** 备注 */
    private String memo;
    /** 是否在保存后取下一条（仅语义标记，下一条由前端决定） */
    private Boolean getNext;

    public String getCollectionCodeId() {
        return collectionCodeId;
    }

    public void setCollectionCodeId(String collectionCodeId) {
        this.collectionCodeId = collectionCodeId;
    }

    public String getPtpFlag() {
        return ptpFlag;
    }

    public void setPtpFlag(String ptpFlag) {
        this.ptpFlag = ptpFlag;
    }

    public String getPtpAmount() {
        return ptpAmount;
    }

    public void setPtpAmount(String ptpAmount) {
        this.ptpAmount = ptpAmount;
    }

    public String getPtpDate() {
        return ptpDate;
    }

    public void setPtpDate(String ptpDate) {
        this.ptpDate = ptpDate;
    }

    public String getLinkMan() {
        return linkMan;
    }

    public void setLinkMan(String linkMan) {
        this.linkMan = linkMan;
    }

    public String getLinkMethod() {
        return linkMethod;
    }

    public void setLinkMethod(String linkMethod) {
        this.linkMethod = linkMethod;
    }

    public String getNotifyDate() {
        return notifyDate;
    }

    public void setNotifyDate(String notifyDate) {
        this.notifyDate = notifyDate;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public Boolean getGetNext() {
        return getNext;
    }

    public void setGetNext(Boolean getNext) {
        this.getNext = getNext;
    }
}
