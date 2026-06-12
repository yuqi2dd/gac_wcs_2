package workbench.apps.cc.functions.cases.services;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

import workbench.apps.cc.entity.constants.CCFlowConstant;
import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;
import workbench.entities.constants.WfConstantsImpl;
import workbench.utils.DateUtils;

public class CollectionCaseHXHandler extends EntityDao
{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 573530380723029647L;
//	private static CollectionCaseHXHandler instance=null;
    public static CollectionCaseHXHandler getInstance(){
    	if(BeanLoader.containsBean(CollectionCaseHXHandler.class))
    		return (CollectionCaseHXHandler)BeanLoader.getBean(CollectionCaseHXHandler.class);
    	else
    		return new CollectionCaseHXHandler();
    }
	// Set and accumulate the value in HX_END_DATE field with all 3 total balance * yearly rate / 365
	public void updateInterest(Double interestRate){
		
//		SQL sql = 
//			SQL.begin().sql("update cm_collection_case_hx set hx_interest=(hx_interest+((principle+interest+overdue)*?/365))",interestRate)
//				.sql(" , last_modify_time=current date where hx_end_date is null and to_char(last_modify_time,'YYY-MM-DD')!=to_char(current date,'YYY-MM-DD')")
//				.end();//TODO  10/100 is the interest , which should be a input parameter, should be got from a system parameter table.
//						//TODO¡¡confirm where interest come from, semaCard ? or from workbench table?
//		getJdbcTemplate().update(sql.getText(),sql.getParamsArray());
		Map params = new HashMap();
		params.put("rate",interestRate);
		params.put("currentTime",DateUtils.getBusinessTimestamp(CCaseConstants.BUSINESS_TIME_ID));
		java.sql.Date currentDate =new java.sql.Date(DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID).getTime());
		params.put("currentDate",currentDate);
		SQL sql = SQLMapService.getSQLClassByName("updateInterest",params);
		getJdbcTemplate().update(sql);
	}

	// Set the field HX_END_DATE to current timestamp if HX_END_DATE is not set and all 4 balances are 0
	public void updateHXEndDate(){
		SQL sql = 
			SQL.begin().sql("update cm_collection_case_hx set hx_end_date=? ")
				.sql("where hx_end_date is null and principle=0 and interest=0 and overdue=0 ")
				//.sql("and hx_interest=0", new Timestamp(System.currentTimeMillis()))
				.sql("and hx_interest=0", DateUtils.getBusinessTimestamp(CCaseConstants.BUSINESS_TIME_ID))
				.end();
		getJdbcTemplate().update(sql.getText(),sql.getParamsArray());
	}
	
	static SQL childTaskType(String taskTypeId){
		return SQL.begin().sql("select task_type_id from ct_task_type where task_category_id = ? ", taskTypeId).end();
	}
	
	// Get all the records with all 4 balances == 0 and HX_END_DATE == null and the taskType and staus are matched
	public List getHXClosingList(){
		String taskCategoryHXCollection=WfConstantsImpl.getProperty(CCFlowConstant.TASK_CATEGORY_HX_COLLECTION);
		SQL sql = 
			SQL.begin().sql("select c.case_id, t.task_id from cm_collection_case_hx c, cm_task t ")
				.sql(" where c.case_id=t.case_id and c.hx_end_date is null ")
				.sql(" and c.principle=0 and c.interest=0 and c.overdue=0 and c.hx_interest=0 ")
				.sql(" and t.task_type_id in ").subquery(childTaskType(taskCategoryHXCollection))
//				.sql("and t.status_id<>'TASK_CLOSE' and t.status_id<>'TASK_SYS_FORWARD'")//why ?
				.sql(" and t.status_id not ").in(WfConstantsImpl.getInstance().getCldTaskStatusLst())
				.end();
		return getJdbcTemplate().queryForList(sql.getText(),sql.getParamsArray());
	}
	public List getHXClosingTasksList(){
		String taskCategoryHXCollection=WfConstantsImpl.getProperty(CCFlowConstant.TASK_CATEGORY_HX_COLLECTION);
		SQL sql = 
			SQL.begin().sql("select t.task_id from cm_collection_case_hx c, cm_task t ")
				.sql(" where c.case_id=t.case_id and c.hx_end_date is null ")
				.sql(" and c.principle=0 and c.interest=0 and c.overdue=0 and c.hx_interest=0 ")
				.sql(" and t.task_type_id in ").subquery(childTaskType(taskCategoryHXCollection))
//				.sql("and t.status_id<>'TASK_CLOSE' and t.status_id<>'TASK_SYS_FORWARD'")//why ?
				.sql(" and t.status_id not ").in(WfConstantsImpl.getInstance().getCldTaskStatusLst())
				.end();
		return getJdbcTemplate().queryForList(sql.getText(),sql.getParamsArray());
	}
	
}
