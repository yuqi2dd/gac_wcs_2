package net.atos.wcs.entity.interfac.gl;

import java.text.DateFormat;
import java.util.Date;
import java.util.HashMap;



public class IGLBody 
{
	public IGLBody() {
		super();
		iniData();
		
	}
	public enum IpayMode{  
	    CASH( "00001" ),  
	    CHEQUE( "00002" ),  
	    DD( "00003" ),  
	    DIRECTPOSIT( "00035" );
	    String value;  
	    IpayMode( String value ) {  
	           this.value = value;  
	    }  
	}
	public  final String BODY_CODE="02";
	public  final String COMPANY_CODE="101"; //公司代码（101固定值）	
	
	private Date transDate;   	//事务处理日期
	private int transSequence=0;//唯一标示一个合同下的每笔贷款，核心系统对应的流水号
	private String contractNumString="";//贷款合同号（使用CMS传过来的合同号）
	private Date contractStartDate;  //放贷日期（案件激活日期）
	private String dealerCodeString="";//使用CMS传过来的经销商编号
	private String productCodeString="";//贷款产品号（使用CMS传过来的产品号）
	private String vehicleTypeCodeString="";//车类型代码（新车/展示车/旧车）（使用CMS传过来的车型代码号）
	private String durationString="";//贷款期限 CMS
	private String brandString="";//品牌（使用CMS传过来的品牌编号）
	private String mainEventTypeString="";
	private String subEventTypeString="";
	private String amountCodeString="";
	private String currencysString="";  //业务币种
	private double amount;  //记账金额（会计事件金额
	private String bankAccountNumString=""; //银行账户帐号
	private IpayMode payMode=null;/*IpayMode.CASH;*/
	
	/*合同状态 
    3. Default（默认状态）
	4. Early payout（合同冲账完成日期早于结束日期）
	5. Payout（合同冲账完成日期等于结束日期）
	6. Repossessed（收车了）
	7.Early payout-sale of asset（卖出了）*/
	private String contractStatus="";  
	private int loanClass=0;
	private String OppositeBankCodeString="" ;
	
	private void iniData()
	{
		
	}
	public Date getTransDate() {
		return transDate;
	}
	public void setTransDate(Date transDate) {
		this.transDate = transDate;
	}
	public int getTransSequence() {
		return transSequence;
	}
	public void setTransSequence(int transSequence) {
		this.transSequence = transSequence;
	}
	public String getContractNumString() {
		return contractNumString;
	}
	public void setContractNumString(String contractNumString) {
		this.contractNumString = contractNumString;
	}
	public Date getContractStartDate() {
		return contractStartDate;
	}
	public void setContractStartDate(Date contractStartDate) {
		this.contractStartDate = contractStartDate;
	}
	public String getDealerCodeString() {
		return dealerCodeString;
	}
	public void setDealerCodeString(String dealerCodeString) {
		this.dealerCodeString = dealerCodeString;
	}
	public String getProductCodeString() {
		return productCodeString;
	}
	public void setProductCodeString(String productCodeString) {
		this.productCodeString = productCodeString;
	}
	public String getVehicleTypeCodeString() {
		return vehicleTypeCodeString;
	}
	public void setVehicleTypeCodeString(String vehicleTypeCodeString) {
		this.vehicleTypeCodeString = vehicleTypeCodeString;
	}
	public String getDurationString() {
		return durationString;
	}
	public void setDurationString(String durationString) {
		this.durationString = durationString;
	}
	public String getBrandString() {
		return brandString;
	}
	public void setBrandString(String brandString) {
		this.brandString = brandString;
	}
	public String getMainEventTypeString() {
		return mainEventTypeString;
	}
	public void setMainEventTypeString(String mainEventTypeString) {
		this.mainEventTypeString = mainEventTypeString;
	}
	public String getSubEventTypeString() {
		return subEventTypeString;
	}
	public void setSubEventTypeString(String subEventTypeString) {
		this.subEventTypeString = subEventTypeString;
	}
	public String getAmountCodeString() {
		return amountCodeString;
	}
	public void setAmountCodeString(String amountCodeString) {
		this.amountCodeString = amountCodeString;
	}
	public String getCurrencysString() {
		return currencysString;
	}
	public void setCurrencysString(String currencysString) {
		this.currencysString = currencysString;
	}
	public double getAmount() {
		return amount;
	}
	public void setAmount(double amount) {
		this.amount = amount;
	}
	public String getBankAccountNumString() {
		return bankAccountNumString;
	}
	public void setBankAccountNumString(String bankAccountNumString) {
		this.bankAccountNumString = bankAccountNumString;
	}
	public IpayMode getPayMode() {
		return payMode;
	}
	public void setPayMode(IpayMode payMode) {
		this.payMode = payMode;
	}
	public String getContractStatus() {
		return contractStatus;
	}
	public void setContractStatus(String contractStatus) {
		this.contractStatus = contractStatus;
	}
	public int getLoanClass() {
		return loanClass;
	}
	public void setLoanClass(int loanClass) {
		this.loanClass = loanClass;
	}
	public String getOppositeBankCodeString() {
		return OppositeBankCodeString;
	}
	public void setOppositeBankCodeString(String oppositeBankCodeString) {
		OppositeBankCodeString = oppositeBankCodeString;
	}	
	
	
	
	
}
