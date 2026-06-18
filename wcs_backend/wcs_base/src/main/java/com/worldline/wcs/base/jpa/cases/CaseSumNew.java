package com.worldline.wcs.base.jpa.cases;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "CM_CASE_SUM")
public class CaseSumNew {

    @Id
    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_DATE")
    private Date createDate;

    @Column(name = "CONTRACT_ID")
    private Long contractId;

    @Column(name = "BUSINESS_PARTNER_ID")
    private Long businessPartnerId;

    @Column(name = "BUSINESS_PARTNER_NME", length = 1)
    private String businessPartnerName;

    @Column(name = "REASON_CODE", length = 2)
    private String reasonCode;

    @Column(name = "SPECIAL_CODE", length = 2)
    private String specialCode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_DATE")
    private Date updateDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "INPUT_DATE")
    private Date inputDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "OUTPUT_DATE")
    private Date outputDate;

    @Column(name = "UPDATE_FLAG", length = 1)
    private String updateFlag;

    @Column(name = "DISPLAY_FLAG", length = 1)
    private String displayFlag;

    @Column(name = "COLLECT_SEQ")
    private Integer collectSeq;

    @Column(name = "RISK_LEVEL", length = 1)
    private String riskLevel;

    @Column(name = "WRITE_OFF_FLAG", length = 1)
    private String writeOffFlag;

    @Column(name = "WRITE_OFF_REASON", length = 256)
    private String writeOffReason;

    @Column(name = "REGION_CDE", length = 4)
    private String regionCde;

    @Column(name = "STATE_CDE", length = 5)
    private String stateCde;

    @Column(name = "CITY_CDE", length = 5)
    private String cityCde;

    @Column(name = "R1_OD_FLAG", length = 1)
    private String r1OdFlag;

    @Column(name = "OD_E1_FLAG", length = 1)
    private String odE1Flag;

    @Column(name = "FIRST_INPUT_FLAG", length = 1)
    private String firstInputFlag;

    @Column(name = "OD_1_RENTAL_ID")
    private Integer od1RentalId;

    @Column(name = "OD_2_RENTAL_ID")
    private Integer od2RentalId;

    @Column(name = "CURR_RENTAL_ID")
    private Integer currRentalId;

    @Column(name = "RENTAL_TERMS")
    private Integer rentalTerms;

    @Column(name = "RENTAL_UN_PAID", length = 5)
    private String unPaidRentals;

    @Column(name = "PAID_TERMS", length = 5)
    private String paidRentals;

    @Column(name = "total_paid_principal", precision = 18, scale = 5)
    private BigDecimal totalPaidPrincipal;

    @Column(name = "OD_LB_FLAG", length = 1)
    private String odLBFlag;

    @Column(name = "WF_LB_FLAG", length = 1)
    private String wfLBFlag;

    @Column(name = "score_card")
    private BigDecimal scoreCard;

    @Column(name = "M2_RISK_LEVEL", length = 8)
    private String m2RiskLevel;

    @Column(name = "m2_score_card")
    private BigDecimal m2ScoreCard;

    @Column(name = "total_paid_interest", precision = 18, scale = 5)
    private BigDecimal totalPaidInterest;

    @Column(name = "RENTAL_TOTALOD_AMT", precision = 18, scale = 5)
    private BigDecimal rentalTotalOdAmt;

    @Column(name = "total_paid_charge", precision = 18, scale = 5)
    private BigDecimal totalPaidCharge;

    @Column(name = "GAP_COST_IND", length = 1)
    private String gapInsuranceFlag;

    @Column(name = "total_paid_penalty", precision = 18, scale = 5)
    private BigDecimal totalPaidPenalty;

    @Column(name = "TOTAL_PAID_AMT", precision = 18, scale = 5)
    private BigDecimal totalPaidAmt;

    @Column(name = "OD_PRICIPAL_AMT", precision = 18, scale = 5)
    private BigDecimal odPricipalAmt;

    @Column(name = "OD_INTEREST_AMT", precision = 18, scale = 5)
    private BigDecimal odInterestAmt;

    @Column(name = "OD_CHARGE_AMT", precision = 18, scale = 5)
    private BigDecimal odChargeAmt;

    @Column(name = "COLL_FEE_AMT", precision = 18, scale = 5)
    private BigDecimal odCollFeeAmt;

    @Column(name = "RESPOSS_FEE_AMT", precision = 18, scale = 5)
    private BigDecimal respossFeeAmt;

    @Column(name = "LEGAL_FEE_AMT", precision = 18, scale = 5)
    private BigDecimal legalFeeAmt;

    @Column(name = "OD_PENALTY_AMT", precision = 18, scale = 5)
    private BigDecimal odPenaltyAmt;

    @Column(name = "TOTAL_OD_AMT", precision = 18, scale = 5)
    private BigDecimal totalOdAmt;

    @Column(name = "reside_due_principal_amt", precision = 18, scale = 5)
    private BigDecimal residuePrincipalAmt;

    @Column(name = "last_paid_amt", precision = 18, scale = 5)
    private BigDecimal lastPaidAmt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "last_paid_date")
    private Date lastPaidDate;

    @Column(name = "CONTRACT_NO")
    private String contractNo;

    @Column(name = "OVERDUE_DD")
    private Integer overdueDD;

    @Column(name = "LAST_COLLECTION_CODE")
    private String lastCollectionCode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LAST_COLLECTION_TIME")
    private Date lastCollectionTime;

    @Column(name = "ABS_FLAG")
    private String absFlag;

    @Column(name = "vps_flag")
    private String vpsFlag;

    @Column(name = "financed_amt")
    private BigDecimal financedAmt;

    @Column(name = "financial_product_id")
    private String financialProductId;

    @Column(name = "financial_product_nme")
    private String financialProductNme;

    @Column(name = "occupation_dsc")
    private String occupationDsc;

    @Column(name = "occupation_cde")
    private String occupationCde;

    @Column(name = "asset_model_dsc")
    private String assetModelDsc;

    @Column(name = "vin_nbr")
    private String vinNbr;

    @Column(name = "vehicle_reg_nbr")
    private String vehicleRegNbr;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CONTRACT_END_DATE")
    private Date contractEndDate;

    @Column(name = "cash_deposit_pct", precision = 18, scale = 5)
    private BigDecimal cashDepositPct;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CONTRACT_START_DATE")
    private Date contractStartDate;

    @Column(name = "payment_DD")
    private String paymentDD;

    @Column(name = "REQUEST_STATUS_CDE")
    private String requestStatusCde;

    @Column(name = "REQUEST_STATUS_DSC")
    private String requestStatusDsc;

    @Column(name = "ET_STATUS")
    private String etStatus;

    @Column(name = "restructure_status")
    private String restructureStatus;

    @Column(name = "balloon_restructure_status")
    private String balloonRestructureStatus;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "FIRST_UNPAID_DATE")
    private Date firstUnpaidDate;

    @Column(name = "residual_amt", precision = 18, scale = 5)
    private BigDecimal residualAmt;

    @Column(name = "residual_total_amt", precision = 18, scale = 5)
    private BigDecimal residueTotalAmt;

    @Column(name = "undue_principal_amt", precision = 18, scale = 5)
    private BigDecimal unduePrincipalAmt;

    @Column(name = "undue_interest_amt", precision = 18, scale = 5)
    private BigDecimal undueInterestAmt;

    @Column(name = "residue_Interest_Amt", precision = 18, scale = 5)
    private BigDecimal residueInterestAmt;

    @Column(name = "FRAUD_CODE")
    private String fraudCode;

    @Column(name = "REPOSS_STATUS")
    private String repossStatus;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REPOSS_DATE")
    private Date repossDate;

    @Column(name = "CLIENT_GROUP_CODE")
    private String clientGroupCode;

    @Column(name = "COLLECTION_PAUSE_FLAG")
    private String collectionPauseFlag;

    @Column(name = "NCA_WRITEOFF_FLAG")
    private String ncaWriteoffFlag;

    @Column(name = "CITY_NME")
    private String cityNme;

    @Column(name = "STATE_NME")
    private String stateNme;

    @Column(name = "PTP_RESULT")
    private String ptpResult;

    @Column(name = "LAST_HAND")
    private String lastHand;

    @Column(name = "dealer_id")
    private String dealerId;

    @Column(name = "dealer_nme")
    private String dealerNme;

    @Column(name = "MANUAL_RISK_FLAG")
    private String manualRiskFlag;

    @Column(name = "LITIGA_FLAG")
    private String litigaFlag;

    @Temporal(TemporalType.DATE)
    @Column(name = "LITIGA_FLAG_DATE")
    private Date litigaFlagDate;

    @Column(name = "PTP_STATUS")
    private String ptpStatus;

    @Column(name = "STRAWBUYER_FLAG")
    private String strawbuyerFlag;

    @Column(name = "sign_jurisdiction_flag")
    private String signJurisdictionFlag;

    @Column(name = "lost_contact_flag")
    private String lostContactFlag;

    @Column(name = "SME_FLAG")
    private String smeFlag;

    @Column(name = "FIELD_TYPE_FLAG")
    private String fieldTypeFlag;

    @Column(name = "low_risk_flag")
    private String lowRiskFlag;

    @Column(name = "union_Certificate")
    private String unionCertificate;

    @Column(name = "MORTAGE_FLAG")
    private String mortageFlag;

    @Column(name = "ENGINE_NO", length = 60)
    private String engineNo;

    @Column(name = "OUT_STATUS", length = 60)
    private String outStatus;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "OUT_CLOSED_DATE")
    private Date outClosedDate;

    @Column(name = "REPAIR_STATUS", length = 1)
    private String repairStatus;

    @Column(name = "OVERDUE_INTEREST_IND", length = 1)
    private String overdueInterestInd;

    @Column(name = "MAN_WRITEOFF_COLL", length = 1)
    private String manWriteoffColl;

    @Column(name = "PRE_POSITION_ID", length = 10)
    private String prePositionId;

    @Column(name = "OUTSOURCE_LITIGA_FLAG", length = 1)
    private String outsourceLitigaFlag;

    @Column(name = "JL_FLAG", length = 1)
    private String jlFlag;

    @Column(name = "OUTSOURCE_LITIGA_TYPE", length = 1)
    private String outsourceLitigaType;

    @Column(name = "DEATH_FLAG", length = 1)
    private String deathFlag;

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public Long getBusinessPartnerId() {
        return businessPartnerId;
    }

    public void setBusinessPartnerId(Long businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    public String getBusinessPartnerName() {
        return businessPartnerName;
    }

    public void setBusinessPartnerName(String businessPartnerName) {
        this.businessPartnerName = businessPartnerName;
    }

    public String getReasonCode() {
        return reasonCode;
    }

    public void setReasonCode(String reasonCode) {
        this.reasonCode = reasonCode;
    }

    public String getSpecialCode() {
        return specialCode;
    }

    public void setSpecialCode(String specialCode) {
        this.specialCode = specialCode;
    }

    public Date getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(Date updateDate) {
        this.updateDate = updateDate;
    }

    public Date getInputDate() {
        return inputDate;
    }

    public void setInputDate(Date inputDate) {
        this.inputDate = inputDate;
    }

    public Date getOutputDate() {
        return outputDate;
    }

    public void setOutputDate(Date outputDate) {
        this.outputDate = outputDate;
    }

    public String getUpdateFlag() {
        return updateFlag;
    }

    public void setUpdateFlag(String updateFlag) {
        this.updateFlag = updateFlag;
    }

    public String getDisplayFlag() {
        return displayFlag;
    }

    public void setDisplayFlag(String displayFlag) {
        this.displayFlag = displayFlag;
    }

    public Integer getCollectSeq() {
        return collectSeq;
    }

    public void setCollectSeq(Integer collectSeq) {
        this.collectSeq = collectSeq;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getWriteOffFlag() {
        return writeOffFlag;
    }

    public void setWriteOffFlag(String writeOffFlag) {
        this.writeOffFlag = writeOffFlag;
    }

    public String getWriteOffReason() {
        return writeOffReason;
    }

    public void setWriteOffReason(String writeOffReason) {
        this.writeOffReason = writeOffReason;
    }

    public String getRegionCde() {
        return regionCde;
    }

    public void setRegionCde(String regionCde) {
        this.regionCde = regionCde;
    }

    public String getStateCde() {
        return stateCde;
    }

    public void setStateCde(String stateCde) {
        this.stateCde = stateCde;
    }

    public String getCityCde() {
        return cityCde;
    }

    public void setCityCde(String cityCde) {
        this.cityCde = cityCde;
    }

    public String getR1OdFlag() {
        return r1OdFlag;
    }

    public void setR1OdFlag(String r1OdFlag) {
        this.r1OdFlag = r1OdFlag;
    }

    public String getOdE1Flag() {
        return odE1Flag;
    }

    public void setOdE1Flag(String odE1Flag) {
        this.odE1Flag = odE1Flag;
    }

    public String getFirstInputFlag() {
        return firstInputFlag;
    }

    public void setFirstInputFlag(String firstInputFlag) {
        this.firstInputFlag = firstInputFlag;
    }

    public Integer getOd1RentalId() {
        return od1RentalId;
    }

    public void setOd1RentalId(Integer od1RentalId) {
        this.od1RentalId = od1RentalId;
    }

    public Integer getOd2RentalId() {
        return od2RentalId;
    }

    public void setOd2RentalId(Integer od2RentalId) {
        this.od2RentalId = od2RentalId;
    }

    public Integer getCurrRentalId() {
        return currRentalId;
    }

    public void setCurrRentalId(Integer currRentalId) {
        this.currRentalId = currRentalId;
    }

    public Integer getRentalTerms() {
        return rentalTerms;
    }

    public void setRentalTerms(Integer rentalTerms) {
        this.rentalTerms = rentalTerms;
    }

    public String getUnPaidRentals() {
        return unPaidRentals;
    }

    public void setUnPaidRentals(String unPaidRentals) {
        this.unPaidRentals = unPaidRentals;
    }

    public String getPaidRentals() {
        return paidRentals;
    }

    public void setPaidRentals(String paidRentals) {
        this.paidRentals = paidRentals;
    }

    public BigDecimal getTotalPaidPrincipal() {
        return totalPaidPrincipal;
    }

    public void setTotalPaidPrincipal(BigDecimal totalPaidPrincipal) {
        this.totalPaidPrincipal = totalPaidPrincipal;
    }

    public String getOdLBFlag() {
        return odLBFlag;
    }

    public void setOdLBFlag(String odLBFlag) {
        this.odLBFlag = odLBFlag;
    }

    public String getWfLBFlag() {
        return wfLBFlag;
    }

    public void setWfLBFlag(String wfLBFlag) {
        this.wfLBFlag = wfLBFlag;
    }

    public BigDecimal getScoreCard() {
        return scoreCard;
    }

    public void setScoreCard(BigDecimal scoreCard) {
        this.scoreCard = scoreCard;
    }

    public String getM2RiskLevel() {
        return m2RiskLevel;
    }

    public void setM2RiskLevel(String m2RiskLevel) {
        this.m2RiskLevel = m2RiskLevel;
    }

    public BigDecimal getM2ScoreCard() {
        return m2ScoreCard;
    }

    public void setM2ScoreCard(BigDecimal m2ScoreCard) {
        this.m2ScoreCard = m2ScoreCard;
    }

    public BigDecimal getTotalPaidInterest() {
        return totalPaidInterest;
    }

    public void setTotalPaidInterest(BigDecimal totalPaidInterest) {
        this.totalPaidInterest = totalPaidInterest;
    }

    public BigDecimal getRentalTotalOdAmt() {
        return rentalTotalOdAmt;
    }

    public void setRentalTotalOdAmt(BigDecimal rentalTotalOdAmt) {
        this.rentalTotalOdAmt = rentalTotalOdAmt;
    }

    public BigDecimal getTotalPaidCharge() {
        return totalPaidCharge;
    }

    public void setTotalPaidCharge(BigDecimal totalPaidCharge) {
        this.totalPaidCharge = totalPaidCharge;
    }

    public String getGapInsuranceFlag() {
        return gapInsuranceFlag;
    }

    public void setGapInsuranceFlag(String gapInsuranceFlag) {
        this.gapInsuranceFlag = gapInsuranceFlag;
    }

    public BigDecimal getTotalPaidPenalty() {
        return totalPaidPenalty;
    }

    public void setTotalPaidPenalty(BigDecimal totalPaidPenalty) {
        this.totalPaidPenalty = totalPaidPenalty;
    }

    public BigDecimal getTotalPaidAmt() {
        return totalPaidAmt;
    }

    public void setTotalPaidAmt(BigDecimal totalPaidAmt) {
        this.totalPaidAmt = totalPaidAmt;
    }

    public BigDecimal getOdPricipalAmt() {
        return odPricipalAmt;
    }

    public void setOdPricipalAmt(BigDecimal odPricipalAmt) {
        this.odPricipalAmt = odPricipalAmt;
    }

    public BigDecimal getOdInterestAmt() {
        return odInterestAmt;
    }

    public void setOdInterestAmt(BigDecimal odInterestAmt) {
        this.odInterestAmt = odInterestAmt;
    }

    public BigDecimal getOdChargeAmt() {
        return odChargeAmt;
    }

    public void setOdChargeAmt(BigDecimal odChargeAmt) {
        this.odChargeAmt = odChargeAmt;
    }

    public BigDecimal getOdCollFeeAmt() {
        return odCollFeeAmt;
    }

    public void setOdCollFeeAmt(BigDecimal odCollFeeAmt) {
        this.odCollFeeAmt = odCollFeeAmt;
    }

    public BigDecimal getRespossFeeAmt() {
        return respossFeeAmt;
    }

    public void setRespossFeeAmt(BigDecimal respossFeeAmt) {
        this.respossFeeAmt = respossFeeAmt;
    }

    public BigDecimal getLegalFeeAmt() {
        return legalFeeAmt;
    }

    public void setLegalFeeAmt(BigDecimal legalFeeAmt) {
        this.legalFeeAmt = legalFeeAmt;
    }

    public BigDecimal getOdPenaltyAmt() {
        return odPenaltyAmt;
    }

    public void setOdPenaltyAmt(BigDecimal odPenaltyAmt) {
        this.odPenaltyAmt = odPenaltyAmt;
    }

    public BigDecimal getTotalOdAmt() {
        return totalOdAmt;
    }

    public void setTotalOdAmt(BigDecimal totalOdAmt) {
        this.totalOdAmt = totalOdAmt;
    }

    public BigDecimal getResiduePrincipalAmt() {
        return residuePrincipalAmt;
    }

    public void setResiduePrincipalAmt(BigDecimal residuePrincipalAmt) {
        this.residuePrincipalAmt = residuePrincipalAmt;
    }

    public BigDecimal getLastPaidAmt() {
        return lastPaidAmt;
    }

    public void setLastPaidAmt(BigDecimal lastPaidAmt) {
        this.lastPaidAmt = lastPaidAmt;
    }

    public Date getLastPaidDate() {
        return lastPaidDate;
    }

    public void setLastPaidDate(Date lastPaidDate) {
        this.lastPaidDate = lastPaidDate;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public Integer getOverdueDD() {
        return overdueDD;
    }

    public void setOverdueDD(Integer overdueDD) {
        this.overdueDD = overdueDD;
    }

    public String getLastCollectionCode() {
        return lastCollectionCode;
    }

    public void setLastCollectionCode(String lastCollectionCode) {
        this.lastCollectionCode = lastCollectionCode;
    }

    public Date getLastCollectionTime() {
        return lastCollectionTime;
    }

    public void setLastCollectionTime(Date lastCollectionTime) {
        this.lastCollectionTime = lastCollectionTime;
    }

    public String getAbsFlag() {
        return absFlag;
    }

    public void setAbsFlag(String absFlag) {
        this.absFlag = absFlag;
    }

    public String getVpsFlag() {
        return vpsFlag;
    }

    public void setVpsFlag(String vpsFlag) {
        this.vpsFlag = vpsFlag;
    }

    public BigDecimal getFinancedAmt() {
        return financedAmt;
    }

    public void setFinancedAmt(BigDecimal financedAmt) {
        this.financedAmt = financedAmt;
    }

    public String getFinancialProductId() {
        return financialProductId;
    }

    public void setFinancialProductId(String financialProductId) {
        this.financialProductId = financialProductId;
    }

    public String getFinancialProductNme() {
        return financialProductNme;
    }

    public void setFinancialProductNme(String financialProductNme) {
        this.financialProductNme = financialProductNme;
    }

    public String getOccupationDsc() {
        return occupationDsc;
    }

    public void setOccupationDsc(String occupationDsc) {
        this.occupationDsc = occupationDsc;
    }

    public String getOccupationCde() {
        return occupationCde;
    }

    public void setOccupationCde(String occupationCde) {
        this.occupationCde = occupationCde;
    }

    public String getAssetModelDsc() {
        return assetModelDsc;
    }

    public void setAssetModelDsc(String assetModelDsc) {
        this.assetModelDsc = assetModelDsc;
    }

    public String getVinNbr() {
        return vinNbr;
    }

    public void setVinNbr(String vinNbr) {
        this.vinNbr = vinNbr;
    }

    public String getVehicleRegNbr() {
        return vehicleRegNbr;
    }

    public void setVehicleRegNbr(String vehicleRegNbr) {
        this.vehicleRegNbr = vehicleRegNbr;
    }

    public Date getContractEndDate() {
        return contractEndDate;
    }

    public void setContractEndDate(Date contractEndDate) {
        this.contractEndDate = contractEndDate;
    }

    public BigDecimal getCashDepositPct() {
        return cashDepositPct;
    }

    public void setCashDepositPct(BigDecimal cashDepositPct) {
        this.cashDepositPct = cashDepositPct;
    }

    public Date getContractStartDate() {
        return contractStartDate;
    }

    public void setContractStartDate(Date contractStartDate) {
        this.contractStartDate = contractStartDate;
    }

    public String getPaymentDD() {
        return paymentDD;
    }

    public void setPaymentDD(String paymentDD) {
        this.paymentDD = paymentDD;
    }

    public String getRequestStatusCde() {
        return requestStatusCde;
    }

    public void setRequestStatusCde(String requestStatusCde) {
        this.requestStatusCde = requestStatusCde;
    }

    public String getRequestStatusDsc() {
        return requestStatusDsc;
    }

    public void setRequestStatusDsc(String requestStatusDsc) {
        this.requestStatusDsc = requestStatusDsc;
    }

    public String getEtStatus() {
        return etStatus;
    }

    public void setEtStatus(String etStatus) {
        this.etStatus = etStatus;
    }

    public String getRestructureStatus() {
        return restructureStatus;
    }

    public void setRestructureStatus(String restructureStatus) {
        this.restructureStatus = restructureStatus;
    }

    public String getBalloonRestructureStatus() {
        return balloonRestructureStatus;
    }

    public void setBalloonRestructureStatus(String balloonRestructureStatus) {
        this.balloonRestructureStatus = balloonRestructureStatus;
    }

    public Date getFirstUnpaidDate() {
        return firstUnpaidDate;
    }

    public void setFirstUnpaidDate(Date firstUnpaidDate) {
        this.firstUnpaidDate = firstUnpaidDate;
    }

    public BigDecimal getResidualAmt() {
        return residualAmt;
    }

    public void setResidualAmt(BigDecimal residualAmt) {
        this.residualAmt = residualAmt;
    }

    public BigDecimal getResidueTotalAmt() {
        return residueTotalAmt;
    }

    public void setResidueTotalAmt(BigDecimal residueTotalAmt) {
        this.residueTotalAmt = residueTotalAmt;
    }

    public BigDecimal getUnduePrincipalAmt() {
        return unduePrincipalAmt;
    }

    public void setUnduePrincipalAmt(BigDecimal unduePrincipalAmt) {
        this.unduePrincipalAmt = unduePrincipalAmt;
    }

    public BigDecimal getUndueInterestAmt() {
        return undueInterestAmt;
    }

    public void setUndueInterestAmt(BigDecimal undueInterestAmt) {
        this.undueInterestAmt = undueInterestAmt;
    }

    public BigDecimal getResidueInterestAmt() {
        return residueInterestAmt;
    }

    public void setResidueInterestAmt(BigDecimal residueInterestAmt) {
        this.residueInterestAmt = residueInterestAmt;
    }

    public String getFraudCode() {
        return fraudCode;
    }

    public void setFraudCode(String fraudCode) {
        this.fraudCode = fraudCode;
    }

    public String getRepossStatus() {
        return repossStatus;
    }

    public void setRepossStatus(String repossStatus) {
        this.repossStatus = repossStatus;
    }

    public Date getRepossDate() {
        return repossDate;
    }

    public void setRepossDate(Date repossDate) {
        this.repossDate = repossDate;
    }

    public String getClientGroupCode() {
        return clientGroupCode;
    }

    public void setClientGroupCode(String clientGroupCode) {
        this.clientGroupCode = clientGroupCode;
    }

    public String getCollectionPauseFlag() {
        return collectionPauseFlag;
    }

    public void setCollectionPauseFlag(String collectionPauseFlag) {
        this.collectionPauseFlag = collectionPauseFlag;
    }

    public String getNcaWriteoffFlag() {
        return ncaWriteoffFlag;
    }

    public void setNcaWriteoffFlag(String ncaWriteoffFlag) {
        this.ncaWriteoffFlag = ncaWriteoffFlag;
    }

    public String getCityNme() {
        return cityNme;
    }

    public void setCityNme(String cityNme) {
        this.cityNme = cityNme;
    }

    public String getStateNme() {
        return stateNme;
    }

    public void setStateNme(String stateNme) {
        this.stateNme = stateNme;
    }

    public String getPtpResult() {
        return ptpResult;
    }

    public void setPtpResult(String ptpResult) {
        this.ptpResult = ptpResult;
    }

    public String getLastHand() {
        return lastHand;
    }

    public void setLastHand(String lastHand) {
        this.lastHand = lastHand;
    }

    public String getDealerId() {
        return dealerId;
    }

    public void setDealerId(String dealerId) {
        this.dealerId = dealerId;
    }

    public String getDealerNme() {
        return dealerNme;
    }

    public void setDealerNme(String dealerNme) {
        this.dealerNme = dealerNme;
    }

    public String getManualRiskFlag() {
        return manualRiskFlag;
    }

    public void setManualRiskFlag(String manualRiskFlag) {
        this.manualRiskFlag = manualRiskFlag;
    }

    public String getLitigaFlag() {
        return litigaFlag;
    }

    public void setLitigaFlag(String litigaFlag) {
        this.litigaFlag = litigaFlag;
    }

    public Date getLitigaFlagDate() {
        return litigaFlagDate;
    }

    public void setLitigaFlagDate(Date litigaFlagDate) {
        this.litigaFlagDate = litigaFlagDate;
    }

    public String getPtpStatus() {
        return ptpStatus;
    }

    public void setPtpStatus(String ptpStatus) {
        this.ptpStatus = ptpStatus;
    }

    public String getStrawbuyerFlag() {
        return strawbuyerFlag;
    }

    public void setStrawbuyerFlag(String strawbuyerFlag) {
        this.strawbuyerFlag = strawbuyerFlag;
    }

    public String getSignJurisdictionFlag() {
        return signJurisdictionFlag;
    }

    public void setSignJurisdictionFlag(String signJurisdictionFlag) {
        this.signJurisdictionFlag = signJurisdictionFlag;
    }

    public String getLostContactFlag() {
        return lostContactFlag;
    }

    public void setLostContactFlag(String lostContactFlag) {
        this.lostContactFlag = lostContactFlag;
    }

    public String getSmeFlag() {
        return smeFlag;
    }

    public void setSmeFlag(String smeFlag) {
        this.smeFlag = smeFlag;
    }

    public String getFieldTypeFlag() {
        return fieldTypeFlag;
    }

    public void setFieldTypeFlag(String fieldTypeFlag) {
        this.fieldTypeFlag = fieldTypeFlag;
    }

    public String getLowRiskFlag() {
        return lowRiskFlag;
    }

    public void setLowRiskFlag(String lowRiskFlag) {
        this.lowRiskFlag = lowRiskFlag;
    }

    public String getUnionCertificate() {
        return unionCertificate;
    }

    public void setUnionCertificate(String unionCertificate) {
        this.unionCertificate = unionCertificate;
    }

    public String getMortageFlag() {
        return mortageFlag;
    }

    public void setMortageFlag(String mortageFlag) {
        this.mortageFlag = mortageFlag;
    }

    public String getEngineNo() {
        return engineNo;
    }

    public void setEngineNo(String engineNo) {
        this.engineNo = engineNo;
    }

    public String getOutStatus() {
        return outStatus;
    }

    public void setOutStatus(String outStatus) {
        this.outStatus = outStatus;
    }

    public Date getOutClosedDate() {
        return outClosedDate;
    }

    public void setOutClosedDate(Date outClosedDate) {
        this.outClosedDate = outClosedDate;
    }

    public String getRepairStatus() {
        return repairStatus;
    }

    public void setRepairStatus(String repairStatus) {
        this.repairStatus = repairStatus;
    }

    public String getOverdueInterestInd() {
        return overdueInterestInd;
    }

    public void setOverdueInterestInd(String overdueInterestInd) {
        this.overdueInterestInd = overdueInterestInd;
    }

    public String getManWriteoffColl() {
        return manWriteoffColl;
    }

    public void setManWriteoffColl(String manWriteoffColl) {
        this.manWriteoffColl = manWriteoffColl;
    }

    public String getPrePositionId() {
        return prePositionId;
    }

    public void setPrePositionId(String prePositionId) {
        this.prePositionId = prePositionId;
    }

    public String getOutsourceLitigaFlag() {
        return outsourceLitigaFlag;
    }

    public void setOutsourceLitigaFlag(String outsourceLitigaFlag) {
        this.outsourceLitigaFlag = outsourceLitigaFlag;
    }

    public String getJlFlag() {
        return jlFlag;
    }

    public void setJlFlag(String jlFlag) {
        this.jlFlag = jlFlag;
    }

    public String getOutsourceLitigaType() {
        return outsourceLitigaType;
    }

    public void setOutsourceLitigaType(String outsourceLitigaType) {
        this.outsourceLitigaType = outsourceLitigaType;
    }

    public String getDeathFlag() {
        return deathFlag;
    }

    public void setDeathFlag(String deathFlag) {
        this.deathFlag = deathFlag;
    }

}
