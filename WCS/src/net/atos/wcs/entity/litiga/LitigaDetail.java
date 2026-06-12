package net.atos.wcs.entity.litiga;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.HashSet;
import java.util.Set;

public class LitigaDetail implements java.io.Serializable
{
	private static final long serialVersionUID = -269980146127046327L;

	// Fields
	private String caseId;// 案件
	private String lawsuitSn; // 案件编号
	private String lawStep; // 诉讼阶段
	private String outsourcingEvent;// 外包事项

	private String caseNbrFst;// 一审案号
	private java.util.Date courtOpentimeFst;// 一审：第一次开庭日期
	private java.util.Date courtOpentimeFst2;// 一审：第二次开庭日期
	private String courtOpenAddressFst;// 一审：第一次开庭地点
	private String courtOpenAddressFst2;// 一审：第二次开庭地点

	private String caseNbrSec;// 二审案号
	private java.util.Date courtOpentimeSec;// 二审：第一次开庭日期
	private java.util.Date courtOpentimeSec2;// 二审：第二次开庭日期
	private String courtOpenAddressSec;// 二审：第一次开庭地点
	private String courtOpenAddressSec2;// 二审：第二次开庭地点

	private String caseNbrRetrial;// 再审案号
	private java.util.Date courtOpentimeRetrial;// 再审：第一次开庭日期
	private java.util.Date courtOpentimeRetrial2;// 再审：第二次开庭日期
	private String courtOpenAddressRetrial;// 再审：第一次开庭地点
	private String courtOpenAddressRetrial2;// 再审：第二次开庭地点

	// 债权主张
	private Date advocateTime;// 提交债权主张日期
	private String appointArbitration;// 合同是否约定仲裁
	private Date advocateResultTime; // 债权主张结果日期
	private Date collDocTime;// 提交收款材料日期
	private Date fee2MyAccountTime;// 款项到达GSAFC账户日期
	private Date fee2SystemTime;// 款项收入系统日期
	private String advocateResult;// 债权主张结果

	// 一审/仲裁相关信息
	private Date docs2CourtTime;// 诉讼/仲裁材料提交法院/仲裁委员会日期
	private String arbitrationMoney;// 诉讼/仲裁标的额
	private BigDecimal arbitrationPrincipal;// 诉讼/仲裁本金
	private BigDecimal arbitrationInterest;// 诉讼/仲裁利息
	private BigDecimal arbitrationPenalty;// 诉讼/仲裁罚息
	private BigDecimal arbitrationFee;// 诉讼/仲裁费用
	private Date caseDataTime;// 取数日期
	private Date caseAcceptedTime;// 案件受理日期
	private Date otherArbitrationTime;// 其他裁定日期
	private Date adjustTime;// 调解日期
	private Date judgmentTime;// 判决/裁决日期
	private String judgmentResult;// 判决/裁决结果
	private String adjustResult;// 调解结果
	private String otherArbitrationResult;// 其他裁定内容
	private Date adjustFinalPaymentTime;// 调解最后还款日期
	private Date adjustFirstPaymentTime;// 调解第一次还款日期
	private Date fileEffectTime;// 裁判文书生效日期
	private Date fileSignedTime;// 签收裁判文书日期
	private String arbitrationResultFst;// 一审仲裁明细

	// 二审
	private String appellor;// 上诉人
	private Date appellatePetitionSubmitedTime;// 提交上诉状日期
	private Date appellatePetitionReceivedTime;// 收到上诉状日期
	private Date fileEffectTimeSec;// 裁判文书生效日期
	private Date fileSignedTimeSec;// 裁判签收日期
	private String arbitrationResultSec;// 二审判决内容

	// 再审
	private String retrialAppellor;// 再审申请人
	private Date retrialAppellatePetitionSubmitedTime;// 提交/收到再审申请书日期
	private String feeReturnedAfterJudgment;// 判决后需退诉讼费金额
	private Date feeReturnedDoc2CourtTime;// 退费申请提交法院时间
	private Date fee2AccountTime;// 诉讼费退费入账时间
	private Date fileEffectTimeRetrial;// 再审裁决生效日期
	private Date fileSignedTimeRetrial;// 再审裁决签收日期
	private String arbitrationResultRetrial;// 再审结果

