package net.atos.wcs.entity.field;

import java.sql.Timestamp;

/**
 * CfvResult entity. @author MyEclipse Persistence Tools
 */

public class CfvResult implements java.io.Serializable {

	// Fields

	private String caseId;
	private String cfvUserId;
	private Double odAmountWhenAlloc;
	private Integer odDaysWhenAlloc;
	private String custMobileVerifyRslt;
	private String custHmPhoneVerifyRslt;
	private String custWkPhoneVerifyRslt;
	private String coAplcMobileVerifyRslt;
	private String coAplcHmPhoneVerifyRslt;
	private String coAplcWkPhoneVerifyRslt;
	private String guarantorMobileVerifyRslt;
	private String guarantorHmPhoneVerifyRslt;
	private String guarantorWkPhoneVerifyRslt;
	private String parentMobileVerifyRslt;
	private String parentHmPhoneVerifyRslt;
	private String parentWkPhoneVerifyRslt;
	private String otherMobilesVerifyRslt;
	private String otherHmPhoneVerifyRslt;
	private String otherWkPhoneVerifyRslt;
	private String addtnlStatusOnGmap;
	private String custAddrConfirmedOnPhone;
	private String custAddrConfirmedOnCfv;
	private String custLivesInTheAddr;
	private String metCustAtTheAddr;
	private String custLivedInTheAddr;
	private String aplcWkAddrConfirmedOnCfv;
	private String coAplcWkAddrCfmOnCfv;
	private String aplcParentHmAddrCollected;
	private String aplcParentWkAddrCollected;
	private String coAplcParentHmAddrClct;
	private String coAplcParentWkAddrClct;
	private String guarantorHmAddrConfirmed;
	private String guarantorWkAddrConfirmed;
	private String guarantorContacted;
	private String otherContactsHmAddrClct;
	private String otherContactsWkAddrClct;
	private String addrOtherInfo;
	private String maritalStatus;
	private Short peopleInFamily;
	private String customerSituation;
	private Double aplcSalary;
	private Double coAplcSalary;
	private String housingStatus;
	private Double monthlyOutgo4OtherLoan;
	private Double monthlyAvaiIncome;
	private Double monthlyOutgo4Gsafc;
	private String custType4PhPtp;
	private String custPtpOnPhone;
	private String custType4CfvPtp;
	private String custPtpOnCfv;
	private String custRefusedToPay;
	private Timestamp ptpDueDate;
	private Double ptpAmount;
	private String carAtHmAddr;
	private String carAtWkAddr;
	private String carIsInHandOfDebtor;
	private String carSituation;
	private Integer days3rdPartyCtrlCar;
	private String cfvLocatedCar;
	private String cfvCfmStickGps;
	private String cfvConfirmedCarLctn;
	private String cfvConfirmedCarKcode;
	private Timestamp timeLocatedCar;
	private String custCarEvaluation;
	private String cfvCarEvaluation;
	private String custReasonOfNotPay;
	private String cfvReasonOfNotPay;
	private String detailOfNotPay;
	private String signedAgrChgJrdtn;
	private String fraudFlag;
	private String fraudType;
	private String fraudObjects;
	private String borrowerWkUnitFake;
	private String fakeAddrInAplcnForm;
	private String confidenceLevel;
	private String emergencyLevel;
	private String memo;
	private Timestamp updateDate;
	private String updatePerson;

	// Constructors

	/** default constructor */
	public CfvResult() {
	}

	/** minimal constructor */
	public CfvResult(String cfvUserId) {
		this.cfvUserId = cfvUserId;
	}

