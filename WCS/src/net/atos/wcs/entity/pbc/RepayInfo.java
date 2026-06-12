package net.atos.wcs.entity.pbc;

/**
 * 还款责任信息
 */
public class RepayInfo {
    private String org;//管理机构
    private String busType;//业务种类
    private String issuanceDate;//开立日期
    private String dueDate;//到期日期
    private String dutyType;//责任人类型
    private String dutyAmt;//还款责任金额
    private String currency;//币种
    private String guarContractCode;//保证合同编号
    private String updateDate;//截至
    private String balance;//余额
    private String fiveClass;//五级分类
    private String repaymentStatus;//还款状态
    private String dueMonthNum;//逾期月数

    public String getOrg() {
        return org;
    }

    public void setOrg(String org) {
        this.org = org;
    }

    public String getBusType() {
        return busType;
    }

    public void setBusType(String busType) {
        this.busType = busType;
    }

    public String getIssuanceDate() {
        return issuanceDate;
    }

    public void setIssuanceDate(String issuanceDate) {
        this.issuanceDate = issuanceDate;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getDutyType() {
        return dutyType;
    }

    public void setDutyType(String dutyType) {
        this.dutyType = dutyType;
    }

    public String getDutyAmt() {
        return dutyAmt;
    }

    public void setDutyAmt(String dutyAmt) {
        this.dutyAmt = dutyAmt;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getGuarContractCode() {
        return guarContractCode;
    }

    public void setGuarContractCode(String guarContractCode) {
        this.guarContractCode = guarContractCode;
    }

    public String getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(String updateDate) {
        this.updateDate = updateDate;
    }

    public String getBalance() {
        return balance;
    }

    public void setBalance(String balance) {
        this.balance = balance;
    }

    public String getFiveClass() {
        return fiveClass;
    }

    public void setFiveClass(String fiveClass) {
        this.fiveClass = fiveClass;
    }

    public String getRepaymentStatus() {
        return repaymentStatus;
    }

    public void setRepaymentStatus(String repaymentStatus) {
        this.repaymentStatus = repaymentStatus;
    }

    public String getDueMonthNum() {
        return dueMonthNum;
    }

    public void setDueMonthNum(String dueMonthNum) {
        this.dueMonthNum = dueMonthNum;
    }
}
