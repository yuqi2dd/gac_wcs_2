package net.atos.wcs.entity.kcss;

/**
 * 职责：车架号数据库映射对象(WCS_VIN_DIM)
 *
 * @author linjl
 *
 */
public class KcssVin implements java.io.Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 车架号(VIN_NO)
	 */
	private String vinNo;
	
	/**
	 * 经销商名称(DLR_NAME)
	 */
	private String dlrName;
	
	/**
	 * 经销商代码(DLR_CODE)
	 */
	private String dlrCode;
	
	/**
	 * 联合贷标识(JL_FLAG)
	 */
	private String jlFlag;
	
	/**
	 * 贷款本金(PAID_AMT)
	 */
	private Double paidAmt;
	
	/**
	 * 状态(LOAN_STATUS)
	 */
	private String loanStatus;
	
	/**
	 * 放款日期(LOAN_GIVEN_DATE)
	 */
	private java.util.Date loanGivenDate;
	
	/**
	 * 放款金额(PAYABLE_AMOUNT)
	 */
	private Double payableAmount;
	
	/**
	 * 放款银行(PAYER_BANK)
	 */
	private String payerBank;
	
	/**
	 * 放款账号(PAYER_ACCOUNT_NUMBER)
	 */
	private String payerAccountNumber;
	
	/**
	 * 贷款利率(INTEREST_RATE)
	 */
	private Double interestRate;
	
	/**
	 * 逾期天数(OVERDUE_DAY)
	 */
	private Integer overdueDay;
	
	/**
	 * 本金余额(PRINCIPAL_OUTSTANDING)
	 */
	private Double principalOutstanding;
	
	/**
	 * 未结清利息(DSP_UNPAID_AMT)
	 */
	private Double dspUnpaidAmt;
	
	/**
	 * 未结清罚息(PEN_UNPAID_AMT)
	 */
	private Double penUnpaidAmt;
	
	/**
	 * 欠款总额(UNPAID_AMT)
	 */
	private Double unpaidAmt;
	
	/**
	 * BI数据来源(SOURCE_CODE)
	 */
	private String sourceCode;
	
	/**
	 * 跑批日期(ETL_DATE)
	 */
	private java.util.Date etlDate;
	



	public KcssVin(){
	}

	public String getVinNo(){
		return this.vinNo;
	}

	public void setVinNo(String vinNo){
		this.vinNo = vinNo;
	}
	
	public String getDlrName(){
		return this.dlrName;
	}

	public void setDlrName(String dlrName){
		this.dlrName = dlrName;
	}
	
	public String getDlrCode(){
		return this.dlrCode;
	}

	public void setDlrCode(String dlrCode){
		this.dlrCode = dlrCode;
	}
	
	public String getJlFlag(){
		return this.jlFlag;
	}

	public void setJlFlag(String jlFlag){
		this.jlFlag = jlFlag;
	}
	
	public Double getPaidAmt(){
		return this.paidAmt;
	}

	public void setPaidAmt(Double paidAmt){
		this.paidAmt = paidAmt;
	}
	
	public String getLoanStatus(){
		return this.loanStatus;
	}

	public void setLoanStatus(String loanStatus){
		this.loanStatus = loanStatus;
	}
	
	public java.util.Date getLoanGivenDate(){
		return this.loanGivenDate;
	}

	public void setLoanGivenDate(java.util.Date loanGivenDate){
		this.loanGivenDate = loanGivenDate;
	}
	
	public Double getPayableAmount(){
		return this.payableAmount;
	}

	public void setPayableAmount(Double payableAmount){
		this.payableAmount = payableAmount;
	}
	
	public String getPayerBank(){
		return this.payerBank;
	}

	public void setPayerBank(String payerBank){
		this.payerBank = payerBank;
	}
	
	public String getPayerAccountNumber(){
		return this.payerAccountNumber;
	}

	public void setPayerAccountNumber(String payerAccountNumber){
		this.payerAccountNumber = payerAccountNumber;
	}
	
	public Double getInterestRate(){
		return this.interestRate;
	}

	public void setInterestRate(Double interestRate){
		this.interestRate = interestRate;
	}
	
	public Integer getOverdueDay(){
		return this.overdueDay;
	}

	public void setOverdueDay(Integer overdueDay){
		this.overdueDay = overdueDay;
	}
	
	public Double getPrincipalOutstanding(){
		return this.principalOutstanding;
	}

	public void setPrincipalOutstanding(Double principalOutstanding){
		this.principalOutstanding = principalOutstanding;
	}
	
	public Double getDspUnpaidAmt(){
		return this.dspUnpaidAmt;
	}

	public void setDspUnpaidAmt(Double dspUnpaidAmt){
		this.dspUnpaidAmt = dspUnpaidAmt;
	}
	
	public Double getPenUnpaidAmt(){
		return this.penUnpaidAmt;
	}

	public void setPenUnpaidAmt(Double penUnpaidAmt){
		this.penUnpaidAmt = penUnpaidAmt;
	}
	
	public Double getUnpaidAmt(){
		return this.unpaidAmt;
	}

	public void setUnpaidAmt(Double unpaidAmt){
		this.unpaidAmt = unpaidAmt;
	}
	
	public String getSourceCode(){
		return this.sourceCode;
	}

	public void setSourceCode(String sourceCode){
		this.sourceCode = sourceCode;
	}
	
	public java.util.Date getEtlDate(){
		return this.etlDate;
	}

	public void setEtlDate(java.util.Date etlDate){
		this.etlDate = etlDate;
	}
	

}