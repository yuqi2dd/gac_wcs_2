package net.atos.wcs.entity.cases;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;

import net.atos.wcs.entity.cms.GacBpMain;
import net.atos.wcs.entity.cms.GacContract;
import workbench.entities.generated.MyCase;

public class CaseSumNew {
	private String caseId;
	private Date createDate; // 创建时间
	private Long contractId; // 合同ID
	private Long businessPartnerId; // 贷款人id
	private String businessPartnerName;// 贷款人姓名 added by ysh
	private String reasonCode; // 入催原因
	private String specialCode; // 特殊入催标识
	private String contractNo; // 合同号
	private Date updateDate; // 更新时间
	private Date inputDate; // 入催日期
	private Date outputDate; // 出催日期
	private String updateFlag; // 更新标识（新增或更新）
	private String displayFlag; // 显示标识
	private Integer collectSeq; // 入催次数
	private String riskLevel; // 风险级别
	private String writeOffFlag; // 核销标识
	private String writeOffReason; // 核销原因
	private String regionCde; // 区域代码
	private String stateCde; // 省份代码
	private String cityCde; // 城市代码
	private String r1OdFlag; // 首期有没有逾期(Y:是 N:不是)
	private String odE1Flag; // 当前是否处于首期逾期中(Y:是 N:不是)
	private String firstInputFlag; // 是否首次逾期
	private Integer od1RentalId; // 当前逾期的最远RENTAL的期号 （最早逾期期号）
	private Integer od2RentalId; // 当前逾期的最近RENTAL的期号（上一次逾期期号）
	private Integer currRentalId; // 当前期号
	private Integer rentalTerms; // 合同总的贷款期数
	private BigDecimal odPricipalAmt; // 到期未偿的本金
	private BigDecimal odInterestAmt; // 到期未偿的利息
	private BigDecimal odChargeAmt; // 已经产生的费用（逾期费用）
	private BigDecimal odCollFeeAmt;//未偿催收工本费
	private BigDecimal respossFeeAmt;//收车费
	private BigDecimal legalFeeAmt;//诉讼费
	private BigDecimal odPenaltyAmt; // 逾期罚息 added by ysh
	private BigDecimal totalOdAmt; // 上述合计
	private Integer overdueDD; // 逾期天数
	private Integer overdueDD1;
	private String ptpStatus; // 是否正在履行承诺还款
	private String ptpResult; // PTP结果、PTP承诺兑现标识
	private String lastCollectionCode; // 最近行动代码
	private Timestamp lastCollectionTime; // 最近行动时间
	private String absFlag;//ABS标识 added by ysh

	// added by ysh
	private String vpsFlag;// VPS标识
	private BigDecimal financedAmt;// 贷款金额
	private String financialProductId;// 产品ID
	private String financialProductNme;// 贷款产品名称
	private String assetModelDsc;// 车型
	private String vinNbr;// 车架
	private String vehicleRegNbr;// 车牌号
	private Date contractEndDate;// 合同终止日期
	private Date contractStartDate;// 合同开始日期
	private BigDecimal cashDepositPct;// 首付比例cash_deposit_pct
	private String paymentDD;// 付款日
	private BigDecimal residualAmt; // 百灵尾款
	private BigDecimal unduePrincipalAmt;// 未到期本金总计
	private BigDecimal residuePrincipalAmt;// 剩余本金总计=未到期本金总计+逾期本金总计
	private BigDecimal undueInterestAmt;// 未到期利息总计
	private BigDecimal residueInterestAmt;// 剩余利息总计=未到期利息总计+逾期利息总计
	private BigDecimal residueTotalAmt;// 剩余金额总计=剩余本金总计+剩余利息总计+逾期费用（无未到期费用）总计+逾期罚息(无未到期罚息)总计
	private BigDecimal lastPaidAmt;// 最近一次还款金额
	private Date lastPaidDate;// 最近一次还款日期
	private String occupationDsc;// 职业类型描述
	private String occupationCde;// 职业类型
	private String dealerId;// 经销商ID
	private String dealerNme;// 经销商名称
	private Date firstUnpaidDate;// 逾期首次未偿日期
	private String requestStatusCde;// 合同状态编号,包含了还款状态等
	private String requestStatusDsc;// 合同状态描述,包含了还款状态等
	private String etStatus;// et状态
	private String restructureStatus;// 展期状态
	private String balloonRestructureStatus;// 百灵展期状态
	private String paidRentals;// 已偿还期数
	private String unPaidRentals;// 未偿还期数
	private BigDecimal rentalTotalOdAmt;// 逾期月供总金额

