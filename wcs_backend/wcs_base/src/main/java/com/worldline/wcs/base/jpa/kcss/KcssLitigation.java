package com.worldline.wcs.base.jpa.kcss;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "KCSS_LITIGATION")
public class KcssLitigation {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "DEALER_ID")
    private Long dealerId;

    @Column(name = "DISTRIBUTOR_NAME", length = 100)
    private String distributorName;

    @Column(name = "DISTRIBUTOR_DEALER_CODE", length = 50)
    private String distributorDealerCode;

    @Column(name = "DEALER_NAME_IN_CHINESE", length = 100)
    private String dealerNameInChinese;

    @Column(name = "PORTFOLIO_FLAG", length = 10)
    private String portfolioFlag;

    @Column(name = "CONTRACT_COUNT", length = 10)
    private String contractCount;

    @Column(name = "ARBITRATE_OR_NOT", length = 50)
    private String arbitrateOrNot;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CASE_ACCEPTANCE_DATE")
    private Date caseAcceptanceDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CHECK1_HEARING_TIME1")
    private Date check1HearingTime1;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CHECK1_HEARING_TIME2")
    private Date check1HearingTime2;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CHECK1_JUDGMENT_TIME")
    private Date check1JudgmentTime;

    @Column(name = "CHECK1_CASE_NO", length = 50)
    private String check1CaseNo;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CHECK1_DOC_SIGN_DATE")
    private Date check1DocSignDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MATERIAL_SUBMIT_DATE")
    private Date materialSubmitDate;

    @Column(name = "SUBJECT_AMOUNT", length = 50)
    private String subjectAmount;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CHECK1_DOC_EFFECTIVE_DATE")
    private Date check1DocEffectiveDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "PROP_PRESERVATION_APPLY_DATE")
    private Date propPreservationApplyDate;

    @Column(name = "PROP_PRESERVATION_CASE_NO", length = 50)
    private String propPreservationCaseNo;

    @Column(name = "APPELLANT", length = 50)
    private String appellant;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "APPEAL_SUBMIT_DATE")
    private Date appealSubmitDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CHECK2_HEARING_DATE1")
    private Date check2HearingDate1;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CHECK2_HEARING_DATE2")
    private Date check2HearingDate2;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CHECK2_JUDGMENT_TIME")
    private Date check2JudgmentTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "APPEAL_RECEIVE_DATE")
    private Date appealReceiveDate;

    @Column(name = "CHECK2_CASE_NO", length = 50)
    private String check2CaseNo;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CHECK2_DOC_SIGN_DATE")
    private Date check2DocSignDate;

    @Column(name = "RETRIAL_APPLICANT", length = 50)
    private String retrialApplicant;

    @Column(name = "RETRIAL_CASE_NO", length = 50)
    private String retrialCaseNo;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "RETRIAL_APPLICATION_DATE")
    private Date retrialApplicationDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "RETRIAL_FIRST_HEARING_DATE")
    private Date retrialFirstHearingDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "RETRIAL_JUDGMENT_TIME")
    private Date retrialJudgmentTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "RETRIAL_SECOND_HEARING_DATE")
    private Date retrialSecondHearingDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "RETRIAL_DOC_SIGN_DATE")
    private Date retrialDocSignDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ENFORCEMENT_APPLY_DATE")
    private Date enforcementApplyDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ENFORCEMENT_RULING_DATE")
    private Date enforcementRulingDate;

    @Column(name = "ENFORCEMENT_CASE_NO", length = 50)
    private String enforcementCaseNo;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ENFORCEMENT_RULING_SIGN_DATE")
    private Date enforcementRulingSignDate;

    @Column(name = "MEMO")
    private String memo;

    @Column(name = "IS_DELETE", length = 2)
    private String isDelete;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_TIME")
    private Date createTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_TIME")
    private Date updateTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "DELETE_TIME")
    private Date deleteTime;

    @Column(name = "UPDATE_USER_NAME", length = 64)
    private String updateUserName;

    @Column(name = "UPDATE_USER", length = 64)
    private String updateUser;

    @Column(name = "CREATE_USER_NAME", length = 64)
    private String createUserName;

    @Column(name = "CREATE_USER", length = 64)
    private String createUser;

    @Column(name = "TAG_CODE", length = 64)
    private String tagCode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "TAG_TIME")
    private Date tagTime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getDealerId() {
        return dealerId;
    }

    public void setDealerId(Long dealerId) {
        this.dealerId = dealerId;
    }

    public String getDistributorName() {
        return distributorName;
    }

    public void setDistributorName(String distributorName) {
        this.distributorName = distributorName;
    }

    public String getDistributorDealerCode() {
        return distributorDealerCode;
    }

    public void setDistributorDealerCode(String distributorDealerCode) {
        this.distributorDealerCode = distributorDealerCode;
    }

    public String getDealerNameInChinese() {
        return dealerNameInChinese;
    }

    public void setDealerNameInChinese(String dealerNameInChinese) {
        this.dealerNameInChinese = dealerNameInChinese;
    }

    public String getPortfolioFlag() {
        return portfolioFlag;
    }

    public void setPortfolioFlag(String portfolioFlag) {
        this.portfolioFlag = portfolioFlag;
    }

    public String getContractCount() {
        return contractCount;
    }

    public void setContractCount(String contractCount) {
        this.contractCount = contractCount;
    }

    public String getArbitrateOrNot() {
        return arbitrateOrNot;
    }

    public void setArbitrateOrNot(String arbitrateOrNot) {
        this.arbitrateOrNot = arbitrateOrNot;
    }

    public Date getCaseAcceptanceDate() {
        return caseAcceptanceDate;
    }

    public void setCaseAcceptanceDate(Date caseAcceptanceDate) {
        this.caseAcceptanceDate = caseAcceptanceDate;
    }

    public Date getCheck1HearingTime1() {
        return check1HearingTime1;
    }

    public void setCheck1HearingTime1(Date check1HearingTime1) {
        this.check1HearingTime1 = check1HearingTime1;
    }

    public Date getCheck1HearingTime2() {
        return check1HearingTime2;
    }

    public void setCheck1HearingTime2(Date check1HearingTime2) {
        this.check1HearingTime2 = check1HearingTime2;
    }

    public Date getCheck1JudgmentTime() {
        return check1JudgmentTime;
    }

    public void setCheck1JudgmentTime(Date check1JudgmentTime) {
        this.check1JudgmentTime = check1JudgmentTime;
    }

    public String getCheck1CaseNo() {
        return check1CaseNo;
    }

    public void setCheck1CaseNo(String check1CaseNo) {
        this.check1CaseNo = check1CaseNo;
    }

    public Date getCheck1DocSignDate() {
        return check1DocSignDate;
    }

    public void setCheck1DocSignDate(Date check1DocSignDate) {
        this.check1DocSignDate = check1DocSignDate;
    }

    public Date getMaterialSubmitDate() {
        return materialSubmitDate;
    }

    public void setMaterialSubmitDate(Date materialSubmitDate) {
        this.materialSubmitDate = materialSubmitDate;
    }

    public String getSubjectAmount() {
        return subjectAmount;
    }

    public void setSubjectAmount(String subjectAmount) {
        this.subjectAmount = subjectAmount;
    }

    public Date getCheck1DocEffectiveDate() {
        return check1DocEffectiveDate;
    }

    public void setCheck1DocEffectiveDate(Date check1DocEffectiveDate) {
        this.check1DocEffectiveDate = check1DocEffectiveDate;
    }

    public Date getPropPreservationApplyDate() {
        return propPreservationApplyDate;
    }

    public void setPropPreservationApplyDate(Date propPreservationApplyDate) {
        this.propPreservationApplyDate = propPreservationApplyDate;
    }

    public String getPropPreservationCaseNo() {
        return propPreservationCaseNo;
    }

    public void setPropPreservationCaseNo(String propPreservationCaseNo) {
        this.propPreservationCaseNo = propPreservationCaseNo;
    }

    public String getAppellant() {
        return appellant;
    }

    public void setAppellant(String appellant) {
        this.appellant = appellant;
    }

    public Date getAppealSubmitDate() {
        return appealSubmitDate;
    }

    public void setAppealSubmitDate(Date appealSubmitDate) {
        this.appealSubmitDate = appealSubmitDate;
    }

    public Date getCheck2HearingDate1() {
        return check2HearingDate1;
    }

    public void setCheck2HearingDate1(Date check2HearingDate1) {
        this.check2HearingDate1 = check2HearingDate1;
    }

    public Date getCheck2HearingDate2() {
        return check2HearingDate2;
    }

    public void setCheck2HearingDate2(Date check2HearingDate2) {
        this.check2HearingDate2 = check2HearingDate2;
    }

    public Date getCheck2JudgmentTime() {
        return check2JudgmentTime;
    }

    public void setCheck2JudgmentTime(Date check2JudgmentTime) {
        this.check2JudgmentTime = check2JudgmentTime;
    }

    public Date getAppealReceiveDate() {
        return appealReceiveDate;
    }

    public void setAppealReceiveDate(Date appealReceiveDate) {
        this.appealReceiveDate = appealReceiveDate;
    }

    public String getCheck2CaseNo() {
        return check2CaseNo;
    }

    public void setCheck2CaseNo(String check2CaseNo) {
        this.check2CaseNo = check2CaseNo;
    }

    public Date getCheck2DocSignDate() {
        return check2DocSignDate;
    }

    public void setCheck2DocSignDate(Date check2DocSignDate) {
        this.check2DocSignDate = check2DocSignDate;
    }

    public String getRetrialApplicant() {
        return retrialApplicant;
    }

    public void setRetrialApplicant(String retrialApplicant) {
        this.retrialApplicant = retrialApplicant;
    }

    public String getRetrialCaseNo() {
        return retrialCaseNo;
    }

    public void setRetrialCaseNo(String retrialCaseNo) {
        this.retrialCaseNo = retrialCaseNo;
    }

    public Date getRetrialApplicationDate() {
        return retrialApplicationDate;
    }

    public void setRetrialApplicationDate(Date retrialApplicationDate) {
        this.retrialApplicationDate = retrialApplicationDate;
    }

    public Date getRetrialFirstHearingDate() {
        return retrialFirstHearingDate;
    }

    public void setRetrialFirstHearingDate(Date retrialFirstHearingDate) {
        this.retrialFirstHearingDate = retrialFirstHearingDate;
    }

    public Date getRetrialJudgmentTime() {
        return retrialJudgmentTime;
    }

    public void setRetrialJudgmentTime(Date retrialJudgmentTime) {
        this.retrialJudgmentTime = retrialJudgmentTime;
    }

    public Date getRetrialSecondHearingDate() {
        return retrialSecondHearingDate;
    }

    public void setRetrialSecondHearingDate(Date retrialSecondHearingDate) {
        this.retrialSecondHearingDate = retrialSecondHearingDate;
    }

    public Date getRetrialDocSignDate() {
        return retrialDocSignDate;
    }

    public void setRetrialDocSignDate(Date retrialDocSignDate) {
        this.retrialDocSignDate = retrialDocSignDate;
    }

    public Date getEnforcementApplyDate() {
        return enforcementApplyDate;
    }

    public void setEnforcementApplyDate(Date enforcementApplyDate) {
        this.enforcementApplyDate = enforcementApplyDate;
    }

    public Date getEnforcementRulingDate() {
        return enforcementRulingDate;
    }

    public void setEnforcementRulingDate(Date enforcementRulingDate) {
        this.enforcementRulingDate = enforcementRulingDate;
    }

    public String getEnforcementCaseNo() {
        return enforcementCaseNo;
    }

    public void setEnforcementCaseNo(String enforcementCaseNo) {
        this.enforcementCaseNo = enforcementCaseNo;
    }

    public Date getEnforcementRulingSignDate() {
        return enforcementRulingSignDate;
    }

    public void setEnforcementRulingSignDate(Date enforcementRulingSignDate) {
        this.enforcementRulingSignDate = enforcementRulingSignDate;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public String getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(String isDelete) {
        this.isDelete = isDelete;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Date getDeleteTime() {
        return deleteTime;
    }

    public void setDeleteTime(Date deleteTime) {
        this.deleteTime = deleteTime;
    }

    public String getUpdateUserName() {
        return updateUserName;
    }

    public void setUpdateUserName(String updateUserName) {
        this.updateUserName = updateUserName;
    }

    public String getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    public String getCreateUserName() {
        return createUserName;
    }

    public void setCreateUserName(String createUserName) {
        this.createUserName = createUserName;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public String getTagCode() {
        return tagCode;
    }

    public void setTagCode(String tagCode) {
        this.tagCode = tagCode;
    }

    public Date getTagTime() {
        return tagTime;
    }

    public void setTagTime(Date tagTime) {
        this.tagTime = tagTime;
    }
}
