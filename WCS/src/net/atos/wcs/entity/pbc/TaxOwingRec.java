package net.atos.wcs.entity.pbc;

/**
 * 欠税记录
 */
public class TaxOwingRec {
    private String taxAuthority;//主管税务机关
    private String taxAmt;//欠税总额
    private String taxDate;//欠税统计日期

    public String getTaxAuthority() {
        return taxAuthority;
    }

    public void setTaxAuthority(String taxAuthority) {
        this.taxAuthority = taxAuthority;
    }

    public String getTaxAmt() {
        return taxAmt;
    }

    public void setTaxAmt(String taxAmt) {
        this.taxAmt = taxAmt;
    }

    public String getTaxDate() {
        return taxDate;
    }

    public void setTaxDate(String taxDate) {
        this.taxDate = taxDate;
    }
}