	// 裁决结果
	private BigDecimal abamMyNoteFee;// 裁决我司承担的公告费
	private BigDecimal abamMyEvaluateFee;// 裁决我司承担的评估费
	private BigDecimal abamMyJudgementFee;// 裁决我司承担的诉讼/仲裁费
	private BigDecimal abamMyAPF;// 裁决我司承担的鉴定费
	private BigDecimal abamMyHoldFee;// 裁决我司承担的保全费
	private BigDecimal abamMyOtherFee;// 裁决我司承担的其他费用
	private BigDecimal abamMyExecuteFee;// 裁决我司承担的执行费
	private BigDecimal abamMyWinFee;// 裁决我司胜诉金额

	// 财产保全相关信息
	private Date applyPropertyProtectTime;// 申请财产保全日期
	private String propertyProtectType;// 财产保全类型
	private Date takePropertyProtectTime;// 采取保全措施时间
	private String applyPropertyProtectStatus;// 申请财产保全情况
	private String propertyProtectCarUnderControl;// 车辆是否已被我司控制
	private Date propertyProtectStartTime;// 财产保全开始日期
	private Date propertyProtectEndTime;// 财产保全结束日期

	// 执行相关信息
	private String executeCaseNbr; // 执行案号
	private Date executeMoney2AccountTime;// 执行回款入对公账户日期
	private Date executeArbitrationForceTime;// 仲裁裁决书申请强制执行日期
	private Date executeJudgementTime;// 执行裁定日期
	private Date executeAdjustPaymentTime;// 执行和解最后还款日期
	private Date executePayment2BorrowerAccountTime;// 执行回款调入借款人账户日期
	private String executeAdjustContent;// 执行和解内容
	private String executeResult;// 执行结果

	// 还款情况
	private Date paymentTime;// 还款日期
	private BigDecimal paymentAmount;// 还款金额
	private Integer paymentReturnDays;// 回收需要天数

	// 经办人员信息
	private String operatorLawyerName;// 经办律师名字
	private String operatorLawyerTel;// 经办律师电话
	private String operatorLawyerAssistantName;// 经办律师助理名字
	private String operatorLawyerAssistantTel;// 经办律师助理电话
	private String operatorSpecialistName;// 我司经办人员姓名
	private String operatorSpecialistTel;// 我司经办人员联系方式
	private String operatorNote;// 备注

	private java.util.Date createDate;
	private String createUser;
	private java.util.Date ModifyDate;
	private String modifyUser;

	private Set lawFees = new HashSet(0);
	private Set lawEstimates = new HashSet(0);
	private Set lawCourts = new HashSet(0);

	private String hasContractOrig;//贷款合同（原件）
	private String hasContractCopy;//贷款合同（扫描件）
	private String hasVehicleCertOrig;//车辆登记证（原件）
	private String hasVehicleCertCopy;//车辆登记证（扫描件）
	private String hasTransferVoucher;//划款凭证（原件）

	public String getCaseId()
	{
		return this.caseId;
	}

	public void setCaseId(String caseId)
	{
		this.caseId = caseId;
	}

	public String getLawsuitSn()
	{
		return this.lawsuitSn;
	}

	public void setLawsuitSn(String lawsuitSn)
	{
		this.lawsuitSn = lawsuitSn;
	}

	public Date getAdvocateTime()
	{
		return this.advocateTime;
	}

	public void setAdvocateTime(Date advocateTime)
	{
		this.advocateTime = advocateTime;
	}

	public String getCaseNbrFst()
	{
		return this.caseNbrFst;
	}

	public void setCaseNbrFst(String caseNbrFst)
	{
		this.caseNbrFst = caseNbrFst;
	}

	public Date getAdjustTime()
	{
		return this.adjustTime;
	}

	public void setAdjustTime(Date adjustTime)
	{
		this.adjustTime = adjustTime;
	}

	public String getLawStep()
	{
		return this.lawStep;
	}

	public void setLawStep(String lawStep)
	{
		this.lawStep = lawStep;
	}

	public String getOutsourcingEvent()
	{
		return outsourcingEvent;
	}

	public void setOutsourcingEvent(String outsourcingEvent)
	{
		this.outsourcingEvent = outsourcingEvent;
	}

	public String getCaseNbrSec()
	{
		return this.caseNbrSec;
	}

	public void setCaseNbrSec(String caseNbrSec)
	{
		this.caseNbrSec = caseNbrSec;
	}

