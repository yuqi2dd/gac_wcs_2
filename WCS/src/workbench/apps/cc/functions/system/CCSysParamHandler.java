package workbench.apps.cc.functions.system;

import java.sql.Timestamp;
import java.util.Map;

import workbench.apps.cc.entity.constants.CCFlowConstant;
import workbench.apps.cc.entity.constants.CCParamConstants;
import workbench.core.db.SQL;
import workbench.core.services.BeanLoader;
import workbench.entities.constants.WfConstantsImpl;
import workbench.entities.generated.SystemParam;
import workbench.entities.generated.SystemParamId;
import workbench.functions.sys.SysParamHandler;

public class CCSysParamHandler extends SysParamHandler{
	
	private static final long serialVersionUID = 6873476679926522794L;

	//private static final String TASK_TYPE_ANY = "ALL";
	
//	private static final String DEFAULT_ORG_ID = "00000000";
	

	public static CCSysParamHandler getSpecialInstance(){
		if(BeanLoader.containsBean(CCSysParamHandler.class))
    		return (CCSysParamHandler)BeanLoader.getBean(CCSysParamHandler.class);
    	else
    		return new CCSysParamHandler();
	}

	
   /*
    * Get the collection date from table  ct_cutver  
    * created by linhai  20060830
    */
	public  Timestamp getCCdate()
	{
		SQL sql = SQL.begin().sql("SELECT CURR_DATE FROM SM_CUTOVER WHERE ISVALID='Y' ").end(); 
	
		Map m = getJdbcTemplateEx().findFirst(sql);
 
		return  m == null ? null :(Timestamp)m.get("CURR_DATE");
	}
	
	public Timestamp getTaskQueueDueDate(long curDate, String taskTypeId, String orgId)
	{
		long days = Integer.parseInt(getParamValue(CCParamConstants.SYS_PARAM_TASK_QUEUE_DUE_DAYS, taskTypeId, orgId));
		Timestamp resultTimeStamp = new Timestamp(curDate);
		resultTimeStamp.setTime(curDate + days*24*60*60*1000);
		return resultTimeStamp;  
		
	}
	
	public String getPtpAllowOffset(String paramId, String taskTypeId, String orgId)
	{
		SystemParamId sys=new SystemParamId();
		sys.setOrgId(orgId);
		sys.setParamName(paramId);
		sys.setTaskTypeId(taskTypeId);
	    SystemParam result=getParamValue(sys);
		return result!=null? result.getParamValue():null;
	}
	
	public String getPtpAllowOffsetByTaskId(String taskId){
		SQL sql = SQL.begin().sql("SELECT ct.TASK_TYPE_ID as taskType,sp.org_id as orgId FROM CM_TASK ct")
							 .sql("sm_position sp,WHERE ct.TASK_ID=? and sp.position_id=ct.position_id", taskId)
							 .end();
		
		Map m = getJdbcTemplateEx().findFirst(sql);
		if (m == null)
			return null;
		String taskTypeId = m.get("taskType").toString();
		String orgId =m.get("orgId").toString();
		return getPtpAllowOffset(CCParamConstants.SYS_PARAM_PTP_ALLOW_OFFSET, taskTypeId, orgId);
	}
	
	public String getPtpMaxCommitCheckDay()
	{
		SQL sql = SQL.begin().sql("SELECT REORG_TIME_AMOUNT FROM CM_ACTION_CODE")
							 .sql(" WHERE ACTION_CODE_ID=?", "PTP")
							 .end();
		Map m = getJdbcTemplateEx().findFirst(sql);
		if (m == null)
			return null;
		return m.get("REORG_TIME_AMOUNT").toString();
	}
	
	public String getPtpMaxNotifyCheckTime()
	{
		SQL sql = SQL.begin().sql("SELECT REORG_TIME_AMOUNT FROM CM_ACTION_CODE")
							 .sql(" WHERE ACTION_CODE_ID=?", "PTP")
							 .end();
		
		Map m = getJdbcTemplateEx().findFirst(sql);
		if (m == null)
			return null;
		return m.get("REORG_TIME_AMOUNT").toString();
	}
/*
	private String getOrgIdByPositionId(String positionId)
	{
		SQL sql = SQL.begin().sql("SELECT ORG_ID FROM SM_POSITION WHERE ")
							 .sql(" POSITION_ID = ?", positionId)
							 .end();
		Map m = getJdbcTemplateEx().findFirst(sql);
		if (m == null)
			return null;
		return m.get("ORG_ID").toString();
	}*/
	
	public String getHXInteresteRate(String orgID){
		return this.getParamValue(CCParamConstants.SYS_PARAM_HX_INTEREST,WfConstantsImpl.getProperty(CCFlowConstant.TASK_CATEGORY_HX_COLLECTION),orgID);
	}
	
	public String getCloseToCurTime(){
		return this.getParamValue(CCParamConstants.SYS_PARAM_CLOSE_DATETIME,CCParamConstants.TASK_TYPE_ALL,CCParamConstants.ORG_ALL);
	}
	
}
