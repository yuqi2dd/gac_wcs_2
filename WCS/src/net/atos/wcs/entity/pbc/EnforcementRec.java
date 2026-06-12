package net.atos.wcs.entity.pbc;

/**
 * 强制执行记录
 */
public class EnforcementRec {
    private String executionCourt;//执行法院
    private String executionCause;//执行案由
    private String initiateDate;//立案日期
    private String settlementDate;//结案日期
    private String caseStatus;//案件状态
    private String applyExecution;//申请执行标的
    private String executionWorth;//申请执行标的价值
    private String executionSubject;//已执行标的
    private String executionSubjectAmt;//已执行标的金额
    private String settlementType;//结案方式

    public String getExecutionCourt() {
        return executionCourt;
    }

    public void setExecutionCourt(String executionCourt) {
        this.executionCourt = executionCourt;
    }

    public String getExecutionCause() {
        return executionCause;
    }

    public void setExecutionCause(String executionCause) {
        this.executionCause = executionCause;
    }

    public String getInitiateDate() {
        return initiateDate;
    }

    public void setInitiateDate(String initiateDate) {
        this.initiateDate = initiateDate;
    }

    public String getSettlementDate() {
        return settlementDate;
    }

    public void setSettlementDate(String settlementDate) {
        this.settlementDate = settlementDate;
    }

    public String getCaseStatus() {
        return caseStatus;
    }

    public void setCaseStatus(String caseStatus) {
        this.caseStatus = caseStatus;
    }

    public String getApplyExecution() {
        return applyExecution;
    }

    public void setApplyExecution(String applyExecution) {
        this.applyExecution = applyExecution;
    }

    public String getExecutionWorth() {
        return executionWorth;
    }

    public void setExecutionWorth(String executionWorth) {
        this.executionWorth = executionWorth;
    }

    public String getExecutionSubject() {
        return executionSubject;
    }

    public void setExecutionSubject(String executionSubject) {
        this.executionSubject = executionSubject;
    }

    public String getExecutionSubjectAmt() {
        return executionSubjectAmt;
    }

    public void setExecutionSubjectAmt(String executionSubjectAmt) {
        this.executionSubjectAmt = executionSubjectAmt;
    }

    public String getSettlementType() {
        return settlementType;
    }

    public void setSettlementType(String settlementType) {
        this.settlementType = settlementType;
    }
}
