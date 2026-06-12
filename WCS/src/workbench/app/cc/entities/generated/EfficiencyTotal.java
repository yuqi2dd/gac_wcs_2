package workbench.app.cc.entities.generated;

import java.math.BigDecimal;
import java.util.Date;

/**
 * CmEfficiencyTotal entity.
 * 
 * @author MyEclipse Persistence Tools
 */

public class EfficiencyTotal implements java.io.Serializable {

	// Fields

	private Integer efficiencyId;
	private String userId;
	private String positionId;
	
	private String taskTypeId;
		
	private String periodSign;
	private Date statDate;
	private Integer dealCount=0;
	private Integer effectableCount = 0;
	private Integer noneffectiveCount=0;
	private BigDecimal dealAmount = BigDecimal.ZERO;
	private BigDecimal dealEffectableAmount = BigDecimal.ZERO;
	private BigDecimal dealNoneffectiveAmount = BigDecimal.ZERO;
	private Integer payCount=0;
	private BigDecimal payAmount = BigDecimal.ZERO;
	
	/**
	 * added by SongChaoqun
	 * 20100909
	 */
	private Integer dealAcctCount = 0;//已处理账户数
	private BigDecimal dealAcctAmount = BigDecimal.ZERO;//已处理账户金额
	private Integer effectableAcctCount = 0;//处理账户有效量
	private BigDecimal effectableAcctAmount = BigDecimal.ZERO;//已处理账户有效金额
	private Integer noeffectableAcctCount = 0;//处理账户无效量
	private BigDecimal noeffectableAcctAmount = BigDecimal.ZERO;//已处理账户无效金额
	private Integer payAcctCount=0;//当天还款账户数
	private BigDecimal payAcctAmount = BigDecimal.ZERO;//当天还款账户金额
	/**
	 * END
	 */

	// Constructors

	/** default constructor */
	public EfficiencyTotal() {
	}

	/** minimal constructor */
	public EfficiencyTotal(Integer efficiencyId, String userId,
			String positionId, String periodSign) {
		this.efficiencyId = efficiencyId;
		this.userId = userId;
		this.positionId = positionId;
		this.periodSign = periodSign;
	}

	/** full constructor */
	public EfficiencyTotal(Integer efficiencyId, String userId,
			String positionId, String periodSign,
			Integer dealCount,BigDecimal dealAmount,Integer effectableCount,
			Integer noneffectiveCount, BigDecimal dealEffectableAmount,
			BigDecimal dealNoneffectiveAmount
			,Integer payCount,BigDecimal payAmount) {
		this.efficiencyId = efficiencyId;
		this.userId = userId;
		this.positionId = positionId;
		this.periodSign = periodSign;
		this.dealCount = dealCount;
		this.dealAmount = dealAmount;
		this.effectableCount = effectableCount;
		this.noneffectiveCount = noneffectiveCount;
		this.dealEffectableAmount = dealEffectableAmount;
		this.dealNoneffectiveAmount = dealNoneffectiveAmount;
		this.payCount = payCount;
		this.payAmount = payAmount;
	}

	// Property accessors

	public Integer getEfficiencyId() {
		return this.efficiencyId;
	}

	public void setEfficiencyId(Integer efficiencyId) {
		this.efficiencyId = efficiencyId;
	}

	public String getUserId() {
		return this.userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getPositionId() {
		return this.positionId;
	}

	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}

	public String getPeriodSign() {
		return this.periodSign;
	}

	public void setPeriodSign(String periodSign) {
		this.periodSign = periodSign;
	}


	public Integer getDealCount() {
		return this.dealCount;
	}

	public void setDealCount(Integer dealCount) {
		this.dealCount = dealCount;
	}
	
	public void addDealCount() {
		if(dealCount==null)
			dealCount = 0;
		this.dealCount++;
	}

	public Integer getEffectableCount() {
		if(effectableCount==null)
			return 0;
		return effectableCount;
	}

	public void setEffectableCount(Integer effectableCount) {
		this.effectableCount = effectableCount;
	}

