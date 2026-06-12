package net.atos.wcs.entity.pbc;

/**
 * 信息概要
 */
public class InfoSumm {
    /**
     * 数字解读
     */
    private String score;//数字解读
    private String position;//相对位置
    private String factor;//说明

    /**
     * 交易信息提示
     */
    private String houseLoanBits;//个人住房贷款-账户数
    private String hlFirstMonth;//个人住房贷款-首笔业务发放月份
    private String commercialHouseLoanBits;//个人商用房贷款-账户数
    private String chlFirstMonth;//个人商用房贷款-首笔业务发放月份
    private String otherLoanBits;//其他类型贷款-账户数
    private String olFirstMonth;//其他类型贷款-首笔业务发放月份
    private String creditAccNum;//贷记卡-账户数
    private String caFirstMonth;//贷记卡-首笔业务发放月份
    private String debitAccNum;//准贷记卡-账户数
    private String daFirstMonth;//准贷记卡-首笔业务发放月份
    private String otherCategoryLoanBits;//其他-账户数
    private String oclFirstMonth;//其他-首笔业务发放月份
    private String sumOfAbove;//合计-账户数
    private String minimumOfAbove;//合计-首笔业务发放月份


    /**
     * 信贷交易违约信息摘要
     */
    //被追偿信息汇总
    private String assetAccNum;//资产处置业务-账户数
    private String assetBal;//资产处置业务-余额
    private String advancesAccNum;//垫款业务-账户数
    private String advancesBal;//垫款业务-余额
    //呆账信息汇总
    private String badDebtsBits;//账户数
    private String badDebtsBal;//余额
    //逾期（透支）信息汇总
    private String noCyclicODAccNum;//非循环贷账户-账户数
    private String noCyclicODMonthNum;//非循环贷账户-月份数
    private String noCyclicODMaxAmt;//非循环贷账户-单月最高逾期/ 透支总额
    private String noCyclicODMaxNum;//非循环贷账户-最长逾期/ 透支月数
    private String cyclicODAccNum;//循环额度下分账户-账户数
    private String cyclicODMonthNum;//循环额度下分账户-月份数
    private String cyclicODMaxAmt;//循环额度下分账户-单月最高逾期/ 透支总额
    private String cyclicODMaxNum;//循环额度下分账户-最长逾期/ 透支月数
    private String cyclicQuotaODAccNum;//循环贷账户-账户数
    private String cyclicQuotaODMonthNum;//循环贷账户-月份数
    private String cyclicQuotaODMaxAmt;//循环贷账户-单月最高逾期/ 透支总额
    private String cyclicQuotaODMaxNum;//循环贷账户-最长逾期/ 透支月数
    private String creditODAccNum;//贷记卡账户-账户数
    private String creditODMonthNum;//贷记卡账户-月份数
    private String creditODMaxAmt;//贷记卡账户-单月最高逾期/ 透支总额
    private String creditODMaxNum;//贷记卡账户-最长逾期/ 透支月数
    private String debitODAccNum;//准贷记卡账户-账户数
    private String debitODMonthNum;//准贷记卡账户-月份数
    private String debitODMaxAmt;//准贷记卡账户-单月最高逾期/ 透支总额
    private String debitODMaxNum;//准贷记卡账户-最长逾期/ 透支月数

    /**
     * 信贷交易授信及负债信息概要
     */
    //非循环贷账户信息汇总
    private String normalNoCyclicOrgNum;//管理机构数
    private String normalNoCyclicAccNum;//账户数
    private String normalNoCyclicMaxAmt;//授信总额
    private String normalNoCyclicBal;//余额
    private String normalNoCyclicAvgAmt;//最近6个月平均应还款

    //循环额度下分账户信息汇总
    private String normalCyclicQuotaOrgNum;//管理机构数
    private String normalCyclicQuotaAccNum;//账户数
    private String normalCyclicQuotaMaxAmt;//授信总额
    private String normalCyclicQuotaBal;//余额
    private String normalCyclicQuotaAvgAmt;//最近6个月平均应还款

    //循环贷账户信息汇总
    private String normalCyclicOrgNum;//管理机构数
    private String normalCyclicAccNum;//账户数
    private String normalCyclicMaxAmt;//授信总额
    private String normalCyclicBal;//余额
    private String normalCyclicAvgAmt;//最近6个月平均应还款