	private BigDecimal totalPaidPrincipal;// 已偿还本金总计
	private BigDecimal totalPaidInterest;// 已偿还利息总计
	private BigDecimal totalPaidCharge;// 已偿还费用总计
	private BigDecimal totalPaidPenalty;// 已偿还罚息总计
	private BigDecimal totalPaidAmt;// 已收回金额=已偿还本金总计+已偿还利息总计+已偿还费用总计+已偿还罚息总计
	private String odLBFlag;// 逾期180天回传LIT标识状态 Y表示已回传,N标识未回传
	private String wfLBFlag;// 核销时回传LIT标识状态 Y表示已回传,N标识未回传
	private String gapInsuranceFlag;//GAP保险标识 add by ysh
	// added by cjl
	private String fraudCode;// 欺诈标识 added by cjl
	private String clientGroupCode;// 敏感客户群标识 added by cjl
	private String collectionPauseFlag;// 停催标识 added by cjl
	private String ncaWriteoffFlag;// 核销后不再追偿标识 added by cjl
	private String manualRiskFlag;// 手工网险标识 added by cjl
	private String litigaFlag; // 诉讼标识
	private Date litigaFlagDate; // 诉讼标识
	private String signJurisdictionFlag; // 是否已签署变更管辖权协议
	private String lostContactFlag;// 是否已失联

	private String stateNme;// 省名
	private String cityNme;// 城市名
	private String lastHand; // 最后一次外包手别
	private String repossStatus; // 收车状态，默认N未收车；Y已收车 added by luheqiang
	private Date repossDate; // 收车时间 added by luheqiang
	private String strawbuyerFlag; // 代购标识 added by luheqiang
	private String fieldTypeFlag; // 实地标识：F-实地覆盖 C-征信员覆盖 N-无实地无征信员

	private MyCase myCase;
	private GacBpMain bpMain;
	private GacContract contract;

	private String engineNo;//发动机号
	//add by 20151026
	private String outStatus;
	private Date outClosedDate;

	private String repairStatus;//信息修复状态

	private String overdueInterestInd;

	private String manWriteoffColl;//人工进入待核销且车辆处置

	private String lowRiskFlag;//低风险客户

	private String mortageFlag ;//免抵押标识

	private String smeFlag;
	private String unionCertificate;

	private BigDecimal scoreCard;// 催收评分
	private String prePositionId;
	private String outsourceLitigaFlag;//外包诉讼标识，用于专员区域管理配置的条件

	private BigDecimal m2ScoreCard;// M2风险评分
	private String m2RiskLevel;// M2风险等级
	private String jlFlag;
	private String outsourceLitigaType;
	private String deathFlag;
	public BigDecimal getScoreCard() {
		return scoreCard;
	}

	public void setScoreCard(BigDecimal scoreCard) {
		this.scoreCard = scoreCard;
	}

	public CaseSumNew() {
		this.ptpStatus = "N";
		this.repossStatus = "N";
	}

	public CaseSumNew(String caseId) {
		this.caseId = caseId;
	}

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

	public MyCase getMyCase() {
		return myCase;
	}

	public void setMyCase(MyCase myCase) {
		this.myCase = myCase;
	}

	public GacBpMain getBpMain() {
		return bpMain;
	}

	public void setBpMain(GacBpMain bpMain) {
		this.bpMain = bpMain;
	}

	public GacContract getContract() {
		return contract;
	}

