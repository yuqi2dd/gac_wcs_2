package net.atos.wcs.agent.rate.web;

import java.util.List;

import net.atos.wcs.entity.agent.AgentRate;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.DaoWebAction;

public class AgentRateWebAction extends DaoWebAction{
	public Object actQuery(){
		SQL sql = new SQL("select o, ai.agentName from AgentRate o,AgentInfomation ai where o.agentId=ai.agentId");
		this.makePager(sql);
		return finish();
	}
	
	public Object actView(){
		String agentId = request("agentId").stringValue();
		this.getAgentRate(agentId);
		return finish();
	}
	
	public Object actPreAdd(){
		SQL sql = new SQL("select o from AgentInfomation o where o.agentId not in (select ar.agentId from AgentRate ar)");
		List<?> agentList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		this.setTransientVar("agentList", agentList);
		return finish();
	}
	
	public Object actAdd(){
		String agentId = request("agentId").stringValue();
		Double rateFirst = request("rateFirst").doubleValue();
		Double rateSecond = request("rateSecond").doubleValue();
		Double rateThird = request("rateThird").doubleValue();
		Double rateFour = request("rateFour").doubleValue();
		Double rateFive = request("rateFive").doubleValue();
		Double rateSix = request("rateSix").doubleValue();
		Double rateSeven = request("rateSeven").doubleValue();
		Double rateEight = request("rateEight").doubleValue();
		
		AgentRate rate = new AgentRate();
		rate.setAgentId(agentId);
		rate.setRateFirst(rateFirst);
		rate.setRateSecond(rateSecond);
		rate.setRateThird(rateThird);
		rate.setRateFour(rateFour);
		rate.setRateFive(rateFive);
		rate.setRateSix(rateSix);
		rate.setRateSeven(rateSeven);
		rate.setRateEight(rateEight);
		
		HibernateTemplateEx.getInstance().save(rate);
		HibernateTemplateEx.getInstance().flush();
		
		this.getAgentRate(agentId);
		
		return finish();
	}
	
	public Object actPreUpdate(){
		String agentId = request("agentId").stringValue();
		this.getAgentRate(agentId);
		return finish();
	}
	public Object actUpdate(){
		String agentId = request("agentId").stringValue();
		Double rateFirst = request("rateFirst").doubleValue();
		Double rateSecond = request("rateSecond").doubleValue();
		Double rateThird = request("rateThird").doubleValue();
		Double rateFour = request("rateFour").doubleValue();
		Double rateFive = request("rateFive").doubleValue();
		Double rateSix = request("rateSix").doubleValue();
		Double rateSeven = request("rateSeven").doubleValue();
		Double rateEight = request("rateEight").doubleValue();
		
		AgentRate rate = (AgentRate)HibernateTemplateEx.getInstance().get(AgentRate.class, agentId);
		rate.setRateFirst(rateFirst);
		rate.setRateSecond(rateSecond);
		rate.setRateThird(rateThird);
		rate.setRateFour(rateFour);
		rate.setRateFive(rateFive);
		rate.setRateSix(rateSix);
		rate.setRateSeven(rateSeven);
		rate.setRateEight(rateEight);
		
		HibernateTemplateEx.getInstance().update(rate);
		HibernateTemplateEx.getInstance().flush();
		
		this.getAgentRate(agentId);
		
		return finish();
		
	}
	
	public Object actDelete(){
		String agentId = request("agentId").stringValue();
		AgentRate ar = (AgentRate)HibernateTemplateEx.getInstance().get(AgentRate.class, agentId);
		if (ar != null){
		HibernateTemplateEx.getInstance().delete(ar);                                                                                                                                                                                                                                                                                                                                                                                       
		}
		return finish();
	}
	
	private void getAgentRate(String agentId){
		SQL sql = SQL.begin().sql("select o,ai.agentName from AgentRate o, AgentInfomation ai where o.agentId=ai.agentId and o.agentId=?", agentId).end();
		List<?> agentRateList = HibernateTemplateEx.getInstance().findByHQL(sql);
		if(agentRateList.size() > 0){
			this.setTransientVar("agentRate", agentRateList.get(0));
		}
	}

}
