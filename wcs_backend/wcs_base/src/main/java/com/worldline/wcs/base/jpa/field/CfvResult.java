package com.worldline.wcs.base.jpa.field;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CFV_RESULT")
public class CfvResult {

    @Id
    @Column(name = "CASE_ID", length = 32)
    private String caseId;

    @Column(name = "CFV_USER_ID", length = 32)
    private String cfvUserId;

    @Column(name = "OD_AMOUNT_WHEN_ALLOC")
    private Double odAmountWhenAlloc;

    @Column(name = "OD_DAYS_WHEN_ALLOC")
    private Integer odDaysWhenAlloc;

    @Column(name = "CUST_MOBILE_VERIFY_RSLT", length = 8)
    private String custMobileVerifyRslt;

    @Column(name = "CUST_HM_PHONE_VERIFY_RSLT", length = 8)
    private String custHmPhoneVerifyRslt;

    @Column(name = "CUST_WK_PHONE_VERIFY_RSLT", length = 8)
    private String custWkPhoneVerifyRslt;

    @Column(name = "CO_APLC_MOBILE_VERIFY_RSLT", length = 8)
    private String coAplcMobileVerifyRslt;

    @Column(name = "CO_APLC_HM_PHONE_VERIFY_RSLT", length = 8)
    private String coAplcHmPhoneVerifyRslt;

    @Column(name = "CO_APLC_WK_PHONE_VERIFY_RSLT", length = 8)
    private String coAplcWkPhoneVerifyRslt;

    @Column(name = "GUARANTOR_MOBILE_VERIFY_RSLT", length = 8)
    private String guarantorMobileVerifyRslt;

    @Column(name = "GUARANTOR_HM_PHONE_VERIFY_RSLT", length = 8)
    private String guarantorHmPhoneVerifyRslt;

    @Column(name = "GUARANTOR_WK_PHONE_VERIFY_RSLT", length = 8)
    private String guarantorWkPhoneVerifyRslt;

    @Column(name = "PARENT_MOBILE_VERIFY_RSLT", length = 8)
    private String parentMobileVerifyRslt;

    @Column(name = "PARENT_HM_PHONE_VERIFY_RSLT", length = 8)
    private String parentHmPhoneVerifyRslt;

    @Column(name = "PARENT_WK_PHONE_VERIFY_RSLT", length = 8)
    private String parentWkPhoneVerifyRslt;

    @Column(name = "OTHER_MOBILES_VERIFY_RSLT", length = 8)
    private String otherMobilesVerifyRslt;

    @Column(name = "OTHER_HM_PHONE_VERIFY_RSLT", length = 8)
    private String otherHmPhoneVerifyRslt;

    @Column(name = "OTHER_WK_PHONE_VERIFY_RSLT", length = 8)
    private String otherWkPhoneVerifyRslt;

    @Column(name = "ADDTNL_STATUS_ON_GMAP", length = 8)
    private String addtnlStatusOnGmap;

    @Column(name = "CUST_ADDR_CONFIRMED_ON_PHONE", length = 8)
    private String custAddrConfirmedOnPhone;

    @Column(name = "CUST_ADDR_CONFIRMED_ON_CFV", length = 8)
    private String custAddrConfirmedOnCfv;

    @Column(name = "CUST_LIVES_IN_THE_ADDR", length = 8)
    private String custLivesInTheAddr;

    @Column(name = "MET_CUST_AT_THE_ADDR", length = 8)
    private String metCustAtTheAddr;

    @Column(name = "CUST_LIVED_IN_THE_ADDR", length = 8)
    private String custLivedInTheAddr;

    @Column(name = "APLC_WK_ADDR_CONFIRMED_ON_CFV", length = 8)
    private String aplcWkAddrConfirmedOnCfv;

    @Column(name = "CO_APLC_WK_ADDR_CFM_ON_CFV", length = 8)
    private String coAplcWkAddrCfmOnCfv;

    @Column(name = "APLC_PARENT_HM_ADDR_COLLECTED", length = 8)
    private String aplcParentHmAddrCollected;

