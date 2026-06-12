package workbench.functions.workflow;

import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;

public class WorkFlowHandler extends EntityDao{


	public static WorkFlowHandler getInstance(){
		return (WorkFlowHandler)BeanLoader.getBean(WorkFlowHandler.class);
	}
	public boolean removeWfSTEP(long wfId){
		return getJdbcTemplate().update("delete from OS_CURRENTSTEP where entry_id=?",new Object[]{new Long(wfId)})>0;
	}
	public boolean removeWfInstance(long wfId){
		
		return getJdbcTemplate().update("delete from os_wfentry where id=?",new Object[]{new Long(wfId)}) > 0;
	}
	public boolean removeWfHistoryStep(long wfId){
		
		return getJdbcTemplate().update("delete from os_wfentry where id=?",new Object[]{new Long(wfId)}) > 0;
	}
	public void deleteWorkFlowObject(long wfId){
		/*
		--drop table OS_WFENTRY;
		--drop table OS_CURRENTSTEP;
		--drop table OS_HISTORYSTEP;
		--drop table OS_CURRENTSTEP_PREV;
		--drop table OS_HISTORYSTEP_PREV;
		*/
		//need to complete 
		/*
		SQL delete1=SQL.begin().sql("delete from OS_HISTORYSTEP_PREV where").end();
		
		  boolean result=true;
		  result=removeWfSTEP(wfId);
		 if(!result)
			 return false;
		  result=removeWfInstance(wfId);
		return result;*/
	}

}