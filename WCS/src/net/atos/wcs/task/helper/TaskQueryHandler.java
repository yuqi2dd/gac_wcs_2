package net.atos.wcs.task.helper;

import java.util.Arrays;
import java.util.List;
import java.util.Map;







import org.apache.ecs.xhtml.s;

import net.atos.wcs.entity.task.TaskCategory;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.Position;
import workbench.utils.DateUtils;

public class TaskQueryHandler {
	private static String CS_INFOREPAIR_CAT = "INF_REPAIR_OUT";
	private static String INFOREPAIR_CAT = "INF_REPAIR";
	
	public static List<?> getTaskStat(String positionId, String userId){
		//如果岗位为外包专员或者诉讼专员，则添加专员岗位区域逾期天数限制
				boolean iscsuser=ISCSuser(positionId);
				
				String csusertable=", cm_case_sum ccs ,ct_region cr,th_case_type tct,th_task_category ttc ";
				SQL sql =SQL.begin().end();
				if(iscsuser){
					sql = SQL.begin().sql("select  cat.task_category_id,cat.task_category_name_cn,cat.task_category_name_en,taskcount,newtask,handled, type ")
							.sql(" from th_task_category cat,")
							.sql("(select rt.task_category_id,count(1) taskcount ,sum(case status when '0300' then 1 when '0420' then 1 else 0 end) newtask,sum(case status when '0410' then 1 else 0 end) handled,'USER' type from th_ru_task rt LEFT JOIN BD_CASE_ENTRUSTMENT ce ON rt.TASK_ID = CE.TASK_ID where rt.position_id=?",positionId)
							.sql(" AND ((RT.USER_ID=? AND RT.IS_ENTRUSTMENT='N') OR (CE.NEWUSER_ID = ? AND CE.VALID='Y')) and rt.closed_time is null group by rt.task_category_id", userId,userId)
							.sql(" union ")
							.sql(" select trt.task_category_id,count(trt.task_id) taskcount ,sum(case trt.status when '0300' then 1 when '0420' then 1 else 0 end) newtask,sum(case trt.status when '0410' then 1 else 0 end) handled,'GROUP' type from th_ru_task trt ")
							.sql(csusertable)//如果不需要专员岗位区域逾期天数限制，注释该行即可
							//.sql("where trt.position_id=? and trt.user_id is null and trt.closed_time is null " , positionId)
							.sql("where trt.user_id is null and trt.closed_time is null and cr.REGION_CODE = ccs.REGION_CDE and ccs.case_id=trt.case_id ")
							.sql("and trt.task_category_id not in ('OUTSOC_THR','OUTSOC_TWO','OUTSOC_ONE','OUTSOC_FOR','OUTSOC_FIV','OUT_LAWYER') ")
							//.sql(csuserLimit,positionId,userId)//如果不需要专员岗位区域逾期天数限制，注释该行即可	
						    .sql( " and trt.position_id=? ",positionId)
							.sql(getRegionCdt(false,true,"ccs", "trt", "cca","tct", "ttc"),userId, positionId)
							.sql(" group by trt.task_category_id ) task where cat.task_category_id=task.task_category_id ")
							.sql(" order by decode(task.task_category_id,'PRE_OUTSOC',1,'PRE_LITIGA',2,3)")//添加任务队列排序，任务处理默认先进入待外包队列、待诉讼队列
							.end();
				}
				else{
					sql = SQL.begin().sql("select  cat.task_category_id,cat.task_category_name_cn,cat.task_category_name_en,taskcount,newtask,handled, type ")
							.sql(" from th_task_category cat,")
							.sql("(select task_category_id,count(1) taskcount ,sum(case status when '0300' then 1 when '0420' then 1 else 0 end) newtask,sum(case status when '0410' then 1 else 0 end) handled,'USER' type from th_ru_task rt LEFT JOIN BD_CASE_ENTRUSTMENT ce ON rt.TASK_ID = CE.TASK_ID where rt.position_id=?",positionId)
							.sql(" AND ((RT.USER_ID=? AND RT.IS_ENTRUSTMENT='N') OR (CE.NEWUSER_ID = ? AND CE.VALID='Y')) and rt.closed_time is null group by rt.task_category_id", userId,userId)
							.sql(" union ")
							.sql(" select trt.task_category_id,count(trt.task_id) taskcount ,sum(case trt.status when '0300' then 1 when '0420' then 1 else 0 end) newtask,sum(case trt.status when '0410' then 1 else 0 end) handled,'GROUP' type from th_ru_task trt ")
							.sql("where trt.position_id=? and trt.user_id is null and trt.closed_time is null " , positionId)
							.sql(" group by task_category_id ) task where cat.task_category_id=task.task_category_id").end();
				}
				
				List result = JdbcTemplateEx.getInstance().find(sql);
				return result;
	}
	