	public String getExecuteCaseNbr()
	{
		return this.executeCaseNbr;
	}

	public void setExecuteCaseNbr(String executeCaseNbr)
	{
		this.executeCaseNbr = executeCaseNbr;
	}

	public Set getLawFees()
	{
		return lawFees;
	}

	public void setLawFees(Set lawFees)
	{
		this.lawFees = lawFees;
	}

	public Set getLawEstimates()
	{
		return lawEstimates;
	}

	public void setLawEstimates(Set lawEstimates)
	{
		this.lawEstimates = lawEstimates;
	}

	public Set getLawCourts()
	{
		return lawCourts;
	}

	public void setLawCourts(Set lawCourts)
	{
		this.lawCourts = lawCourts;
	}

	public java.util.Date getCourtOpentimeFst()
	{
		return courtOpentimeFst;
	}

	public void setCourtOpentimeFst(java.util.Date courtOpentimeFst)
	{
		this.courtOpentimeFst = courtOpentimeFst;
	}

	public java.util.Date getCourtOpentimeFst2()
	{
		return courtOpentimeFst2;
	}

	public void setCourtOpentimeFst2(java.util.Date courtOpentimeFst2)
	{
		this.courtOpentimeFst2 = courtOpentimeFst2;
	}

	public java.util.Date getCourtOpentimeSec()
	{
		return courtOpentimeSec;
	}

	public void setCourtOpentimeSec(java.util.Date courtOpentimeSec)
	{
		this.courtOpentimeSec = courtOpentimeSec;
	}

	public String getAppointArbitration()
	{
		return appointArbitration;
	}

	public void setAppointArbitration(String appointArbitration)
	{
		this.appointArbitration = appointArbitration;
	}

	public Date getAdvocateResultTime()
	{
		return advocateResultTime;
	}

	public void setAdvocateResultTime(Date advocateResultTime)
	{
		this.advocateResultTime = advocateResultTime;
	}

	public Date getCollDocTime()
	{
		return collDocTime;
	}

	public void setCollDocTime(Date collDocTime)
	{
		this.collDocTime = collDocTime;
	}

	public Date getFee2MyAccountTime()
	{
		return fee2MyAccountTime;
	}

	public void setFee2MyAccountTime(Date fee2MyAccountTime)
	{
		this.fee2MyAccountTime = fee2MyAccountTime;
	}

	public Date getFee2SystemTime()
	{
		return fee2SystemTime;
	}

	public void setFee2SystemTime(Date fee2SystemTime)
	{
		this.fee2SystemTime = fee2SystemTime;
	}

	public String getAdvocateResult()
	{
		return advocateResult;
	}

	public void setAdvocateResult(String advocateResult)
	{
		this.advocateResult = advocateResult;
	}

	public Date getDocs2CourtTime()
	{
		return docs2CourtTime;
	}

	public void setDocs2CourtTime(Date docs2CourtTime)
	{
		this.docs2CourtTime = docs2CourtTime;
	}

	public String getArbitrationMoney()
	{
		return arbitrationMoney;
	}

	public void setArbitrationMoney(String arbitrationMoney)
	{
		this.arbitrationMoney = arbitrationMoney;
	}

	public BigDecimal getArbitrationPrincipal()
	{
		return arbitrationPrincipal;
	}

	public void setArbitrationPrincipal(BigDecimal arbitrationPrincipal)
	{
		this.arbitrationPrincipal = arbitrationPrincipal;
	}

	public BigDecimal getArbitrationInterest()
	{
		return arbitrationInterest;
	}

	public void setArbitrationInterest(BigDecimal arbitrationInterest)
	{
		this.arbitrationInterest = arbitrationInterest;
	}

	public BigDecimal getArbitrationPenalty()
	{
		return arbitrationPenalty;
	}

	public void setArbitrationPenalty(BigDecimal arbitrationPenalty)
	{
		this.arbitrationPenalty = arbitrationPenalty;
	}

	public BigDecimal getArbitrationFee()
	{
		return arbitrationFee;
	}

	public void setArbitrationFee(BigDecimal arbitrationFee)
	{
		this.arbitrationFee = arbitrationFee;
	}

	public Date getCaseDataTime()
	{
		return caseDataTime;
	}

	public void setCaseDataTime(Date caseDataTime)
	{
		this.caseDataTime = caseDataTime;
	}

