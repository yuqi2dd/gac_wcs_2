package workbench.apps.cc.functions.mainleader.service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;



public class KpiHelperForUser {
	
	private String userId;
	private String positionId;
	
	/*
	 * 在界面显示岗位名称
	 * Liu,Eric 2010-12-15
	 */
//	private String positionName;
	/*** end ***/

	private Integer caseCount = 0;
	private BigDecimal caseAmount = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//总金额*
	private Integer dealCount = 0;//处理量*
	private BigDecimal dealAmount = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//当日处理金额*
	private Integer unDealCount = 0;//未处理量*
	private BigDecimal unDealAmount = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//未处理金额*
	private Integer dealCountOfMonth = 0;
	private BigDecimal dealAmountOfMonth = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);
	private BigDecimal payAmountOfMonth = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);
	private Integer payCountOfMonth = 0;
	
	//Add by Huanghm @2012-12-27 For TMF
	private Map<String,Integer> actionCodeMap = new HashMap<String,Integer>();//当天案件最近一次行动代码
	private Map<String,Integer> actionStatusMap = new HashMap<String,Integer>();//当天案件最近一次行动状态
	
	/*
	 * 一下为组模式需用到字段
	 */
	private Integer effectableCount=0;//有效量
	private Integer noneffectiveCount=0;//无效量
	private BigDecimal dealEffectableAmount=BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//处理有效金额*
	private BigDecimal dealNoneffectiveAmount=BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//处理无效金额*
	/*
	 * END
	 */
	/**
	 * modify by SongChaoqun 20100909 绩效信息查看页面新增字段
	 */
	private Integer accountCount = 0;//总账户数
	private Integer dealAcctCount = 0;//处理账户数
	private BigDecimal dealAcctAmount = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//已处理账户金额
	private Integer noDealAcctCount = 0;//未处理账户数
	private BigDecimal noDealAcctAmount = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//未处理账户金额
	private Integer dealAcctCountOfMonth = 0;//当月处理账户数
	private BigDecimal dealAcctAmountOfMonth = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//当月处理账户金额
	private Integer effectableCaseCountOfMonth = 0;//当月处理案件有效量
	private Integer effectableAcctCountOfMonth = 0;//当月处理账户有效量
	private Integer payAcctCountOfMonth=0;//当天还款账户数
	private BigDecimal payAcctAmountOfMonth = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//当天还款账户金额
	

	
	/**
	 * END
	 */
	
	public int getCaseCount() {
		return caseCount;
	}
	public void setCaseCount(int caseCount) {
		this.caseCount = caseCount;
	}
	public BigDecimal getCaseAmount() {
		return caseAmount;
	}
	public void setCaseAmount(BigDecimal caseAmount) {
		this.caseAmount = caseAmount;
	}
	public int getDealCount() {
		return dealCount;
	}
	public void setDealCount(int dealCount) {
		this.dealCount = dealCount;
	}
	public BigDecimal getDealAmount() {
		return dealAmount;
	}
	public void setDealAmount(BigDecimal dealAmount) {
		this.dealAmount = dealAmount;
	}
	public int getUnDealCount() {
		return unDealCount;
	}
	public void setUnDealCount(int unDealCount) {
		this.unDealCount = unDealCount;
	}
	public BigDecimal getUnDealAmount() {
		return unDealAmount;
	}
	public void setUnDealAmount(BigDecimal unDealAmount) {
		this.unDealAmount = unDealAmount;
	}
	public int getDealCountOfMonth() {
		return dealCountOfMonth;
	}
	public void setDealCountOfMonth(int dealCountOfMonth) {
		this.dealCountOfMonth = dealCountOfMonth;
	}
	public void addDealCountOfMonth(int dealCountOfMonth) {
		this.dealCountOfMonth+=dealCountOfMonth;
	}
	public BigDecimal getDealAmountOfMonth() {
		return dealAmountOfMonth;
	}
	public void setDealAmountOfMonth(BigDecimal dealAmountOfMonth) {
		this.dealAmountOfMonth = dealAmountOfMonth;
	}
	public void addDealAmountOfMonth(BigDecimal dealAmountOfMonth){
		if(dealAmountOfMonth!=null)
			this.dealAmountOfMonth = this.dealAmountOfMonth.add(dealAmountOfMonth);
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public Integer getEffectableCount() {
		return effectableCount;
	}
	public void setEffectableCount(Integer effectableCount) {
		this.effectableCount = effectableCount;
	}
	public void addEffectableCount(Integer effectableCount){
		if(effectableCount!=null)
			this.effectableCount = this.effectableCount+effectableCount;
	}
	public Integer getNoneffectiveCount() {
		return noneffectiveCount;
	}
	public void setNoneffectiveCount(Integer noneffectiveCount) {
		this.noneffectiveCount = noneffectiveCount;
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
	public String getPositionId() {
		return positionId;
	}
	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}
	public BigDecimal getPayAmountOfMonth() {
		return payAmountOfMonth;
	}
	public void setPayAmountOfMonth(BigDecimal payAmountOfMonth) {
		this.payAmountOfMonth = payAmountOfMonth;
	}
	public Integer getPayCountOfMonth() {
		return payCountOfMonth;
	}
	public void setPayCountOfMonth(Integer payCountOfMonth) {
		this.payCountOfMonth = payCountOfMonth;
	}
	public Integer getAccountCount() {
		return accountCount;
	}
	public void setAccountCount(Integer accountCount) {
		this.accountCount = accountCount;
	}
	public Integer getDealAcctCount() {
		return dealAcctCount;
	}
	public void setDealAcctCount(Integer dealAcctCount) {
		this.dealAcctCount = dealAcctCount;
	}
	public BigDecimal getDealAcctAmount() {
		return dealAcctAmount;
	}
	public void setDealAcctAmount(BigDecimal dealAcctAmount) {
		this.dealAcctAmount = dealAcctAmount;
	}
	public Integer getNoDealAcctCount() {
		return noDealAcctCount;
	}
	public void setNoDealAcctCount(Integer noDealAcctCount) {
		this.noDealAcctCount = noDealAcctCount;
	}
	public BigDecimal getNoDealAcctAmount() {
		return noDealAcctAmount;
	}
	public void setNoDealAcctAmount(BigDecimal noDealAcctAmount) {
		this.noDealAcctAmount = noDealAcctAmount;
	}
	public Integer getDealAcctCountOfMonth() {
		return dealAcctCountOfMonth;
	}
	public void setDealAcctCountOfMonth(Integer dealAcctCountOfMonth) {
		this.dealAcctCountOfMonth = dealAcctCountOfMonth;
	}
	public BigDecimal getDealAcctAmountOfMonth() {
		return dealAcctAmountOfMonth;
	}
	public void setDealAcctAmountOfMonth(BigDecimal dealAcctAmountOfMonth) {
		this.dealAcctAmountOfMonth = dealAcctAmountOfMonth;
	}
	public Integer getEffectableCaseCountOfMonth() {
		return effectableCaseCountOfMonth;
	}
	public void setEffectableCaseCountOfMonth(Integer effectableCaseCountOfMonth) {
		this.effectableCaseCountOfMonth = effectableCaseCountOfMonth;
	}
	public Integer getEffectableAcctCountOfMonth() {
		return effectableAcctCountOfMonth;
	}
	public void setEffectableAcctCountOfMonth(Integer effectableAcctCountOfMonth) {
		this.effectableAcctCountOfMonth = effectableAcctCountOfMonth;
	}
	public Integer getPayAcctCountOfMonth() {
		return payAcctCountOfMonth;
	}
	public void setPayAcctCountOfMonth(Integer payAcctCountOfMounth) {
		this.payAcctCountOfMonth = payAcctCountOfMounth;
	}
	public BigDecimal getPayAcctAmountOfMonth() {
		return payAcctAmountOfMonth;
	}
	public void setPayAcctAmountOfMonth(BigDecimal payAcctAmountOfMounth) {
		this.payAcctAmountOfMonth = payAcctAmountOfMounth;
	}
	public void setCaseCount(Integer caseCount) {
		this.caseCount = caseCount;
	}
	public void setDealCount(Integer dealCount) {
		this.dealCount = dealCount;
	}
	public void setUnDealCount(Integer unDealCount) {
		this.unDealCount = unDealCount;
	}
	public void setDealCountOfMonth(Integer dealCountOfMonth) {
		this.dealCountOfMonth = dealCountOfMonth;
	}
	/*
	 * Liu, Eric 2010-12-01
	 */
	public Integer getUnDealAcctCount(){
		return noDealAcctCount;
	}
	/*** end ***/
/*	public String getPositionName() {
		return positionName;
	}
	public void setPositionName(String positionName) {
		this.positionName = positionName;
	}
*/
	public Map<String, Integer> getActionCodeMap() {
		return actionCodeMap;
	}
	public void setActionCodeMap(Map<String, Integer> actionCodeMap) {
		this.actionCodeMap = actionCodeMap;
	}
	public Map<String, Integer> getActionStatusMap() {
		return actionStatusMap;
	}
	public void setActionStatusMap(Map<String, Integer> actionStatusMap) {
		this.actionStatusMap = actionStatusMap;
	}
	
}