	public void addEffectableCount() {
		if(effectableCount==null)
			effectableCount = 0;
		this.effectableCount ++;
	}
	
	public Integer getNoneffectiveCount() {
		if(noneffectiveCount==null)
			return 0;
		return this.noneffectiveCount;
	}

	public void setNoneffectiveCount(Integer noneffectiveCount) {
		this.noneffectiveCount = noneffectiveCount;
	}

	public void addNoneffectiveCount() {
		if(noneffectiveCount==null)
			noneffectiveCount = 0;
		noneffectiveCount ++;
	}
	

	
	public BigDecimal getDealAmount() {
		return this.dealAmount;
	}

	public void setDealAmount(BigDecimal dealAmount) {
		this.dealAmount = dealAmount;
	}
	
	public void addDealAmount(BigDecimal dealAmount) {
		if(this.dealAmount!=null){
			if(dealAmount!=null)
				this.dealAmount = this.dealAmount.add(dealAmount);
		}
		else
			this.dealAmount = dealAmount;
	}

	public BigDecimal getDealEffectableAmount() {
		return this.dealEffectableAmount;
	}

	public void setDealEffectableAmount(BigDecimal dealEffectableAmount) {
		this.dealEffectableAmount = dealEffectableAmount;
	}

	public void addDealEffectableAmount(BigDecimal dealEffectableAmount) {
		if(this.dealEffectableAmount!=null){
			if(dealEffectableAmount!=null)
				this.dealEffectableAmount = this.dealEffectableAmount.add(dealEffectableAmount);
		}
		else
			this.dealEffectableAmount = dealEffectableAmount;
	}
	
	public BigDecimal getDealNoneffectiveAmount() {
		return this.dealNoneffectiveAmount;
	}

	public void setDealNoneffectiveAmount(BigDecimal dealNoneffectiveAmount) {
		this.dealNoneffectiveAmount = dealNoneffectiveAmount;
	}

	public void addDealNoneffectiveAmount(BigDecimal dealNoneffectiveAmount) {
		if(this.dealNoneffectiveAmount!=null){
			if(dealNoneffectiveAmount!=null)
				this.dealNoneffectiveAmount = this.dealNoneffectiveAmount.add(dealNoneffectiveAmount);
		}
		else
			this.dealNoneffectiveAmount = dealNoneffectiveAmount;
	}
	

	
//	public Integer getPayCount() {
//		return this.payCount;
//	}
//
//	public void setPayCount(Integer payCount) {
//		this.payCount = payCount;
//	}
//
//	public void addPayCount() {
//		this.payCount++;
//	}
//	
//	public BigDecimal getPayAmount() {
//		return this.payAmount;
//	}
//
//	public void setPayAmount(BigDecimal payAmount) {
//		this.payAmount = payAmount;
//	}
//	
//	public void addPayAmount(BigDecimal payAmount) {
//		if(this.payAmount!=null){
//			if(payAmount!=null)
//				this.payAmount = this.payAmount.add(payAmount);
//		}
//		else
//			this.payAmount = payAmount;
//	}

	public Date getStatDate() {
		return statDate;
	}

	public void setStatDate(Date DatestatDate) {
		this.statDate = DatestatDate;
	}

	public Integer getPayCount() {
		return payCount;
	}

	public void addPayCount(){
		this.payCount++;
	}
	
	public void setPayCount(Integer payCount) {
		this.payCount = payCount;
	}

	public BigDecimal getPayAmount() {
		return payAmount;
	}

	public void setPayAmount(BigDecimal payAmount) {
		this.payAmount = payAmount;
	}

	public void addPayAmount(BigDecimal payAmount){
		if(this.payAmount!=null){
			if(payAmount!=null)
				this.payAmount = this.payAmount.add(payAmount);
		}
		else
			this.payAmount = payAmount;
	}

	public Integer getDealAcctCount() {
		if(dealAcctCount==null)
			dealAcctCount = 0;
		return dealAcctCount;
	}

	public void setDealAcctCount(Integer dealAcctCount) {
		this.dealAcctCount = dealAcctCount;
	}
	
