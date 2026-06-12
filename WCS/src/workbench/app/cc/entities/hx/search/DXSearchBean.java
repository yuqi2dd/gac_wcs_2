package workbench.app.cc.entities.hx.search;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

public class DXSearchBean implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 6067815717774408313L;
	private String caseId; //催收索引号
	private String accountNbr;//账户号
	private String customerName;//客户姓名
	private String cardNbr;//卡片号码
	private String custIdNbr;//证件号
	private String custNbr;//客户号
	private BigDecimal acctUpAmt;//当前户口余额
	private Date acctDtlmt; //最后还款日期
	private Date acctDtldlq;//最后延滞日期
	/**
	 * @return Returns the accountNbr.
	 */
	public String getAccountNbr() {
		return accountNbr;
	}
	/**
	 * @param accountNbr The accountNbr to set.
	 */
	public void setAccountNbr(String accountNbr) {
		this.accountNbr = accountNbr;
	}
	/**
	 * @return Returns the acctDtldlq.
	 */
	public Date getAcctDtldlq() {
		return acctDtldlq;
	}
	/**
	 * @param acctDtldlq The acctDtldlq to set.
	 */
	public void setAcctDtldlq(Date acctDtldlq) {
		this.acctDtldlq = acctDtldlq;
	}
	/**
	 * @return Returns the acctDtlmt.
	 */
	public Date getAcctDtlmt() {
		return acctDtlmt;
	}
	/**
	 * @param acctDtlmt The acctDtlmt to set.
	 */
	public void setAcctDtlmt(Date acctDtlmt) {
		this.acctDtlmt = acctDtlmt;
	}
	/**
	 * @return Returns the acctUpAmt.
	 */
	public BigDecimal getAcctUpAmt() {
		return acctUpAmt;
	}
	/**
	 * @param acctUpAmt The acctUpAmt to set.
	 */
	public void setAcctUpAmt(BigDecimal acctUpAmt) {
		this.acctUpAmt = acctUpAmt;
	}
	/**
	 * @return Returns the cardNbr.
	 */
	public String getCardNbr() {
		return cardNbr;
	}
	/**
	 * @param cardNbr The cardNbr to set.
	 */
	public void setCardNbr(String cardNbr) {
		this.cardNbr = cardNbr;
	}
	/**
	 * @return Returns the caseId.
	 */
	public String getCaseId() {
		return caseId;
	}
	/**
	 * @param caseId The caseId to set.
	 */
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	/**
	 * @return Returns the custIdNbr.
	 */
	public String getCustIdNbr() {
		return custIdNbr;
	}
	/**
	 * @param custIdNbr The custIdNbr to set.
	 */
	public void setCustIdNbr(String custIdNbr) {
		this.custIdNbr = custIdNbr;
	}
	/**
	 * @return Returns the custNbr.
	 */
	public String getCustNbr() {
		return custNbr;
	}
	/**
	 * @param custNbr The custNbr to set.
	 */
	public void setCustNbr(String custNbr) {
		this.custNbr = custNbr;
	}
	/**
	 * @return Returns the customerName.
	 */
	public String getCustomerName() {
		return customerName;
	}
	/**
	 * @param customerName The customerName to set.
	 */
	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

}