	/** full constructor */
	public CfvResult(String cfvUserId, Double odAmountWhenAlloc,
			Integer odDaysWhenAlloc, String custMobileVerifyRslt,
			String custHmPhoneVerifyRslt, String custWkPhoneVerifyRslt,
			String coAplcMobileVerifyRslt, String coAplcHmPhoneVerifyRslt,
			String coAplcWkPhoneVerifyRslt, String guarantorMobileVerifyRslt,
			String guarantorHmPhoneVerifyRslt,
			String guarantorWkPhoneVerifyRslt, String parentMobileVerifyRslt,
			String parentHmPhoneVerifyRslt, String parentWkPhoneVerifyRslt,
			String otherMobilesVerifyRslt, String otherHmPhoneVerifyRslt,
			String otherWkPhoneVerifyRslt, String addtnlStatusOnGmap,
			String custAddrConfirmedOnPhone, String custAddrConfirmedOnCfv,
			String custLivesInTheAddr, String metCustAtTheAddr,
			String custLivedInTheAddr, String aplcWkAddrConfirmedOnCfv,
			String coAplcWkAddrCfmOnCfv, String aplcParentHmAddrCollected,
			String aplcParentWkAddrCollected, String coAplcParentHmAddrClct,
			String coAplcParentWkAddrClct, String guarantorHmAddrConfirmed, String guarantorWkAddrConfirmed,
			String guarantorContacted, String otherContactsHmAddrClct,
			String otherContactsWkAddrClct, String addrOtherInfo,
			String maritalStatus, Short peopleInFamily,
			String customerSituation, Double aplcSalary, Double coAplcSalary,
			String housingStatus, Double monthlyOutgo4OtherLoan,
			Double monthlyAvaiIncome, Double monthlyOutgo4Gsafc,
			String custType4PhPtp, String custPtpOnPhone,
			String custType4CfvPtp, String custPtpOnCfv,
			String custRefusedToPay, Timestamp ptpDueDate, Double ptpAmount,
			String carAtHmAddr, String carAtWkAddr, String carIsInHandOfDebtor,
			String carSituation, Integer days3rdPartyCtrlCar,
			String cfvLocatedCar, String cfvCfmStickGps,
			String cfvConfirmedCarLctn, String cfvConfirmedCarKcode,
			Timestamp timeLocatedCar, String custCarEvaluation,
			String cfvCarEvaluation, String custReasonOfNotPay,
			String cfvReasonOfNotPay, String detailOfNotPay,
			String signedAgrChgJrdtn, String fraudFlag, String fraudType,
			String fraudObjects, String borrowerWkUnitFake,
			String fakeAddrInAplcnForm, String confidenceLevel,
			String emergencyLevel, String memo, Timestamp updateDate,
			String updatePerson) {
		this.cfvUserId = cfvUserId;
		this.odAmountWhenAlloc = odAmountWhenAlloc;
		this.odDaysWhenAlloc = odDaysWhenAlloc;
		this.custMobileVerifyRslt = custMobileVerifyRslt;
		this.custHmPhoneVerifyRslt = custHmPhoneVerifyRslt;
		this.custWkPhoneVerifyRslt = custWkPhoneVerifyRslt;
		this.coAplcMobileVerifyRslt = coAplcMobileVerifyRslt;
		this.coAplcHmPhoneVerifyRslt = coAplcHmPhoneVerifyRslt;
		this.coAplcWkPhoneVerifyRslt = coAplcWkPhoneVerifyRslt;
		this.guarantorMobileVerifyRslt = guarantorMobileVerifyRslt;
		this.guarantorHmPhoneVerifyRslt = guarantorHmPhoneVerifyRslt;
		this.guarantorWkPhoneVerifyRslt = guarantorWkPhoneVerifyRslt;
		this.parentMobileVerifyRslt = parentMobileVerifyRslt;
		this.parentHmPhoneVerifyRslt = parentHmPhoneVerifyRslt;
		this.parentWkPhoneVerifyRslt = parentWkPhoneVerifyRslt;
		this.otherMobilesVerifyRslt = otherMobilesVerifyRslt;
		this.otherHmPhoneVerifyRslt = otherHmPhoneVerifyRslt;
		this.otherWkPhoneVerifyRslt = otherWkPhoneVerifyRslt;
		this.addtnlStatusOnGmap = addtnlStatusOnGmap;
		this.custAddrConfirmedOnPhone = custAddrConfirmedOnPhone;
		this.custAddrConfirmedOnCfv = custAddrConfirmedOnCfv;
		this.custLivesInTheAddr = custLivesInTheAddr;
		this.metCustAtTheAddr = metCustAtTheAddr;
		this.custLivedInTheAddr = custLivedInTheAddr;
		this.aplcWkAddrConfirmedOnCfv = aplcWkAddrConfirmedOnCfv;
		this.coAplcWkAddrCfmOnCfv = coAplcWkAddrCfmOnCfv;
		this.aplcParentHmAddrCollected = aplcParentHmAddrCollected;
		this.aplcParentWkAddrCollected = aplcParentWkAddrCollected;
		this.coAplcParentHmAddrClct = coAplcParentHmAddrClct;
		this.coAplcParentWkAddrClct = coAplcParentWkAddrClct;
		this.guarantorHmAddrConfirmed = guarantorHmAddrConfirmed;
		this.guarantorWkAddrConfirmed = guarantorWkAddrConfirmed;
		this.guarantorContacted = guarantorContacted;
		this.otherContactsHmAddrClct = otherContactsHmAddrClct;
		this.otherContactsWkAddrClct = otherContactsWkAddrClct;
		this.addrOtherInfo = addrOtherInfo;
		this.maritalStatus = maritalStatus;
		this.peopleInFamily = peopleInFamily;
		this.customerSituation = customerSituation;
		this.aplcSalary = aplcSalary;
		this.coAplcSalary = coAplcSalary;
		this.housingStatus = housingStatus;
		this.monthlyOutgo4OtherLoan = monthlyOutgo4OtherLoan;
		this.monthlyAvaiIncome = monthlyAvaiIncome;
		this.monthlyOutgo4Gsafc = monthlyOutgo4Gsafc;
		this.custType4PhPtp = custType4PhPtp;
		this.custPtpOnPhone = custPtpOnPhone;
		this.custType4CfvPtp = custType4CfvPtp;
		this.custPtpOnCfv = custPtpOnCfv;
		this.custRefusedToPay = custRefusedToPay;
		this.ptpDueDate = ptpDueDate;
		this.ptpAmount = ptpAmount;
		this.carAtHmAddr = carAtHmAddr;
		this.carAtWkAddr = carAtWkAddr;
		this.carIsInHandOfDebtor = carIsInHandOfDebtor;
		this.carSituation = carSituation;
		this.days3rdPartyCtrlCar = days3rdPartyCtrlCar;
		this.cfvLocatedCar = cfvLocatedCar;
		this.cfvCfmStickGps = cfvCfmStickGps;
		this.cfvConfirmedCarLctn = cfvConfirmedCarLctn;
		this.cfvConfirmedCarKcode = cfvConfirmedCarKcode;
		this.timeLocatedCar = timeLocatedCar;
		this.custCarEvaluation = custCarEvaluation;
		this.cfvCarEvaluation = cfvCarEvaluation;
		this.custReasonOfNotPay = custReasonOfNotPay;
		this.cfvReasonOfNotPay = cfvReasonOfNotPay;
		this.detailOfNotPay = detailOfNotPay;
		this.signedAgrChgJrdtn = signedAgrChgJrdtn;
		this.fraudFlag = fraudFlag;
		this.fraudType = fraudType;
		this.fraudObjects = fraudObjects;
		this.borrowerWkUnitFake = borrowerWkUnitFake;
		this.fakeAddrInAplcnForm = fakeAddrInAplcnForm;
		this.confidenceLevel = confidenceLevel;
		this.emergencyLevel = emergencyLevel;
		this.memo = memo;
		this.updateDate = updateDate;
		this.updatePerson = updatePerson;
	}

