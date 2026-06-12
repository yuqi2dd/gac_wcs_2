package workbench.app.cc.entities.hs;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;

public class HXAdjustmentEntityHS implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -5409715558818015895L;
	private String adjustId;
	private String lockUser;
	private String hxSeq;
	private String accountNumber;
	private String caseId;
	private String custNumber;
	private String cardNumber;
	private BigDecimal hxPrincipal;
	private BigDecimal hxAfterInterest;
	private BigDecimal hxBeginInterest;
	private BigDecimal hxBeginFee;
	private BigDecimal hxAfterFee;
	private String applyer;
	private Date applyTime;
	private String approveId;
	private String approveResult;
	private Date approveTime;
	

	public HXAdjustmentEntityHS() {
		super();
		// TODO Auto-generated constructor stub
	}
	public HXAdjustmentEntityHS(String id, String number, String id2, String applyer, Date time, String id3, String result, Date time2, String number2, String id4, String number3, BigDecimal fee, BigDecimal interest, BigDecimal fee2, BigDecimal interest2, BigDecimal principal) {
		super();
		// TODO Auto-generated constructor stub
		hxSeq = id;
		accountNumber = number;
		adjustId = id2;
		this.applyer = applyer;
		applyTime = time;
		approveId = id3;
		approveResult = result;
		approveTime = time2;
		cardNumber = number2;
		caseId = id4;
		custNumber = number3;
		hxAfterFee = fee;
		hxAfterInterest = interest;
		hxBeginFee = fee2;
		hxBeginInterest = interest2;
		hxPrincipal = principal;
	}
	//private Timestamp createTime;
	/**
	 * @return Returns the accountNumber.
	 */
	public String getAccountNumber() {
		return accountNumber;
	}
	/**
	 * @param accountNumber The accountNumber to set.
	 */
	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}
	/**
	 * @return Returns the cardNumber.
	 */
	public String getCardNumber() {
		return cardNumber;
	}
	/**
	 * @param cardNumber The cardNumber to set.
	 */
	public void setCardNumber(String cardNumber) {
		this.cardNumber = cardNumber;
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
	 * @return Returns the createTime.
	 */
	/*
	public Timestamp getCreateTime() {
		return createTime;
	}
	*/
	/**
	 * @param createTime The createTime to set.
	 */
	/*
	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}
	*/
	/**
	 * @return Returns the custNumber.
	 */
	public String getCustNumber() {
		return custNumber;
	}
	/**
	 * @param custNumber The custNumber to set.
	 */
	public void setCustNumber(String custNumber) {
		this.custNumber = custNumber;
	}
	
	/**
	 * @return Returns the adjustId.
	 */
	public String getAdjustId() {
		return adjustId;
	}
	/**
	 * @param adjustId The adjustId to set.
	 */
	public void setAdjustId(String adjustId) {
		this.adjustId = adjustId;
	}
	/**
	 * @return Returns the applyer.
	 */
	public String getApplyer() {
		return applyer;
	}
	/**
	 * @param applyer The applyer to set.
	 */
	public void setApplyer(String applyer) {
		this.applyer = applyer;
	}
	/**
	 * @return Returns the applyTime.
	 */
	public Date getApplyTime() {
		return applyTime;
	}
	/**
	 * @param applyTime The applyTime to set.
	 */
	public void setApplyTime(Date applyTime) {
		this.applyTime = applyTime;
	}
	/**
	 * @return Returns the approveId.
	 */
	public String getApproveId() {
		return approveId;
	}
	/**
	 * @param approveId The approveId to set.
	 */
	public void setApproveId(String approveId) {
		this.approveId = approveId;
	}
	/**
	 * @return Returns the approveResult.
	 */
	public String getApproveResult() {
		return approveResult;
	}
	/**
	 * @param approveResult The approveResult to set.
	 */
	public void setApproveResult(String approveResult) {
		this.approveResult = approveResult;
	}
	/**
	 * @return Returns the approveTime.
	 */
	public Date getApproveTime() {
		return approveTime;
	}
	/**
	 * @param approveTime The approveTime to set.
	 */
	public void setApproveTime(Date approveTime) {
		this.approveTime = approveTime;
	}
	/**
	 * @return Returns the accountEntityId.
	 */
	public String getHxSeq() {
		return hxSeq;
	}
	/**
	 * @param accountEntityId The accountEntityId to set.
	 */
	public void setHxSeq(String hxSeq) {
		this.hxSeq = hxSeq;
	}
	/**
	 * @return Returns the hxAfterFee.
	 */
	public BigDecimal getHxAfterFee() {
		return hxAfterFee;
	}
	/**
	 * @param hxAfterFee The hxAfterFee to set.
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
	 * @param hxAfterInterest The hxAfterInterest to set.
	 */
	public void setHxAfterInterest(BigDecimal hxAfterInterest) {
		this.hxAfterInterest = hxAfterInterest;
	}
	/**
	 * @return Returns the hxBeginFee.
	 */
	public BigDecimal getHxBeginFee() {
		return hxBeginFee;
	}
	/**
	 * @param hxBeginFee The hxBeginFee to set.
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
	 * @param hxBeginInterest The hxBeginInterest to set.
	 */
	public void setHxBeginInterest(BigDecimal hxBeginInterest) {
		this.hxBeginInterest = hxBeginInterest;
	}
	/**
	 * @return Returns the hxPrincipal.
	 */
	public BigDecimal getHxPrincipal() {
		return hxPrincipal;
	}
	/**
	 * @param hxPrincipal The hxPrincipal to set.
	 */
	public void setHxPrincipal(BigDecimal hxPrincipal) {
		this.hxPrincipal = hxPrincipal;
	}
	public String getLockUser() {
		return lockUser;
	}
	public void setLockUser(String lockUser) {
		this.lockUser = lockUser;
	}
	
}