	public static SQL getUserTaskSQL(String positionId, String userId,	String taskCategoryId, String conditionStr1,String orderStr,int searchType) {
		if(orderStr == null || orderStr.equals(""))
			orderStr = " order by task.create_time desc ";
		else
			orderStr = " order by " + orderStr;
	
		//内部诉讼队列，外包律所队列的案件处理列表中，增加显示“诉讼阶段”字段，增加“诉讼阶段”筛选项
		String lawStepAnd =" left join PM_LITIGA_DETAIL litiga on cc.case_id = litiga.case_id ";
		String lawStepSelect = " , law_step as lawStep";
		String currentDt = DateUtils.getBusinessDate("yyyy-MM-dd HH:mm:ss", "0001");
		
		//添加外包标识字段
	//	String outsource= " left join pm_outsource_case poc on cc.case_id = poc.case_id ";
	//	String outsourceSelect = " ,  poc.status as outsourceFlag";
		String outsourceSelect = " , ( select case when sum(case when poc.status ='A' then 1 else 0 end )>0 then 'A' else 'N' end   from pm_outsource_case poc where  cc.case_id = poc.case_id ) as outsourceFlag";
		String parallelFlag = ", (case when exists(select case_id,count(case_id) from TH_RU_task  where case_id = task.case_Id and closed_time is null " + 
				"group by case_id having count(case_id) >1) then 'Y' else 'N' end) as parallelFlag";
		String ptpTime = ",(trunc(collection.commit_date,'DD') - trunc(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS'),'DD')) as ptpTime";
		
		SQL sqlUserStr = SQL.begin().sql("SELECT  task.TASK_ID as taskId,task.TASK_CATEGORY_ID as taskCategoryId, cc.CASE_ID as caseId, '0000' as statusID" +
				",cc.risk_level as riskLevel, cc.score_card as scoreCard,cc.m2_risk_level as m2RiskLevel, cc.m2_score_card as m2ScoreCard,cc.JL_FLAG as jlFlag "+
				",bp.BUSINESS_PARTNER_NME as bpName,cc.OCCUPATION_DSC as occupation,cc.OVERDUE_DD as totalODDays,cc.TOTAL_OD_AMT as totalODAmt,cc.DEALER_NME as dealerName" +
				",cc.FINANCIAL_PRODUCT_NME as product,cc.ASSET_MODEL_DSC as carStyle,contract.EXTERNAL_CONTRACT_NBR as contractNbr,task.appoint_Date as appointTime,cc.STATE_NME as provinceNme,cc.CITY_NME as cityNme" +
				",cc.LAST_COLLECTION_CODE as lstActionName,task.user_id as userId,'XXX' as taskType,"+
				"cc.LAST_COLLECTION_TIME as lstActionTime,cc.FINANCED_AMT as financialAmt,cc.RESIDE_DUE_PRINCIPAL_AMT as NonreceivablePrin,cc.CASH_DEPOSIT_PCT as DownpaymentPro,task.create_time as createTime,task.TASK_CATEGORY_ID as QueueNme"+
				",cc.PTP_RESULT as KPTPFlag,' ' as ParallelStatus,decode(cc.WRITE_OFF_FLAG,'Y','已核销','W','待核销','B','正在申请核销', '未核销') as WriteoffStatus,decode(cc.REPOSS_STATUS,'Y','已收车','P','已放车','N','未收车', '未收车') as repossStatus,cc.CONTRACT_ID as contractId")
				.sql(",case when to_char(task.appoint_Date,'yyyyMMdd') = to_char(cutover.curr_date,'yyyyMMdd') then 'Y'  else 'N'  end as isOverAppointDate")
				.sql(",cr.REGION_NAME as regionName,contract.ABS_PROJECT as absFlag,decode(cc.REPAIR_STATUS,'A','一次修复成功','B','一次修复失败','C','二次修复成功','D','二次修复失败','E','外包修复', '')   as repairStatus ")
				.sql(lawStepSelect)  //内部诉讼队列，外包律所队列  增加显示“诉讼阶段”字段
				.sql(outsourceSelect)  //“外包标识”
				.sql(parallelFlag)
				.sql(ptpTime)
				.sql(" from TH_RU_TASK task ")
				.sql(" left join BD_CUST_COLLECTION collection on collection.case_id=task.CASE_ID and collection.PTP_FLAG='Y' and collection.collection_result='P' ")
				.sql(", CM_CASE_SUM cc " )
				.sql(lawStepAnd)     //内部诉讼队列，外包律所队列  增加显示“诉讼阶段”字段
			//	.sql(outsource)      //“外包标识”
				.sql(" ,CONTRACT contract,BP_MAIN bp left join SM_CUTOVER cutover on cutover.CASE_TYPE_ID = '0001'")
				.sql(",CT_REGION cr")
				.sql(" where task.user_id='"+userId+"'")
				.sql(" and task.position_id='"+positionId+"'")
				.sql(" and task.task_category_id='"+taskCategoryId+"'")
				.sql(" and task.case_id=cc.case_id")
				.sql(" and cc.CONTRACT_ID=contract.CONTRACT_ID")
				.sql(" and cc.BUSINESS_PARTNER_ID=bp.BUSINESS_PARTNER_ID")
				.sql(" and task.closed_time is null")
				.sql(" and (task.IS_ENTRUSTMENT is null or task.IS_ENTRUSTMENT='N')")
				.sql(" and cr.REGION_CODE = cc.REGION_CDE")
				.sql(conditionStr1)
				.sql(" "+orderStr)
					.end();
		if( searchType==1){
			sqlUserStr = SQL.begin().sql("SELECT rownum,temp.* from (").sql(sqlUserStr).sql(") temp").end();
		}
		else{
			sqlUserStr = SQL.begin().sql("SELECT rownum,temp.taskId from (").sql(sqlUserStr).sql(") temp").end();
		}
		return sqlUserStr;
	}
	