	public Date getCaseAcceptedTime()
	{
		return caseAcceptedTime;
	}

	public void setCaseAcceptedTime(Date caseAcceptedTime)
	{
		this.caseAcceptedTime = caseAcceptedTime;
	}

	public String getCourtOpenAddressFst()
	{
		return courtOpenAddressFst;
	}

	public void setCourtOpenAddressFst(String courtOpenAddressFst)
	{
		this.courtOpenAddressFst = courtOpenAddressFst;
	}

	public String getCourtOpenAddressFst2()
	{
		return courtOpenAddressFst2;
	}

	public void setCourtOpenAddressFst2(String courtOpenAddressFst2)
	{
		this.courtOpenAddressFst2 = courtOpenAddressFst2;
	}

	public Date getOtherArbitrationTime()
	{
		return otherArbitrationTime;
	}

	public void setOtherArbitrationTime(Date otherArbitrationTime)
	{
		this.otherArbitrationTime = otherArbitrationTime;
	}

	public Date getJudgmentTime()
	{
		return judgmentTime;
	}

	public void setJudgmentTime(Date judgmentTime)
	{
		this.judgmentTime = judgmentTime;
	}

	public String getJudgmentResult()
	{
		return judgmentResult;
	}

	public void setJudgmentResult(String judgmentResult)
	{
		this.judgmentResult = judgmentResult;
	}

	public String getAdjustResult()
	{
		return adjustResult;
	}

	public void setAdjustResult(String adjustResult)
	{
		this.adjustResult = adjustResult;
	}

	public String getOtherArbitrationResult()
	{
		return otherArbitrationResult;
	}

	public void setOtherArbitrationResult(String otherArbitrationResult)
	{
		this.otherArbitrationResult = otherArbitrationResult;
	}

	public Date getAdjustFinalPaymentTime()
	{
		return adjustFinalPaymentTime;
	}

	public void setAdjustFinalPaymentTime(Date adjustFinalPaymentTime)
	{
		this.adjustFinalPaymentTime = adjustFinalPaymentTime;
	}

	public Date getAdjustFirstPaymentTime()
	{
		return adjustFirstPaymentTime;
	}

	public void setAdjustFirstPaymentTime(Date adjustFirstPaymentTime)
	{
		this.adjustFirstPaymentTime = adjustFirstPaymentTime;
	}

	public Date getFileEffectTime()
	{
		return fileEffectTime;
	}

	public void setFileEffectTime(Date fileEffectTime)
	{
		this.fileEffectTime = fileEffectTime;
	}

	public Date getFileSignedTime()
	{
		return fileSignedTime;
	}

	public void setFileSignedTime(Date fileSignedTime)
	{
		this.fileSignedTime = fileSignedTime;
	}

	public String getArbitrationResultFst()
	{
		return arbitrationResultFst;
	}

	public void setArbitrationResultFst(String arbitrationResultFst)
	{
		this.arbitrationResultFst = arbitrationResultFst;
	}

	public String getAppellor()
	{
		return appellor;
	}

	public void setAppellor(String appellor)
	{
		this.appellor = appellor;
	}

	public Date getAppellatePetitionSubmitedTime()
	{
		return appellatePetitionSubmitedTime;
	}

	public void setAppellatePetitionSubmitedTime(
			Date appellatePetitionSubmitedTime)
	{
		this.appellatePetitionSubmitedTime = appellatePetitionSubmitedTime;
	}

	public Date getAppellatePetitionReceivedTime()
	{
		return appellatePetitionReceivedTime;
	}

	public void setAppellatePetitionReceivedTime(
			Date appellatePetitionReceivedTime)
	{
		this.appellatePetitionReceivedTime = appellatePetitionReceivedTime;
	}

	public String getCourtOpenAddressSec()
	{
		return courtOpenAddressSec;
	}

	public void setCourtOpenAddressSec(String courtOpenAddressSec)
	{
		this.courtOpenAddressSec = courtOpenAddressSec;
	}

	public java.util.Date getCourtOpentimeSec2()
	{
		return courtOpentimeSec2;
	}

	public void setCourtOpentimeSec2(java.util.Date courtOpentimeSec2)
	{
		this.courtOpentimeSec2 = courtOpentimeSec2;
	}

	public String getCourtOpenAddressSec2()
	{
		return courtOpenAddressSec2;
	}