    @Column(name = "APLC_PARENT_WK_ADDR_COLLECTED", length = 8)
    private String aplcParentWkAddrCollected;

    @Column(name = "CO_APLC_PARENT_HM_ADDR_CLCT", length = 8)
    private String coAplcParentHmAddrClct;

    @Column(name = "CO_APLC_PARENT_WK_ADDR_CLCT", length = 8)
    private String coAplcParentWkAddrClct;

    @Column(name = "GUARANTOR_HM_ADDR_CONFIRMED", length = 8)
    private String guarantorHmAddrConfirmed;

    @Column(name = "GUARANTOR_WK_ADDR_CONFIRMED", length = 8)
    private String guarantorWkAddrConfirmed;

    @Column(name = "GUARANTOR_CONTACTED", length = 8)
    private String guarantorContacted;

    @Column(name = "OTHER_CONTACTS_HM_ADDR_CLCT", length = 8)
    private String otherContactsHmAddrClct;

    @Column(name = "OTHER_CONTACTS_WK_ADDR_CLCT", length = 8)
    private String otherContactsWkAddrClct;

    @Column(name = "ADDR_OTHER_INFO", length = 512)
    private String addrOtherInfo;

    @Column(name = "MARITAL_STATUS", length = 8)
    private String maritalStatus;

    @Column(name = "PEOPLE_IN_FAMILY")
    private Short peopleInFamily;

    @Column(name = "CUSTOMER_SITUATION", length = 512)
    private String customerSituation;

    @Column(name = "APLC_SALARY")
    private Double aplcSalary;

    @Column(name = "CO_APLC_SALARY")
    private Double coAplcSalary;

    @Column(name = "HOUSING_STATUS", length = 8)
    private String housingStatus;

    @Column(name = "MONTHLY_OUTGO_4_OTHER_LOAN")
    private Double monthlyOutgo4OtherLoan;

    @Column(name = "MONTHLY_AVAI_INCOME")
    private Double monthlyAvaiIncome;

    @Column(name = "MONTHLY_OUTGO_4_GSAFC")
    private Double monthlyOutgo4Gsafc;

    @Column(name = "CUST_TYPE_4_PH_PTP", length = 8)
    private String custType4PhPtp;

    @Column(name = "CUST_PTP_ON_PHONE", length = 8)
    private String custPtpOnPhone;

    @Column(name = "CUST_TYPE_4_CFV_PTP", length = 8)
    private String custType4CfvPtp;

    @Column(name = "CUST_PTP_ON_CFV", length = 8)
    private String custPtpOnCfv;

    @Column(name = "CUST_REFUSED_TO_PAY", length = 8)
    private String custRefusedToPay;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "PTP_DUE_DATE")
    private Date ptpDueDate;

