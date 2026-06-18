package com.worldline.wcs.base.jpa.litiga;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "PM_LITIGA_DETAIL")
public class LitigaDetail {

    @Id
    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "LAWSUIT_SN", length = 80)
    private String lawsuitSn;

    @Temporal(TemporalType.DATE)
    @Column(name = "ADVOCATE_TIME")
    private Date advocateTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "JUDGMENT_TIME")
    private Date judgmentTime;

    @Column(name = "JUDGMENT_RESULT", length = 2000)
    private String judgmentResult;

    @Column(name = "CASE_NBR_FST", length = 120)
    private String caseNbrFst;

    @Temporal(TemporalType.DATE)
    @Column(name = "ADJUST_TIME")
    private Date adjustTime;

    @Column(name = "LAW_STEP", length = 120)
    private String lawStep;

    @Column(name = "OUTSOURCING_EVENT", length = 80)
    private String outsourcingEvent;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "COURT_OPENTIME_FST")
    private Date courtOpentimeFst;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "COURT_OPENTIME_FST2")
    private Date courtOpentimeFst2;

    @Column(name = "CASE_NBR_SEC", length = 120)
    private String caseNbrSec;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "COURT_OPENTIME_SEC")
    private Date courtOpentimeSec;

    @Column(name = "EXECUTE_CASE_NBR", length = 120)
    private String executeCaseNbr;

    @Column(name = "APPOINT_ARBITRATION")
    private String appointArbitration;

    @Temporal(TemporalType.DATE)
    @Column(name = "ADVOCATE_RESULT_TIME")
    private Date advocateResultTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "COLL_DOC_TIME")
    private Date collDocTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "FEE2_MY_ACCOUNT_TIME")
    private Date fee2MyAccountTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "FEE2_SYSTEM_TIME")
    private Date fee2SystemTime;

    @Column(name = "ADVOCATE_RESULT", length = 200)
    private String advocateResult;

    @Temporal(TemporalType.DATE)
    @Column(name = "DOCS2_COURT_TIME")
    private Date docs2CourtTime;

    @Column(name = "ARBITRATION_MONEY", length = 120)
    private String arbitrationMoney;

    @Column(name = "ARBITRATION_PRINCIPAL")
    private BigDecimal arbitrationPrincipal;

    @Column(name = "ARBITRATION_INTEREST")
    private BigDecimal arbitrationInterest;

    @Column(name = "ARBITRATION_PENALTY")
    private BigDecimal arbitrationPenalty;

    @Column(name = "ARBITRATION_FEE")
    private BigDecimal arbitrationFee;

    @Temporal(TemporalType.DATE)
    @Column(name = "CASE_DATA_TIME")
    private Date caseDataTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "CASE_ACCEPTED_TIME")
    private Date caseAcceptedTime;

    @Column(name = "COURT_OPEN_ADDRESS_FST", length = 400)
    private String courtOpenAddressFst;

    @Column(name = "COURT_OPEN_ADDRESS_FST2", length = 400)
    private String courtOpenAddressFst2;

    @Temporal(TemporalType.DATE)
    @Column(name = "OTHER_ARBITRATION_TIME")
    private Date otherArbitrationTime;

    @Column(name = "ADJUST_RESULT", length = 500)
    private String adjustResult;

    @Column(name = "OTHER_ARBITRATION_RESULT", length = 400)
    private String otherArbitrationResult;

    @Temporal(TemporalType.DATE)
    @Column(name = "ADJUST_FINAL_PAYMENT_TIME")
    private Date adjustFinalPaymentTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "ADJUST_FIRST_PAYMENT_TIME")
    private Date adjustFirstPaymentTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "FILE_EFFECT_TIME")
    private Date fileEffectTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "FILE_SIGNED_TIME")
    private Date fileSignedTime;

    @Column(name = "ARBITRATION_RESULT_FST", length = 2000)
    private String arbitrationResultFst;

    @Column(name = "APPELLOR", length = 120)
    private String appellor;

    @Temporal(TemporalType.DATE)
    @Column(name = "AP_SUBMITED_TIME")
    private Date appellatePetitionSubmitedTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "AP_RECEIVED_TIME")
    private Date appellatePetitionReceivedTime;

    @Column(name = "COURT_OPEN_ADDRESS_SEC", length = 400)
    private String courtOpenAddressSec;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "COURT_OPENTIME_SEC2")
    private Date courtOpentimeSec2;

    @Column(name = "COURT_OPEN_ADDRESS_SEC2", length = 400)
    private String courtOpenAddressSec2;

    @Temporal(TemporalType.DATE)
    @Column(name = "FILE_EFFECT_TIME_SEC")
    private Date fileEffectTimeSec;

    @Temporal(TemporalType.DATE)
    @Column(name = "FILE_SIGNED_TIME_SEC")
    private Date fileSignedTimeSec;

    @Column(name = "ARBITRATION_RESULT_SEC", length = 2000)
    private String arbitrationResultSec;

    @Column(name = "CASE_NBR_RETRIAL", length = 120)
    private String caseNbrRetrial;

    @Column(name = "RETRIAL_APPELLOR", length = 120)
    private String retrialAppellor;

    @Temporal(TemporalType.DATE)
    @Column(name = "RETRIAL_AP_SUBMITED_TIME")
    private Date retrialAppellatePetitionSubmitedTime;

    @Column(name = "FEE_RETURNED_AFTER_JUDGMENT")
    private String feeReturnedAfterJudgment;

    @Temporal(TemporalType.DATE)
    @Column(name = "FEE_RETURNED_DOC2_COURT_TIME")
    private Date feeReturnedDoc2CourtTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "FEE2_ACCOUNT_TIME")
    private Date fee2AccountTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "COURT_OPENTIME_RETRIAL")
    private Date courtOpentimeRetrial;

    @Column(name = "COURT_OPEN_ADDRESS_RETRIAL", length = 400)
    private String courtOpenAddressRetrial;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "COURT_OPENTIME_RETRIAL2")
    private Date courtOpentimeRetrial2;

    @Column(name = "COURT_OPEN_ADDRESS_RETRIAL2", length = 400)
    private String courtOpenAddressRetrial2;

    @Temporal(TemporalType.DATE)
    @Column(name = "FILE_EFFECT_TIME_RETRIAL")
    private Date fileEffectTimeRetrial;

    @Temporal(TemporalType.DATE)
    @Column(name = "FILE_SIGNED_TIME_RETRIAL")
    private Date fileSignedTimeRetrial;

    @Column(name = "ARBITRATION_RESULT_RETRIAL", length = 2000)
    private String arbitrationResultRetrial;

    @Column(name = "ABAM_MY_NOTE_FEE")
    private BigDecimal abamMyNoteFee;

    @Column(name = "ABAM_MY_EVALUATE_FEE")
    private BigDecimal abamMyEvaluateFee;

    @Column(name = "ABAM_MY_JUDGEMENT_FEE")
    private BigDecimal abamMyJudgementFee;

    @Column(name = "ABAM_MY_APF")
    private BigDecimal abamMyAPF;

    @Column(name = "ABAM_MY_HOLD_FEE")
    private BigDecimal abamMyHoldFee;

    @Column(name = "ABAM_MY_OTHER_FEE")
    private BigDecimal abamMyOtherFee;

    @Column(name = "ABAM_MY_EXECUTE_FEE")
    private BigDecimal abamMyExecuteFee;

    @Column(name = "ABAM_MY_WIN_FEE")
    private BigDecimal abamMyWinFee;

    @Temporal(TemporalType.DATE)
    @Column(name = "APPLY_PROPERTY_PROTECT_TIME")
    private Date applyPropertyProtectTime;

    @Column(name = "PROPERTY_PROTECT_TYPE")
    private String propertyProtectType;

    @Temporal(TemporalType.DATE)
    @Column(name = "TAKE_PROPERTY_PROTECT_TIME")
    private Date takePropertyProtectTime;

    @Column(name = "APPLY_PROPERTY_PROTECT_STATUS", length = 400)
    private String applyPropertyProtectStatus;

    @Column(name = "PP_CAR_UNDER_CONTROL")
    private String propertyProtectCarUnderControl;

    @Temporal(TemporalType.DATE)
    @Column(name = "PP_START_TIME")
    private Date propertyProtectStartTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "PP_END_TIME")
    private Date propertyProtectEndTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "EXE_MONEY2_ACCOUNT_TIME")
    private Date executeMoney2AccountTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "EXE_ARBITRATION_FORCE_TIME")
    private Date executeArbitrationForceTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "EXE_JUDGEMENT_TIME")
    private Date executeJudgementTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "EXE_ADJUST_PAYMENT_TIME")
    private Date executeAdjustPaymentTime;

    @Temporal(TemporalType.DATE)
    @Column(name = "EXE_PAYMENT_2_BOWACC_TIME")
    private Date executePayment2BorrowerAccountTime;

    @Column(name = "EXE_ADJUST_CONTENT", length = 400)
    private String executeAdjustContent;

    @Column(name = "EXE_RESULT", length = 2000)
    private String executeResult;

    @Temporal(TemporalType.DATE)
    @Column(name = "PAYMENT_TIME")
    private Date paymentTime;

    @Column(name = "PAYMENT_AMOUNT")
    private BigDecimal paymentAmount;

    @Column(name = "PAYMENT_RETURN_DAYS")
    private Integer paymentReturnDays;

    @Column(name = "OPERATOR_LAWYER_NAME", length = 80)
    private String operatorLawyerName;

    @Column(name = "OPERATOR_LAWYER_TEL", length = 80)
    private String operatorLawyerTel;

    @Column(name = "OPERATOR_LAWYER_ASSISTANT_NAME", length = 80)
    private String operatorLawyerAssistantName;

    @Column(name = "OPERATOR_LAWYER_ASSISTANT_TEL", length = 80)
    private String operatorLawyerAssistantTel;

    @Column(name = "OPERATOR_SPECIALIST_NAME", length = 80)
    private String operatorSpecialistName;

    @Column(name = "OPERATOR_SPECIALIST_TEL", length = 80)
    private String operatorSpecialistTel;

    @Column(name = "OPERATOR_NOTE", length = 4000)
    private String operatorNote;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_DATE")
    private Date createDate;

    @Column(name = "CREATE_USER")
    private String createUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFY_DATE")
    private Date modifyDate;

    @Column(name = "MODIFY_USER")
    private String modifyUser;

    @Column(name = "HAS_CONTRACT_ORIG")
    private String hasContractOrig;

    @Column(name = "HAS_CONTRACT_COPY")
    private String hasContractCopy;

    @Column(name = "HAS_VEHICLE_CERT_ORIG")
    private String hasVehicleCertOrig;

    @Column(name = "HAS_VEHICLE_CERT_COPY")
    private String hasVehicleCertCopy;

    @Column(name = "HAS_TRANSFER_VOUCHER")
    private String hasTransferVoucher;

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getLawsuitSn() {
        return lawsuitSn;
    }

    public void setLawsuitSn(String lawsuitSn) {
        this.lawsuitSn = lawsuitSn;
    }

    public Date getAdvocateTime() {
        return advocateTime;
    }

    public void setAdvocateTime(Date advocateTime) {
        this.advocateTime = advocateTime;
    }

    public Date getJudgmentTime() {
        return judgmentTime;
    }

    public void setJudgmentTime(Date judgmentTime) {
        this.judgmentTime = judgmentTime;
    }

    public String getJudgmentResult() {
        return judgmentResult;
    }

    public void setJudgmentResult(String judgmentResult) {
        this.judgmentResult = judgmentResult;
    }

    public String getCaseNbrFst() {
        return caseNbrFst;
    }

    public void setCaseNbrFst(String caseNbrFst) {
        this.caseNbrFst = caseNbrFst;
    }

    public Date getAdjustTime() {
        return adjustTime;
    }

    public void setAdjustTime(Date adjustTime) {
        this.adjustTime = adjustTime;
    }

    public String getLawStep() {
        return lawStep;
    }

    public void setLawStep(String lawStep) {
        this.lawStep = lawStep;
    }

    public String getOutsourcingEvent() {
        return outsourcingEvent;
    }

    public void setOutsourcingEvent(String outsourcingEvent) {
        this.outsourcingEvent = outsourcingEvent;
    }

    public Date getCourtOpentimeFst() {
        return courtOpentimeFst;
    }

    public void setCourtOpentimeFst(Date courtOpentimeFst) {
        this.courtOpentimeFst = courtOpentimeFst;
    }

    public Date getCourtOpentimeFst2() {
        return courtOpentimeFst2;
    }

    public void setCourtOpentimeFst2(Date courtOpentimeFst2) {
        this.courtOpentimeFst2 = courtOpentimeFst2;
    }

    public String getCaseNbrSec() {
        return caseNbrSec;
    }

    public void setCaseNbrSec(String caseNbrSec) {
        this.caseNbrSec = caseNbrSec;
    }

    public Date getCourtOpentimeSec() {
        return courtOpentimeSec;
    }

    public void setCourtOpentimeSec(Date courtOpentimeSec) {
        this.courtOpentimeSec = courtOpentimeSec;
    }

    public String getExecuteCaseNbr() {
        return executeCaseNbr;
    }

    public void setExecuteCaseNbr(String executeCaseNbr) {
        this.executeCaseNbr = executeCaseNbr;
    }

    public String getAppointArbitration() {
        return appointArbitration;
    }

    public void setAppointArbitration(String appointArbitration) {
        this.appointArbitration = appointArbitration;
    }

    public Date getAdvocateResultTime() {
        return advocateResultTime;
    }

    public void setAdvocateResultTime(Date advocateResultTime) {
        this.advocateResultTime = advocateResultTime;
    }

    public Date getCollDocTime() {
        return collDocTime;
    }

    public void setCollDocTime(Date collDocTime) {
        this.collDocTime = collDocTime;
    }

    public Date getFee2MyAccountTime() {
        return fee2MyAccountTime;
    }

    public void setFee2MyAccountTime(Date fee2MyAccountTime) {
        this.fee2MyAccountTime = fee2MyAccountTime;
    }

    public Date getFee2SystemTime() {
        return fee2SystemTime;
    }

    public void setFee2SystemTime(Date fee2SystemTime) {
        this.fee2SystemTime = fee2SystemTime;
    }

    public String getAdvocateResult() {
        return advocateResult;
    }

    public void setAdvocateResult(String advocateResult) {
        this.advocateResult = advocateResult;
    }

    public Date getDocs2CourtTime() {
        return docs2CourtTime;
    }

    public void setDocs2CourtTime(Date docs2CourtTime) {
        this.docs2CourtTime = docs2CourtTime;
    }

    public String getArbitrationMoney() {
        return arbitrationMoney;
    }

    public void setArbitrationMoney(String arbitrationMoney) {
        this.arbitrationMoney = arbitrationMoney;
    }

    public BigDecimal getArbitrationPrincipal() {
        return arbitrationPrincipal;
    }

    public void setArbitrationPrincipal(BigDecimal arbitrationPrincipal) {
        this.arbitrationPrincipal = arbitrationPrincipal;
    }

    public BigDecimal getArbitrationInterest() {
        return arbitrationInterest;
    }

    public void setArbitrationInterest(BigDecimal arbitrationInterest) {
        this.arbitrationInterest = arbitrationInterest;
    }

    public BigDecimal getArbitrationPenalty() {
        return arbitrationPenalty;
    }

    public void setArbitrationPenalty(BigDecimal arbitrationPenalty) {
        this.arbitrationPenalty = arbitrationPenalty;
    }

    public BigDecimal getArbitrationFee() {
        return arbitrationFee;
    }

    public void setArbitrationFee(BigDecimal arbitrationFee) {
        this.arbitrationFee = arbitrationFee;
    }

    public Date getCaseDataTime() {
        return caseDataTime;
    }

    public void setCaseDataTime(Date caseDataTime) {
        this.caseDataTime = caseDataTime;
    }

    public Date getCaseAcceptedTime() {
        return caseAcceptedTime;
    }

    public void setCaseAcceptedTime(Date caseAcceptedTime) {
        this.caseAcceptedTime = caseAcceptedTime;
    }

    public String getCourtOpenAddressFst() {
        return courtOpenAddressFst;
    }

    public void setCourtOpenAddressFst(String courtOpenAddressFst) {
        this.courtOpenAddressFst = courtOpenAddressFst;
    }

    public String getCourtOpenAddressFst2() {
        return courtOpenAddressFst2;
    }

    public void setCourtOpenAddressFst2(String courtOpenAddressFst2) {
        this.courtOpenAddressFst2 = courtOpenAddressFst2;
    }

    public Date getOtherArbitrationTime() {
        return otherArbitrationTime;
    }

    public void setOtherArbitrationTime(Date otherArbitrationTime) {
        this.otherArbitrationTime = otherArbitrationTime;
    }

    public String getAdjustResult() {
        return adjustResult;
    }

    public void setAdjustResult(String adjustResult) {
        this.adjustResult = adjustResult;
    }

    public String getOtherArbitrationResult() {
        return otherArbitrationResult;
    }

    public void setOtherArbitrationResult(String otherArbitrationResult) {
        this.otherArbitrationResult = otherArbitrationResult;
    }

    public Date getAdjustFinalPaymentTime() {
        return adjustFinalPaymentTime;
    }

    public void setAdjustFinalPaymentTime(Date adjustFinalPaymentTime) {
        this.adjustFinalPaymentTime = adjustFinalPaymentTime;
    }

    public Date getAdjustFirstPaymentTime() {
        return adjustFirstPaymentTime;
    }

    public void setAdjustFirstPaymentTime(Date adjustFirstPaymentTime) {
        this.adjustFirstPaymentTime = adjustFirstPaymentTime;
    }

    public Date getFileEffectTime() {
        return fileEffectTime;
    }

    public void setFileEffectTime(Date fileEffectTime) {
        this.fileEffectTime = fileEffectTime;
    }

    public Date getFileSignedTime() {
        return fileSignedTime;
    }

    public void setFileSignedTime(Date fileSignedTime) {
        this.fileSignedTime = fileSignedTime;
    }

    public String getArbitrationResultFst() {
        return arbitrationResultFst;
    }

    public void setArbitrationResultFst(String arbitrationResultFst) {
        this.arbitrationResultFst = arbitrationResultFst;
    }

    public String getAppellor() {
        return appellor;
    }

    public void setAppellor(String appellor) {
        this.appellor = appellor;
    }

    public Date getAppellatePetitionSubmitedTime() {
        return appellatePetitionSubmitedTime;
    }

    public void setAppellatePetitionSubmitedTime(Date appellatePetitionSubmitedTime) {
        this.appellatePetitionSubmitedTime = appellatePetitionSubmitedTime;
    }

    public Date getAppellatePetitionReceivedTime() {
        return appellatePetitionReceivedTime;
    }

    public void setAppellatePetitionReceivedTime(Date appellatePetitionReceivedTime) {
        this.appellatePetitionReceivedTime = appellatePetitionReceivedTime;
    }

    public String getCourtOpenAddressSec() {
        return courtOpenAddressSec;
    }

    public void setCourtOpenAddressSec(String courtOpenAddressSec) {
        this.courtOpenAddressSec = courtOpenAddressSec;
    }

    public Date getCourtOpentimeSec2() {
        return courtOpentimeSec2;
    }

    public void setCourtOpentimeSec2(Date courtOpentimeSec2) {
        this.courtOpentimeSec2 = courtOpentimeSec2;
    }

    public String getCourtOpenAddressSec2() {
        return courtOpenAddressSec2;
    }

    public void setCourtOpenAddressSec2(String courtOpenAddressSec2) {
        this.courtOpenAddressSec2 = courtOpenAddressSec2;
    }

    public Date getFileEffectTimeSec() {
        return fileEffectTimeSec;
    }

    public void setFileEffectTimeSec(Date fileEffectTimeSec) {
        this.fileEffectTimeSec = fileEffectTimeSec;
    }

    public Date getFileSignedTimeSec() {
        return fileSignedTimeSec;
    }

    public void setFileSignedTimeSec(Date fileSignedTimeSec) {
        this.fileSignedTimeSec = fileSignedTimeSec;
    }

    public String getArbitrationResultSec() {
        return arbitrationResultSec;
    }

    public void setArbitrationResultSec(String arbitrationResultSec) {
        this.arbitrationResultSec = arbitrationResultSec;
    }

    public String getCaseNbrRetrial() {
        return caseNbrRetrial;
    }

    public void setCaseNbrRetrial(String caseNbrRetrial) {
        this.caseNbrRetrial = caseNbrRetrial;
    }

    public String getRetrialAppellor() {
        return retrialAppellor;
    }

    public void setRetrialAppellor(String retrialAppellor) {
        this.retrialAppellor = retrialAppellor;
    }

    public Date getRetrialAppellatePetitionSubmitedTime() {
        return retrialAppellatePetitionSubmitedTime;
    }

    public void setRetrialAppellatePetitionSubmitedTime(Date retrialAppellatePetitionSubmitedTime) {
        this.retrialAppellatePetitionSubmitedTime = retrialAppellatePetitionSubmitedTime;
    }

    public String getFeeReturnedAfterJudgment() {
        return feeReturnedAfterJudgment;
    }

    public void setFeeReturnedAfterJudgment(String feeReturnedAfterJudgment) {
        this.feeReturnedAfterJudgment = feeReturnedAfterJudgment;
    }

    public Date getFeeReturnedDoc2CourtTime() {
        return feeReturnedDoc2CourtTime;
    }

    public void setFeeReturnedDoc2CourtTime(Date feeReturnedDoc2CourtTime) {
        this.feeReturnedDoc2CourtTime = feeReturnedDoc2CourtTime;
    }

    public Date getFee2AccountTime() {
        return fee2AccountTime;
    }

    public void setFee2AccountTime(Date fee2AccountTime) {
        this.fee2AccountTime = fee2AccountTime;
    }

    public Date getCourtOpentimeRetrial() {
        return courtOpentimeRetrial;
    }

    public void setCourtOpentimeRetrial(Date courtOpentimeRetrial) {
        this.courtOpentimeRetrial = courtOpentimeRetrial;
    }

    public String getCourtOpenAddressRetrial() {
        return courtOpenAddressRetrial;
    }

    public void setCourtOpenAddressRetrial(String courtOpenAddressRetrial) {
        this.courtOpenAddressRetrial = courtOpenAddressRetrial;
    }

    public Date getCourtOpentimeRetrial2() {
        return courtOpentimeRetrial2;
    }

    public void setCourtOpentimeRetrial2(Date courtOpentimeRetrial2) {
        this.courtOpentimeRetrial2 = courtOpentimeRetrial2;
    }

    public String getCourtOpenAddressRetrial2() {
        return courtOpenAddressRetrial2;
    }

    public void setCourtOpenAddressRetrial2(String courtOpenAddressRetrial2) {
        this.courtOpenAddressRetrial2 = courtOpenAddressRetrial2;
    }

    public Date getFileEffectTimeRetrial() {
        return fileEffectTimeRetrial;
    }

    public void setFileEffectTimeRetrial(Date fileEffectTimeRetrial) {
        this.fileEffectTimeRetrial = fileEffectTimeRetrial;
    }

    public Date getFileSignedTimeRetrial() {
        return fileSignedTimeRetrial;
    }

    public void setFileSignedTimeRetrial(Date fileSignedTimeRetrial) {
        this.fileSignedTimeRetrial = fileSignedTimeRetrial;
    }

    public String getArbitrationResultRetrial() {
        return arbitrationResultRetrial;
    }

    public void setArbitrationResultRetrial(String arbitrationResultRetrial) {
        this.arbitrationResultRetrial = arbitrationResultRetrial;
    }

    public BigDecimal getAbamMyNoteFee() {
        return abamMyNoteFee;
    }

    public void setAbamMyNoteFee(BigDecimal abamMyNoteFee) {
        this.abamMyNoteFee = abamMyNoteFee;
    }

    public BigDecimal getAbamMyEvaluateFee() {
        return abamMyEvaluateFee;
    }

    public void setAbamMyEvaluateFee(BigDecimal abamMyEvaluateFee) {
        this.abamMyEvaluateFee = abamMyEvaluateFee;
    }

    public BigDecimal getAbamMyJudgementFee() {
        return abamMyJudgementFee;
    }

    public void setAbamMyJudgementFee(BigDecimal abamMyJudgementFee) {
        this.abamMyJudgementFee = abamMyJudgementFee;
    }

    public BigDecimal getAbamMyAPF() {
        return abamMyAPF;
    }

    public void setAbamMyAPF(BigDecimal abamMyAPF) {
        this.abamMyAPF = abamMyAPF;
    }

    public BigDecimal getAbamMyHoldFee() {
        return abamMyHoldFee;
    }

    public void setAbamMyHoldFee(BigDecimal abamMyHoldFee) {
        this.abamMyHoldFee = abamMyHoldFee;
    }

    public BigDecimal getAbamMyOtherFee() {
        return abamMyOtherFee;
    }

    public void setAbamMyOtherFee(BigDecimal abamMyOtherFee) {
        this.abamMyOtherFee = abamMyOtherFee;
    }

    public BigDecimal getAbamMyExecuteFee() {
        return abamMyExecuteFee;
    }

    public void setAbamMyExecuteFee(BigDecimal abamMyExecuteFee) {
        this.abamMyExecuteFee = abamMyExecuteFee;
    }

    public BigDecimal getAbamMyWinFee() {
        return abamMyWinFee;
    }

    public void setAbamMyWinFee(BigDecimal abamMyWinFee) {
        this.abamMyWinFee = abamMyWinFee;
    }

    public Date getApplyPropertyProtectTime() {
        return applyPropertyProtectTime;
    }

    public void setApplyPropertyProtectTime(Date applyPropertyProtectTime) {
        this.applyPropertyProtectTime = applyPropertyProtectTime;
    }

    public String getPropertyProtectType() {
        return propertyProtectType;
    }

    public void setPropertyProtectType(String propertyProtectType) {
        this.propertyProtectType = propertyProtectType;
    }

    public Date getTakePropertyProtectTime() {
        return takePropertyProtectTime;
    }

    public void setTakePropertyProtectTime(Date takePropertyProtectTime) {
        this.takePropertyProtectTime = takePropertyProtectTime;
    }

    public String getApplyPropertyProtectStatus() {
        return applyPropertyProtectStatus;
    }

    public void setApplyPropertyProtectStatus(String applyPropertyProtectStatus) {
        this.applyPropertyProtectStatus = applyPropertyProtectStatus;
    }

    public String getPropertyProtectCarUnderControl() {
        return propertyProtectCarUnderControl;
    }

    public void setPropertyProtectCarUnderControl(String propertyProtectCarUnderControl) {
        this.propertyProtectCarUnderControl = propertyProtectCarUnderControl;
    }

    public Date getPropertyProtectStartTime() {
        return propertyProtectStartTime;
    }

    public void setPropertyProtectStartTime(Date propertyProtectStartTime) {
        this.propertyProtectStartTime = propertyProtectStartTime;
    }

    public Date getPropertyProtectEndTime() {
        return propertyProtectEndTime;
    }

    public void setPropertyProtectEndTime(Date propertyProtectEndTime) {
        this.propertyProtectEndTime = propertyProtectEndTime;
    }

    public Date getExecuteMoney2AccountTime() {
        return executeMoney2AccountTime;
    }

    public void setExecuteMoney2AccountTime(Date executeMoney2AccountTime) {
        this.executeMoney2AccountTime = executeMoney2AccountTime;
    }

    public Date getExecuteArbitrationForceTime() {
        return executeArbitrationForceTime;
    }

    public void setExecuteArbitrationForceTime(Date executeArbitrationForceTime) {
        this.executeArbitrationForceTime = executeArbitrationForceTime;
    }

    public Date getExecuteJudgementTime() {
        return executeJudgementTime;
    }

    public void setExecuteJudgementTime(Date executeJudgementTime) {
        this.executeJudgementTime = executeJudgementTime;
    }

    public Date getExecuteAdjustPaymentTime() {
        return executeAdjustPaymentTime;
    }

    public void setExecuteAdjustPaymentTime(Date executeAdjustPaymentTime) {
        this.executeAdjustPaymentTime = executeAdjustPaymentTime;
    }

    public Date getExecutePayment2BorrowerAccountTime() {
        return executePayment2BorrowerAccountTime;
    }

    public void setExecutePayment2BorrowerAccountTime(Date executePayment2BorrowerAccountTime) {
        this.executePayment2BorrowerAccountTime = executePayment2BorrowerAccountTime;
    }

    public String getExecuteAdjustContent() {
        return executeAdjustContent;
    }

    public void setExecuteAdjustContent(String executeAdjustContent) {
        this.executeAdjustContent = executeAdjustContent;
    }

    public String getExecuteResult() {
        return executeResult;
    }

    public void setExecuteResult(String executeResult) {
        this.executeResult = executeResult;
    }

    public Date getPaymentTime() {
        return paymentTime;
    }

    public void setPaymentTime(Date paymentTime) {
        this.paymentTime = paymentTime;
    }

    public BigDecimal getPaymentAmount() {
        return paymentAmount;
    }

    public void setPaymentAmount(BigDecimal paymentAmount) {
        this.paymentAmount = paymentAmount;
    }

    public Integer getPaymentReturnDays() {
        return paymentReturnDays;
    }

    public void setPaymentReturnDays(Integer paymentReturnDays) {
        this.paymentReturnDays = paymentReturnDays;
    }

    public String getOperatorLawyerName() {
        return operatorLawyerName;
    }

    public void setOperatorLawyerName(String operatorLawyerName) {
        this.operatorLawyerName = operatorLawyerName;
    }

    public String getOperatorLawyerTel() {
        return operatorLawyerTel;
    }

    public void setOperatorLawyerTel(String operatorLawyerTel) {
        this.operatorLawyerTel = operatorLawyerTel;
    }

    public String getOperatorLawyerAssistantName() {
        return operatorLawyerAssistantName;
    }

    public void setOperatorLawyerAssistantName(String operatorLawyerAssistantName) {
        this.operatorLawyerAssistantName = operatorLawyerAssistantName;
    }

    public String getOperatorLawyerAssistantTel() {
        return operatorLawyerAssistantTel;
    }

    public void setOperatorLawyerAssistantTel(String operatorLawyerAssistantTel) {
        this.operatorLawyerAssistantTel = operatorLawyerAssistantTel;
    }

    public String getOperatorSpecialistName() {
        return operatorSpecialistName;
    }

    public void setOperatorSpecialistName(String operatorSpecialistName) {
        this.operatorSpecialistName = operatorSpecialistName;
    }

    public String getOperatorSpecialistTel() {
        return operatorSpecialistTel;
    }

    public void setOperatorSpecialistTel(String operatorSpecialistTel) {
        this.operatorSpecialistTel = operatorSpecialistTel;
    }

    public String getOperatorNote() {
        return operatorNote;
    }

    public void setOperatorNote(String operatorNote) {
        this.operatorNote = operatorNote;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public Date getModifyDate() {
        return modifyDate;
    }

    public void setModifyDate(Date modifyDate) {
        this.modifyDate = modifyDate;
    }

    public String getModifyUser() {
        return modifyUser;
    }

    public void setModifyUser(String modifyUser) {
        this.modifyUser = modifyUser;
    }

    public String getHasContractOrig() {
        return hasContractOrig;
    }

    public void setHasContractOrig(String hasContractOrig) {
        this.hasContractOrig = hasContractOrig;
    }

    public String getHasContractCopy() {
        return hasContractCopy;
    }

    public void setHasContractCopy(String hasContractCopy) {
        this.hasContractCopy = hasContractCopy;
    }

    public String getHasVehicleCertOrig() {
        return hasVehicleCertOrig;
    }

    public void setHasVehicleCertOrig(String hasVehicleCertOrig) {
        this.hasVehicleCertOrig = hasVehicleCertOrig;
    }

    public String getHasVehicleCertCopy() {
        return hasVehicleCertCopy;
    }

    public void setHasVehicleCertCopy(String hasVehicleCertCopy) {
        this.hasVehicleCertCopy = hasVehicleCertCopy;
    }

    public String getHasTransferVoucher() {
        return hasTransferVoucher;
    }

    public void setHasTransferVoucher(String hasTransferVoucher) {
        this.hasTransferVoucher = hasTransferVoucher;
    }
}
