package net.atos.wcs.app.message.web;

import java.util.HashMap;
import java.util.Map;

import net.atos.wcs.app.common.web.AppWebAction;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;

@SuppressWarnings("rawtypes")
public class NoticeWebAction extends AppWebAction{
	
	
	/**
	 * App主界面 展示数据：当日任务数、当日PTP任务数、当日约会案件数、当前正在处理的任务
	 * */
	public Object actShow(){
		
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
			String userId = this.getUserId();
			String positionId= this.getPositionId();
			
			//System.out.println(userId+","+positionId);
			//当日任务数
			SQL sqlTask = SQL.begin().sql("select count(0) from th_ru_task " +
					"where position_id=? and user_id=? " +
					"and closed_time is null and IS_ENTRUSTMENT='N'",positionId,userId).end();
			Integer taskCount = JdbcTemplateEx.getInstance().findInt(sqlTask);
			result.put("taskCount", taskCount);
			//当前PTP任务数
			SQL sqlPtp = SQL.begin().sql("select count(0) from cm_case_sum cs, th_ru_task task " +
					"where cs.ptp_status='Y' and cs.case_id=task.case_id " +
					"and task.user_id=? and task.position_id=? " +
					"and task.closed_time is null", userId, positionId).end();
			Integer ptpCount = JdbcTemplateEx.getInstance().findInt(sqlPtp);
			result.put("ptpCount", ptpCount);
			//当日约会案件数
			SQL sqlAppoint = SQL.begin().sql("select count(0) from th_ru_task " +
					"where appoint_date=? and user_id=? and position_id=? " +
					"and closed_time is null",DateUtils.getBusinessDate("0001"),userId, positionId).end();
			Integer appointCount = JdbcTemplateEx.getInstance().findInt(sqlAppoint);
			result.put("appointCount", appointCount);
			String currDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
			//当前正在处理的任务
			SQL sqlCurrTask =SQL.begin().sql("select ccs.contract_no,ccs.business_partner_nme,atl.task_id,atl.case_id,atl.id taskLineId,atl.type addressType"+
					"  from app_task_line atl, app_plan ap, cm_case_sum ccs              "+
					" where ap.user_id = ?                                               "+
					"   and atl.plan_id = ap.id                                          "+
					"   and ccs.case_id = atl.case_id                                    "+
					"   and atl.curr_state = 'C'    ",userId) .sql("and to_char(ap.create_time,'YYYY-MM-DD') = ?",currDate).end();
			Map currTask = JdbcTemplateEx.getInstance().findFirst(sqlCurrTask);
			result.put("currTask", currTask);
			result.put("state", "001");
		}
		catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
		
	}
}