@Column(name = "PTP_AMOUNT")
    private Double ptpAmount;

    @Column(name = "CAR_AT_HM_ADDR", length = 8)
    private String carAtHmAddr;

    @Column(name = "CAR_AT_WK_ADDR", length = 8)
    private String carAtWkAddr;

    @Column(name = "CAR_IS_IN_HAND_OF_DEBTOR", length = 8)
    private String carIsInHandOfDebtor;

    @Column(name = "CAR_SITUATION", length = 8)
    private String carSituation;

    @Column(name = "DAYS_3RD_PARTY_CTRL_CAR")
    private Integer days3rdPartyCtrlCar;

    @Column(name = "CFV_LOCATED_CAR", length = 8)
    private String cfvLocatedCar;

    @Column(name = "CFV_CFM_STICK_GPS", length = 8)
    private String cfvCfmStickGps;

    @Column(name = "CFV_CONFIRMED_CAR_LCTN", length = 128)
    private String cfvConfirmedCarLctn;

    @Column(name = "CFV_CONFIRMED_CAR_KCODE", length = 64)
    private String cfvConfirmedCarKcode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "TIME_LOCATED_CAR")
    private Date timeLocatedCar;

    @Column(name = "CUST_CAR_EVALUATION", length = 8)
    private String custCarEvaluation;

    @Column(name = "CFV_CAR_EVALUATION", length = 8)
    private String cfvCarEvaluation;

    @Column(name = "CUST_REASON_OF_NOT_PAY", length = 8)
    private String custReasonOfNotPay;

    @Column(name = "CFV_REASON_OF_NOT_PAY", length = 8)
    private String cfvReasonOfNotPay;

    @Column(name = "DETAIL_OF_NOT_PAY", length = 512)
    private String detailOfNotPay;

    @Column(name = "SIGNED_AGR_CHG_JRDTN", length = 8)
    private String signedAgrChgJrdtn;

    @Column(name = "FRAUD_FLAG", length = 8)
    private String fraudFlag;

    @Column(name = "FRAUD_TYPE", length = 8)
    private String fraudType;

    @Column(name = "FRAUD_OBJECTS", length = 128)
    private String fraudObjects;

    @Column(name = "BORROWER_WK_UNIT_FAKE", length = 8)
    private String borrowerWkUnitFake;

    @Column(name = "FAKE_ADDR_IN_APLCN_FORM", length = 8)
    private String fakeAddrInAplcnForm;

    @Column(name = "CONFIDENCE_LEVEL", length = 8)
    private String confidenceLevel;

    @Column(name = "EMERGENCY_LEVEL", length = 8)
    private String emergencyLevel;

    @Column(name = "MEMO", length = 512)
    private String memo;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_DATE")
    private Date updateDate;

    @Column(name = "UPDATE_PERSON", length = 32)
    private String updatePerson;

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getCfvUserId() {
        return cfvUserId;
    }

    public void setCfvUserId(String cfvUserId) {
        this.cfvUserId = cfvUserId;
    }

    public Double getOdAmountWhenAlloc() {
        return odAmountWhenAlloc;
    }

    public void setOdAmountWhenAlloc(Double odAmountWhenAlloc) {
        this.odAmountWhenAlloc = odAmountWhenAlloc;
    }

    public Integer getOdDaysWhenAlloc() {
        return odDaysWhenAlloc;
    }

    public void setOdDaysWhenAlloc(Integer odDaysWhenAlloc) {
        this.odDaysWhenAlloc = odDaysWhenAlloc;
    }

    public String getCustMobileVerifyRslt() {
        return custMobileVerifyRslt;
    }

    public void setCustMobileVerifyRslt(String custMobileVerifyRslt) {
        this.custMobileVerifyRslt = custMobileVerifyRslt;
    }

    public String getCustHmPhoneVerifyRslt() {
        return custHmPhoneVerifyRslt;
    }

    public void setCustHmPhoneVerifyRslt(String custHmPhoneVerifyRslt) {
        this.custHmPhoneVerifyRslt = custHmPhoneVerifyRslt;
    }

    public String getCustWkPhoneVerifyRslt() {
        return custWkPhoneVerifyRslt;
    }

    public void setCustWkPhoneVerifyRslt(String custWkPhoneVerifyRslt) {
        this.custWkPhoneVerifyRslt = custWkPhoneVerifyRslt;
    }

    public String getCoAplcMobileVerifyRslt() {
        return coAplcMobileVerifyRslt;
    }

    public void setCoAplcMobileVerifyRslt(String coAplcMobileVerifyRslt) {
        this.coAplcMobileVerifyRslt = coAplcMobileVerifyRslt;
    }

    public String getCoAplcHmPhoneVerifyRslt() {
        return coAplcHmPhoneVerifyRslt;
    }

    public void setCoAplcHmPhoneVerifyRslt(String coAplcHmPhoneVerifyRslt) {
        this.coAplcHmPhoneVerifyRslt = coAplcHmPhoneVerifyRslt;
    }

    public String getCoAplcWkPhoneVerifyRslt() {
        return coAplcWkPhoneVerifyRslt;
    }

    public void setCoAplcWkPhoneVerifyRslt(String coAplcWkPhoneVerifyRslt) {
        this.coAplcWkPhoneVerifyRslt = coAplcWkPhoneVerifyRslt;
    }

    public String getGuarantorMobileVerifyRslt() {
        return guarantorMobileVerifyRslt;
    }

    public void setGuarantorMobileVerifyRslt(String guarantorMobileVerifyRslt) {
        this.guarantorMobileVerifyRslt = guarantorMobileVerifyRslt;
    }

    public String getGuarantorHmPhoneVerifyRslt() {
        return guarantorHmPhoneVerifyRslt;
    }

    public void setGuarantorHmPhoneVerifyRslt(String guarantorHmPhoneVerifyRslt) {
        this.guarantorHmPhoneVerifyRslt = guarantorHmPhoneVerifyRslt;
    }

    public String getGuarantorWkPhoneVerifyRslt() {
        return guarantorWkPhoneVerifyRslt;
    }

    public void setGuarantorWkPhoneVerifyRslt(String guarantorWkPhoneVerifyRslt) {
        this.guarantorWkPhoneVerifyRslt = guarantorWkPhoneVerifyRslt;
    }

    public String getParentMobileVerifyRslt() {
        return parentMobileVerifyRslt;
    }

    public void setParentMobileVerifyRslt(String parentMobileVerifyRslt) {
        this.parentMobileVerifyRslt = parentMobileVerifyRslt;
    }

    public String getParentHmPhoneVerifyRslt() {
        return parentHmPhoneVerifyRslt;
    }

    public void setParentHmPhoneVerifyRslt(String parentHmPhoneVerifyRslt) {
        this.parentHmPhoneVerifyRslt = parentHmPhoneVerifyRslt;
    }

    public String getParentWkPhoneVerifyRslt() {
        return parentWkPhoneVerifyRslt;
    }

    public void setParentWkPhoneVerifyRslt(String parentWkPhoneVerifyRslt) {
        this.parentWkPhoneVerifyRslt = parentWkPhoneVerifyRslt;
    }

    public String getOtherMobilesVerifyRslt() {
        return otherMobilesVerifyRslt;
    }

    public void setOtherMobilesVerifyRslt(String otherMobilesVerifyRslt) {
        this.otherMobilesVerifyRslt = otherMobilesVerifyRslt;
    }

    public String getOtherHmPhoneVerifyRslt() {
        return otherHmPhoneVerifyRslt;
    }

    public void setOtherHmPhoneVerifyRslt(String otherHmPhoneVerifyRslt) {
        this.otherHmPhoneVerifyRslt = otherHmPhoneVerifyRslt;
    }

    public String getOtherWkPhoneVerifyRslt() {
        return otherWkPhoneVerifyRslt;
    }

    public void setOtherWkPhoneVerifyRslt(String otherWkPhoneVerifyRslt) {
        this.otherWkPhoneVerifyRslt = otherWkPhoneVerifyRslt;
    }

    public String getAddtnlStatusOnGmap() {
        return addtnlStatusOnGmap;
    }

    public void setAddtnlStatusOnGmap(String addtnlStatusOnGmap) {
        this.addtnlStatusOnGmap = addtnlStatusOnGmap;
    }

    public String getCustAddrConfirmedOnPhone() {
        return custAddrConfirmedOnPhone;
    }

    public void setCustAddrConfirmedOnPhone(String custAddrConfirmedOnPhone) {
        this.custAddrConfirmedOnPhone = custAddrConfirmedOnPhone;
    }

    public String getCustAddrConfirmedOnCfv() {
        return custAddrConfirmedOnCfv;
    }

    public void setCustAddrConfirmedOnCfv(String custAddrConfirmedOnCfv) {
        this.custAddrConfirmedOnCfv = custAddrConfirmedOnCfv;
    }

    public String getCustLivesInTheAddr() {
        return custLivesInTheAddr;
    }

    public void setCustLivesInTheAddr(String custLivesInTheAddr) {
        this.custLivesInTheAddr = custLivesInTheAddr;
    }

    public String getMetCustAtTheAddr() {
        return metCustAtTheAddr;
    }

    public void setMetCustAtTheAddr(String metCustAtTheAddr) {
        this.metCustAtTheAddr = metCustAtTheAddr;
    }

    public String getCustLivedInTheAddr() {
        return custLivedInTheAddr;
    }

    public void setCustLivedInTheAddr(String custLivedInTheAddr) {
        this.custLivedInTheAddr = custLivedInTheAddr;
    }

    public String getAplcWkAddrConfirmedOnCfv() {
        return aplcWkAddrConfirmedOnCfv;
    }

    public void setAplcWkAddrConfirmedOnCfv(String aplcWkAddrConfirmedOnCfv) {
        this.aplcWkAddrConfirmedOnCfv = aplcWkAddrConfirmedOnCfv;
    }

    public String getCoAplcWkAddrCfmOnCfv() {
        return coAplcWkAddrCfmOnCfv;
    }

    public void setCoAplcWkAddrCfmOnCfv(String coAplcWkAddrCfmOnCfv) {
        this.coAplcWkAddrCfmOnCfv = coAplcWkAddrCfmOnCfv;
    }

    public String getAplcParentHmAddrCollected() {
        return aplcParentHmAddrCollected;
    }

    public void setAplcParentHmAddrCollected(String aplcParentHmAddrCollected) {
        this.aplcParentHmAddrCollected = aplcParentHmAddrCollected;
    }

    public String getAplcParentWkAddrCollected() {
        return aplcParentWkAddrCollected;
    }

    public void setAplcParentWkAddrCollected(String aplcParentWkAddrCollected) {
        this.aplcParentWkAddrCollected = aplcParentWkAddrCollected;
    }

    public String getCoAplcParentHmAddrClct() {
        return coAplcParentHmAddrClct;
    }

    public void setCoAplcParentHmAddrClct(String coAplcParentHmAddrClct) {
        this.coAplcParentHmAddrClct = coAplcParentHmAddrClct;
    }

    public String getCoAplcParentWkAddrClct() {
        return coAplcParentWkAddrClct;
    }

    public void setCoAplcParentWkAddrClct(String coAplcParentWkAddrClct) {
        this.coAplcParentWkAddrClct = coAplcParentWkAddrClct;
    }

    public String getGuarantorHmAddrConfirmed() {
        return guarantorHmAddrConfirmed;
    }

    public void setGuarantorHmAddrConfirmed(String guarantorHmAddrConfirmed) {
        this.guarantorHmAddrConfirmed = guarantorHmAddrConfirmed;
    }

    public String getGuarantorWkAddrConfirmed() {
        return guarantorWkAddrConfirmed;
    }

    public void setGuarantorWkAddrConfirmed(String guarantorWkAddrConfirmed) {
        this.guarantorWkAddrConfirmed = guarantorWkAddrConfirmed;
    }

    public String getGuarantorContacted() {
        return guarantorContacted;
    }

    public void setGuarantorContacted(String guarantorContacted) {
        this.guarantorContacted = guarantorContacted;
    }

    public String getOtherContactsHmAddrClct() {
        return otherContactsHmAddrClct;
    }

    public void setOtherContactsHmAddrClct(String otherContactsHmAddrClct) {
        this.otherContactsHmAddrClct = otherContactsHmAddrClct;
    }

    public String getOtherContactsWkAddrClct() {
        return otherContactsWkAddrClct;
    }

    public void setOtherContactsWkAddrClct(String otherContactsWkAddrClct) {
        this.otherContactsWkAddrClct = otherContactsWkAddrClct;
    }

    public String getAddrOtherInfo() {
        return addrOtherInfo;
    }

    public void setAddrOtherInfo(String addrOtherInfo) {
        this.addrOtherInfo = addrOtherInfo;
    }

    public String getMaritalStatus() {
        return maritalStatus;
    }

    public void setMaritalStatus(String maritalStatus) {
        this.maritalStatus = maritalStatus;
    }

    public Short getPeopleInFamily() {
        return peopleInFamily;
    }

    public void setPeopleInFamily(Short peopleInFamily) {
        this.peopleInFamily = peopleInFamily;
    }

    public String getCustomerSituation() {
        return customerSituation;
    }

    public void setCustomerSituation(String customerSituation) {
        this.customerSituation = customerSituation;
    }

    public Double getAplcSalary() {
        return aplcSalary;
    }

    public void setAplcSalary(Double aplcSalary) {
        this.aplcSalary = aplcSalary;
    }

    public Double getCoAplcSalary() {
        return coAplcSalary;
    }

    public void setCoAplcSalary(Double coAplcSalary) {
        this.coAplcSalary = coAplcSalary;
    }

    public String getHousingStatus() {
        return housingStatus;
    }

    public void setHousingStatus(String housingStatus) {
        this.housingStatus = housingStatus;
    }

    public Double getMonthlyOutgo4OtherLoan() {
        return monthlyOutgo4OtherLoan;
    }

    public void setMonthlyOutgo4OtherLoan(Double monthlyOutgo4OtherLoan) {
        this.monthlyOutgo4OtherLoan = monthlyOutgo4OtherLoan;
    }

    public Double getMonthlyAvaiIncome() {
        return monthlyAvaiIncome;
    }

    public void setMonthlyAvaiIncome(Double monthlyAvaiIncome) {
        this.monthlyAvaiIncome = monthlyAvaiIncome;
    }

    public Double getMonthlyOutgo4Gsafc() {
        return monthlyOutgo4Gsafc;
    }

    public void setMonthlyOutgo4Gsafc(Double monthlyOutgo4Gsafc) {
        this.monthlyOutgo4Gsafc = monthlyOutgo4Gsafc;
    }

    public String getCustType4PhPtp() {
        return custType4PhPtp;
    }

    public void setCustType4PhPtp(String custType4PhPtp) {
        this.custType4PhPtp = custType4PhPtp;
    }

    public String getCustPtpOnPhone() {
        return custPtpOnPhone;
    }

    public void setCustPtpOnPhone(String custPtpOnPhone) {
        this.custPtpOnPhone = custPtpOnPhone;
    }

    public String getCustType4CfvPtp() {
        return custType4CfvPtp;
    }

    public void setCustType4CfvPtp(String custType4CfvPtp) {
        this.custType4CfvPtp = custType4CfvPtp;
    }

    public String getCustPtpOnCfv() {
        return custPtpOnCfv;
    }

    public void setCustPtpOnCfv(String custPtpOnCfv) {
        this.custPtpOnCfv = custPtpOnCfv;
    }

    public String getCustRefusedToPay() {
        return custRefusedToPay;
    }

    public void setCustRefusedToPay(String custRefusedToPay) {
        this.custRefusedToPay = custRefusedToPay;
    }

    public Date getPtpDueDate() {
        return ptpDueDate;
    }

    public void setPtpDueDate(Date ptpDueDate) {
        this.ptpDueDate = ptpDueDate;
    }

    public Double getPtpAmount() {
        return ptpAmount;
    }

    public void setPtpAmount(Double ptpAmount) {
        this.ptpAmount = ptpAmount;
    }

    public String getCarAtHmAddr() {
        return carAtHmAddr;
    }

    public void setCarAtHmAddr(String carAtHmAddr) {
        this.carAtHmAddr = carAtHmAddr;
    }

    public String getCarAtWkAddr() {
        return carAtWkAddr;
    }

    public void setCarAtWkAddr(String carAtWkAddr) {
        this.carAtWkAddr = carAtWkAddr;
    }

    public String getCarIsInHandOfDebtor() {
        return carIsInHandOfDebtor;
    }

    public void setCarIsInHandOfDebtor(String carIsInHandOfDebtor) {
        this.carIsInHandOfDebtor = carIsInHandOfDebtor;
    }

    public String getCarSituation() {
        return carSituation;
    }

    public void setCarSituation(String carSituation) {
        this.carSituation = carSituation;
    }

    public Integer getDays3rdPartyCtrlCar() {
        return days3rdPartyCtrlCar;
    }

    public void setDays3rdPartyCtrlCar(Integer days3rdPartyCtrlCar) {
        this.days3rdPartyCtrlCar = days3rdPartyCtrlCar;
    }

    public String getCfvLocatedCar() {
        return cfvLocatedCar;
    }

    public void setCfvLocatedCar(String cfvLocatedCar) {
        this.cfvLocatedCar = cfvLocatedCar;
    }

    public String getCfvCfmStickGps() {
        return cfvCfmStickGps;
    }

    public void setCfvCfmStickGps(String cfvCfmStickGps) {
        this.cfvCfmStickGps = cfvCfmStickGps;
    }

    public String getCfvConfirmedCarLctn() {
        return cfvConfirmedCarLctn;
    }

    public void setCfvConfirmedCarLctn(String cfvConfirmedCarLctn) {
        this.cfvConfirmedCarLctn = cfvConfirmedCarLctn;
    }

    public String getCfvConfirmedCarKcode() {
        return cfvConfirmedCarKcode;
    }

    public void setCfvConfirmedCarKcode(String cfvConfirmedCarKcode) {
        this.cfvConfirmedCarKcode = cfvConfirmedCarKcode;
    }

    public Date getTimeLocatedCar() {
        return timeLocatedCar;
    }

    public void setTimeLocatedCar(Date timeLocatedCar) {
        this.timeLocatedCar = timeLocatedCar;
    }

    public String getCustCarEvaluation() {
        return custCarEvaluation;
    }

    public void setCustCarEvaluation(String custCarEvaluation) {
        this.custCarEvaluation = custCarEvaluation;
    }

    public String getCfvCarEvaluation() {
        return cfvCarEvaluation;
    }

    public void setCfvCarEvaluation(String cfvCarEvaluation) {
        this.cfvCarEvaluation = cfvCarEvaluation;
    }

    public String getCustReasonOfNotPay() {
        return custReasonOfNotPay;
    }

    public void setCustReasonOfNotPay(String custReasonOfNotPay) {
        this.custReasonOfNotPay = custReasonOfNotPay;
    }

    public String getCfvReasonOfNotPay() {
        return cfvReasonOfNotPay;
    }

    public void setCfvReasonOfNotPay(String cfvReasonOfNotPay) {
        this.cfvReasonOfNotPay = cfvReasonOfNotPay;
    }

    public String getDetailOfNotPay() {
        return detailOfNotPay;
    }

    public void setDetailOfNotPay(String detailOfNotPay) {
        this.detailOfNotPay = detailOfNotPay;
    }

    public String getSignedAgrChgJrdtn() {
        return signedAgrChgJrdtn;
    }

    public void setSignedAgrChgJrdtn(String signedAgrChgJrdtn) {
        this.signedAgrChgJrdtn = signedAgrChgJrdtn;
    }

    public String getFraudFlag() {
        return fraudFlag;
    }

    public void setFraudFlag(String fraudFlag) {
        this.fraudFlag = fraudFlag;
    }

    public String getFraudType() {
        return fraudType;
    }

    public void setFraudType(String fraudType) {
        this.fraudType = fraudType;
    }

    public String getFraudObjects() {
        return fraudObjects;
    }

    public void setFraudObjects(String fraudObjects) {
        this.fraudObjects = fraudObjects;
    }

    public String getBorrowerWkUnitFake() {
        return borrowerWkUnitFake;
    }

    public void setBorrowerWkUnitFake(String borrowerWkUnitFake) {
        this.borrowerWkUnitFake = borrowerWkUnitFake;
    }

    public String getFakeAddrInAplcnForm() {
        return fakeAddrInAplcnForm;
    }

    public void setFakeAddrInAplcnForm(String fakeAddrInAplcnForm) {
        this.fakeAddrInAplcnForm = fakeAddrInAplcnForm;
    }

    public String getConfidenceLevel() {
        return confidenceLevel;
    }

    public void setConfidenceLevel(String confidenceLevel) {
        this.confidenceLevel = confidenceLevel;
    }

    public String getEmergencyLevel() {
        return emergencyLevel;
    }

    public void setEmergencyLevel(String emergencyLevel) {
        this.emergencyLevel = emergencyLevel;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public Date getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(Date updateDate) {
        this.updateDate = updateDate;
    }

    public String getUpdatePerson() {
        return updatePerson;
    }

    public void setUpdatePerson(String updatePerson) {
        this.updatePerson = updatePerson;
    }
}
