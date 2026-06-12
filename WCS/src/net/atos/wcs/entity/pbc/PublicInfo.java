package net.atos.wcs.entity.pbc;

import java.util.ArrayList;
import java.util.List;

/**
 * 公共信息明细
 */
public class PublicInfo {
    private List<TaxOwingRec> taxOwingRecList = new ArrayList<TaxOwingRec>();//欠税记录
    private List<JudgmentRec> judgmentRecList;//民事判决记录
    private List<EnforcementRec> enforcementRecList;//强制执行记录
    private List<PenaltyRec> penaltyRecList;//行政处罚记录
    private List<ProvidentFundRec> providentFundRecList;//住房公积金参缴记录
    private List<SecurityRec> securityRecList;//低保救助记录
    private List<ProfessionalRec> professionalRecList;//职业资格记录
    private List<RewardRec> rewardRecList;//行政奖励记录

    public List<TaxOwingRec> getTaxOwingRecList() {
        return taxOwingRecList;
    }

    public void setTaxOwingRecList(List<TaxOwingRec> taxOwingRecList) {
        this.taxOwingRecList = taxOwingRecList;
    }

    public List<JudgmentRec> getJudgmentRecList() {
        return judgmentRecList;
    }

    public void setJudgmentRecList(List<JudgmentRec> judgmentRecList) {
        this.judgmentRecList = judgmentRecList;
    }

    public List<EnforcementRec> getEnforcementRecList() {
        return enforcementRecList;
    }

    public void setEnforcementRecList(List<EnforcementRec> enforcementRecList) {
        this.enforcementRecList = enforcementRecList;
    }

    public List<PenaltyRec> getPenaltyRecList() {
        return penaltyRecList;
    }

    public void setPenaltyRecList(List<PenaltyRec> penaltyRecList) {
        this.penaltyRecList = penaltyRecList;
    }

    public List<ProvidentFundRec> getProvidentFundRecList() {
        return providentFundRecList;
    }

    public void setProvidentFundRecList(List<ProvidentFundRec> providentFundRecList) {
        this.providentFundRecList = providentFundRecList;
    }

    public List<SecurityRec> getSecurityRecList() {
        return securityRecList;
    }

    public void setSecurityRecList(List<SecurityRec> securityRecList) {
        this.securityRecList = securityRecList;
    }

    public List<ProfessionalRec> getProfessionalRecList() {
        return professionalRecList;
    }

    public void setProfessionalRecList(List<ProfessionalRec> professionalRecList) {
        this.professionalRecList = professionalRecList;
    }

    public List<RewardRec> getRewardRecList() {
        return rewardRecList;
    }

    public void setRewardRecList(List<RewardRec> rewardRecList) {
        this.rewardRecList = rewardRecList;
    }
}