	/**
	 * add by 20151028
	 * @param positionId
	 * @param userId
	 * @param taskCategoryId
	 * @param conditionStr1
	 * @param orderStr
	 * @param searchType
	 * @return
	 */
	public static SQL getFiledUserTaskSQL(String positionId, String userId,	String taskCategoryId, String conditionStr1,String orderStr,int searchType) {
		//Date currentDt= DateUtils.getBusinessDate("0001");
		String currentDt = DateUtils.getBusinessDate("yyyy-MM-dd HH:mm:ss", "0001");
		if(orderStr == null || orderStr.equals(""))
			orderStr = " order by task.create_time asc ";
		else
			orderStr = " order by " + orderStr;
	
		//内部诉讼队列，外包律所队列的案件处理列表中，增加显示“诉讼阶段”字段，增加“诉讼阶段”筛选项
		String lawStepAnd =" left join PM_LITIGA_DETAIL litiga on cc.case_id = litiga.case_id ";
		String lawStepSelect = " , law_step as lawStep";
		
		//添加外包标识字段
		//String outsource= " left join pm_outsource_case poc on cc.case_id = poc.case_id ";
		//String outsourceSelect = " ,  poc.status as outsourceFlag";
		String outsourceSelect = " , ( select case when sum(case when poc.status ='A' then 1 else 0 end )>0 then 'A' else 'N' end   from pm_outsource_case poc where  cc.case_id = poc.case_id ) as outsourceFlag";
		String parallelFlag = ", (case when exists(select case_id,count(case_id) from TH_RU_task  where case_id = task.case_Id and closed_time is null " + 
    							"group by case_id having count(case_id) >1) then 'Y' else 'N' end) as parallelFlag";
		String ptpTime = ",(trunc(collection.commit_date,'DD') - trunc(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS'),'DD')) as ptpTime";
		SQL sqlUserStr = SQL.begin().sql("SELECT  task.TASK_ID as taskId,task.TASK_CATEGORY_ID as taskCategoryId, cc.CASE_ID as caseId, '0000' as statusID" +
				",cc.risk_level as riskLevel, cc.score_card as scoreCard,cc.m2_risk_level as m2RiskLevel, cc.m2_score_card as m2ScoreCard,cc.JL_FLAG as jlFlag "+
				",bp.BUSINESS_PARTNER_NME as bpName,cc.OCCUPATION_DSC as occupation,cc.OVERDUE_DD as totalODDays,cc.TOTAL_OD_AMT as totalODAmt,cc.DEALER_NME as dealerName" +
				",cc.FINANCIAL_PRODUCT_NME as product,cc.ASSET_MODEL_DSC as carStyle,contract.EXTERNAL_CONTRACT_NBR as contractNbr,task.appoint_Date as appointTime,cc.STATE_NME as provinceNme,cc.CITY_NME as cityNme" +
				",cc.LAST_COLLECTION_CODE as lstActionName,task.user_id as userId,'XXX' as taskType,"+
				"cc.LAST_COLLECTION_TIME as lstActionTime,cc.FINANCED_AMT as financialAmt,cc.RESIDE_DUE_PRINCIPAL_AMT as NonreceivablePrin,cc.CASH_DEPOSIT_PCT as DownpaymentPro,task.create_time as createTime,task.TASK_CATEGORY_ID as QueueNme"+
				",cc.PTP_RESULT as KPTPFlag,' ' as ParallelStatus,decode(cc.WRITE_OFF_FLAG,'Y','已核销','W','待核销','B','正在申请核销', '未核销') as WriteoffStatus,decode(cc.REPOSS_STATUS,'Y','已收车','P','已放车','N','未收车', '未收车') as repossStatus,cc.CONTRACT_ID as contractId")
				.sql(",case when to_char(task.appoint_Date,'yyyyMMdd') = to_char(cutover.curr_date,'yyyyMMdd') then 'Y'  else 'N'  end as isOverAppointDate")
				.sql(",cr.REGION_NAME as regionName,contract.ABS_PROJECT as absFlag")
				.sql(lawStepSelect)  //内部诉讼队列，外包律所队列  增加显示“诉讼阶段”字段
				.sql(outsourceSelect)  //“外包标识”
				.sql(parallelFlag)
				.sql(ptpTime)
				//新增判断最近跟进天数
				.sql(" ,case when tempp.pnoc > 3 and tempf.fnoc > 10 then 'R' ")
				.sql(" WHEN tempp.pnoc > 3 AND tempf.fnoc < 10 THEN 'Y' ")
				.sql(" WHEN tempp.pnoc < 3 AND tempf.fnoc > 10 then 'R' ")
				.sql(" ELSE 'N' END AS COLOR ")
				.sql(" from TH_RU_TASK task " )
				.sql(" left join BD_CUST_COLLECTION collection on collection.case_id=task.CASE_ID and collection.PTP_FLAG='Y' and collection.collection_result='P' ")
				//新增判断最近跟进天数
				.sql(" left join (select trt.task_id, NVL(round(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS') - max(bcc.create_datetime),0),round(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS') - min(trt.create_time),0)) as fnoc from th_ru_task trt left join BD_CUST_COLLECTION bcc on TRT.TASK_ID = BCC.TASK_ID ")
				.sql(" and BCC.COLLECTION_CODE_NAME in ('FVCH-NA','FVCW-Y','FVGH-NA','FVGH-N','FVGW-NA','FVO-NA','FVO-N','FVBH-Y','FVBH-N','FVBW-NA','FVBW-N','FVGW-Y','FVGW-N','FVCH-Y','FVCW-NA','FVO-Y','FVBH-NA','FVBW-Y','FVCH-N','FVCW-N','FVGH-Y') ")
				.sql(" where trt.user_id=? and trt.position_id=? and trt.task_category_id=? GROUP by trt.task_id) tempf  ",userId,positionId,taskCategoryId)
				.sql(" on task.task_id = tempf.task_id  left join ")
				.sql(" (select trt.task_id,NVL(round(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS') - max(bcc.create_datetime),0),round(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS') - min(trt.create_time),0)) as pnoc from th_ru_task trt left join BD_CUST_COLLECTION bcc on TRT.TASK_ID = BCC.TASK_ID ")
				.sql(" and BCC.COLLECTION_CODE_NAME in ('FVBC','FVCC','FVGC') ")
				.sql(" where trt.user_id=? and trt.position_id=? and trt.task_category_id=? GROUP by trt.task_id) tempp on task.task_id = tempp.task_id ",userId,positionId,taskCategoryId)
				.sql(" , CM_CASE_SUM cc  ")
				.sql(lawStepAnd)     //内部诉讼队列，外包律所队列  增加显示“诉讼阶段”字段
			//	.sql(outsource)      //“外包标识”
				.sql(" ,CONTRACT contract,BP_MAIN bp left join SM_CUTOVER cutover on cutover.CASE_TYPE_ID = '0001'")
				.sql(",CT_REGION cr")
				.sql(" where task.user_id='"+userId+"'")
				.sql(" and task.position_id='"+positionId+"'")
				.sql(" and task.task_category_id='"+taskCategoryId+"'")
				.sql(" and task.case_id=cc.case_id")
				.sql(" and cc.CONTRACT_ID=contract.CONTRACT_ID")
				.sql(" and cc.BUSINESS_PARTNER_ID=bp.BUSINESS_PARTNER_ID")
				.sql(" and task.closed_time is null")
				.sql(" and (task.IS_ENTRUSTMENT is null or task.IS_ENTRUSTMENT='N')")
				.sql(" and cr.REGION_CODE = cc.REGION_CDE")
				.sql(conditionStr1)
				.sql(" "+orderStr)
					.end();
		if( searchType==1){
			sqlUserStr = SQL.begin().sql("SELECT rownum,temp.* from (").sql(sqlUserStr).sql(") temp").end();
		}
		else{
			sqlUserStr = SQL.begin().sql("SELECT rownum,temp.taskId from (").sql(sqlUserStr).sql(") temp").end();
		}
		return sqlUserStr;
	}
	
