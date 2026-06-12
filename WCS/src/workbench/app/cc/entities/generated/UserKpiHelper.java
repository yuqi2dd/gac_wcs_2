package workbench.app.cc.entities.generated;

import java.math.BigDecimal;
import java.sql.Timestamp;


import workbench.apps.cc.functions.mainleader.service.KpiHelperForUser;


public class UserKpiHelper extends KpiHelperForUser{
	/*
	 * Liu,Eric 2010-11-22 ADD TWO PROPERTIES
	 */

	private Integer userKpihelpId;
	private Timestamp kpihelperCreateTime;
	/*** end ***/
	
	
	/*
	 * Liu,Eric 2010-11-22
	 */
	public Integer getUserKpihelpId() {
		return userKpihelpId;
	}
	public void setUserKpihelpId(Integer userKpihelpId) {
		this.userKpihelpId = userKpihelpId;
	}

	
	public Timestamp getKpihelperCreateTime() {
		return kpihelperCreateTime;
	}
	public void setKpihelperCreateTime(Timestamp kpihelperCreateTime) {
		this.kpihelperCreateTime = kpihelperCreateTime;
	}
	/*** end ***/
	
	public UserKpiHelper(){
		
	}
	
	public UserKpiHelper(Timestamp timestamp,KpiHelperForUser kpiHelperForUser){
		this.kpihelperCreateTime=timestamp;
		this.setAccountCount(kpiHelperForUser.getAccountCount());
		this.setCaseAmount(kpiHelperForUser.getCaseAmount());
		this.setCaseCount(kpiHelperForUser.getCaseCount());
		this.setDealAcctAmount(kpiHelperForUser.getDealAcctAmount());
		this.setDealAcctAmountOfMonth(kpiHelperForUser.getDealAmountOfMonth());
		this.setDealAcctCount(kpiHelperForUser.getDealAcctCount());
		this.setDealAcctCountOfMonth(kpiHelperForUser.getDealAcctCountOfMonth());
		this.setDealAmount(kpiHelperForUser.getDealAmount());
		this.setDealAmountOfMonth(kpiHelperForUser.getDealAmountOfMonth());
		this.setDealCount(kpiHelperForUser.getDealCount());
		this.setDealCountOfMonth(kpiHelperForUser.getDealCountOfMonth());
		this.setDealEffectableAmount(kpiHelperForUser.getDealEffectableAmount());
		this.setDealNoneffectiveAmount(kpiHelperForUser.getDealNoneffectiveAmount());
		this.setEffectableAcctCountOfMonth(kpiHelperForUser.getEffectableAcctCountOfMonth());
		this.setEffectableCaseCountOfMonth(kpiHelperForUser.getEffectableCaseCountOfMonth());
		this.setEffectableCount(kpiHelperForUser.getEffectableCount());
		this.setNoDealAcctAmount(kpiHelperForUser.getNoDealAcctAmount());
		this.setNoDealAcctCount(kpiHelperForUser.getNoDealAcctCount());
		this.setNoneffectiveCount(kpiHelperForUser.getNoneffectiveCount());
		this.setPayAcctAmountOfMonth(kpiHelperForUser.getPayAcctAmountOfMonth());
		this.setPayAcctCountOfMonth(kpiHelperForUser.getPayAcctCountOfMonth());
		this.setPayAmountOfMonth(kpiHelperForUser.getPayAmountOfMonth());
		this.setPayCountOfMonth(kpiHelperForUser.getPayCountOfMonth());
		this.setPositionId(kpiHelperForUser.getPositionId());
		this.setUnDealAmount(kpiHelperForUser.getUnDealAmount());
		this.setUnDealCount(kpiHelperForUser.getUnDealCount());
		this.setUserId(kpiHelperForUser.getUserId());
	}
	
	public KpiHelperForUser getKpiHelperForUser(){
		return (KpiHelperForUser)this;
	}
	
	
	
}
