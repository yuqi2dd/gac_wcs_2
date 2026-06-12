package net.atos.wcs.entity.pbc;

/**
 * 住房公积金参缴记录
 */
public class ProvidentFundRec {
    private String paymentCompany;//缴费单位
    private String paymentPlace;//参缴地
    private String paymentDate;//参缴日期
    private String beginPayMonth;//初缴月份
    private String payToMonth;//缴至月份
    private String paymentStatus;//缴费状态
    private String paymentAmt;//月缴存额
    private String personPercent;//个人缴存比例(%)
    private String companyPercent;//单位缴存比例(%)
    private String updateDate;//信息更新日期

    public String getPaymentCompany() {
        return paymentCompany;
    }

    public void setPaymentCompany(String paymentCompany) {
        this.paymentCompany = paymentCompany;
    }

    public String getPaymentPlace() {
        return paymentPlace;
    }

    public void setPaymentPlace(String paymentPlace) {
        this.paymentPlace = paymentPlace;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getBeginPayMonth() {
        return beginPayMonth;
    }

    public void setBeginPayMonth(String beginPayMonth) {
        this.beginPayMonth = beginPayMonth;
    }

    public String getPayToMonth() {
        return payToMonth;
    }

    public void setPayToMonth(String payToMonth) {
        this.payToMonth = payToMonth;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentAmt() {
        return paymentAmt;
    }

    public void setPaymentAmt(String paymentAmt) {
        this.paymentAmt = paymentAmt;
    }

    public String getPersonPercent() {
        return personPercent;
    }

    public void setPersonPercent(String personPercent) {
        this.personPercent = personPercent;
    }

    public String getCompanyPercent() {
        return companyPercent;
    }

    public void setCompanyPercent(String companyPercent) {
        this.companyPercent = companyPercent;
    }

    public String getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(String updateDate) {
        this.updateDate = updateDate;
    }
}
