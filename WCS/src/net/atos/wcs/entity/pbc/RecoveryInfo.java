package net.atos.wcs.entity.pbc;

/**
 * 被追偿信息
 */
public class RecoveryInfo {
    private String org;//管理机构
    private String busType;//业务种类
    private String loanAmt;//债权金额
    private String repaymentStatus;//债权转移时的划款状态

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

    public String getLoanAmt() {
        return loanAmt;
    }

    public void setLoanAmt(String loanAmt) {
        this.loanAmt = loanAmt;
    }

    public String getRepaymentStatus() {
        return repaymentStatus;
    }

    public void setRepaymentStatus(String repaymentStatus) {
        this.repaymentStatus = repaymentStatus;
    }
}