	public void setCourtOpenAddressSec2(String courtOpenAddressSec2)
	{
		this.courtOpenAddressSec2 = courtOpenAddressSec2;
	}

	public Date getFileEffectTimeSec()
	{
		return fileEffectTimeSec;
	}

	public void setFileEffectTimeSec(Date fileEffectTimeSec)
	{
		this.fileEffectTimeSec = fileEffectTimeSec;
	}

	public Date getFileSignedTimeSec()
	{
		return fileSignedTimeSec;
	}

	public void setFileSignedTimeSec(Date fileSignedTimeSec)
	{
		this.fileSignedTimeSec = fileSignedTimeSec;
	}

	public String getArbitrationResultSec()
	{
		return arbitrationResultSec;
	}

	public void setArbitrationResultSec(String arbitrationResultSec)
	{
		this.arbitrationResultSec = arbitrationResultSec;
	}

	public String getCaseNbrRetrial()
	{
		return caseNbrRetrial;
	}

	public void setCaseNbrRetrial(String caseNbrRetrial)
	{
		this.caseNbrRetrial = caseNbrRetrial;
	}

	public String getRetrialAppellor()
	{
		return retrialAppellor;
	}

	public void setRetrialAppellor(String retrialAppellor)
	{
		this.retrialAppellor = retrialAppellor;
	}

	public Date getRetrialAppellatePetitionSubmitedTime()
	{
		return retrialAppellatePetitionSubmitedTime;
	}

	public void setRetrialAppellatePetitionSubmitedTime(
			Date retrialAppellatePetitionSubmitedTime)
	{
		this.retrialAppellatePetitionSubmitedTime = retrialAppellatePetitionSubmitedTime;
	}

	public String getFeeReturnedAfterJudgment()
	{
		return feeReturnedAfterJudgment;
	}

	public void setFeeReturnedAfterJudgment(String feeReturnedAfterJudgment)
	{
		this.feeReturnedAfterJudgment = feeReturnedAfterJudgment;
	}

	public Date getFeeReturnedDoc2CourtTime()
	{
		return feeReturnedDoc2CourtTime;
	}

	public void setFeeReturnedDoc2CourtTime(Date feeReturnedDoc2CourtTime)
	{
		this.feeReturnedDoc2CourtTime = feeReturnedDoc2CourtTime;
	}

	public Date getFee2AccountTime()
	{
		return fee2AccountTime;
	}

	public void setFee2AccountTime(Date fee2AccountTime)
	{
		this.fee2AccountTime = fee2AccountTime;
	}

	public java.util.Date getCourtOpentimeRetrial()
	{
		return courtOpentimeRetrial;
	}

	public void setCourtOpentimeRetrial(java.util.Date courtOpentimeRetrial)
	{
		this.courtOpentimeRetrial = courtOpentimeRetrial;
	}

	public String getCourtOpenAddressRetrial()
	{
		return courtOpenAddressRetrial;
	}

	public void setCourtOpenAddressRetrial(String courtOpenAddressRetrial)
	{
		this.courtOpenAddressRetrial = courtOpenAddressRetrial;
	}

	public java.util.Date getCourtOpentimeRetrial2()
	{
		return courtOpentimeRetrial2;
	}

	public void setCourtOpentimeRetrial2(java.util.Date courtOpentimeRetrial2)
	{
		this.courtOpentimeRetrial2 = courtOpentimeRetrial2;
	}

	public String getCourtOpenAddressRetrial2()
	{
		return courtOpenAddressRetrial2;
	}

	public void setCourtOpenAddressRetrial2(String courtOpenAddressRetrial2)
	{
		this.courtOpenAddressRetrial2 = courtOpenAddressRetrial2;
	}

	public Date getFileEffectTimeRetrial()
	{
		return fileEffectTimeRetrial;
	}

	public void setFileEffectTimeRetrial(Date fileEffectTimeRetrial)
	{
		this.fileEffectTimeRetrial = fileEffectTimeRetrial;
	}

	public Date getFileSignedTimeRetrial()
	{
		return fileSignedTimeRetrial;
	}

	public void setFileSignedTimeRetrial(Date fileSignedTimeRetrial)
	{
		this.fileSignedTimeRetrial = fileSignedTimeRetrial;
	}

	public String getArbitrationResultRetrial()
	{
		return arbitrationResultRetrial;
	}

