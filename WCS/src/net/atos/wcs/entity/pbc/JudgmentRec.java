package net.atos.wcs.entity.pbc;

/**
 * 民事判决记录
 */
public class JudgmentRec {
    private String initiateCourt;//立案法院
    private String cause;//案由
    private String initiateDate;//立案日期
    private String settlementType;//结案方式
    private String mediationResult;//判决/调解结果
    private String effectiveDate;//判决/调解生效日期
    private String actionObject;//诉讼标的
    private String objectAmt;//诉讼标的金额

    public String getInitiateCourt() {
        return initiateCourt;
    }

    public void setInitiateCourt(String initiateCourt) {
        this.initiateCourt = initiateCourt;
    }

    public String getCause() {
        return cause;
    }

    public void setCause(String cause) {
        this.cause = cause;
    }

    public String getInitiateDate() {
        return initiateDate;
    }

    public void setInitiateDate(String initiateDate) {
        this.initiateDate = initiateDate;
    }

    public String getSettlementType() {
        return settlementType;
    }

    public void setSettlementType(String settlementType) {
        this.settlementType = settlementType;
    }

    public String getMediationResult() {
        return mediationResult;
    }

    public void setMediationResult(String mediationResult) {
        this.mediationResult = mediationResult;
    }

    public String getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(String effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public String getActionObject() {
        return actionObject;
    }

    public void setActionObject(String actionObject) {
        this.actionObject = actionObject;
    }

    public String getObjectAmt() {
        return objectAmt;
    }

    public void setObjectAmt(String objectAmt) {
        this.objectAmt = objectAmt;
    }
}
