package workbench.apps.cc.functions.mainleader.service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import workbench.apps.cc.entity.constants.CCParamConstants;
import workbench.functions.sys.SysParamHandler;

public class KpiHelperForTaskType {
    private String taskTypeId;
    private String taskTypeName;
    private Integer caseCount = 0;
    private BigDecimal caseAmount = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//总金额*
    private Integer accountCount = 0;//总账户数
    private Integer dealCount = 0;//处理案件数
	private BigDecimal dealAmount = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//已处理案件金额*
	private Integer dealAcctCount = 0;//处理账户数
	private BigDecimal dealAcctAmount = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//已处理账户金额
	private Integer unDealCount = 0;//未处理案件数*
	private Integer unDealAcctCount = 0;//未处理账户数
	private BigDecimal unDealAmount = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//未处理金额*
	private Integer effectableCount=0;//有效量
	private Integer noneffectiveCount=0;//无效量
	private BigDecimal dealEffectableAmount=BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//处理有效金额*
	private BigDecimal dealNoneffectiveAmount=BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//处理无效金额*
	
	//Add by Huanghm @2012-12-27 For TMF
	private Map<String,Integer> actionCodeMap = new HashMap<String,Integer>();//当天案件最近一次行动代码
	private Map<String,Integer> actionStatusMap = new HashMap<String,Integer>();//当天案件最近一次行动状态
		
	
	/*
	 * 从用户角度看其所拥有的任务队列汇总信息
	 * Liu,Eric 2010-12-15
	 */
	private Integer dealCountOfMonth = 0;
	private BigDecimal dealAmountOfMonth = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);
	private BigDecimal payAmountOfMonth = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);
	private Integer payCountOfMonth = 0;
	private Integer noDealAcctCount = 0;//未处理账户数
	private BigDecimal noDealAcctAmount = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//未处理账户金额
	private Integer dealAcctCountOfMonth = 0;//当月处理账户数
	private BigDecimal dealAcctAmountOfMonth = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//当月处理账户金额
	private Integer effectableCaseCountOfMonth = 0;//当月处理案件有效量
	private Integer effectableAcctCountOfMonth = 0;//当月处理账户有效量
	private Integer payAcctCountOfMonth=0;//当天还款账户数
	private BigDecimal payAcctAmountOfMonth = BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_EVEN);//当天还款账户金额
	/*** end ***/
	
	public String getTaskTypeId() {
		return taskTypeId;
	}
	public void setTaskTypeId(String taskTYpeId) {
		this.taskTypeId = taskTYpeId;
	}
	public Integer getCaseCount() {
		return caseCount;
	}
	public void setCaseCount(Integer caseCount) {
		this.caseCount = caseCount;
	}
	public BigDecimal getCaseAmount() {
		return caseAmount;
	}
	public void setCaseAmount(BigDecimal caseAmount) {
		this.caseAmount = caseAmount;
	}
	public Integer getAccountCount() {
		return accountCount;
	}
	public void setAccountCount(Integer accountCount) {
		this.accountCount = accountCount;
	}
	public Integer getDealCount() {
		return dealCount;
	}
	public void setDealCount(Integer dealCount) {
		this.dealCount = dealCount;
	}
	public BigDecimal getDealAmount() {
		return dealAmount;
	}
	public void setDealAmount(BigDecimal dealAmount) {
		this.dealAmount = dealAmount;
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
	public Integer getUnDealCount() {
		return unDealCount;
	}
	public void setUnDealCount(Integer unDealCount) {
		this.unDealCount = unDealCount;
	}
	public Integer getUnDealAcctCount() {
		return unDealAcctCount;
	}
	public void setUnDealAcctCount(Integer unDealAcctCount) {
		this.unDealAcctCount = unDealAcctCount;
	}
	public BigDecimal getUnDealAmount() {
		return unDealAmount;
	}
	public void setUnDealAmount(BigDecimal unDealAmount) {
		this.unDealAmount = unDealAmount;
	}
	public Integer getEffectableCount() {
		return effectableCount;
	}
	public void addEffectableCount(Integer effectableCount){
		if(effectableCount!=null)
			this.effectableCount = this.effectableCount+effectableCount;
	}
	public void setEffectableCount(Integer effectableCount) {
		this.effectableCount = effectableCount;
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
	public String getTaskTypeName() {
		return taskTypeName;
	}
	public void setTaskTypeName(String taskTypeName) {
		this.taskTypeName = taskTypeName;
	}
	public Integer getDealCountOfMonth() {
		return dealCountOfMonth;
	}
	public void addDealCountOfMonth(int dealCountOfMonth) {
		this.dealCountOfMonth+=dealCountOfMonth;
	}
	public void setDealCountOfMonth(Integer dealCountOfMonth) {
		this.dealCountOfMonth = dealCountOfMonth;
	}
	public BigDecimal getDealAmountOfMonth() {
		return dealAmountOfMonth;
	}
	public void addDealAmountOfMonth(BigDecimal dealAmountOfMonth){
		if(dealAmountOfMonth!=null)
			this.dealAmountOfMonth = this.dealAmountOfMonth.add(dealAmountOfMonth);
	}
	public void setDealAmountOfMonth(BigDecimal dealAmountOfMonth) {
		this.dealAmountOfMonth = dealAmountOfMonth;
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
	public void setPayAcctCountOfMonth(Integer payAcctCountOfMonth) {
		this.payAcctCountOfMonth = payAcctCountOfMonth;
	}
	public BigDecimal getPayAcctAmountOfMonth() {
		return payAcctAmountOfMonth;
	}
	public void setPayAcctAmountOfMonth(BigDecimal payAcctAmountOfMonth) {
		this.payAcctAmountOfMonth = payAcctAmountOfMonth;
	}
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