	// Property accessors

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getCfvUserId() {
		return this.cfvUserId;
	}

	public void setCfvUserId(String cfvUserId) {
		this.cfvUserId = cfvUserId;
	}

	public Double getOdAmountWhenAlloc() {
		return this.odAmountWhenAlloc;
	}

	public void setOdAmountWhenAlloc(Double odAmountWhenAlloc) {
		this.odAmountWhenAlloc = odAmountWhenAlloc;
	}

	public Integer getOdDaysWhenAlloc() {
		return this.odDaysWhenAlloc;
	}

	public void setOdDaysWhenAlloc(Integer odDaysWhenAlloc) {
		this.odDaysWhenAlloc = odDaysWhenAlloc;
	}

	public String getCustMobileVerifyRslt() {
		return this.custMobileVerifyRslt;
	}

	public void setCustMobileVerifyRslt(String custMobileVerifyRslt) {
		this.custMobileVerifyRslt = custMobileVerifyRslt;
	}

	public String getCustHmPhoneVerifyRslt() {
		return this.custHmPhoneVerifyRslt;
	}

	public void setCustHmPhoneVerifyRslt(String custHmPhoneVerifyRslt) {
		this.custHmPhoneVerifyRslt = custHmPhoneVerifyRslt;
	}

	public String getCustWkPhoneVerifyRslt() {
		return this.custWkPhoneVerifyRslt;
	}

