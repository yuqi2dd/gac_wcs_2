package workbench.apps.cc.functions.mainleader.service;

import java.math.BigDecimal;


public class KpiHelperForPosition {
	private String positionId;
	private String positionName;
	private int sonPositionCount = 0 ;//下属用户/岗位数*
	private BigDecimal dealCountByPercapita =BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//人均处理量
	private BigDecimal effectableCountByPercapita =BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//人均有效量
	private BigDecimal unEffectableCountByPercapita =BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//人均无效量
	private BigDecimal unDealCount=BigDecimal.ZERO; //未处理量
	private BigDecimal caseAmount = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);
	private BigDecimal dealAmountByPercapita=BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//人均处理金额
	private BigDecimal dealEffectableAmountByPercapita=BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//人均有效金额
	private BigDecimal dealNoneffectiveAmountByPercapita=BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//人均无效金额	
	private BigDecimal unDealAmount = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//未处理金额*
	
	private BigDecimal dealCount=BigDecimal.ZERO;//处理案件数
	private BigDecimal effectableCount = BigDecimal.ZERO;//有效数量
	private BigDecimal noneffectiveCount = BigDecimal.ZERO;//无效数量
	private BigDecimal dealAmount=BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//处理金额
	private BigDecimal dealEffectableAmount=BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//处理有效金额
	private BigDecimal dealNoneffectiveAmount=BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//处理无效金额
	
	/**
	 *绩效信息查看页面新增字段
	 *added by SongChaoqun 20100909
	 */
	private Integer caseCount = 0;//总案件数
	private Integer accountCount = 0;//总账户数
//	private Integer dealCaseCount = 0;//处理案件数
	private Integer dealAcctCount = 0;//处理账户数
