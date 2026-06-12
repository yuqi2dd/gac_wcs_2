package workbench.apps.cc.functions.agent.services;

import java.math.BigDecimal;

public class AgentAssignBean {

	private String cityCode;
	private Integer hand3;//TMF不用 置0
	private int count;
	private java.math.BigDecimal currETAmt;
	private java.math.BigDecimal etCount;
	private Integer agentTimes;	// 委外次数 TMF不用置0
	private String cityName;
	
	public AgentAssignBean(String cityCode, Integer hand3,BigDecimal currETAmt,Integer agentTimes, int count) {
		super();
		// TODO Auto-generated constructor stub
		this.cityCode = cityCode;
		this.hand3 = hand3;
		this.count = count;
		this.currETAmt = currETAmt;
		this.etCount = new BigDecimal("0.00000");
		this.agentTimes = agentTimes;
	}
	
	public String getcityCode() {
		return cityCode;
	}
	public void setcityCode(String cityCode) {
		this.cityCode = cityCode;
	}
	public int getCount() {
		return count;
	}
	public void setCount(int count) {
		this.count = count;
	}
	public Integer getHand3() {
		return hand3;
	}
	public void setHand3(Integer hand) {
		this.hand3 = hand;
	}

	public java.math.BigDecimal getEtCount() {
		return etCount;
	}

	public void setEtCount(java.math.BigDecimal etCount) {
		this.etCount = etCount;
	}

	/**
	 * 委外次数 
	 * @author Derek
	 * @return
	 */
	public Integer getAgentTimes() {
		return agentTimes;
	}

	/**
	 * @author Derek
	 * @param agentTimes
	 */
	public void setAgentTimes(Integer agentTimes) {
		this.agentTimes = agentTimes;
	}

	public java.math.BigDecimal getCurrETAmt() {
		return currETAmt;
	}

	public void setCurrETAmt(java.math.BigDecimal currETAmt) {
		this.currETAmt = currETAmt;
	}
	public void addBalanceCount(java.math.BigDecimal balanceCount) {
		this.etCount = this.etCount.add(balanceCount);
	}

	public void add(){
		count++;
	}

	public String getCityName() {
		return cityName;
	}

	public void setCityName(String cityName) {
		this.cityName = cityName;
	}
}