	public void setCustWkPhoneVerifyRslt(String custWkPhoneVerifyRslt) {
		this.custWkPhoneVerifyRslt = custWkPhoneVerifyRslt;
	}

	public String getCoAplcMobileVerifyRslt() {
		return this.coAplcMobileVerifyRslt;
	}

	public void setCoAplcMobileVerifyRslt(String coAplcMobileVerifyRslt) {
		this.coAplcMobileVerifyRslt = coAplcMobileVerifyRslt;
	}

	public String getCoAplcHmPhoneVerifyRslt() {
		return this.coAplcHmPhoneVerifyRslt;
	}

	public void setCoAplcHmPhoneVerifyRslt(String coAplcHmPhoneVerifyRslt) {
		this.coAplcHmPhoneVerifyRslt = coAplcHmPhoneVerifyRslt;
	}

	public String getCoAplcWkPhoneVerifyRslt() {
		return this.coAplcWkPhoneVerifyRslt;
	}

	public void setCoAplcWkPhoneVerifyRslt(String coAplcWkPhoneVerifyRslt) {
		this.coAplcWkPhoneVerifyRslt = coAplcWkPhoneVerifyRslt;
	}

	public String getGuarantorMobileVerifyRslt() {
		return this.guarantorMobileVerifyRslt;
	}

	public void setGuarantorMobileVerifyRslt(String guarantorMobileVerifyRslt) {
		this.guarantorMobileVerifyRslt = guarantorMobileVerifyRslt;
	}

	public String getGuarantorHmPhoneVerifyRslt() {
		return this.guarantorHmPhoneVerifyRslt;
	}

	public void setGuarantorHmPhoneVerifyRslt(String guarantorHmPhoneVerifyRslt) {
		this.guarantorHmPhoneVerifyRslt = guarantorHmPhoneVerifyRslt;
	}

	public String getGuarantorWkPhoneVerifyRslt() {
		return this.guarantorWkPhoneVerifyRslt;
	}

	public void setGuarantorWkPhoneVerifyRslt(String guarantorWkPhoneVerifyRslt) {
		this.guarantorWkPhoneVerifyRslt = guarantorWkPhoneVerifyRslt;
	}

	public String getParentMobileVerifyRslt() {
		return this.parentMobileVerifyRslt;
	}

	public void setParentMobileVerifyRslt(String parentMobileVerifyRslt) {
		this.parentMobileVerifyRslt = parentMobileVerifyRslt;
	}

	public String getParentHmPhoneVerifyRslt() {
		return this.parentHmPhoneVerifyRslt;
	}