	public static SQL getGroupTaskSQL(String positionId, String taskCategoryId,String conditionStr1,String orderStr,int searchType) {
		/*SQL sqlUserStr = SQL.begin().sql("SELECT  task.TASK_ID as taskId,task.TASK_CATEGORY_ID as taskCategoryId, cc.CASE_ID as caseId, '0000' as statusID" +
				",bp.BUSINESS_PARTNER_NME as bpName,cc.OD_1_DUE_DAYS as totalODDays,cc.TOTAL_OD_AMT as totalODAmt" +
				",contract.FINANCIAL_PRODUCT_NME as product,contract.EXTERNAL_CONTRACT_NBR as contractNbr,cc.LST_ACTION_STATUS_CODE as lstActionStatus" +
				",contract.CITY_NME as cityNme,task.ASSIGNEE as userId,'XXX' as taskType,"+
				"cc.PAYMENT_STATUS as paymentStatus,cc.BALLOON_RES_CODE as balloonResCode,cc.ET_STATUS as etStatus,cc.LASTDAY_PAID_AMT as lastdayPaidAmt,cc.PTP_BROKEN as ptpBroken"+
				",cc.ACT_TO_WORK_DATE as appointDate,cc.ACT_APPOINT_TIME as appointTime,cc.LST_ACTION_TIME as lstActionTime,cc.LST_ACTION_NAME as lstActionName,contract.AUTO_BALLOON_IND as autoBalloonInd ")						
				.sql(" from TH_RU_TASK task, CM_CASE_SUM cc,CONTRACT contract,BP_MAIN bp")
				.sql(" where task.assignee=?",userId)
				.sql(" and task.task_category_id=?",taskCategoryId)
				.sql(" and task.case_id=cc.case_id")
				.sql(" and cc.CONTRACT_ID=contract.CONTRACT_ID")
				.sql(" and cc.BUSINESS_PARTNER_ID=bp.BUSINESS_PARTNER_ID")
				.sql(" and task.closed_time is null")
					.end();*/
		if(orderStr == null || orderStr.equals(""))
			orderStr = " order by task.create_time asc ";
		else
			orderStr = " order by " + orderStr;
		
		//内部诉讼队列，外包律所队列的案件处理列表中，增加显示“诉讼阶段”字段，增加“诉讼阶段”筛选项
				String lawStepAnd =" left join PM_LITIGA_DETAIL litiga on cc.case_id = litiga.case_id ";
				String lawStepSelect = " , law_step as lawStep";
				
		//添加外包标识字段
//		String outsource= " left join pm_outsource_case poc on cc.case_id = poc.case_id ";
//		String outsourceSelect = " ,  poc.status as outsourceFlag";
		String outsourceSelect = " , ( select case when sum(case when poc.status ='A' then 1 else 0 end )>0 then 'A' else 'N' end   from pm_outsource_case poc where  cc.case_id = poc.case_id ) as outsourceFlag";
		String parallelFlag = ", (case when exists(select case_id,count(case_id) from TH_RU_task  where case_id = task.case_Id " + 
				"group by case_id having count(case_id) >1) then 'Y' else 'N' end) as parallelFlag";
		
		
		SQL sqlGroupStr=SQL.begin().sql("SELECT  task.TASK_ID as taskId,task.TASK_CATEGORY_ID as taskCategoryId, cc.CASE_ID as caseId, '0000' as statusID" +
				",cc.risk_level as riskLevel, cc.score_card as scoreCard,cc.m2_risk_level as m2RiskLevel, cc.m2_score_card as m2ScoreCard,cc.JL_FLAG as jlFlag "+
				",bp.BUSINESS_PARTNER_NME as bpName,cc.OCCUPATION_DSC as occupation,cc.OVERDUE_DD as totalODDays,cc.TOTAL_OD_AMT as totalODAmt,cc.DEALER_NME as dealerName" +
				",cc.FINANCIAL_PRODUCT_NME as product,cc.ASSET_MODEL_DSC as carStyle,contract.EXTERNAL_CONTRACT_NBR as contractNbr,task.appoint_Date as appointTime,cr.REGION_NAME as regionName,cc.STATE_NME as provinceNme,cc.CITY_NME as cityNme" +
				",cc.LAST_COLLECTION_CODE as lstActionName,task.user_id as userId,'XXX' as taskType,"+
				"cc.LAST_COLLECTION_TIME as lstActionTime,cc.FINANCED_AMT as financialAmt,cc.RESIDE_DUE_PRINCIPAL_AMT as NonreceivablePrin,cc.CASH_DEPOSIT_PCT as DownpaymentPro,task.create_time as createTime,task.TASK_CATEGORY_ID as QueueNme"+
				",cc.PTP_RESULT as KPTPFlag,' ' as ParallelStatus,decode(cc.WRITE_OFF_FLAG,'Y','已核销','W','待核销','B','正在申请核销', '未核销') as WriteoffStatus,decode(cc.REPOSS_STATUS,'Y','已收车','P','已放车','N','未收车', '未收车') as repossStatus,cc.CONTRACT_ID as contractId")
				.sql(",case when to_char(task.appoint_Date,'yyyyMMdd') <= to_char(cutover.curr_date,'yyyyMMdd') then 'Y'  else 'N'  end as isOverAppointDate ,contract.ABS_PROJECT as absFlag,decode(cc.REPAIR_STATUS,'A','一次修复成功','B','一次修复失败','C','二次修复成功','D','二次修复失败','E','外包修复', '')   as repairStatus  ")
				.sql(lawStepSelect) //内部诉讼队列，外包律所队列  增加显示“诉讼阶段”字段
				.sql(outsourceSelect)  //外包标识
				.sql(parallelFlag) 
				.sql(" from TH_RU_TASK task,CT_REGION cr, CM_CASE_SUM cc  ")
				.sql(lawStepAnd)  //内部诉讼队列，外包律所队列  增加显示“诉讼阶段”字段
			//	.sql(outsource)  //外包标识
				.sql(", CONTRACT contract,BP_MAIN bp left join SM_CUTOVER cutover on cutover.CASE_TYPE_ID = '0001'")
				.sql(" where task.user_id is null ")
				.sql(" and task.position_id='"+positionId+"'")
				.sql(" and task.task_category_id='"+taskCategoryId+"'")
				.sql(" and task.case_id=cc.case_id")
				.sql(" and cc.CONTRACT_ID=contract.CONTRACT_ID")
				.sql(" and cc.BUSINESS_PARTNER_ID=bp.BUSINESS_PARTNER_ID")
				.sql(" and task.closed_time is null")
				.sql(" and (task.IS_ENTRUSTMENT is null or task.IS_ENTRUSTMENT='N')")
				.sql(" and cr.REGION_CODE = cc.REGION_CDE ")
				.sql(conditionStr1)
				.sql(" "+orderStr)
					.end();
		if( searchType==1){
			sqlGroupStr = SQL.begin().sql("SELECT rownum,temp.* from (").sql(sqlGroupStr).sql(") temp").end();
		}
		else{
			sqlGroupStr = SQL.begin().sql("SELECT rownum,temp.taskId from (").sql(sqlGroupStr).sql(") temp").end();
		}
		return sqlGroupStr;
	}
	