    //贷记卡账户信息汇总
    private String normalCreditOrgNum;//管理机构数
    private String normalCreditAccNum;//账户数
    private String normalCreditMaxAmt;//授信总额
    private String normalCreditBal;//余额
    private String normalCreditAvgAmt;//最近6个月平均应还款

    //准贷记卡账户信息汇总
    private String normalDebitOrgNum;//管理机构数
    private String normalDebitAccNum;//账户数
    private String normalDebitMaxAmt;//授信总额
    private String normalDebitBal;//余额
    private String normalDebitAvgAmt;//最近6个月平均应还款

    //相关还款责任信息汇总-为个人
    private String srdPersonalAccNum;//账户数
    private String srdPersonalAmt;//担保金额
    private String srdPersonalBal;//余额
    private String otherPersonalAccNum;//账户数
    private String otherPersonalAmt;//还款责任金额
    private String otherPersonalBal;//余额

    //相关还款责任信息汇总-为企业
    private String srdEnterpriseAccNum;//账户数
    private String srdEnterpriseAmt;//担保金额
    private String srdEnterpriseBal;//余额
    private String otherEnterpriseAccNum;//账户数
    private String otherEnterpriseAmt;//还款责任金额
    private String otherEnterpriseBal;//余额


    /**
     * 公共信息概要
     */
    private String taxInfoNum;//欠税信息-记录数
    private String taxInfoAmt;//欠税信息-涉及金额
    private String judgInfoNum;//民事判决信息-记录数
    private String judgInfoAmt;//民事判决信息-涉及金额
    private String enforcementInfoNum;//强制执行信息-记录数
    private String enforcementInfoAmt;//强制执行信息-涉及金额
    private String penaltyInfoNum;//行政处罚信息-记录数
    private String penaltyInfoAmt;//行政处罚信息-涉及金额


    /**
     * 查询记录概要
     */
    private String lastQueryDate;//上一次查询时间
    private String lastOrgCode;//上一次查询机构
    private String lastReason;//上一次查询原因

    public String getScore() {
        return score;
    }