	public void setArbitrationResultRetrial(String arbitrationResultRetrial)
	{
		this.arbitrationResultRetrial = arbitrationResultRetrial;
	}

	public BigDecimal getAbamMyNoteFee()
	{
		return abamMyNoteFee;
	}

	public void setAbamMyNoteFee(BigDecimal abamMyNoteFee)
	{
		this.abamMyNoteFee = abamMyNoteFee;
	}

	public BigDecimal getAbamMyEvaluateFee()
	{
		return abamMyEvaluateFee;
	}

	public void setAbamMyEvaluateFee(BigDecimal abamMyEvaluateFee)
	{
		this.abamMyEvaluateFee = abamMyEvaluateFee;
	}

	public BigDecimal getAbamMyJudgementFee()
	{
		return abamMyJudgementFee;
	}

	public void setAbamMyJudgementFee(BigDecimal abamMyJudgementFee)
	{
		this.abamMyJudgementFee = abamMyJudgementFee;
	}

	public BigDecimal getAbamMyAPF()
	{
		return abamMyAPF;
	}

	public void setAbamMyAPF(BigDecimal abamMyAPF)
	{
		this.abamMyAPF = abamMyAPF;
	}

	public BigDecimal getAbamMyHoldFee()
	{
		return abamMyHoldFee;
	}

	public void setAbamMyHoldFee(BigDecimal abamMyHoldFee)
	{
		this.abamMyHoldFee = abamMyHoldFee;
	}

	public BigDecimal getAbamMyOtherFee()
	{
		return abamMyOtherFee;
	}

	public void setAbamMyOtherFee(BigDecimal abamMyOtherFee)
	{
		this.abamMyOtherFee = abamMyOtherFee;
	}

	public BigDecimal getAbamMyExecuteFee()
	{
		return abamMyExecuteFee;
	}

	public void setAbamMyExecuteFee(BigDecimal abamMyExecuteFee)
	{
		this.abamMyExecuteFee = abamMyExecuteFee;
	}

	public BigDecimal getAbamMyWinFee()
	{
		return abamMyWinFee;
	}

	public void setAbamMyWinFee(BigDecimal abamMyWinFee)
	{
		this.abamMyWinFee = abamMyWinFee;
	}

	public Date getApplyPropertyProtectTime()
	{
		return applyPropertyProtectTime;
	}

	public void setApplyPropertyProtectTime(Date applyPropertyProtectTime)
	{
		this.applyPropertyProtectTime = applyPropertyProtectTime;
	}

	public String getPropertyProtectType()
	{
		return propertyProtectType;
	}

	public void setPropertyProtectType(String propertyProtectType)
	{
		this.propertyProtectType = propertyProtectType;
	}

	public Date getTakePropertyProtectTime()
	{
		return takePropertyProtectTime;
	}

	public void setTakePropertyProtectTime(Date takePropertyProtectTime)
	{
		this.takePropertyProtectTime = takePropertyProtectTime;
	}

	public String getApplyPropertyProtectStatus()
	{
		return applyPropertyProtectStatus;
	}

	public void setApplyPropertyProtectStatus(String applyPropertyProtectStatus)
	{
		this.applyPropertyProtectStatus = applyPropertyProtectStatus;
	}

	public String getPropertyProtectCarUnderControl()
	{
		return propertyProtectCarUnderControl;
	}

	public void setPropertyProtectCarUnderControl(
			String propertyProtectCarUnderControl)
	{
		this.propertyProtectCarUnderControl = propertyProtectCarUnderControl;
	}

	public Date getPropertyProtectStartTime()
	{
		return propertyProtectStartTime;
	}

	public void setPropertyProtectStartTime(Date propertyProtectStartTime)
	{
		this.propertyProtectStartTime = propertyProtectStartTime;
	}

	public Date getPropertyProtectEndTime()
	{
		return propertyProtectEndTime;
	}

	public void setPropertyProtectEndTime(Date propertyProtectEndTime)
	{
		this.propertyProtectEndTime = propertyProtectEndTime;
	}

	public Date getExecuteMoney2AccountTime()
	{
		return executeMoney2AccountTime;
	}

	public void setExecuteMoney2AccountTime(Date executeMoney2AccountTime)
	{
		this.executeMoney2AccountTime = executeMoney2AccountTime;
	}

	public Date getExecuteArbitrationForceTime()
	{
		return executeArbitrationForceTime;
	}