	/*public static SQL getGroupTaskSQL(String positionId, String userId,	String taskCategoryId, String orderStr) {
		if(orderStr == null || orderStr.equals(""))
			orderStr = " order by task.create_time desc ";
		else
			orderStr = " order by " + orderStr;
		
		String regionStr = null;
		//待外包队列增加业务员区域的判断
		if(taskCategoryId.equals("PRE_OUTSOC"))
			regionStr = " inner join CT_CSUSER_AREA userarea on cc.REGION_CDE = userarea.AREA_CODE  and task.position_id = userarea.position_id and userarea.USER_ID = '" + userId +"'";
		else	
			regionStr = "";
			
		SQL sqlGroupStr = SQL.begin().sql("SELECT  task.TASK_ID as taskId,task.TASK_CATEGORY_ID as taskCategoryId, cc.CASE_ID as caseId, '0000' as statusID" +
				",bp.BUSINESS_PARTNER_NME as bpName,cc.OCCUPATION_DSC as occupation,cc.OVERDUE_DD as totalODDays,cc.TOTAL_OD_AMT as totalODAmt,cc.DEALER_NME as dealerName" +
				",cc.FINANCIAL_PRODUCT_NME as product,cc.ASSET_MODEL_DSC as carStyle,contract.EXTERNAL_CONTRACT_NBR as contractNbr,task.appoint_Date as appointTime,cc.STATE_NME as provinceNme,cc.CITY_NME as cityNme" +
				",cc.LAST_COLLECTION_CODE as lstActionName,task.user_id as userId,'XXX' as taskType,"+
				"cc.LAST_COLLECTION_TIME as lstActionTime,cc.FINANCED_AMT as financialAmt,cc.RESIDE_DUE_PRINCIPAL_AMT as NonreceivablePrin,cc.CASH_DEPOSIT_PCT as DownpaymentPro,task.TASK_CATEGORY_ID as QueueNme"+
				",cc.PTP_RESULT as KPTPFlag,' ' as ParallelStatus,decode(cc.WRITE_OFF_FLAG,'Y','已核销','W','待核销','B','正在申请核销', '未核销') as WriteoffStatus,cc.CONTRACT_ID as contractId")
				.sql(",case when to_char(task.appoint_Date,'yyyyMMdd') >= to_char(cutover.curr_date,'yyyyMMdd') then 'Y'  else 'N'  end as isOverAppointDate")
				.sql(" from TH_RU_TASK task inner join CM_CASE_SUM cc on task.case_id=cc.case_id")
				.sql(regionStr)
				.sql(",CONTRACT contract,BP_MAIN bp left join SM_CUTOVER cutover on cutover.CASE_TYPE_ID = '0001'")
				.sql(" where task.user_id is null")
				.sql(" and task.position_id=?", positionId)
				.sql(" and task.task_category_id=?",taskCategoryId)
				.sql(" and cc.CONTRACT_ID=contract.CONTRACT_ID")
				.sql(" and cc.BUSINESS_PARTNER_ID=bp.BUSINESS_PARTNER_ID")
				.sql(" and task.closed_time is null")
				.sql(" and (task.IS_ENTRUSTMENT is null or task.IS_ENTRUSTMENT='N')")
				.sql(" "+orderStr)
				.end();
		return sqlGroupStr;
	}*/
	