	public void setParentHmPhoneVerifyRslt(String parentHmPhoneVerifyRslt) {
		this.parentHmPhoneVerifyRslt = parentHmPhoneVerifyRslt;
	}

	public String getParentWkPhoneVerifyRslt() {
		return this.parentWkPhoneVerifyRslt;
	}

	public void setParentWkPhoneVerifyRslt(String parentWkPhoneVerifyRslt) {
		this.parentWkPhoneVerifyRslt = parentWkPhoneVerifyRslt;
	}

	public String getOtherMobilesVerifyRslt() {
		return this.otherMobilesVerifyRslt;
	}

	public void setOtherMobilesVerifyRslt(String otherMobilesVerifyRslt) {
		this.otherMobilesVerifyRslt = otherMobilesVerifyRslt;
	}

	public String getOtherHmPhoneVerifyRslt() {
		return this.otherHmPhoneVerifyRslt;
	}

	public void setOtherHmPhoneVerifyRslt(String otherHmPhoneVerifyRslt) {
		this.otherHmPhoneVerifyRslt = otherHmPhoneVerifyRslt;
	}

	public String getOtherWkPhoneVerifyRslt() {
		return this.otherWkPhoneVerifyRslt;
	}

	public void setOtherWkPhoneVerifyRslt(String otherWkPhoneVerifyRslt) {
		this.otherWkPhoneVerifyRslt = otherWkPhoneVerifyRslt;
	}

	public String getAddtnlStatusOnGmap() {
		return this.addtnlStatusOnGmap;
	}

	public void setAddtnlStatusOnGmap(String addtnlStatusOnGmap) {
		this.addtnlStatusOnGmap = addtnlStatusOnGmap;
	}

	public String getCustAddrConfirmedOnPhone() {
		return this.custAddrConfirmedOnPhone;
	}

	public void setCustAddrConfirmedOnPhone(String custAddrConfirmedOnPhone) {
		this.custAddrConfirmedOnPhone = custAddrConfirmedOnPhone;
	}

	public String getCustAddrConfirmedOnCfv() {
		return this.custAddrConfirmedOnCfv;
	}

	public void setCustAddrConfirmedOnCfv(String custAddrConfirmedOnCfv) {
		this.custAddrConfirmedOnCfv = custAddrConfirmedOnCfv;
	}

	public String getCustLivesInTheAddr() {
		return this.custLivesInTheAddr;
	}

	public void setCustLivesInTheAddr(String custLivesInTheAddr) {
		this.custLivesInTheAddr = custLivesInTheAddr;
	}

	public String getMetCustAtTheAddr() {
		return this.metCustAtTheAddr;
	}

	public void setMetCustAtTheAddr(String metCustAtTheAddr) {
		this.metCustAtTheAddr = metCustAtTheAddr;
	}

	public String getCustLivedInTheAddr() {
		return this.custLivedInTheAddr;
	}

	public void setCustLivedInTheAddr(String custLivedInTheAddr) {
		this.custLivedInTheAddr = custLivedInTheAddr;
	}

	public String getAplcWkAddrConfirmedOnCfv() {
		return this.aplcWkAddrConfirmedOnCfv;
	}

	public void setAplcWkAddrConfirmedOnCfv(String aplcWkAddrConfirmedOnCfv) {
		this.aplcWkAddrConfirmedOnCfv = aplcWkAddrConfirmedOnCfv;
	}

	public String getCoAplcWkAddrCfmOnCfv() {
		return this.coAplcWkAddrCfmOnCfv;
	}

	public void setCoAplcWkAddrCfmOnCfv(String coAplcWkAddrCfmOnCfv) {
		this.coAplcWkAddrCfmOnCfv = coAplcWkAddrCfmOnCfv;
	}

	public String getAplcParentHmAddrCollected() {
		return this.aplcParentHmAddrCollected;
	}

