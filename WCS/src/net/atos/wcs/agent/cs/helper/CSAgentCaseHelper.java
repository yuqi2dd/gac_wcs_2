package net.atos.wcs.agent.cs.helper;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.helper.TaskQueryHandler;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;

public class CSAgentCaseHelper {
	private static String CS_INFOREPAIR_CAT = "INF_REPAIR_OUT";
	private static String INFOREPAIR_CAT = "INF_REPAIR";
	public static List<?> getCaseStat(String positionId, String userId){
		SQL sql = SQL.begin().sql("select  cat.task_category_id,cat.task_category_name_cn,cat.task_category_name_en,taskcount")
			.sql(" from th_task_category cat,")
			.sql("(select task.task_category_id,count(0) taskcount ")
			.sql(" from cm_case_sum cs, th_ru_task task,th_task_category cat where cs.case_id=task.case_id and task.task_category_id=cat.task_category_id")
			.sql(" and cat.case_type_id in(?,?) and task.closed_time is null", TaskConstant.CASE_TYPE_OUTSRC, TaskConstant.CASE_TYPE_LITIG)
			.sql(" and cs.region_Cde in (select area_code from ct_csuser_area where position_id=? and user_id=? and cat.case_type_id=task_category)",positionId,userId)
			.sql("and task.task_category_id not in(?,?,?,?) group by task.task_category_id)",TaskConstant.PRE_OUTSOURCE_CATEGORY,TaskConstant.PRE_LITIGAT_CATEGORY,TaskConstant.LITIGA_INTERNAL_CATEGORY,TaskConstant.LITIGA_CLOSE_CATEGORY)
			.sql(" task where cat.task_category_id=task.task_category_id")
			.end();
		List result = JdbcTemplateEx.getInstance().find(sql);
		return result;
	}
	
	public static SQL getCaseListSQL(String positionId, String userId, String conditionClause, String orderClause,boolean smeFlag ){
		SQL sql = SQL.begin().sql("SELECT distinct task.task_id as taskId,task.task_category_id as taskCategoryId,task.create_time createTime,cc.CASE_ID as caseId, " +
			"bp.BUSINESS_PARTNER_NME as bpName,cc.OCCUPATION_DSC as occupation,cc.OVERDUE_DD as totalODDays,cc.TOTAL_OD_AMT as totalODAmt,cc.DEALER_NME as dealerName" +
			",cc.FINANCIAL_PRODUCT_NME as product,cc.ASSET_MODEL_DSC as carStyle,contract.EXTERNAL_CONTRACT_NBR as contractNbr,cc.STATE_NME as provinceNme,cc.STATE_CDE as provinceCde,cc.CITY_NME as cityNme,cc.CITY_CDE as cityCde" +
			",cc.LAST_COLLECTION_CODE as lstActionName,agent.agent_name as agentName, "+
			"cc.LAST_COLLECTION_TIME as lstActionTime,cc.FINANCED_AMT as financialAmt,cc.RESIDE_DUE_PRINCIPAL_AMT as NonreceivablePrin,cc.CASH_DEPOSIT_PCT as DownpaymentPro,task.TASK_CATEGORY_ID as QueueNme"+
			",cc.PTP_RESULT as KPTPFlag,decode(cc.WRITE_OFF_FLAG,'Y','已核销','N','未核销','W','待核销','B','正在申请核销', '未核销') as WriteoffStatus,decode(cc.REPOSS_STATUS,'Y','已收车','P','已放车','N','未收车', '未收车') as repossStatus," +
			"contract.ABS_PROJECT as absflag,cc.CONTRACT_ID as contractId,task.appoint_Date as appointTime,cc.region_cde regionCde,cc.write_off_flag,cc.curr_Rental_Id ")
			.sql(" from TH_RU_TASK task, CM_CASE_SUM cc,CONTRACT contract,BP_MAIN bp,th_task_category cat,bd_agent_infomation agent, ct_csuser_area cca, TH_CASE_TYPE tct")
			.sql(" where cc.sme_Flag = ? and task.case_id=cc.case_id and task.task_category_id=cat.task_category_id",smeFlag?"Y":"N")
			.sql(" and cc.CONTRACT_ID=contract.CONTRACT_ID")
			.sql(" and cc.BUSINESS_PARTNER_ID=bp.BUSINESS_PARTNER_ID")
			.sql(" and task.position_id=agent.position_id")
			//.sql(" and cc.region_Cde in (select area_code from ct_csuser_area where position_id=? and user_id=?)",positionId,userId)
			.sql(" and cat.case_type_id = (select distinct case when task_category = '"+CS_INFOREPAIR_CAT+"' then '"+INFOREPAIR_CAT+"' else task_category end from ct_csuser_area where position_id=? and user_id=? and type = ?)",positionId,userId,smeFlag?"Y":"N")
			.sql(" and task.closed_time is null")
			.sql(TaskQueryHandler.getRegionCdt(false,true,"cc", "task", "cca","tct", "cat"), userId,positionId)
			.sql(conditionClause)
			.sql(orderClause)
			.end();
		return sql;
	}
	
	public static String getConditionClause(Map<String, String> queryFields,String overdueDD1,String overdueDD2,String outstandingAmt1,String outstandingAmt2){
		String clause=" ";
		for(Iterator<String> it=queryFields.keySet().iterator();it.hasNext();){
			String field=it.next();
				String value=queryFields.get(field);
				if(!(value==null||value.trim().equals(""))){
					clause+=" and "+field+" like '%"+value.trim()+"%' ";
			}
		}
		clause+=" and cc.OVERDUE_DD between "+overdueDD1.trim()+" and "+overdueDD2.trim();
		clause+=" and cc.TOTAL_OD_AMT between "+outstandingAmt1.trim()+" and "+outstandingAmt2.trim();
		return clause;
	}
	
	public static String getOrderClause(String firstOrder,String firstSort,String secondOrder,String secondSort){
		String empty = "";
		String orderStr = empty;
		if(firstOrder != null && !firstOrder.equals(empty)){
			orderStr = firstOrder + " " + firstSort;
		}
		if(secondOrder !=null && !secondOrder.equals(empty)){
			if(orderStr.equals(empty))
				orderStr = secondOrder + " " + secondSort;
			else
				orderStr += "," +secondOrder + " " + secondSort;
		}
		if(!orderStr.equals(empty)){
			orderStr=" order by "+orderStr;
		}
		else if(orderStr.equals(empty)){
			orderStr = " order by decode(contract.ABS_PROJECT,'ABS',1,'ABS ON',2,'ABS DEL',3,4),task.create_time desc ";
		}
		return orderStr;
	}
}