	public static SQL getGroupTaskSQL(String positionId, String userId, String taskCategoryId,String conditionStr1,String orderStr,int searchType) {
		if(orderStr == null || orderStr.equals(""))
			orderStr = " order by task.create_time asc ";
		else
			orderStr = " order by " + orderStr;
		
/*		String regionStr = null;
		//待外包队列增加业务员区域的判断
		if(taskCategoryId.equals("PRE_OUTSOC"))
			regionStr = " inner join CT_CSUSER_AREA userarea on cc.REGION_CDE = userarea.AREA_CODE  and task.position_id = userarea.position_id and userarea.USER_ID = '" + userId +"'";
		else	
			regionStr = "";*/
		
		//内部诉讼队列，外包律所队列的案件处理列表中，增加显示“诉讼阶段”字段，增加“诉讼阶段”筛选项
		String lawStepAnd =" left join PM_LITIGA_DETAIL litiga on cc.case_id = litiga.case_id ";
		String lawStepSelect = " , law_step as lawStep";
		
		//添加外包标识字段
//		String outsource= " left join pm_outsource_case poc on cc.case_id = poc.case_id ";
//		String outsourceSelect = " ,  poc.status as outsourceFlag";
		String outsourceSelect = " , ( select case when sum(case when poc.status ='A' then 1 else 0 end )>0 then 'A' else 'N' end   from pm_outsource_case poc where  cc.case_id = poc.case_id ) as outsourceFlag";
		String parallelFlag = ", (case when exists(select case_id,count(case_id) from TH_RU_task  where case_id = task.case_Id " + 
				"group by case_id having count(case_id) >1) then 'Y' else 'N' end) as parallelFlag";

		
		SQL sqlGroupStr=SQL.begin().sql("SELECT  task.TASK_ID as taskId,task.TASK_CATEGORY_ID as taskCategoryId, cc.CASE_ID as caseId, '0000' as statusID" +
				",cc.risk_level as riskLevel, cc.score_card as scoreCard,cc.m2_risk_level as m2RiskLevel, cc.m2_score_card as m2ScoreCard,cc.JL_FLAG as jlFlag "+
				",bp.BUSINESS_PARTNER_NME as bpName,cc.OCCUPATION_DSC as occupation,cc.OVERDUE_DD as totalODDays,cc.TOTAL_OD_AMT as totalODAmt,cc.DEALER_NME as dealerName" +
				",cc.FINANCIAL_PRODUCT_NME as product,cc.ASSET_MODEL_DSC as carStyle,contract.EXTERNAL_CONTRACT_NBR as contractNbr,task.appoint_Date as appointTime,cc.STATE_NME as provinceNme,cc.CITY_NME as cityNme" +
				",cc.LAST_COLLECTION_CODE as lstActionName,task.user_id as userId,'XXX' as taskType,"+
				"cc.LAST_COLLECTION_TIME as lstActionTime,cc.FINANCED_AMT as financialAmt,cc.RESIDE_DUE_PRINCIPAL_AMT as NonreceivablePrin,cc.CASH_DEPOSIT_PCT as DownpaymentPro,task.create_time as createTime,task.TASK_CATEGORY_ID as QueueNme"+
				",cc.PTP_RESULT as KPTPFlag,' ' as ParallelStatus,decode(cc.WRITE_OFF_FLAG,'Y','已核销','W','待核销','B','正在申请核销', '未核销') as WriteoffStatus,decode(cc.REPOSS_STATUS,'Y','已收车','P','已放车','N','未收车', '未收车') as repossStatus,cc.CONTRACT_ID as contractId")
				.sql(",case when to_char(task.appoint_Date,'yyyyMMdd') = to_char(cutover.curr_date,'yyyyMMdd') then 'Y'  else 'N'  end as isOverAppointDate")
				.sql(",cr.REGION_NAME as regionName,contract.ABS_PROJECT as absFlag,decode(cc.REPAIR_STATUS,'A','一次修复成功','B','一次修复失败','C','二次修复成功','D','二次修复失败','E','外包修复', '')   as repairStatus  ")
				.sql(lawStepSelect)  //内部诉讼队列，外包律所队列  增加显示“诉讼阶段”字段
				.sql(outsourceSelect)     //"外包标识"
				.sql(parallelFlag)
				.sql(" from TH_RU_TASK task inner join CM_CASE_SUM cc on task.case_id=cc.case_id")
				.sql(lawStepAnd)     //内部诉讼队列，外包律所队列  增加显示“诉讼阶段”字段
				//.sql(outsource)     //"外包标识"
				.sql(",CONTRACT contract,BP_MAIN bp left join SM_CUTOVER cutover on cutover.CASE_TYPE_ID = '0001'")
				.sql(",CT_REGION cr, TH_CASE_TYPE tct, th_task_category ttc")
				.sql(" where task.user_id is null")
	//			.sql(" and task.position_id='"+positionId+"'")
				.sql(" and task.task_category_id='"+taskCategoryId+"'")
				.sql(" and cc.CONTRACT_ID=contract.CONTRACT_ID")
				.sql(" and cc.BUSINESS_PARTNER_ID=bp.BUSINESS_PARTNER_ID")
				.sql(" and task.closed_time is null")
				.sql(" and (task.IS_ENTRUSTMENT is null or task.IS_ENTRUSTMENT='N')")
				.sql(" and cr.REGION_CODE = cc.REGION_CDE")		
				.sql(getRegionCdt(false,true,"cc", "task", "cca","tct", "ttc"),userId, positionId)
				.sql(conditionStr1)
				.sql(" "+orderStr)
				.end();
		if( searchType==1){
			sqlGroupStr = SQL.begin().sql("SELECT rownum,temp.* from (").sql(sqlGroupStr).sql(") temp").end();
		}
		else{
			sqlGroupStr = SQL.begin().sql("SELECT rownum,temp.taskId from (").sql(sqlGroupStr).sql(") temp").end();
		}
		return sqlGroupStr;
	}
	