	public void setAplcParentHmAddrCollected(String aplcParentHmAddrCollected) {
		this.aplcParentHmAddrCollected = aplcParentHmAddrCollected;
	}

	public String getAplcParentWkAddrCollected() {
		return this.aplcParentWkAddrCollected;
	}

	public void setAplcParentWkAddrCollected(String aplcParentWkAddrCollected) {
		this.aplcParentWkAddrCollected = aplcParentWkAddrCollected;
	}

	public String getCoAplcParentHmAddrClct() {
		return this.coAplcParentHmAddrClct;
	}

	public void setCoAplcParentHmAddrClct(String coAplcParentHmAddrClct) {
		this.coAplcParentHmAddrClct = coAplcParentHmAddrClct;
	}

	public String getCoAplcParentWkAddrClct() {
		return this.coAplcParentWkAddrClct;
	}

	public void setCoAplcParentWkAddrClct(String coAplcParentWkAddrClct) {
		this.coAplcParentWkAddrClct = coAplcParentWkAddrClct;
	}

	public String getGuarantorHmAddrConfirmed() {
		return this.guarantorHmAddrConfirmed;
	}

	public void setGuarantorHmAddrConfirmed(String guarantorHmAddrConfirmed) {
		this.guarantorHmAddrConfirmed = guarantorHmAddrConfirmed;
	}

	public String getGuarantorWkAddrConfirmed() {
		return this.guarantorWkAddrConfirmed;
	}

	public void setGuarantorWkAddrConfirmed(String guarantorWkAddrConfirmed) {
		this.guarantorWkAddrConfirmed = guarantorWkAddrConfirmed;
	}
	
	
	public String getGuarantorContacted() {
		return this.guarantorContacted;
	}

	public void setGuarantorContacted(String guarantorContacted) {
		this.guarantorContacted = guarantorContacted;
	}

	public String getOtherContactsHmAddrClct() {
		return this.otherContactsHmAddrClct;
	}

	public void setOtherContactsHmAddrClct(String otherContactsHmAddrClct) {
		this.otherContactsHmAddrClct = otherContactsHmAddrClct;
	}

	public String getOtherContactsWkAddrClct() {
		return this.otherContactsWkAddrClct;
	}

	public void setOtherContactsWkAddrClct(String otherContactsWkAddrClct) {
		this.otherContactsWkAddrClct = otherContactsWkAddrClct;
	}

	public String getAddrOtherInfo() {
		return this.addrOtherInfo;
	}

	public void setAddrOtherInfo(String addrOtherInfo) {
		this.addrOtherInfo = addrOtherInfo;
	}

	public String getMaritalStatus() {
		return this.maritalStatus;
	}

	public void setMaritalStatus(String maritalStatus) {
		this.maritalStatus = maritalStatus;
	}

	public Short getPeopleInFamily() {
		return this.peopleInFamily;
	}

	public void setPeopleInFamily(Short peopleInFamily) {
		this.peopleInFamily = peopleInFamily;
	}

	public String getCustomerSituation() {
		return this.customerSituation;
	}

	public void setCustomerSituation(String customerSituation) {
		this.customerSituation = customerSituation;
	}

	public Double getAplcSalary() {
		return this.aplcSalary;
	}

	public void setAplcSalary(Double aplcSalary) {
		this.aplcSalary = aplcSalary;
	}

	public Double getCoAplcSalary() {
		return this.coAplcSalary;
	}

	public void setCoAplcSalary(Double coAplcSalary) {
		this.coAplcSalary = coAplcSalary;
	}

	public String getHousingStatus() {
		return this.housingStatus;
	}

	public void setHousingStatus(String housingStatus) {
		this.housingStatus = housingStatus;
	}

	public Double getMonthlyOutgo4OtherLoan() {
		return this.monthlyOutgo4OtherLoan;
	}

