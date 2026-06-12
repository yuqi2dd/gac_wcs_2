package workbench.app.cc.entities.hs;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;

public class HxAccountHS implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7255109092727328338L;

	private String hxSeq;
	
	private String acctEntityId;

	private String custName;

	private String idNumber;

	private String cardNumber;

	private String accountNumber;

	private String branchNumber;

	private String cardType;

	private String currency;

	private BigDecimal hxPrincipal;

	private BigDecimal hxBeginInterest;

	private BigDecimal hxBeginFee;

	private BigDecimal hxAfterInterest;

	private BigDecimal hxAfterFee;

	private BigDecimal hxLayerFee;

	private BigDecimal agentingHxAmount;

	private BigDecimal hxHangInterest;
	
	private Date createTime;

	private Date lastUpdateTime;

	public HxAccountHS() {
		super();
		// TODO Auto-generated constructor stub
	}

	public HxAccountHS(String acctEntityId, String name,

			String idNumber, String cardNumber, String accountNumber,
			String branchNumber, String cardType, String currency,
			BigDecimal hxPrincipal, BigDecimal hxBeginInterest,
			BigDecimal hxBeginFee, BigDecimal hxAfterInterest,
			BigDecimal hxAfterFee, BigDecimal hxLayerFee,
			BigDecimal agentingHxAmount, Date createTime,
			Date lastUpdateTime) {
		super();

		this.acctEntityId = acctEntityId;
		this.custName = name;
		this.idNumber = idNumber;
		this.cardNumber = cardNumber;
		this.accountNumber = accountNumber;
		this.branchNumber = branchNumber;

		this.cardType = cardType;
		this.currency = currency;
		this.hxPrincipal = hxPrincipal;
		this.hxBeginInterest = hxBeginInterest;
		this.hxBeginFee = hxBeginFee;
		this.hxAfterInterest = hxAfterInterest;
		this.hxAfterFee = hxAfterFee;
		this.hxLayerFee = hxLayerFee;
		this.agentingHxAmount = agentingHxAmount;
		this.createTime = createTime;
		this.lastUpdateTime = lastUpdateTime;
	}

	/**
	 * @return Returns the lastUpdateTime.
	 */
	public Date getLastUpdateTime() {
		return lastUpdateTime;
	}

	/**
	 * @param lastUpdateTime
	 *            The lastUpdateTime to set.
	 */
	public void setLastUpdateTime(Date lastUpdateTime) {
		this.lastUpdateTime = lastUpdateTime;
	}

	/**
	 * @return Returns the accountNumber.
	 */
	public String getAccountNumber() {
		return accountNumber;
	}

	/**
	 * @param accountNumber
	 *            The accountNumber to set.
	 */
	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	/**
	 * @return Returns the branchNumber.
	 */
	public String getBranchNumber() {
		return branchNumber;
	}

	/**
	 * @param branchNumber
	 *            The branchNumber to set.
	 */
	public void setBranchNumber(String branchNumber) {
		this.branchNumber = branchNumber;
	}

	/**
	 * @return Returns the cardNumber.
	 */
	public String getCardNumber() {
		return cardNumber;
	}

	/**
	 * @param cardNumber
	 *            The cardNumber to set.
	 */
	public void setCardNumber(String cardNumber) {
		this.cardNumber = cardNumber;
	}

	/**
	 * @return Returns the cardType.
	 */
	public String getCardType() {
		return cardType;
	}

	/**
	 * @param cardType
	 *            The cardType to set.
	 */
	public void setCardType(String cardType) {
		this.cardType = cardType;
	}

	/**
	 * @return Returns the createTime.
	 */
	public Date getCreateTime() {
		return createTime;
	}

	/**
	 * @param createTime
	 *            The createTime to set.
	 */
	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	/**
	 * @return Returns the currency.
	 */
	public String getCurrency() {
		return currency;
	}

	/**
	 * @param currency
	 *            The currency to set.
	 */
	public void setCurrency(String currency) {
		this.currency = currency;
	}

	/**
	 * @return Returns the hxBeginFee.
	 */
	public BigDecimal getHxBeginFee() {
		return hxBeginFee;
	}

	/**
	 * @param hxBeginFee
	 *            The hxBeginFee to set.
	 */
	public void setHxBeginFee(BigDecimal hxBeginFee) {
		this.hxBeginFee = hxBeginFee;
	}

	/**
	 * @return Returns the hxBeginInterest.
	 */
	public BigDecimal getHxBeginInterest() {
		return hxBeginInterest;
	}

	/**
	 * @param hxBeginInterest
	 *            The hxBeginInterest to set.
	 */
	public void setHxBeginInterest(BigDecimal hxBeginInterest) {
		this.hxBeginInterest = hxBeginInterest;
	}

	/**
	 * @return Returns the hxLayerFee.
	 */
	public BigDecimal getHxLayerFee() {
		return hxLayerFee;
	}

	/**
	 * @param hxLayerFee
	 *            The hxLayerFee to set.
	 */
	public void setHxLayerFee(BigDecimal hxLayerFee) {
		this.hxLayerFee = hxLayerFee;
	}

	/**
	 * @return Returns the hxPrincipal.
	 */
	public BigDecimal getHxPrincipal() {
		return hxPrincipal;
	}

	/**
	 * @param hxPrincipal
	 *            The hxPrincipal to set.
	 */
	public void setHxPrincipal(BigDecimal hxPrincipal) {
		this.hxPrincipal = hxPrincipal;
	}

	/**
	 * @return Returns the hxSerialNumber.
	 */


	/**
	 * @return Returns the idNumber.
	 */
	public String getIdNumber() {
		return idNumber;
	}

	/**
	 * @param idNumber
	 *            The idNumber to set.
	 */
	public void setIdNumber(String idNumber) {
		this.idNumber = idNumber;
	}

	/**
	 * @return Returns the custName.
	 */
	public String getCustName() {
		return custName;
	}

	/**
	 * @param custName
	 *            The custName to set.
	 */
	public void setCustName(String custName) {
		this.custName = custName;
	}

	/**
	 * @return Returns the hxAfterFee.
	 */
	public BigDecimal getHxAfterFee() {
		return hxAfterFee;
	}

	/**
	 * @param hxAfterFee
	 *            The hxAfterFee to set.
	 */
	public void setHxAfterFee(BigDecimal hxAfterFee) {
		this.hxAfterFee = hxAfterFee;
	}

	/**
	 * @return Returns the hxAfterInterest.
	 */
	public BigDecimal getHxAfterInterest() {
		return hxAfterInterest;
	}

	/**
	 * @param hxAfterInterest
	 *            The hxAfterInterest to set.
	 */
	public void setHxAfterInterest(BigDecimal hxAfterInterest) {
		this.hxAfterInterest = hxAfterInterest;
	}

	/**
	 * @return Returns the acctEntityId.
	 */
	public String getAcctEntityId() {
		return acctEntityId;
	}

	/**
	 * @param acctEntityId
	 *            The acctEntityId to set.
	 */
	public void setAcctEntityId(String acctEntityId) {
		this.acctEntityId = acctEntityId;
	}
	/**
	 * @return the agentingHxAmount
	 */
	public BigDecimal getAgentingHxAmount() {
		return agentingHxAmount;
	}

	/**
	 * @param agentingHxAmount the agentingHxAmount to set
	 */
	public void setAgentingHxAmount(BigDecimal agentingHxAmount) {
		this.agentingHxAmount = agentingHxAmount;
	}

	public String getHxSeq() {
		return hxSeq;
	}

	public void setHxSeq(String hxSeq) {
		this.hxSeq = hxSeq;
	}

	public BigDecimal getHxHangInterest() {
		return hxHangInterest;
	}

	public void setHxHangInterest(BigDecimal hxHangInterest) {
		this.hxHangInterest = hxHangInterest;
	}
}