	/**
	 * 加入专员区域映射的约束
	 * @param isHQL
	 * @param casesumAlias
	 * @param taskAlias
	 * @return
	 */
	public static String getRegionCdt(boolean isHQL,boolean isTaskProcessQuery,String casesumAlias, String taskAlias, String csUserAreaAlias, String caseTypeAlias, String taskCategoryAlias){
		StringBuffer regionCdt = new StringBuffer();
		regionCdt.append(" and (");
		if(!isHQL){
			if(!isTaskProcessQuery){//不是任务处理菜单栏中的查询或者专员外包案件处理，首先需要判断folliw_up_ps，来确定当前任务的更进人
				regionCdt.append(" taskAlias.follow_up_ps=? or (taskAlias.follow_up_ps is null and casesumAlias.region_cde = csUserAreaAlias.area_code and csUserAreaAlias.user_id=? ");
				regionCdt.append(" and csUserAreaAlias.position_id=? ");
				regionCdt.append(" and casesumAlias.OVERDUE_DD>=csUserAreaAlias.od_days_start and casesumAlias.OVERDUE_DD<=csUserAreaAlias.od_days_end ");
				regionCdt.append(" and caseTypeAlias.case_type_id=taskCategoryAlias.case_type_id and taskCategoryAlias.case_type_id=(case when csUserAreaAlias.task_category = '"+CS_INFOREPAIR_CAT+"' then '"+INFOREPAIR_CAT+"' else csUserAreaAlias.task_category end) and taskCategoryAlias.task_category_id=taskAlias.task_category_id ");
				regionCdt.append(" and (csUserAreaAlias.OUTSOURCE_LITIGA_FLAG ='A' OR csUserAreaAlias.OUTSOURCE_LITIGA_FLAG = casesumAlias.OUTSOURCE_LITIGA_FLAG) ");
				regionCdt.append(" )");
			}
			else{//如果是任务处理菜单栏中的任务查询或者专员外包案件处理
			  regionCdt.append(" taskAlias.follow_up_ps is null and casesumAlias.region_cde in (select csUserAreaAlias.area_code from ct_csuser_area csUserAreaAlias where  csUserAreaAlias.user_id=? ");
			  regionCdt.append(" and csUserAreaAlias.position_id=? ");
			  regionCdt.append(" and casesumAlias.OVERDUE_DD>=csUserAreaAlias.od_days_start and casesumAlias.OVERDUE_DD<=csUserAreaAlias.od_days_end ");
			  regionCdt.append(" and caseTypeAlias.case_type_id=taskCategoryAlias.case_type_id and taskCategoryAlias.case_type_id=(case when csUserAreaAlias.task_category = '"+CS_INFOREPAIR_CAT+"' then '"+INFOREPAIR_CAT+"' else csUserAreaAlias.task_category end) and taskCategoryAlias.task_category_id=taskAlias.task_category_id ");
			  regionCdt.append(" and (csUserAreaAlias.OUTSOURCE_LITIGA_FLAG ='A' OR csUserAreaAlias.OUTSOURCE_LITIGA_FLAG = casesumAlias.OUTSOURCE_LITIGA_FLAG) ");
			  regionCdt.append(" )");
			}
		}
		else{
			regionCdt.append(" taskAlias.followUpPs = ? or (taskAlias.followUpPs is null and casesumAlias.regionCde = csUserAreaAlias.id.areaCode and csUserAreaAlias.id.userId=?");
			regionCdt.append(" and csUserAreaAlias.id.positionId=? ");
			regionCdt.append(" and casesumAlias.overdueDD>=csUserAreaAlias.id.odDaysStart and casesumAlias.overdueDD<=csUserAreaAlias.id.odDaysEnd ");
			regionCdt.append(" and caseTypeAlias.caseTypeId=taskCategoryAlias.caseTypeId and caseTypeAlias.caseTypeId=csUserAreaAlias.id.taskCategory and taskCategoryAlias.taskCategoryId=taskAlias.taskCategoryId ");
			regionCdt.append(" and (csUserAreaAlias.id.outsourceLitigaFlag ='A' OR csUserAreaAlias.id.outsourceLitigaFlag = casesumAlias.outsourceLitigaFlag) ");
			regionCdt.append(" )");
		}
		
		regionCdt.append(" ) ");
		
		return regionCdt.toString().replaceAll("casesumAlias", casesumAlias).replaceAll("taskAlias", taskAlias).replaceAll("csUserAreaAlias", csUserAreaAlias).replaceAll("caseTypeAlias", caseTypeAlias).replaceAll("taskCategoryAlias", taskCategoryAlias);
	}
	
	/**判断是否为外包专员或者诉讼专员岗位或者车辆处置专员
	 * 
	 */
	public static boolean ISCSuser(String positionId){
		SQL csusersql = SQL.begin().sql("select count(1)  from  sm_system_param  ssp,sm_role_position srp where ssp.param_name in  ('CS_OUTSOURCE_ROLE','CS_LITIGA_ROLE','REPOSS_ROLE','CS_INFOREPAIR_ROLE','CS_OUTINFO_ROLE','SME_OUTSOURCE_ROLE','SME_LITIGA_ROLE','SME_REPOSS_ROLE','SME_INFOREPAIR_ROLE','SME_OUTINFO_ROLE')  and ssp.PARAM_VALUE = srp.role_id   and srp.position_id = ?",positionId).end();
		Map csuser = JdbcTemplateEx.getInstance().findFirst(csusersql);
		int count=Integer.valueOf(csuser.get("count(1)").toString());
		boolean iscsuser=count>0?true:false;
		return iscsuser;
	}
	