//	private BigDecimal dealCaseAmount = BigDecimal.ZERO;//处理案件金额
	/*
	 * 页面显示效果调整为小数点后两位
	 * Liu,Eric 2010-12-15
	 */
	private BigDecimal dealAcctAmount = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//处理账户金额
	/*** end ***/
	private Integer noDealAcctCount = 0;//未处理账户数
	/*
	 * 页面显示效果调整为小数点后两位
	 * Liu,Eric 2010-12-15
	 */
	private BigDecimal noDealAcctAmount = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//未处理账户金额
	/*** end ***/
	/**
	 * END
	 */
	
	public void addSonPositionCount(int sonPositionCount){
		this.sonPositionCount += sonPositionCount;

	}
	public void addCaseAmount(BigDecimal caseAmount){
		if(isNull(caseAmount))
			return;
		this.caseAmount=this.caseAmount.add(caseAmount);
	}
	public BigDecimal getDealCount(){
		return this.dealCount;
	}
	public void setDealCount(BigDecimal dealCount){
		this.dealCount = dealCount;
	}
	public void addDealCount(BigDecimal dealCount){
		this.dealCount = this.dealCount.add(dealCount);
	}
	public void addDealAmount(BigDecimal dealAmount){
		if(isNull(dealAmount))
			return;
		this.dealAmount=this.dealAmount.add(dealAmount);
	}
	public void addUnDealCount(BigDecimal unDealCount){
		this.unDealCount=this.unDealCount.add(unDealCount);
	}
	public void addUnDealAmount(BigDecimal unDealAmount){
		if(isNull(unDealAmount))
			return;
		this.unDealAmount = this.unDealAmount.add(unDealAmount);
	}
	
	public void addEffectableCount(BigDecimal effectableCount){
		this.effectableCount=this.effectableCount.add(effectableCount);
	}
	public void addUnEffectableCount(BigDecimal noneffectiveCount){
		this.noneffectiveCount = this.noneffectiveCount.add(noneffectiveCount);
	}
	
	public void addDealEffectableAmount(BigDecimal dealEffectableAmount){
		if(isNull(dealEffectableAmount))
			return;
		this.dealEffectableAmount=this.dealEffectableAmount.add(dealEffectableAmount);
	}
	public void addDealNoneffectiveAmount(BigDecimal dealNoneffectiveAmount){
		if(isNull(dealNoneffectiveAmount))
			return;
		this.dealNoneffectiveAmount=this.dealNoneffectiveAmount.add(dealNoneffectiveAmount);
	}
	public boolean isNull(BigDecimal object){
		if(object==null)
			return true;
		else
			return false;
	}
	/*END
	 */
	
	public void init() {
		if(sonPositionCount==0)
			return;
		BigDecimal sonPositonBigCount = new BigDecimal(sonPositionCount);
		dealCountByPercapita = dealCount.setScale(2).divide(sonPositonBigCount,BigDecimal.ROUND_HALF_EVEN);
		effectableCountByPercapita = effectableCount.setScale(2).divide(sonPositonBigCount,BigDecimal.ROUND_HALF_EVEN);
		unEffectableCountByPercapita = noneffectiveCount.setScale(2).divide(sonPositonBigCount,BigDecimal.ROUND_HALF_EVEN);
		dealAmountByPercapita = dealAmount.setScale(2).divide(sonPositonBigCount,BigDecimal.ROUND_HALF_EVEN);
		dealEffectableAmountByPercapita = dealEffectableAmount.setScale(2).divide(sonPositonBigCount,BigDecimal.ROUND_HALF_EVEN);
		dealNoneffectiveAmountByPercapita = dealNoneffectiveAmount.setScale(2).divide(sonPositonBigCount,BigDecimal.ROUND_HALF_EVEN);
	}
	
	public int getSonPositionCount() {
		return sonPositionCount;
	}
	public void setSonPositionCount(int sonPositionCount) {
		this.sonPositionCount = sonPositionCount;
	}
	public BigDecimal getDealCountByPercapita() {
		return dealCountByPercapita;
	}
	public void setDealCountByPercapita(BigDecimal dealCountByPercapita) {
		this.dealCountByPercapita = dealCountByPercapita;
	}
	public BigDecimal getEffectableCountByPercapita() {
		return effectableCountByPercapita;
	}
	public void setEffectableCountByPercapita(BigDecimal effectableCountByPercapita) {
		this.effectableCountByPercapita = effectableCountByPercapita;
	}
	public BigDecimal getUnEffectableCountByPercapita() {
		return unEffectableCountByPercapita;
	}
	public void setUnEffectableCountByPercapita(BigDecimal unEffectableCountByPercapita) {
		this.unEffectableCountByPercapita = unEffectableCountByPercapita;
	}
	public BigDecimal getUnDealCount() {
		return unDealCount;
	}
	public void setUnDealCount(BigDecimal unDealCount) {
		this.unDealCount = unDealCount;
	}
	public BigDecimal getUnDealAmount() {
		return unDealAmount;
	}
	public void setUnDealAmount(BigDecimal unDealAmount) {
		this.unDealAmount = unDealAmount;
	}
	
	public BigDecimal getDealAmountByPercapita() {
		return dealAmountByPercapita;
	}
	public void setDealAmountByPercapita(BigDecimal dealAmountByPercapita) {
		this.dealAmountByPercapita = dealAmountByPercapita;
	}
	public BigDecimal getDealEffectableAmountByPercapita() {
		return dealEffectableAmountByPercapita;
	}
	public void setDealEffectableAmountByPercapita(
			BigDecimal dealEffectableAmountByPercapita) {
		this.dealEffectableAmountByPercapita = dealEffectableAmountByPercapita;
	}
	public BigDecimal getDealNoneffectiveAmountByPercapita() {
		return dealNoneffectiveAmountByPercapita;
	}
	public void setDealNoneffectiveAmountByPercapita(
			BigDecimal dealNoneffectiveAmountByPercapita) {
		this.dealNoneffectiveAmountByPercapita = dealNoneffectiveAmountByPercapita;
	}
	public String getPositionId() {
		return positionId;
	}
	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}
	public String getPositionName() {
		return positionName;
	}
	public void setPositionName(String positionName) {
		this.positionName = positionName;
	}
	public BigDecimal getCaseAmount() {
		return caseAmount;
	}
	public void setCaseAmount(BigDecimal caseAmount) {
		this.caseAmount = caseAmount;
	}
	public Integer getCaseCount() {
		return caseCount;
	}
	public void setCaseCount(Integer caseCount) {
		this.caseCount = caseCount;
	}
	public void addCaseCount(Integer caseCount) {
		this.caseCount = this.caseCount+caseCount;
	}
	public Integer getAccountCount() {
		return accountCount;
	}
	public void setAccountCount(Integer accountCount) {
		this.accountCount = accountCount;
	}
	public void addAccountCount(Integer acctCount) {
		if(acctCount!=null)
		this.accountCount = this.accountCount+acctCount;
	}
	public Integer getDealAcctCount() {
		return dealAcctCount;
	}
	public void setDealAcctCount(Integer dealAcctCount) {
		this.dealAcctCount = dealAcctCount;
	}
	public void addDealAcctCount(Integer dealAcctCount) {
		if(dealAcctCount!=null)
			this.dealAcctCount = this.dealAcctCount+dealAcctCount;
	}