	public void setExecuteArbitrationForceTime(Date executeArbitrationForceTime)
	{
		this.executeArbitrationForceTime = executeArbitrationForceTime;
	}

	public Date getExecuteJudgementTime()
	{
		return executeJudgementTime;
	}

	public void setExecuteJudgementTime(Date executeJudgementTime)
	{
		this.executeJudgementTime = executeJudgementTime;
	}

	public Date getExecuteAdjustPaymentTime()
	{
		return executeAdjustPaymentTime;
	}

	public void setExecuteAdjustPaymentTime(Date executeAdjustPaymentTime)
	{
		this.executeAdjustPaymentTime = executeAdjustPaymentTime;
	}

	public Date getExecutePayment2BorrowerAccountTime()
	{
		return executePayment2BorrowerAccountTime;
	}

	public void setExecutePayment2BorrowerAccountTime(
			Date executePayment2BorrowerAccountTime)
	{
		this.executePayment2BorrowerAccountTime = executePayment2BorrowerAccountTime;
	}

	public String getExecuteAdjustContent()
	{
		return executeAdjustContent;
	}

	public void setExecuteAdjustContent(String executeAdjustContent)
	{
		this.executeAdjustContent = executeAdjustContent;
	}

	public String getExecuteResult()
	{
		return executeResult;
	}

	public void setExecuteResult(String executeResult)
	{
		this.executeResult = executeResult;
	}

	public Date getPaymentTime()
	{
		return paymentTime;
	}

	public void setPaymentTime(Date paymentTime)
	{
		this.paymentTime = paymentTime;
	}

	public BigDecimal getPaymentAmount()
	{
		return paymentAmount;
	}

	public void setPaymentAmount(BigDecimal paymentAmount)
	{
		this.paymentAmount = paymentAmount;
	}

	public Integer getPaymentReturnDays()
	{
		return paymentReturnDays;
	}

	public void setPaymentReturnDays(Integer paymentReturnDays)
	{
		this.paymentReturnDays = paymentReturnDays;
	}

	public String getOperatorLawyerName()
	{
		return operatorLawyerName;
	}

	public void setOperatorLawyerName(String operatorLawyerName)
	{
		this.operatorLawyerName = operatorLawyerName;
	}

	public String getOperatorLawyerTel()
	{
		return operatorLawyerTel;
	}

	public void setOperatorLawyerTel(String operatorLawyerTel)
	{
		this.operatorLawyerTel = operatorLawyerTel;
	}

	public String getOperatorLawyerAssistantName()
	{
		return operatorLawyerAssistantName;
	}

	public void setOperatorLawyerAssistantName(
			String operatorLawyerAssistantName)
	{
		this.operatorLawyerAssistantName = operatorLawyerAssistantName;
	}

	public String getOperatorLawyerAssistantTel()
	{
		return operatorLawyerAssistantTel;
	}

	public void setOperatorLawyerAssistantTel(String operatorLawyerAssistantTel)
	{
		this.operatorLawyerAssistantTel = operatorLawyerAssistantTel;
	}

	public String getOperatorSpecialistName()
	{
		return operatorSpecialistName;
	}

	public void setOperatorSpecialistName(String operatorSpecialistName)
	{
		this.operatorSpecialistName = operatorSpecialistName;
	}

	public String getOperatorSpecialistTel()
	{
		return operatorSpecialistTel;
	}

	public void setOperatorSpecialistTel(String operatorSpecialistTel)
	{
		this.operatorSpecialistTel = operatorSpecialistTel;
	}

	public String getOperatorNote()
	{
		return operatorNote;
	}

	public void setOperatorNote(String operatorNote)
	{
		this.operatorNote = operatorNote;
	}

	public java.util.Date getCreateDate()
	{
		return createDate;
	}

	public void setCreateDate(java.util.Date createDate)
	{
		this.createDate = createDate;
	}

	public String getCreateUser()
	{
		return createUser;
	}

	public void setCreateUser(String createUser)
	{
		this.createUser = createUser;
	}

	public java.util.Date getModifyDate()
	{
		return ModifyDate;
	}

	public void setModifyDate(java.util.Date modifyDate)
	{
		ModifyDate = modifyDate;
	}

	public String getModifyUser()
	{
		return modifyUser;
	}

	public void setModifyUser(String modifyUser)
	{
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