	/*
	 * 根据岗位判断是否展示并行标识
	 * positionId  岗位ID
	 * return      Y:展示，N：不展示
	 */
	public static String IsViewParallelFlag(String positionId){
		SQL csusersql = SQL.begin().sql("select ssp.PARAM_VALUE as paramValues  from  sm_system_param  ssp where ssp.param_name = 'PARALLEL_FLAG' ").end();
		Map csuser = JdbcTemplateEx.getInstance().findFirst(csusersql); 
		String iscsuser = "N";
		if(csuser!=null&&csuser.containsKey("paramValues")){
			String paramValues = csuser.get("paramValues").toString();
			if(paramValues.contains(positionId)){
				iscsuser="Y";
			}
		}
		return iscsuser;
	}
	
	/**判断是否为外包专员或者诉讼专员岗位
	 * 
	 */
	public static boolean ISOutCSuser(String positionId){
		SQL csusersql = SQL.begin().sql("select count(1)  from  sm_system_param  ssp,sm_role_position srp where ssp.param_name in  ('CS_OUTSOURCE_ROLE','CS_LITIGA_ROLE','SME_OUTSOURCE_ROLE','SME_LITIGA_ROLE')  and ssp.PARAM_VALUE = srp.role_id   and srp.position_id = ?",positionId).end();
		Map csuser = JdbcTemplateEx.getInstance().findFirst(csusersql);
		int count=Integer.valueOf(csuser.get("count(1)").toString());
		boolean iscsuser=count>0?true:false;
		return iscsuser;
	}
	/**判断是否为车辆处置专员岗位
	 * 
	 */
	public static boolean ISReposUser(String positionId){
		SQL csusersql = SQL.begin().sql("select count(1)  from  sm_system_param  ssp,sm_role_position srp where ssp.param_name in  ('REPOSS_ROLE','SME_REPOSS_ROLE')  and ssp.PARAM_VALUE = srp.role_id   and srp.position_id = ?",positionId).end();
		Map csuser = JdbcTemplateEx.getInstance().findFirst(csusersql);
		int count=Integer.valueOf(csuser.get("count(1)").toString());
		boolean iscsuser=count>0?true:false;
		return iscsuser;
	}
	
	/**
	 * 判断是否为外包催收经理或外包专员或者外包公司岗位及其子岗位
	 * 这2个岗位可以在任务处理列表不需要显示"外包标识"一列
	 */
	public static boolean ISOSuser(String positionId){
		SQL csusersql = SQL.begin()
				.sql("select count(1) nbr  from SM_POSITION smp WHERE (SMP.PARENT_POSITION_ID in ('GAC1020100','GAC1020900') " )
				.sql(" or smp.position_id in ('GAC1020100','GAC1020900')) " )
				.sql(" and smp.position_id = ?",positionId).end();
		Map csuser = JdbcTemplateEx.getInstance().findFirst(csusersql);
		int count=Integer.valueOf(csuser.get("nbr").toString());
		boolean iscsuser=count>0?true:false;
		return iscsuser;
	}
	
	public static boolean IsInfoRepairCaseType(String taskCategoryId){
		boolean isInfoRepair = false;
		SQL sql = SQL.begin().sql("select * from TH_TASK_CATEGORY where case_type_id = 'INF_REPAIR' and task_category_id = ?",taskCategoryId).end();
		List infRepairTypeList = JdbcTemplateEx.getInstance().find(sql);
		if(infRepairTypeList != null && infRepairTypeList.size() > 0){
			isInfoRepair = true;
		}
		return isInfoRepair;
	}
	
	public static boolean PositionIsBelongTaskCategory(String positionId, String currTtaskCategory,String tarCategory) {
		boolean isOutInfoRepair = false;
		if (!tarCategory.equals(currTtaskCategory)) {
			return false;
		}
		
		SQL sql = SQL.begin().sql("select position_id from th_task_category_position where task_category_id = ?",tarCategory).end();
		List outInfoList = JdbcTemplateEx.getInstance().find(sql);
		if (outInfoList != null && outInfoList.size() > 0) {
			for (Object object : outInfoList) {
				Map<?, ?> map = (Map<?, ?>) object;
				if (positionId.equals(map.get("position_id").toString())) {
					isOutInfoRepair = true;
					break;
				}
			}
		}
		return isOutInfoRepair;
	}
	
	/*
	 * 是否是外包信息修复公司
	 * */
	public static boolean isOutInfoRepairCompany(String positionId) {
		boolean isOutInfoRepair = false;
		
		SQL sql = SQL.begin().sql("select position_id as id,agent_name as value,agent_id from bd_agent_infomation where agent_type = 'OINF'").end();
		
		//SQL sql = SQL.begin().sql("select position_id from th_task_category_position where task_category_id = ?",tarCategory).end();
		List outInfoList = JdbcTemplateEx.getInstance().find(sql);
		if (outInfoList != null && outInfoList.size() > 0) {
			for (Object object : outInfoList) {
				Map<?, ?> map = (Map<?, ?>) object;
				if (positionId.equals(map.get("id").toString())) {
					isOutInfoRepair = true;
					break;
				}
			}
		}
		return isOutInfoRepair;
	}
	
	/*
	 * 判断是否展示诉讼标识
	 */
	public static boolean isDisplayLitigaFlag(String positionId){
		boolean isDispaly = false;
		SQL csusersql = SQL.begin().sql("select param_value  from  sm_system_param  ssp where ssp.param_name = 'FLAG_MAINTAIN'").end();
		Map csuser = JdbcTemplateEx.getInstance().findFirst(csusersql);
		String[] positionList=csuser.get("param_value").toString().split(",");
		for (String string : positionList) {
			if (positionId.equals(string)) {
				isDispaly = true;
				break;
			}
		}
		return isDispaly;
	}
	
}
