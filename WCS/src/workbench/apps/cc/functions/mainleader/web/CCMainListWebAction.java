/*
 * Created on 200510る8ら
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package workbench.apps.cc.functions.mainleader.web;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.cc.functions.search.service.CCSearchCaseTaskHandler;
import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.entities.constants.WfConstantsImpl;
import workbench.functions.common.ListBean;
import workbench.functions.common.Perspective;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;
;
/**
 * @author Administrator
 *
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public class CCMainListWebAction extends DaoWebAction {
	public Object actCCMainList()
	{
		
	    Perspective perspective = (Perspective)getHttpSession().getAttribute("perspective");
	      
		if (perspective == null) {
			logger.warn("no perspective");
			return this.forward("/index.jsp");
			//return mapping.findForward("home");
		}
		  
		   
		   
	
	        String operation=(String)request("operation").stringValue();
	        String nodeType=(String)request("parent").stringValue();
	        String tt_id=(String)request("node").stringValue();
	        
	        if("selectTreeNode".equals(operation))
	        {
	        	this.setListBean(perspective,nodeType,tt_id);
	        }
	        setTransientVar("node",tt_id);
	        setTransientVar("parent",nodeType);
	        setTransientVar("listBean",perspective.getListBean());
	        setTransientVar("tableTitle",DataSourceMeta.loadByName("CCMainLeader"));
	       // return new ActionForward(perspective.getListBeanPage(), false);
		return success();
	}
	public Object actQueryTaskList()
	{
		Perspective perspective = (Perspective)getHttpSession().getAttribute("perspective");
	      
		if (perspective == null) {
			logger.warn("no perspective");
			return this.forward("/index.jsp");
		}
		    
	
	        String operation=(String)request("operation").stringValue();
	        String nodeType=(String)request("parent").stringValue();
	        String tt_id=(String)request("node").stringValue();
	        
	        if("selectTreeNode".equals(operation))
	        {
	        	SQL sql=this.getSQL(nodeType,tt_id);
	        	this.makePager(sql);
	        }
	        setTransientVar("node",tt_id);
	        setTransientVar("parent",nodeType);
	      // setTransientVar("listBean",perspective.getListBean());
	       // setTransientVar("tableTitle",DataSourceMeta.loadByName("CCMainLeader"));
	        this.getHttpSession().setAttribute("tableTitle",DataSourceMeta.loadByName("CCMainLeader"));
	       // return new ActionForward(perspective.getListBeanPage(), false);
		return success();
	}
	public SQL getSQL(String nodeType,String taskTypeId){
		 if(nodeType==null||nodeType.length()==0)
		   {
			   return this.selectTaskTypeID_SQL(taskTypeId);
			//   ListBean listbean=new ListBean(list,15,true,null);
			 //  logger.info("size is:"+list.size());
			  
		   }
		   else
		   {
			  return this.setNode_SQL(nodeType,taskTypeId);
			 
		   }
		  
	}
    protected void makePager(SQL cond) {
		SQL appendCond = getAppendCond();
		if (appendCond != null) {
			if (cond == null) {
				cond = appendCond;
			} else {
				cond = cond.extend(appendCond);
			}
		}

        IPageViewer viewer=this.getEntityDao().list_usingDATASQL_SQL(cond);
		Pager pager = new Pager(viewer, getPageSize(),true);
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
		
	}
	
	
//   ***************** start********************************  
	

	
	public void setListBean(Perspective perspective,String nodeType,String tt_id)
	{
		
	   if(nodeType==null||nodeType.length()==0)
	   {
		   List list=this.selectTaskTypeID(tt_id);
		   ListBean listbean=new ListBean(list,15,true,null);
		   logger.info("size is:"+list.size());
		   perspective.setListBean(listbean);
	   }
	   else
	   {
		   List list=this.setNode(nodeType,tt_id);
		   ListBean listbean=new ListBean(list,15,true,null);
		   perspective.setListBean(listbean);
	   }
	  
		   
	}
	
	public List selectTaskTypeID(String tt_id)
	{
       List paras=new ArrayList();
		
		paras.add(getUserId());
		paras.add(getUserId());
	  
		//获得催收队列的名称
		//String sql5="select task_type_id as tt_id,task_type_name as showName from ct_task_type";
	    
	    //获得用户所属所有position，包括其子position
        List positionSet=CCSearchCaseTaskHandler.getInstance()
             .executeSQL_Array(SQLMapService.getSQL("positionSet",paras));
		
		Map parasMap=new HashMap(2);
		parasMap.put("taskTypeId",tt_id);
		parasMap.put("positionSet",positionSet);
		try
		{
			
			SQL sql=SQLMapService.getSQLClassByName("ccList.getcaseByTTID",parasMap);
			
		   Map map=CCSearchCaseTaskHandler.getInstance().executeSQL_Map(sql,"caseID");
		  
		   
		   //logger.info("map size is:"+map.size());

		   List list=new ArrayList();
		   if(map!=null)
		   list.addAll(map.values());
		   return list;
		}
		catch(Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}
	public SQL selectTaskTypeID_SQL(String tt_id)
	{
		
		
		   List paras=new ArrayList();
			
			paras.add(getUserId());
			paras.add(getUserId());
		  
			//获得催收队列的名称
			//String sql5="select task_type_id as tt_id,task_type_name as showName from ct_task_type";
		    
		    //获得用户所属所有position，包括其子position
	        List positionSet=CCSearchCaseTaskHandler.getInstance()
	             .executeSQL_Array(SQLMapService.getSQL("positionSet",paras));
			
			Map parasMap=new HashMap(2);
			parasMap.put("taskTypeId",tt_id);
			parasMap.put("positionSet",positionSet.get(0));
		try
		{
			//logger.info(sql);
			SQL sql=SQLMapService.getSQLClassByName("ccList.getcaseByTTID",parasMap);
			return sql;
		}
		catch(Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}
	public List setNode(String tt_id,String nodeType)
	{
		

		//List paras=new ArrayList();
		//paras.add(tt_id);
		Map paras = new HashMap();
		paras.put("taskTypeId",tt_id);
		String sqlName=null;
		 if("highRisk".equals(nodeType))
		 {
			//paras.add(tt_id);
			sqlName="ccList.highRisk";
			/*sql="select c.case_id as caseID,t.task_id as taskID,c.account_bank_number,c.account_number,c.card_number,c.customer_name,c.account_total_amount_deal,c.rule_category,c.rule_risk,a.status_id as statusID,to_char(a.create_datetime,'yyyy-mm-dd') as createDateTime,t.user_id as userID,position_id "+
			"from cm_collection_case c,cm_case a,cm_task t inner join sm_system_param s on(s.task_type_id='"+tt_id+"' and s.param_id='CASE_HIGH_RISK' and s.isvalid='Y')" +
			" where to_number(s.param_value)<=to_number(c.rule_risk) and t.task_type_id='"+tt_id+"' and t.status_id  in('TASK_PENDING','TASK_PROCESSING','TASK_OPEN','TASK_MONITORING','TASK_UNASSIGN') and c.case_id=a.case_id and t.case_id=a.case_id";
		*/ 
			}
	    else if("noPTP".equals(nodeType))
	    {
	    	paras.put("custActionType",WfConstantsImpl.getInstance().getActionTypeCustom());
	    	sqlName="ccList.noPTP";
			/*sql="select c.case_id as caseID,t.task_id as taskID,c.account_bank_number,c.account_number,c.card_number,c.customer_name,c.account_total_amount_deal,c.rule_category,c.rule_risk,a.status_id as statusID,to_char(a.create_datetime,'yyyy-mm-dd') as createDateTime,t.user_id as userID,position_id "+
                " from cm_collection_case c,cm_case a,cm_task t,cm_action n,cm_cc_customize_action d,ct_action_template e"+
                " where t.task_id=n.task_id and n.action_id=d.action_id and d.action_template_id=e.action_template_id and e.apply_to_usercc='Y'  and t.status_id  in('TASK_PENDING','TASK_PROCESSING','TASK_OPEN','TASK_MONITORING','TASK_UNASSIGN') " +
                " and c.case_id=a.case_id and t.case_id=a.case_id and t.task_type_id='"+tt_id+"'";*/
	    }
	    else if("longCare".equals(nodeType))
	    {
	    	paras.put("currentDate",DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID));
	    	sqlName="ccList.longCare";
			/*sql="select c.case_id as caseID,t.task_id as taskID,c.account_bank_number,c.account_number,c.card_number,c.customer_name,c.account_total_amount_deal,c.rule_category,c.rule_risk,a.status_id as statusID,to_char(a.create_datetime,'yyyy-mm-dd') as createDateTime,t.user_id as userID,position_id "+
			"from cm_collection_case c,cm_case a,cm_task t "+
			" where t.task_type_id='"+tt_id+"' and t.status_id  in('TASK_PENDING','TASK_PROCESSING','TASK_OPEN','TASK_MONITORING','TASK_UNASSIGN') and c.case_id=a.case_id and t.case_id=a.case_id"+
			" and c.case_id not in(select distinct c.case_id " +
			"from cm_case c,cm_action a,cm_task t inner join sm_system_param s on(s.task_type_id='"+tt_id+"' and s.param_id='CASE_LONG_CARE' and s.isvalid='Y')" +
			" where  s.param_value is not null and cast(c.create_datetime as date)<sysdate and ((sysdate-cast(c.create_datetime as date))<to_number(s.param_value) or (sysdate-cast(c.modify_datetime as date))<to_number(s.param_value) or (sysdate-cast(c.modify_datetime as date))<to_number(s.param_value)) " +
			" and t.case_id=c.case_id and t.task_id=a.task_id)";*/
		     
	    }
	    else if("dueCase".equals(nodeType))
	    {
	    	paras.put("currentTime",DateUtils.getBusinessTimestamp(CCaseConstants.BUSINESS_TIME_ID));
	    	sqlName="ccList.getDueCase";
	    }
	    else
	    	return null;
		try
		{
			//logger.info(sql);
			SQL sql=SQLMapService.getSQLClassByName(sqlName,paras);
			
			Map map=CCSearchCaseTaskHandler.getInstance().executeSQL_Map(sql,"caseID");
		 
		   List list=new ArrayList();
		   if(map!=null)
		   list.addAll(map.values());
		   return list;

		}
		catch(Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}
	public SQL setNode_SQL(String tt_id,String nodeType)
	{
		
		   List paras=new ArrayList();
			
			paras.add(getUserId());
			paras.add(getUserId());
		  
			//获得催收队列的名称
			//String sql5="select task_type_id as tt_id,task_type_name as showName from ct_task_type";
		    
		    //获得用户所属所有position，包括其子position
	        List positionSet=CCSearchCaseTaskHandler.getInstance()
	             .executeSQL_Array(SQLMapService.getSQL("positionSet",paras));
			
			Map parasMap=new HashMap(2);
			parasMap.put("taskTypeId",tt_id);
			parasMap.put("positionSet",positionSet.get(0));
	
		String sqlName=null;
		 if("highRisk".equals(nodeType))
		 {
			 parasMap.put("highRisk",Integer.valueOf(SysParamHandler.getInstance().getParamValue("CASE_HIGH_RISK",tt_id)));
		    	
			sqlName="ccList.highRisk";
		
			}
	    else if("noPTP".equals(nodeType))
	    {
	    	parasMap.put("custActionType",WfConstantsImpl.getInstance().getActionTypeCustom());
	    	sqlName="ccList.noPTP";
		}
	    else if("longCare".equals(nodeType))
	    {
	    	Calendar today=DateUtils.getBusinessCalendar(CCaseConstants.BUSINESS_TIME_ID);
	    	today.set(Calendar.SECOND,0);
	    	today.set(Calendar.MINUTE,0);
	    	today.set(Calendar.HOUR,0);
	    	int dateDiff=Integer.valueOf(SysParamHandler.getInstance().getParamValue("CASE_LONG_CARE",tt_id)).intValue();
    		today.add(Calendar.DATE,-dateDiff);
	    	parasMap.put("longCareTime",new Timestamp(today.getTimeInMillis()));
	    	parasMap.put("currentDate",DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID));
	    	sqlName="ccList.longCare";    
	    }
	    else if("dueCase".equals(nodeType))
	    {
	    	parasMap.put("currentTime",DateUtils.getBusinessTimestamp(CCaseConstants.BUSINESS_TIME_ID));
	    	sqlName="ccList.getDueCase";
	    }
	    else
	    	return null;
		try
		{
			SQL sql=SQLMapService.getSQLClassByName(sqlName,parasMap);
			//Map map=CCSearchCaseTaskHandler.getInstance().executeSQL_Map(sql,"caseID");
		 
		    return sql;

		}
		catch(Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}
//  ***************** end********************************  
}