	public void addDealAcctCount(int acctCount) {
		if(dealAcctCount==null)
			dealAcctCount = 0;
		if(acctCount!=0)
			dealAcctCount = dealAcctCount+acctCount;
	}
	
	public BigDecimal getDealAcctAmount() {
		if(dealAcctAmount==null) {
			dealAcctAmount= BigDecimal.ZERO;
		}
		return dealAcctAmount;
	}

	public void setDealAcctAmount(BigDecimal dealAcctAmount) {
		this.dealAcctAmount = dealAcctAmount;
	}

	public void addDealAcctAmount(BigDecimal dealAcctAmount) {
		if(this.dealAcctAmount!=null){
			if(dealAmount!=null)
				this.dealAcctAmount = this.dealAcctAmount.add(dealAcctAmount);
		}
		else
			this.dealAcctAmount = dealAcctAmount;
	}
	
	public Integer getEffectableAcctCount() {
		return effectableAcctCount;
	}

	public void setEffectableAcctCount(Integer effectableAcctCount) {
		this.effectableAcctCount = effectableAcctCount;
	}

	public void addEffectableAcctCount(int count) {
		if(effectableAcctCount==null)
			effectableAcctCount = 0;
		if(count!=0)
		this.effectableAcctCount = effectableAcctCount+count;
	}
	public BigDecimal getEffectableAcctAmount() {
		return effectableAcctAmount;
	}

	public void setEffectableAcctAmount(BigDecimal effectableAcctAmount) {
		this.effectableAcctAmount = effectableAcctAmount;
	}

	public void addEffectableAcctAmount(BigDecimal effectableAcctAmount) {
		if(this.effectableAcctAmount!=null){
			if(effectableAcctAmount!=null)
				this.effectableAcctAmount = this.effectableAcctAmount.add(effectableAcctAmount);
		}
		else
			this.effectableAcctAmount = effectableAcctAmount;
	}
	
	public Integer getPayAcctCount() {
		return payAcctCount;
	}

	public void setPayAcctCount(Integer payAcctCount) {
		this.payAcctCount = payAcctCount;
	}

	public void addPayAcctCount(){
		this.payAcctCount++;
	}

	public BigDecimal getPayAcctAmount() {
		return payAcctAmount;
	}

	public void setPayAcctAmount(BigDecimal payAcctAmount) {
		this.payAcctAmount = payAcctAmount;
	}

	public void addPayAcctAmount(BigDecimal payAcctAmount){
		if(this.payAcctAmount!=null){
			if(payAcctAmount!=null)
				this.payAcctAmount = this.payAcctAmount.add(payAcctAmount);
		}
		else
			this.payAmount = payAmount;
	}
	
	public Integer getNoeffectableAcctCount() {
		return noeffectableAcctCount;
	}

	public void setNoeffectableAcctCount(Integer noeffectableAcctCount) {
		this.noeffectableAcctCount = noeffectableAcctCount;
	}

	public void addNoeffectableAcctCount(int count) {
		if(noeffectableAcctCount==null)
			noeffectableAcctCount = 0;
		if(count!=0)
		this.noeffectableAcctCount = noeffectableAcctCount+ count;
	}
	
	public BigDecimal getNoeffectableAcctAmount() {
		return noeffectableAcctAmount;
	}

	public void setNoeffectableAcctAmount(BigDecimal noeffectableAcctAmount) {
		this.noeffectableAcctAmount = noeffectableAcctAmount;
	}
	
	public void addNoeffectableAcctAmount(BigDecimal noeffectableAcctAmount) {
		if(this.noeffectableAcctAmount!=null){
			if(noeffectableAcctAmount!=null)
				this.noeffectableAcctAmount = this.noeffectableAcctAmount.add(noeffectableAcctAmount);
		}
		else
			this.noeffectableAcctAmount = noeffectableAcctAmount;
	}

	public String getTaskTypeId() {
		return taskTypeId;
	}

	public void setTaskTypeId(String taskTypeId) {
		this.taskTypeId = taskTypeId;
	}
}