	public void setMonthlyOutgo4OtherLoan(Double monthlyOutgo4OtherLoan) {
		this.monthlyOutgo4OtherLoan = monthlyOutgo4OtherLoan;
	}

	public Double getMonthlyAvaiIncome() {
		return this.monthlyAvaiIncome;
	}

	public void setMonthlyAvaiIncome(Double monthlyAvaiIncome) {
		this.monthlyAvaiIncome = monthlyAvaiIncome;
	}

	public Double getMonthlyOutgo4Gsafc() {
		return this.monthlyOutgo4Gsafc;
	}

	public void setMonthlyOutgo4Gsafc(Double monthlyOutgo4Gsafc) {
		this.monthlyOutgo4Gsafc = monthlyOutgo4Gsafc;
	}

	public String getCustType4PhPtp() {
		return this.custType4PhPtp;
	}

	public void setCustType4PhPtp(String custType4PhPtp) {
		this.custType4PhPtp = custType4PhPtp;
	}

	public String getCustPtpOnPhone() {
		return this.custPtpOnPhone;
	}

	public void setCustPtpOnPhone(String custPtpOnPhone) {
		this.custPtpOnPhone = custPtpOnPhone;
	}

	public String getCustType4CfvPtp() {
		return this.custType4CfvPtp;
	}

	public void setCustType4CfvPtp(String custType4CfvPtp) {
		this.custType4CfvPtp = custType4CfvPtp;
	}

	public String getCustPtpOnCfv() {
		return this.custPtpOnCfv;
	}

	public void setCustPtpOnCfv(String custPtpOnCfv) {
		this.custPtpOnCfv = custPtpOnCfv;
	}

	public String getCustRefusedToPay() {
		return this.custRefusedToPay;
	}

	public void setCustRefusedToPay(String custRefusedToPay) {
		this.custRefusedToPay = custRefusedToPay;
	}

	public Timestamp getPtpDueDate() {
		return this.ptpDueDate;
	}

	public void setPtpDueDate(Timestamp ptpDueDate) {
		this.ptpDueDate = ptpDueDate;
	}

	public Double getPtpAmount() {
		return this.ptpAmount;
	}

	public void setPtpAmount(Double ptpAmount) {
		this.ptpAmount = ptpAmount;
	}

	public String getCarAtHmAddr() {
		return this.carAtHmAddr;
	}

	public void setCarAtHmAddr(String carAtHmAddr) {
		this.carAtHmAddr = carAtHmAddr;
	}

	public String getCarAtWkAddr() {
		return this.carAtWkAddr;
	}

	public void setCarAtWkAddr(String carAtWkAddr) {
		this.carAtWkAddr = carAtWkAddr;
	}

	public String getCarIsInHandOfDebtor() {
		return this.carIsInHandOfDebtor;
	}

	public void setCarIsInHandOfDebtor(String carIsInHandOfDebtor) {
		this.carIsInHandOfDebtor = carIsInHandOfDebtor;
	}

	public String getCarSituation() {
		return this.carSituation;
	}

	public void setCarSituation(String carSituation) {
		this.carSituation = carSituation;
	}

	public Integer getDays3rdPartyCtrlCar() {
		return this.days3rdPartyCtrlCar;
	}

	public void setDays3rdPartyCtrlCar(Integer days3rdPartyCtrlCar) {
		this.days3rdPartyCtrlCar = days3rdPartyCtrlCar;
	}

	public String getCfvLocatedCar() {
		return this.cfvLocatedCar;
	}

	public void setCfvLocatedCar(String cfvLocatedCar) {
		this.cfvLocatedCar = cfvLocatedCar;
	}

	public String getCfvCfmStickGps() {
		return this.cfvCfmStickGps;
	}

	public void setCfvCfmStickGps(String cfvCfmStickGps) {
		this.cfvCfmStickGps = cfvCfmStickGps;
	}

	public String getCfvConfirmedCarLctn() {
		return this.cfvConfirmedCarLctn;
	}

