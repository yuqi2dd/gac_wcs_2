package net.atos.wcs.entity.pbc;


import java.util.ArrayList;
import java.util.List;

/**
 * 信贷摘要信息明细
 */
public class CreditInfo {
    private List<RecoveryInfo> disposalAssets = new ArrayList<RecoveryInfo>();//账户1
    private List<RecoveryInfo> compensatoryDebts = new ArrayList<RecoveryInfo>();//账户2
    private List<RepayInfo> perLoansRepays = new ArrayList<RepayInfo>();//有相关还款责任的个人贷款
    private List<RepayInfo> corLoansRepays = new ArrayList<RepayInfo>();//有相关还款责任的企业借款

    public List<RecoveryInfo> getDisposalAssets() {
        return disposalAssets;
    }

    public void setDisposalAssets(List<RecoveryInfo> disposalAssets) {
        this.disposalAssets = disposalAssets;
    }

    public List<RecoveryInfo> getCompensatoryDebts() {
        return compensatoryDebts;
    }

    public void setCompensatoryDebts(List<RecoveryInfo> compensatoryDebts) {
        this.compensatoryDebts = compensatoryDebts;
    }

    public List<RepayInfo> getPerLoansRepays() {
        return perLoansRepays;
    }

    public void setPerLoansRepays(List<RepayInfo> perLoansRepays) {
        this.perLoansRepays = perLoansRepays;
    }

    public List<RepayInfo> getCorLoansRepays() {
        return corLoansRepays;
    }

    public void setCorLoansRepays(List<RepayInfo> corLoansRepays) {
        this.corLoansRepays = corLoansRepays;
    }
}