    public void setScore(String score) {
        this.score = score;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getFactor() {
        return factor;
    }

    public void setFactor(String factor) {
        this.factor = factor;
    }

    public String getHouseLoanBits() {
        return houseLoanBits;
    }

    public void setHouseLoanBits(String houseLoanBits) {
        this.houseLoanBits = houseLoanBits;
    }

    public String getHlFirstMonth() {
        return hlFirstMonth;
    }

    public void setHlFirstMonth(String hlFirstMonth) {
        this.hlFirstMonth = hlFirstMonth;
    }

    public String getCommercialHouseLoanBits() {
        return commercialHouseLoanBits;
    }

    public void setCommercialHouseLoanBits(String commercialHouseLoanBits) {
        this.commercialHouseLoanBits = commercialHouseLoanBits;
    }

    public String getChlFirstMonth() {
        return chlFirstMonth;
    }

    public void setChlFirstMonth(String chlFirstMonth) {
        this.chlFirstMonth = chlFirstMonth;
    }

    public String getOtherLoanBits() {
        return otherLoanBits;
    }

    public void setOtherLoanBits(String otherLoanBits) {
        this.otherLoanBits = otherLoanBits;
    }

    public String getOlFirstMonth() {
        return olFirstMonth;
    }

    public void setOlFirstMonth(String olFirstMonth) {
        this.olFirstMonth = olFirstMonth;
    }

    public String getCreditAccNum() {
        return creditAccNum;
    }

    public void setCreditAccNum(String creditAccNum) {
        this.creditAccNum = creditAccNum;
    }

    public String getCaFirstMonth() {
        return caFirstMonth;
    }

    public void setCaFirstMonth(String caFirstMonth) {
        this.caFirstMonth = caFirstMonth;
    }

    public String getDebitAccNum() {
        return debitAccNum;
    }

    public void setDebitAccNum(String debitAccNum) {
        this.debitAccNum = debitAccNum;
    }

    public String getDaFirstMonth() {
        return daFirstMonth;
    }

    public void setDaFirstMonth(String daFirstMonth) {
        this.daFirstMonth = daFirstMonth;
    }

    public String getOtherCategoryLoanBits() {
        return otherCategoryLoanBits;
    }

    public void setOtherCategoryLoanBits(String otherCategoryLoanBits) {
        this.otherCategoryLoanBits = otherCategoryLoanBits;
    }

    public String getOclFirstMonth() {
        return oclFirstMonth;
    }

    public void setOclFirstMonth(String oclFirstMonth) {
        this.oclFirstMonth = oclFirstMonth;
    }

    public String getSumOfAbove() {
        return sumOfAbove;
    }

    public void setSumOfAbove(String sumOfAbove) {
        this.sumOfAbove = sumOfAbove;
    }

    public String getMinimumOfAbove() {
        return minimumOfAbove;
    }

    public void setMinimumOfAbove(String minimumOfAbove) {
        this.minimumOfAbove = minimumOfAbove;
    }

    public String getAssetAccNum() {
        return assetAccNum;
    }

    public void setAssetAccNum(String assetAccNum) {
        this.assetAccNum = assetAccNum;
    }

    public String getAssetBal() {
        return assetBal;
    }

    public void setAssetBal(String assetBal) {
        this.assetBal = assetBal;
    }

    public String getAdvancesAccNum() {
        return advancesAccNum;
    }

    public void setAdvancesAccNum(String advancesAccNum) {
        this.advancesAccNum = advancesAccNum;
    }

    public String getAdvancesBal() {
        return advancesBal;
    }

    public void setAdvancesBal(String advancesBal) {
        this.advancesBal = advancesBal;
    }

    public String getBadDebtsBits() {
        return badDebtsBits;
    }

    public void setBadDebtsBits(String badDebtsBits) {
        this.badDebtsBits = badDebtsBits;
    }

    public String getBadDebtsBal() {
        return badDebtsBal;
    }

    public void setBadDebtsBal(String badDebtsBal) {
        this.badDebtsBal = badDebtsBal;
    }

    public String getNoCyclicODAccNum() {
        return noCyclicODAccNum;
    }

    public void setNoCyclicODAccNum(String noCyclicODAccNum) {
        this.noCyclicODAccNum = noCyclicODAccNum;
    }

    public String getNoCyclicODMonthNum() {
        return noCyclicODMonthNum;
    }

    public void setNoCyclicODMonthNum(String noCyclicODMonthNum) {
        this.noCyclicODMonthNum = noCyclicODMonthNum;
    }

    public String getNoCyclicODMaxAmt() {
        return noCyclicODMaxAmt;
    }

    public void setNoCyclicODMaxAmt(String noCyclicODMaxAmt) {
        this.noCyclicODMaxAmt = noCyclicODMaxAmt;
    }

    public String getNoCyclicODMaxNum() {
        return noCyclicODMaxNum;
    }

    public void setNoCyclicODMaxNum(String noCyclicODMaxNum) {
        this.noCyclicODMaxNum = noCyclicODMaxNum;
    }

    public String getCyclicODAccNum() {
        return cyclicODAccNum;
    }

    public void setCyclicODAccNum(String cyclicODAccNum) {
        this.cyclicODAccNum = cyclicODAccNum;
    }

    public String getCyclicODMonthNum() {
        return cyclicODMonthNum;
    }

    public void setCyclicODMonthNum(String cyclicODMonthNum) {
        this.cyclicODMonthNum = cyclicODMonthNum;
    }

    public String getCyclicODMaxAmt() {
        return cyclicODMaxAmt;
    }

    public void setCyclicODMaxAmt(String cyclicODMaxAmt) {
        this.cyclicODMaxAmt = cyclicODMaxAmt;
    }

    public String getCyclicODMaxNum() {
        return cyclicODMaxNum;
    }

    public void setCyclicODMaxNum(String cyclicODMaxNum) {
        this.cyclicODMaxNum = cyclicODMaxNum;
    }

    public String getCyclicQuotaODAccNum() {
        return cyclicQuotaODAccNum;
    }

    public void setCyclicQuotaODAccNum(String cyclicQuotaODAccNum) {
        this.cyclicQuotaODAccNum = cyclicQuotaODAccNum;
    }

    public String getCyclicQuotaODMonthNum() {
        return cyclicQuotaODMonthNum;
    }

    public void setCyclicQuotaODMonthNum(String cyclicQuotaODMonthNum) {
        this.cyclicQuotaODMonthNum = cyclicQuotaODMonthNum;
    }

    public String getCyclicQuotaODMaxAmt() {
        return cyclicQuotaODMaxAmt;
    }

    public void setCyclicQuotaODMaxAmt(String cyclicQuotaODMaxAmt) {
        this.cyclicQuotaODMaxAmt = cyclicQuotaODMaxAmt;
    }

    public String getCyclicQuotaODMaxNum() {
        return cyclicQuotaODMaxNum;
    }

    public void setCyclicQuotaODMaxNum(String cyclicQuotaODMaxNum) {
        this.cyclicQuotaODMaxNum = cyclicQuotaODMaxNum;
    }

    public String getCreditODAccNum() {
        return creditODAccNum;
    }

    public void setCreditODAccNum(String creditODAccNum) {
        this.creditODAccNum = creditODAccNum;
    }

    public String getCreditODMonthNum() {
        return creditODMonthNum;
    }

    public void setCreditODMonthNum(String creditODMonthNum) {
        this.creditODMonthNum = creditODMonthNum;
    }

    public String getCreditODMaxAmt() {
        return creditODMaxAmt;
    }

    public void setCreditODMaxAmt(String creditODMaxAmt) {
        this.creditODMaxAmt = creditODMaxAmt;
    }

    public String getCreditODMaxNum() {
        return creditODMaxNum;
    }

    public void setCreditODMaxNum(String creditODMaxNum) {
        this.creditODMaxNum = creditODMaxNum;
    }

    public String getDebitODAccNum() {
        return debitODAccNum;
    }

    public void setDebitODAccNum(String debitODAccNum) {
        this.debitODAccNum = debitODAccNum;
    }

    public String getDebitODMonthNum() {
        return debitODMonthNum;
    }

    public void setDebitODMonthNum(String debitODMonthNum) {
        this.debitODMonthNum = debitODMonthNum;
    }

    public String getDebitODMaxAmt() {
        return debitODMaxAmt;
    }

    public void setDebitODMaxAmt(String debitODMaxAmt) {
        this.debitODMaxAmt = debitODMaxAmt;
    }

    public String getDebitODMaxNum() {
        return debitODMaxNum;
    }

    public void setDebitODMaxNum(String debitODMaxNum) {
        this.debitODMaxNum = debitODMaxNum;
    }

    public String getNormalNoCyclicOrgNum() {
        return normalNoCyclicOrgNum;
    }

    public void setNormalNoCyclicOrgNum(String normalNoCyclicOrgNum) {
        this.normalNoCyclicOrgNum = normalNoCyclicOrgNum;
    }

    public String getNormalNoCyclicAccNum() {
        return normalNoCyclicAccNum;
    }

    public void setNormalNoCyclicAccNum(String normalNoCyclicAccNum) {
        this.normalNoCyclicAccNum = normalNoCyclicAccNum;
    }

    public String getNormalNoCyclicMaxAmt() {
        return normalNoCyclicMaxAmt;
    }

    public void setNormalNoCyclicMaxAmt(String normalNoCyclicMaxAmt) {
        this.normalNoCyclicMaxAmt = normalNoCyclicMaxAmt;
    }

    public String getNormalNoCyclicBal() {
        return normalNoCyclicBal;
    }

    public void setNormalNoCyclicBal(String normalNoCyclicBal) {
        this.normalNoCyclicBal = normalNoCyclicBal;
    }

    public String getNormalNoCyclicAvgAmt() {
        return normalNoCyclicAvgAmt;
    }

    public void setNormalNoCyclicAvgAmt(String normalNoCyclicAvgAmt) {
        this.normalNoCyclicAvgAmt = normalNoCyclicAvgAmt;
    }

    public String getNormalCyclicQuotaOrgNum() {
        return normalCyclicQuotaOrgNum;
    }

    public void setNormalCyclicQuotaOrgNum(String normalCyclicQuotaOrgNum) {
        this.normalCyclicQuotaOrgNum = normalCyclicQuotaOrgNum;
    }

    public String getNormalCyclicQuotaAccNum() {
        return normalCyclicQuotaAccNum;
    }

    public void setNormalCyclicQuotaAccNum(String normalCyclicQuotaAccNum) {
        this.normalCyclicQuotaAccNum = normalCyclicQuotaAccNum;
    }

    public String getNormalCyclicQuotaMaxAmt() {
        return normalCyclicQuotaMaxAmt;
    }

    public void setNormalCyclicQuotaMaxAmt(String normalCyclicQuotaMaxAmt) {
        this.normalCyclicQuotaMaxAmt = normalCyclicQuotaMaxAmt;
    }

    public String getNormalCyclicQuotaBal() {
        return normalCyclicQuotaBal;
    }

    public void setNormalCyclicQuotaBal(String normalCyclicQuotaBal) {
        this.normalCyclicQuotaBal = normalCyclicQuotaBal;
    }

    public String getNormalCyclicQuotaAvgAmt() {
        return normalCyclicQuotaAvgAmt;
    }

    public void setNormalCyclicQuotaAvgAmt(String normalCyclicQuotaAvgAmt) {
        this.normalCyclicQuotaAvgAmt = normalCyclicQuotaAvgAmt;
    }

    public String getNormalCyclicOrgNum() {
        return normalCyclicOrgNum;
    }

    public void setNormalCyclicOrgNum(String normalCyclicOrgNum) {
        this.normalCyclicOrgNum = normalCyclicOrgNum;
    }

    public String getNormalCyclicAccNum() {
        return normalCyclicAccNum;
    }

    public void setNormalCyclicAccNum(String normalCyclicAccNum) {
        this.normalCyclicAccNum = normalCyclicAccNum;
    }

    public String getNormalCyclicMaxAmt() {
        return normalCyclicMaxAmt;
    }

    public void setNormalCyclicMaxAmt(String normalCyclicMaxAmt) {
        this.normalCyclicMaxAmt = normalCyclicMaxAmt;
    }

    public String getNormalCyclicBal() {
        return normalCyclicBal;
    }

    public void setNormalCyclicBal(String normalCyclicBal) {
        this.normalCyclicBal = normalCyclicBal;
    }

    public String getNormalCyclicAvgAmt() {
        return normalCyclicAvgAmt;
    }

    public void setNormalCyclicAvgAmt(String normalCyclicAvgAmt) {
        this.normalCyclicAvgAmt = normalCyclicAvgAmt;
    }

    public String getNormalCreditOrgNum() {
        return normalCreditOrgNum;
    }

    public void setNormalCreditOrgNum(String normalCreditOrgNum) {
        this.normalCreditOrgNum = normalCreditOrgNum;
    }

    public String getNormalCreditAccNum() {
        return normalCreditAccNum;
    }

    public void setNormalCreditAccNum(String normalCreditAccNum) {
        this.normalCreditAccNum = normalCreditAccNum;
    }

    public String getNormalCreditMaxAmt() {
        return normalCreditMaxAmt;
    }

    public void setNormalCreditMaxAmt(String normalCreditMaxAmt) {
        this.normalCreditMaxAmt = normalCreditMaxAmt;
    }

    public String getNormalCreditBal() {
        return normalCreditBal;
    }

    public void setNormalCreditBal(String normalCreditBal) {
        this.normalCreditBal = normalCreditBal;
    }

    public String getNormalCreditAvgAmt() {
        return normalCreditAvgAmt;
    }

    public void setNormalCreditAvgAmt(String normalCreditAvgAmt) {
        this.normalCreditAvgAmt = normalCreditAvgAmt;
    }

    public String getNormalDebitOrgNum() {
        return normalDebitOrgNum;
    }

    public void setNormalDebitOrgNum(String normalDebitOrgNum) {
        this.normalDebitOrgNum = normalDebitOrgNum;
    }

    public String getNormalDebitAccNum() {
        return normalDebitAccNum;
    }

    public void setNormalDebitAccNum(String normalDebitAccNum) {
        this.normalDebitAccNum = normalDebitAccNum;
    }

    public String getNormalDebitMaxAmt() {
        return normalDebitMaxAmt;
    }

    public void setNormalDebitMaxAmt(String normalDebitMaxAmt) {
        this.normalDebitMaxAmt = normalDebitMaxAmt;
    }

    public String getNormalDebitBal() {
        return normalDebitBal;
    }

    public void setNormalDebitBal(String normalDebitBal) {
        this.normalDebitBal = normalDebitBal;
    }

    public String getNormalDebitAvgAmt() {
        return normalDebitAvgAmt;
    }

    public void setNormalDebitAvgAmt(String normalDebitAvgAmt) {
        this.normalDebitAvgAmt = normalDebitAvgAmt;
    }

    public String getSrdPersonalAccNum() {
        return srdPersonalAccNum;
    }

    public void setSrdPersonalAccNum(String srdPersonalAccNum) {
        this.srdPersonalAccNum = srdPersonalAccNum;
    }

    public String getSrdPersonalAmt() {
        return srdPersonalAmt;
    }

    public void setSrdPersonalAmt(String srdPersonalAmt) {
        this.srdPersonalAmt = srdPersonalAmt;
    }

    public String getSrdPersonalBal() {
        return srdPersonalBal;
    }

    public void setSrdPersonalBal(String srdPersonalBal) {
        this.srdPersonalBal = srdPersonalBal;
    }

    public String getOtherPersonalAccNum() {
        return otherPersonalAccNum;
    }

    public void setOtherPersonalAccNum(String otherPersonalAccNum) {
        this.otherPersonalAccNum = otherPersonalAccNum;
    }

    public String getOtherPersonalAmt() {
        return otherPersonalAmt;
    }

    public void setOtherPersonalAmt(String otherPersonalAmt) {
        this.otherPersonalAmt = otherPersonalAmt;
    }

    public String getOtherPersonalBal() {
        return otherPersonalBal;
    }

    public void setOtherPersonalBal(String otherPersonalBal) {
        this.otherPersonalBal = otherPersonalBal;
    }

    public String getSrdEnterpriseAccNum() {
        return srdEnterpriseAccNum;
    }

    public void setSrdEnterpriseAccNum(String srdEnterpriseAccNum) {
        this.srdEnterpriseAccNum = srdEnterpriseAccNum;
    }

    public String getSrdEnterpriseAmt() {
        return srdEnterpriseAmt;
    }

    public void setSrdEnterpriseAmt(String srdEnterpriseAmt) {
        this.srdEnterpriseAmt = srdEnterpriseAmt;
    }

    public String getSrdEnterpriseBal() {
        return srdEnterpriseBal;
    }

    public void setSrdEnterpriseBal(String srdEnterpriseBal) {
        this.srdEnterpriseBal = srdEnterpriseBal;
    }

    public String getOtherEnterpriseAccNum() {
        return otherEnterpriseAccNum;
    }

    public void setOtherEnterpriseAccNum(String otherEnterpriseAccNum) {
        this.otherEnterpriseAccNum = otherEnterpriseAccNum;
    }

    public String getOtherEnterpriseAmt() {
        return otherEnterpriseAmt;
    }

    public void setOtherEnterpriseAmt(String otherEnterpriseAmt) {
        this.otherEnterpriseAmt = otherEnterpriseAmt;
    }

    public String getOtherEnterpriseBal() {
        return otherEnterpriseBal;
    }

    public void setOtherEnterpriseBal(String otherEnterpriseBal) {
        this.otherEnterpriseBal = otherEnterpriseBal;
    }

    public String getTaxInfoNum() {
        return taxInfoNum;
    }

    public void setTaxInfoNum(String taxInfoNum) {
        this.taxInfoNum = taxInfoNum;
    }

    public String getTaxInfoAmt() {
        return taxInfoAmt;
    }

    public void setTaxInfoAmt(String taxInfoAmt) {
        this.taxInfoAmt = taxInfoAmt;
    }

    public String getJudgInfoNum() {
        return judgInfoNum;
    }

    public void setJudgInfoNum(String judgInfoNum) {
        this.judgInfoNum = judgInfoNum;
    }

    public String getJudgInfoAmt() {
        return judgInfoAmt;
    }

    public void setJudgInfoAmt(String judgInfoAmt) {
        this.judgInfoAmt = judgInfoAmt;
    }

    public String getEnforcementInfoNum() {
        return enforcementInfoNum;
    }

    public void setEnforcementInfoNum(String enforcementInfoNum) {
        this.enforcementInfoNum = enforcementInfoNum;
    }

    public String getEnforcementInfoAmt() {
        return enforcementInfoAmt;
    }

    public void setEnforcementInfoAmt(String enforcementInfoAmt) {
        this.enforcementInfoAmt = enforcementInfoAmt;
    }

    public String getPenaltyInfoNum() {
        return penaltyInfoNum;
    }

    public void setPenaltyInfoNum(String penaltyInfoNum) {
        this.penaltyInfoNum = penaltyInfoNum;
    }

    public String getPenaltyInfoAmt() {
        return penaltyInfoAmt;
    }

    public void setPenaltyInfoAmt(String penaltyInfoAmt) {
        this.penaltyInfoAmt = penaltyInfoAmt;
    }

    public String getLastQueryDate() {
        return lastQueryDate;
    }

    public void setLastQueryDate(String lastQueryDate) {
        this.lastQueryDate = lastQueryDate;
    }

    public String getLastOrgCode() {
        return lastOrgCode;
    }

    public void setLastOrgCode(String lastOrgCode) {
        this.lastOrgCode = lastOrgCode;
    }

    public String getLastReason() {
        return lastReason;
    }

    public void setLastReason(String lastReason) {
        this.lastReason = lastReason;
    }
}