	public void setCfvConfirmedCarLctn(String cfvConfirmedCarLctn) {
		this.cfvConfirmedCarLctn = cfvConfirmedCarLctn;
	}

	public String getCfvConfirmedCarKcode() {
		return this.cfvConfirmedCarKcode;
	}

	public void setCfvConfirmedCarKcode(String cfvConfirmedCarKcode) {
		this.cfvConfirmedCarKcode = cfvConfirmedCarKcode;
	}

	public Timestamp getTimeLocatedCar() {
		return this.timeLocatedCar;
	}

	public void setTimeLocatedCar(Timestamp timeLocatedCar) {
		this.timeLocatedCar = timeLocatedCar;
	}

	public String getCustCarEvaluation() {
		return this.custCarEvaluation;
	}

	public void setCustCarEvaluation(String custCarEvaluation) {
		this.custCarEvaluation = custCarEvaluation;
	}

	public String getCfvCarEvaluation() {
		return this.cfvCarEvaluation;
	}

	public void setCfvCarEvaluation(String cfvCarEvaluation) {
		this.cfvCarEvaluation = cfvCarEvaluation;
	}

	public String getCustReasonOfNotPay() {
		return this.custReasonOfNotPay;
	}

	public void setCustReasonOfNotPay(String custReasonOfNotPay) {
		this.custReasonOfNotPay = custReasonOfNotPay;
	}

	public String getCfvReasonOfNotPay() {
		return this.cfvReasonOfNotPay;
	}

	public void setCfvReasonOfNotPay(String cfvReasonOfNotPay) {
		this.cfvReasonOfNotPay = cfvReasonOfNotPay;
	}

	public String getDetailOfNotPay() {
		return this.detailOfNotPay;
	}

	public void setDetailOfNotPay(String detailOfNotPay) {
		this.detailOfNotPay = detailOfNotPay;
	}

	public String getSignedAgrChgJrdtn() {
		return this.signedAgrChgJrdtn;
	}

	public void setSignedAgrChgJrdtn(String signedAgrChgJrdtn) {
		this.signedAgrChgJrdtn = signedAgrChgJrdtn;
	}

	public String getFraudFlag() {
		return this.fraudFlag;
	}

	public void setFraudFlag(String fraudFlag) {
		this.fraudFlag = fraudFlag;
	}

	public String getFraudType() {
		return this.fraudType;
	}

	public void setFraudType(String fraudType) {
		this.fraudType = fraudType;
	}

	public String getFraudObjects() {
		return this.fraudObjects;
	}

	public void setFraudObjects(String fraudObjects) {
		this.fraudObjects = fraudObjects;
	}

	public String getBorrowerWkUnitFake() {
		return this.borrowerWkUnitFake;
	}

	public void setBorrowerWkUnitFake(String borrowerWkUnitFake) {
		this.borrowerWkUnitFake = borrowerWkUnitFake;
	}

	public String getFakeAddrInAplcnForm() {
		return this.fakeAddrInAplcnForm;
	}

	public void setFakeAddrInAplcnForm(String fakeAddrInAplcnForm) {
		this.fakeAddrInAplcnForm = fakeAddrInAplcnForm;
	}

	public String getConfidenceLevel() {
		return this.confidenceLevel;
	}

	public void setConfidenceLevel(String confidenceLevel) {
		this.confidenceLevel = confidenceLevel;
	}

	public String getEmergencyLevel() {
		return this.emergencyLevel;
	}

	public void setEmergencyLevel(String emergencyLevel) {
		this.emergencyLevel = emergencyLevel;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public Timestamp getUpdateDate() {
		return this.updateDate;
	}

	public void setUpdateDate(Timestamp updateDate) {
		this.updateDate = updateDate;
	}

	public String getUpdatePerson() {
		return this.updatePerson;
	}

	public void setUpdatePerson(String updatePerson) {
		this.updatePerson = updatePerson;
	}

}