package net.atos.wcs.docexport;

public enum PlaceHolder {
	
	 BORROWER_NAME("Borrower"), // 借款人姓名
	 BORROWER_ID("BorrowerID"), // 贷款人身份证号码
	 BORROWER_GENDER("BorrowerGender"), // 借款人姓别
	 BORROWER_DOB("BorrowerDoB"), // 借款人出生日期
	 BORROWER_HOME_ADDR("BorrowerHomeAddr"), // 借款人住址
	 BORROWER_PHONE("BorrowerMPhone"), // 借款人手机号码

	 COBORROWER_NAME("CoBorrower"), // 共同借款人姓名
	 COBORROWER_ID("CoBorrowerID"), // 共同借款人身份证号码
	 COBORROWER_GENDER("CoBorrowerGender"), // 共同借款人姓别
	 COBORROWER_DOB("CoBorrowerDoB"), // 共同借款人出生日期
	 COBORROWER_HOME_ADDR("CoBorrowerHomeAddr"), // 共同借款人住址
	 COBORROWER_PHONE("CoBorrowerMPhone"), // 共同借款人手机号码

	 GUARANTOR_NAME("Guarantor"), // 担保人姓名
	 GUARANTOR_ID("GuarantorID"), // 担保人身份证号码
	 GUARANTOR_GENDER("GuarantorGender"), // 担保人姓别
	 GUARANTOR_DOB("GuarantorDoB"), // 担保人出生日期
	 GUARANTOR_HOME_ADDR("GuarantorHomeAddr"), // 担保人地址
	 GUARANTOR_PHONE("GuarantorMPhone"), // 担保人手机号码

	 FINANCIAL_AMT("FinancialAmt"), // 贷款本金
	 RESI_PRI_AMT("ResiPriAmt"), // 剩余贷款本金
	 TOTAL_INT_AMT("DROInt"), // 利息=到期利息+应收利息+逾期利息
	 OD_INTEREST_AMT("DueInt"), // 到期利息
	 RECE_INT_AMT("ReceInt"), // 应收利息
	 RESI_INT_AMT("ResiInt"), // 到期利息+应收利息
	 RE_TOT_INT_AMT("ReTolInt"), // 尚欠利息
	 OD_PENALTY_AMT("ODIntAmt"), // 逾期利息
	 ET_CHARGE_AMT("ePCharge"), // 提前还款手续费
	 COLLEC_CHARGE_AMT("cIFee"), // 催收工本金
	 COLLEC_CHARGE_AMT_WRITEOFF("cIFeew"), // 催收工本金（核销文书用）
	 ROPO_CHARGE_AMT("rACost"), // 控制车辆违约金
	 PENALTY_CHARGE_AMT("cvCharge"), // 催收违约金=催收工本金+控制车辆违约金
	 OTHER_CHARGE_AMT("otherCharge"), // 其他费用
	 TOTAL_CHARGE("TotalCharge"), // 提前还款手续费+催收工本金+控制车辆违约金
	 TOTAL_AMT_LITI("ResidueTotalAMT"), // 剩余贷款本金+到期利息+应收利息+逾期利息
	 TOTAL_AMT("TotalAmt"), // 剩余贷款本金+利息+提前还款手续费+催收违约金

	 CURRENT_DATE("CurrentDate"), // 取数日期（截止日期）
	 CURRENT_DATE2("CurrentDate2"), // 取数日期（截止日期）次日
	 CONTRACT_SIGN_DATE("ContractSignDate"), // 合同签署日期
	 CONTRACT_START_DATE("ContractStartDate"), // 合同签署日期
	 CONTRACT_END_DATE("ContractEndDate"), // 合同签署日期

	 REGISTRATION_NO("RegistrationNo"), // 车牌号码
	 BRAND("Brand"), // 汽车品牌
	 ENGINE_NO("EngineNo"), // 发动机号

	 CONTRACT_NO("ContractNo"), // cms合同号
	 PROPOSAL_NO("ProposalNo"), // BR合同号
	 MONTH_RATE("PLMIntRate"), // 月利率
	 LOAN_TERM("LoanTerms"), // 贷款期限
	 PAYMENT_DAY("PayDate"), // 每月付款日
	 OVERDUE_DD("OverdueDD"), // 每月付款日

	 FILE_NO("FileNo"), // 当前案号
	 FILE_NO_FST("FileNoFst"), // 一审案号
	 PRE_LITI_FEE("PPLitiFee"), // 预缴诉讼费
	 JUDGE_CONTENT("judgeContent"), // 判别内容
	 
	 DEALER_NME("dealerNme"),  //经销商
	 RJL_BANK_NAME("RJLBankName"),//联合贷合同的合作银行名称
	 ;
	 
	 private String placeHolder;
	 private PlaceHolder(String placeHolder){
		 this.placeHolder=placeHolder;
	 }
	 public String getPlaceHolder(){
		 return placeHolder;
	 }

}