	public void setContract(GacContract contract) {
		this.contract = contract;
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

	public BigDecimal getTotalOdAmt() {
		return totalOdAmt;
	}

	public void setTotalOdAmt(BigDecimal totalOdAmt) {
		this.totalOdAmt = totalOdAmt;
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

	public String getFinancialProductNme() {
		return financialProductNme;
	}

	public void setFinancialProductNme(String financialProductNme) {
		this.financialProductNme = financialProductNme;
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

	public String getFinancialProductId() {
		return financialProductId;
	}

	public void setFinancialProductId(String financialProductId) {
		this.financialProductId = financialProductId;
	}

	public String getFraudCode() {
		return fraudCode;
	}

	public void setFraudCode(String fraudCode) {
		this.fraudCode = fraudCode;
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

	public String getLastCollectionCode() {
		return lastCollectionCode;
	}

	public void setLastCollectionCode(String lastCollectionCode) {
		this.lastCollectionCode = lastCollectionCode;
	}

	public Timestamp getLastCollectionTime() {
		return lastCollectionTime;
	}

	public void setLastCollectionTime(Timestamp lastCollectionTime) {
		this.lastCollectionTime = lastCollectionTime;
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

	public BigDecimal getResidualAmt() {
		return residualAmt;
	}

	public void setResidualAmt(BigDecimal residualAmt) {
		this.residualAmt = residualAmt;
	}

	public BigDecimal getUnduePrincipalAmt() {
		return unduePrincipalAmt;
	}

	public void setUnduePrincipalAmt(BigDecimal unduePrincipalAmt) {
		this.unduePrincipalAmt = unduePrincipalAmt;
	}

	public BigDecimal getOdPenaltyAmt() {
		return odPenaltyAmt;
	}

	public void setOdPenaltyAmt(BigDecimal odPenaltyAmt) {
		this.odPenaltyAmt = odPenaltyAmt;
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

	public String getLastHand() {
		return lastHand;
	}

	public void setLastHand(String lastHand) {
		this.lastHand = lastHand;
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

	public BigDecimal getResidueTotalAmt() {
		return residueTotalAmt;
	}

	public void setResidueTotalAmt(BigDecimal residueTotalAmt) {
		this.residueTotalAmt = residueTotalAmt;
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

	public Date getFirstUnpaidDate() {
		return firstUnpaidDate;
	}

	public void setFirstUnpaidDate(Date firstUnpaidDate) {
		this.firstUnpaidDate = firstUnpaidDate;
	}

	public String getBusinessPartnerName() {
		return businessPartnerName;
	}

	public void setBusinessPartnerName(String businessPartnerName) {
		this.businessPartnerName = businessPartnerName;
	}

	public Integer getOverdueDD1() {
		return overdueDD1;
	}

	public void setOverdueDD1(Integer overdueDD1) {
		this.overdueDD1 = overdueDD1;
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

	public String getPaidRentals() {
		return paidRentals;
	}

	public void setPaidRentals(String paidRentals) {
		this.paidRentals = paidRentals;
	}

	public String getUnPaidRentals() {
		return unPaidRentals;
	}

	public void setUnPaidRentals(String unPaidRentals) {
		this.unPaidRentals = unPaidRentals;
	}

	public BigDecimal getTotalPaidPrincipal() {
		return totalPaidPrincipal;
	}

	public void setTotalPaidPrincipal(BigDecimal totalPaidPrincipal) {
		this.totalPaidPrincipal = totalPaidPrincipal;
	}

	public BigDecimal getTotalPaidInterest() {
		return totalPaidInterest;
	}

	public void setTotalPaidInterest(BigDecimal totalPaidInterest) {
		this.totalPaidInterest = totalPaidInterest;
	}

	public BigDecimal getTotalPaidCharge() {
		return totalPaidCharge;
	}

	public void setTotalPaidCharge(BigDecimal totalPaidCharge) {
		this.totalPaidCharge = totalPaidCharge;
	}

	public BigDecimal getTotalPaidPenalty() {
		return totalPaidPenalty;
	}

	public void setTotalPaidPenalty(BigDecimal totalPaidPenalty) {
		this.totalPaidPenalty = totalPaidPenalty;
	}

	public String getRepossStatus() {
		return repossStatus;
	}

	public void setRepossStatus(String repossStatus) {
		this.repossStatus = repossStatus;
	}

	public BigDecimal getTotalPaidAmt() {
		return totalPaidAmt;
	}

	public void setTotalPaidAmt(BigDecimal totalPaidAmt) {
		this.totalPaidAmt = totalPaidAmt;
	}

	public Date getRepossDate() {
		return repossDate;
	}

	public void setRepossDate(Date repossDate) {
		this.repossDate = repossDate;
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

	public String getFieldTypeFlag() {
		return fieldTypeFlag;
	}

	public void setFieldTypeFlag(String fieldTypeFlag) {
		this.fieldTypeFlag = fieldTypeFlag;
	}

	public BigDecimal getRentalTotalOdAmt() {
		return rentalTotalOdAmt;
	}

	public void setRentalTotalOdAmt(BigDecimal rentalTotalOdAmt) {
		this.rentalTotalOdAmt = rentalTotalOdAmt;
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
	public String getGapInsuranceFlag() {
		return gapInsuranceFlag;
	}

	public void setGapInsuranceFlag(String gapInsuranceFlag) {
		this.gapInsuranceFlag = gapInsuranceFlag;
	}

	public String getAbsFlag() {
		return absFlag;
	}

	public void setAbsFlag(String absFlag) {
		this.absFlag = absFlag;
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

	public String getLowRiskFlag() {
		return lowRiskFlag;
	}

	public void setLowRiskFlag(String lowRiskFlag) {
		this.lowRiskFlag = lowRiskFlag;
	}

	public String getMortageFlag() {
		return mortageFlag;
	}

	public void setMortageFlag(String mortageFlag) {
		this.mortageFlag = mortageFlag;
	}

	public String getSmeFlag() {
		return smeFlag;
	}

	public void setSmeFlag(String smeFlag) {
		this.smeFlag = smeFlag;
	}

	public String getUnionCertificate() {
		return unionCertificate;
	}

	public void setUnionCertificate(String unionCertificate) {
		this.unionCertificate = unionCertificate;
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

	public BigDecimal getM2ScoreCard() {
		return m2ScoreCard;
	}

	public void setM2ScoreCard(BigDecimal m2ScoreCard) {
		this.m2ScoreCard = m2ScoreCard;
	}

	public String getM2RiskLevel() {
		return m2RiskLevel;
	}

	public void setM2RiskLevel(String m2RiskLevel) {
		this.m2RiskLevel = m2RiskLevel;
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