//	public BigDecimal getDealCaseAmount() {
//		return dealCaseAmount;
//	}
//	public void setDealCaseAmount(BigDecimal dealCaseAmount) {
//		this.dealCaseAmount = dealCaseAmount;
//	}
//	public void addDealCaseAmount(BigDecimal dealCaseAmount) {
//		if(isNull(dealCaseAmount))
//			return;
//		this.dealCaseAmount=this.dealCaseAmount.add(dealCaseAmount);
//	}
	public BigDecimal getDealAcctAmount() {
		return dealAcctAmount;
	}
	public void setDealAcctAmount(BigDecimal dealAcctAmount) {
		this.dealAcctAmount = dealAcctAmount;
	}
	public void addDealAcctAmount(BigDecimal dealAcctAmount) {
		if(isNull(dealAcctAmount))
			return;
		this.dealAcctAmount=this.dealAcctAmount.add(dealAcctAmount);
	}
	public Integer getNoDealAcctCount() {
		return noDealAcctCount;
	}
	public void setNoDealAcctCount(Integer noDealAcctCount) {
		this.noDealAcctCount = noDealAcctCount;
	}
	public void addNoDealAcctCount(Integer noDealAcctCount) {
		if(noDealAcctCount!=null)
		this.noDealAcctCount = this.noDealAcctCount+noDealAcctCount;
	}
	public BigDecimal getNoDealAcctAmount() {
		return noDealAcctAmount;
	}
	public void setNoDealAcctAmount(BigDecimal noDealAcctAmount) {
		this.noDealAcctAmount = noDealAcctAmount;
	}
	public void addNoDealAcctAmount(BigDecimal noDealAcctAmount) {
		if(isNull(noDealAcctAmount))
			return;
		this.noDealAcctAmount=this.noDealAcctAmount.add(noDealAcctAmount);
	}
//	public Integer getDealCaseCount() {
//		return dealCaseCount;
//	}
//	public void setDealCaseCount(Integer dealCaseCount) {
//		this.dealCaseCount = dealCaseCount;
//	}
//	public void addDealCaseCount(Integer dealCaseCount) {
//		if(dealCaseCount!=null)
//		this.dealCaseCount = this.dealCaseCount+dealCaseCount;
//	}
	public BigDecimal getEffectableCount() {
		return effectableCount;
	}
	public void setEffectableCount(BigDecimal effectableCount) {
		this.effectableCount = effectableCount;
	}
	public BigDecimal getNoneffectiveCount() {
		return noneffectiveCount;
	}
	public void setNoneffectiveCount(BigDecimal noneffectiveCount) {
		this.noneffectiveCount = noneffectiveCount;
	}
	public BigDecimal getDealAmount() {
		return dealAmount;
	}
	public void setDealAmount(BigDecimal dealAmount) {
		this.dealAmount = dealAmount;
	}
	public BigDecimal getDealEffectableAmount() {
		return dealEffectableAmount;
	}
	public void setDealEffectableAmount(BigDecimal dealEffectableAmount) {
		this.dealEffectableAmount = dealEffectableAmount;
	}
	public BigDecimal getDealNoneffectiveAmount() {
		return dealNoneffectiveAmount;
	}
	public void setDealNoneffectiveAmount(BigDecimal dealNoneffectiveAmount) {
		this.dealNoneffectiveAmount = dealNoneffectiveAmount;
	}
}
