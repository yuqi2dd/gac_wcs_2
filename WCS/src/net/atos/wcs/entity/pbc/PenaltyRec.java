package net.atos.wcs.entity.pbc;

/**
 * 行政处罚记录
 */
public class PenaltyRec {
    private String org;//处罚机构
    private String penaltyContent;//处罚内容
    private String penaltyAmt;//处罚金额
    private String effectiveDate;//生效日期
    private String expirationDate;//截止日期
    private String reconsiderationResult;//行政复议结果

    public String getOrg() {
        return org;
    }

    public void setOrg(String org) {
        this.org = org;
    }

    public String getPenaltyContent() {
        return penaltyContent;
    }

    public void setPenaltyContent(String penaltyContent) {
        this.penaltyContent = penaltyContent;
    }

    public String getPenaltyAmt() {
        return penaltyAmt;
    }

    public void setPenaltyAmt(String penaltyAmt) {
        this.penaltyAmt = penaltyAmt;
    }

    public String getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(String effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }

    public String getReconsiderationResult() {
        return reconsiderationResult;
    }

    public void setReconsiderationResult(String reconsiderationResult) {
        this.reconsiderationResult = reconsiderationResult;
    }
}
