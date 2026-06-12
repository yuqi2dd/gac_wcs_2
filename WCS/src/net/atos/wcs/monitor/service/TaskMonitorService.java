package net.atos.wcs.monitor.service;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.Position;
import workbench.utils.DateUtils;

public class TaskMonitorService {
	
	private static TaskMonitorService inst = null;
	private static Object obj = new Object();
	
	public static TaskMonitorService getInstance(){
		if(inst == null){
			synchronized (obj) {
				if(inst == null)
					inst = new TaskMonitorService();
			}
		}
		return inst;
	}
	public SqlBuilder getCaseListSQL(){
		String currentDt = DateUtils.getBusinessDate("yyyy-MM-dd HH:mm:ss", "0001");
		String ptpTime = ",(trunc(collection.commit_date,'DD')-trunc(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS'),'DD')) as ptpTime";
		
		SqlBuilder sqlBuilder = SQL.begin().sql("SELECT task.user_id as userId,task.handler as handler,task.task_id as taskId,task.task_category_id as taskCategoryId,task.create_time as createTime,cc.CASE_ID as caseId,cc.risk_level as riskLevel, cc.score_card as scoreCard, " +
			"bp.BUSINESS_PARTNER_NME as bpName,cc.OCCUPATION_DSC as occupation,cc.OVERDUE_DD as totalODDays,cc.TOTAL_OD_AMT as totalODAmt,cc.DEALER_NME as dealerName" +
			",cc.FINANCIAL_PRODUCT_NME as product,cc.ASSET_MODEL_DSC as carStyle,contract.EXTERNAL_CONTRACT_NBR as contractNbr ,cc.STATE_NME as provinceNme,cc.CITY_NME as cityNme" +
			",cc.LAST_COLLECTION_CODE as lstActionName,task.position_id as positionId, "+
			"cc.LAST_COLLECTION_TIME as lstActionTime,cc.FINANCED_AMT as financialAmt,cc.RESIDE_DUE_PRINCIPAL_AMT as NonreceivablePrin,cc.CASH_DEPOSIT_PCT as DownpaymentPro,task.TASK_CATEGORY_ID as QueueNme"+
			",cc.PTP_RESULT as KPTPFlag,cc.WRITE_OFF_FLAG as WriteoffStatus,cc.CONTRACT_ID as contractId")	
			.sql("  , poc.status as outsourceFlag , cc.JL_FLAG as jlFlag ")
			.sql(" ,decode(cc.REPOSS_STATUS,'Y','已收车','P','已放车','N','未收车', '未收车') as repossStatus,contract.ABS_PROJECT as absFlag ")
			.sql(ptpTime)
			.sql(" from TH_RU_TASK task ")
			.sql(" left join BD_CUST_COLLECTION collection on collection.case_id=task.CASE_ID and collection.PTP_FLAG='Y' and collection.collection_result='P' ")
			.sql(", CM_CASE_SUM cc " )
			.sql(" left join pm_outsource_case poc on cc.case_id = poc.case_id ")
			.sql(",CONTRACT contract,BP_MAIN bp")
			.sql(" where task.case_id=cc.case_id")
			.sql(" and cc.CONTRACT_ID=contract.CONTRACT_ID")
			.sql(" and cc.BUSINESS_PARTNER_ID=bp.BUSINESS_PARTNER_ID")
			.sql(" and task.closed_time is null");
		return sqlBuilder;
	}
	private Object getValidValue(String name){
		SQL sql = SQL.begin().sql("select PARAM_VALUE value from  sm_system_param  ssp where isvalid = 'Y' and param_name = ?" ,name).end();
		
		Map m = JdbcTemplateEx.getInstance().findFirst(sql);
		
		return m==null?"":(m.get("value")==null?"":(String)m.get("value"));
		
	}
	public String getCFVAssistantPosition(){
		return (String) this.getValidValue("CVF_ASSISTANT_POS");
	}
	
	public List getCFVPositionsId(){
		SQL sql = SQL.begin().sql("select p.position_id from sm_position p  start with  p.position_id in (select position_id from sm_position where position_name like '%高级实地催收协调员' )connect by prior p.position_id = p.parent_position_id").end();
		return JdbcTemplateEx.getInstance().find(sql);
	}
	
	public List<Position> getCFVPositions(){
		List<Position> lp = new ArrayList<Position>();
		SQL sql = SQL.begin().sql("select p.POSITION_ID,p.PARENT_POSITION_ID,p.POSITION_NAME from sm_position p  start with  p.position_id in (select position_id from sm_position where position_name like '%高级实地催收协调员' )connect by prior p.position_id = p.parent_position_id").end();
		List list =JdbcTemplateEx.getInstance().find(sql);
		if(list!=null && list.size()>0){
			for (int i = 0; i < list.size(); i++) {
				Map map = (Map) list.get(i);
				String postionId = map.get("POSITION_ID")+"";
				//String PARENT_POSITION_ID = map.get("PARENT_POSITION_ID")+"";
				String POSITION_NAME = map.get("POSITION_NAME")+"";
				Position p = new Position();
				p.setPositionId(postionId);
				p.setPositionName(POSITION_NAME);
				lp.add(p);
			}
		}
		
		return lp;
	}
	
	public List getCFVUsers(){
		SQL sql = SQL.begin().sql(" select distinct u.user_id from sm_user u,sm_user_position p where ") 
							.sql("  p.position_id in ( select p.position_id from sm_position p  start with ")
							.sql(" p.position_id in (select position_id from sm_position where position_name like '%高级实地催收协调员' )")
							.sql(" connect by prior p.position_id = p.parent_position_id  ) and u.user_id =p.user_id ").end();
		return  JdbcTemplateEx.getInstance().find(sql);
	}
	
	public String getMonitorSqlStr(int monitorcode){
		String currentDt = DateUtils.getBusinessDate("yyyy-MM-dd HH:mm:ss", "0001");
		String currDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
		String nextDate = DateUtils.getNextBusinessDateStr("yyyy-MM-dd", "0001");
		String monitorSqlStr=null;
		
		switch(monitorcode){
		
		//cfvmonitor
		case 1:monitorSqlStr="select cfvname.user_id,cfvname.user_name_cn,categoryCount.categoryCount,CFVcontractnoCount.CFVcontractnoCount," +
				"CFVaddresscount.CFVaddresscount,PCcontractnocount.PCcontractnocount, otherContracstcount.otherContracstcount,ptpcount.ptpcount " +
				" ,tempf1.tenday,tempp1.threeday "+
				"from " +
				"(select su.user_id,su.user_name_cn from sm_user su,sm_user_position sup,sm_role_position srp,sm_system_param ssp " +
				"where ssp.param_name=? and ssp.PARAM_VALUE=srp.role_id and srp.position_id=sup.position_id and su.user_id=sup.user_id) cfvname " +
				"left join " +
				"(select user_id,count(case_id) categoryCount from (select tt.case_id,tt.user_id from th_ru_task tt " +
				"where tt.task_category_id in (select task_category_id from th_task_category where case_type_id='FIELD_COLL') " +
				"and tt.closed_time is null "+
				"group by case_id,user_id) group by user_id) categoryCount " +
				"on cfvname.user_id = categoryCount.user_id " +
				"left join " +
				"(select collection_user ,count(case_id) CFVcontractnoCount from " +
				"(select bcc.case_id,bcc.collection_user from " +
				" bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('FVBH-NA','FVBH-Y','FVBH-N','FVBW-NA','FVBW-Y','FVBW-N','FVCH-NA','FVCH-Y','FVCH-N','FVCW-NA'," +
				"'FVCW-Y','FVCW-N','FVGH-NA','FVGH-Y','FVGH-N','FVGW-NA','FVGW-Y','FVGW-N','FVO-NA','FVO-Y','FVO-N') " +
				" and bcc.create_datetime  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd') "+
				"group by bcc.case_id,bcc.collection_user)group by collection_user ) CFVcontractnoCount " +
				"on cfvname.user_id = CFVcontractnoCount.collection_user " +
				"left join " +
				"(select collection_user ,count(case_id) CFVaddresscount from " +
				"(select bcc.case_id,bcc.collection_user from " +
				"bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('FVBH-NA','FVBH-Y','FVBH-N','FVBW-NA','FVBW-Y','FVBW-N','FVCH-NA','FVCH-Y','FVCH-N','FVCW-NA'," +
				"'FVCW-Y','FVCW-N','FVGH-NA','FVGH-Y','FVGH-N','FVGW-NA','FVGW-Y','FVGW-N','FVO-NA','FVO-Y','FVO-N') " +
				" and bcc.create_datetime  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd') "+
				")group by collection_user )  CFVaddresscount " +
				"on cfvname.user_id = CFVaddresscount.collection_user " +
				"left join " +
				"(select collection_user ,count(case_id) PCcontractnocount from  (select bcc.case_id,bcc.collection_user from " +
				" bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('TNA','TC','IBC','HU','FVBC','FVCC','FVGC','FVRC','CDPP') " +
				" and bcc.create_datetime  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd') "+
				"group by bcc.case_id,bcc.collection_user)group by collection_user) PCcontractnocount " +
				"on cfvname.user_id = PCcontractnocount.collection_user " +
				"left join " +
				"(select collection_user ,count(case_id) otherContracstcount from " +
				"(select bcc.case_id,bcc.collection_user from " +
				" bd_cust_collection bcc " +
				"where  bcc.collection_code_name  not  in ('TNA','TC','IBC','HU','FVBC','FVCC','FVGC','FVRC','CDPP','FVBH-NA','FVBH-Y'," +
				"'FVBH-N','FVBW-NA','FVBW-Y','FVBW-N','FVCH-NA','FVCH-Y','FVCH-N','FVCW-NA'," +
				"'FVCW-Y','FVCW-N','FVGH-NA','FVGH-Y','FVGH-N','FVGW-NA','FVGW-Y','FVGW-N','FVO-NA','FVO-Y','FVO-N','PTP') " +
				" and bcc.create_datetime  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd') "+
				"group by bcc.case_id,bcc.collection_user )group by collection_user) otherContracstcount " +
				"on cfvname.user_id = otherContracstcount.collection_user " +
				"left join " +
				"(select collection_user ,count(case_id) ptpcount from  (select bcc.case_id,bcc.collection_user from " +
				"bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('PTP') " +
				" and bcc.create_datetime  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd') "+
				" )group by collection_user) ptpcount " +
				"on cfvname.user_id = ptpcount.collection_user " +
				//新增逻辑
				" left join "+
				" (select tempf.user_id,count(1) as tenday from ( "+
				" select trt.task_id,trt.user_id, NVL(round(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS') - max(bcc.create_datetime),0),round(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS') - min(trt.create_time),0)) as fnoc from th_ru_task trt left join BD_CUST_COLLECTION bcc on TRT.TASK_ID = BCC.TASK_ID "+
				" and BCC.COLLECTION_CODE_NAME in ('FVCH-NA','FVCW-Y','FVGH-NA','FVGH-N','FVGW-NA','FVO-NA','FVO-N','FVBH-Y','FVBH-N','FVBW-NA','FVBW-N','FVGW-Y','FVGW-N','FVCH-Y','FVCW-NA','FVO-Y','FVBH-NA','FVBW-Y','FVCH-N','FVCW-N','FVGH-Y') "+
				" where  trt.task_category_id='CFV_FIELD' and trt.CLOSED_TIME is null  GROUP by trt.task_id,trt.user_id)tempf where tempf.fnoc >=10 group by tempf.user_id) tempf1 "+
				"  on cfvname.user_id =  tempf1.user_id "+
				" left join "+
				" (select tempp.user_id,count(1) as threeday from  "+
				" (select trt.task_id,trt.user_id,NVL(round(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS') - max(bcc.create_datetime),0),round(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS') - min(trt.create_time),0)) as pnoc from th_ru_task trt left join BD_CUST_COLLECTION bcc on TRT.TASK_ID = BCC.TASK_ID "+
				" and BCC.COLLECTION_CODE_NAME in ('FVBC','FVCC','FVGC') "+
				" where trt.task_category_id='CFV_FIELD' and trt.CLOSED_TIME is null  GROUP by trt.task_id,trt.user_id) tempp where tempp.pnoc >= 3 group by tempp.user_id) tempp1  "+
				"   on cfvname.user_id=tempp1.user_id "+
				
				"group by cfvname.user_id,cfvname.user_name_cn,categoryCount.categoryCount,CFVcontractnoCount.CFVcontractnoCount," +
				"CFVaddresscount.CFVaddresscount,PCcontractnocount.PCcontractnocount, otherContracstcount.otherContracstcount,ptpcount.ptpcount"+
				" ,tempf1.tenday,tempp1.threeday  ";
		break;
		//scfvmonitor
		case 2:monitorSqlStr="select scfvname.user_id,scfvname.user_name_cn,checkcount.checkcount,contractcount.contractcount,cfvcheckcount.cfvcheckcount " +
				"from (select su.user_id,su.user_name_cn from sm_user su,sm_user_position sup,sm_role_position srp,sm_system_param ssp " +
				"where ssp.param_name=? and ssp.PARAM_VALUE=srp.role_id and srp.position_id=sup.position_id and su.user_id=sup.user_id " +
				"group by su.user_id,su.user_name_cn ) scfvname " +
				"left join (select collection_user ,count(case_id) checkcount from " +
				"(select bcc.case_id,bcc.collection_user from " +
				"bd_cust_collection bcc where  bcc.collection_code_name  in ('PROCA-V','PRORA-V','PRCFV-V') " +
				" and bcc.create_datetime  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd') "+
				")group by collection_user  ) checkcount " +
				"on checkcount.collection_user=scfvname.user_id " +
				"left join " +
				"(select collection_user ,count(case_id) contractcount from " +
				"(select bcc.case_id,bcc.collection_user from " +
				"bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('FVWCFV') " +
				" and bcc.create_datetime  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd') "+
				")group by collection_user) contractcount " +
				"on scfvname.user_id=contractcount.collection_user " +
				"left join " +
				"(select collection_user ,count(case_id) cfvcheckcount from " +
				"(select bcc.case_id,bcc.collection_user from " +
				"bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('FVOCA','PRORA') " +
				" and bcc.create_datetime  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd') "+
				") group by collection_user  ) cfvcheckcount " +
				"on scfvname.user_id=cfvcheckcount.collection_user " +
				"group by scfvname.user_id,scfvname.user_name_cn,checkcount.checkcount,contractcount.contractcount,cfvcheckcount.cfvcheckcount";
		break;
		//PsCfvmonitor
		case 3:monitorSqlStr="select pscfvname.user_id,pscfvname.user_name_cn,preoutsourcecount.preoutsourcecount,outsourcecount.outsourcecount," +
				"AsOutCount.AsOutCount,PCOUTcount.PCOUTcount,assignCount.assignCount  from " +
				"(select user_id,user_name_cn from sm_user su where exists ( select su.user_id,su.user_name_cn,SRP.ROLE_ID " +
				"from sm_position sp,sm_user_position sup,sm_role_position srp,sm_system_param ssp " +
				"where ssp.param_name =?  and ssp.PARAM_VALUE=srp.role_id " +
				"and srp.position_id=sup.position_id  and sp.position_id=sup.position_id and su.user_id=sup.user_id) " +
				"and exists(select su.user_id,su.user_name_cn,SRP.ROLE_ID " +
				"from sm_position sp,sm_user_position sup,sm_role_position srp,sm_system_param ssp " +
				"where ssp.param_name =?  and ssp.PARAM_VALUE=srp.role_id " +
				"and srp.position_id=sup.position_id  and sp.position_id=sup.position_id and su.user_id=sup.user_id )) pscfvname " +
				"left join " +
				"(select user_id,count(case_id)  as preoutsourcecount from " +
				"(select cca.user_id,cc.case_id from  ct_csuser_area cca , " +
				"cm_case_sum cc, th_ru_task tt where cc.case_id=tt.case_id  and tt.task_category_id ='PRE_OUTSOC' " +
				
				" and (tt.follow_up_ps = ? " +				
				"   or (tt.follow_up_ps is null and cc.region_cde =CCA.AREA_CODE " +
				" and CC.OVERDUE_DD>=CCA.OD_DAYS_START " +
				" and CC.OVERDUE_DD<=CCA.OD_DAYS_END " +
				" and (CCA.OUTSOURCE_LITIGA_FLAG ='A' OR CCA.OUTSOURCE_LITIGA_FLAG=CC.OUTSOURCE_LITIGA_FLAG) " +
				" and cca.task_category='OUTSR_COLL' " +
				" ) )" +
				
				" and tt.closed_time is null " +
				" group by cca.user_id,cc.case_id) group by  user_id )preoutsourcecount " +
				" on pscfvname.user_id = preoutsourcecount.user_id " +
				" left join " +
				" (select user_id,count(case_id)  as outsourcecount from " +
				" (select cca.user_id,cc.case_id from " +
				"ct_csuser_area cca , cm_case_sum cc, th_ru_task tt " +
				"where cc.case_id=tt.case_id " +
				" and tt.task_category_id !='PRE_OUTSOC' " +
				" and tt.task_category_id in (select task_category_id from th_task_category where case_type_id='OUTSR_COLL') " +
				
                " and (tt.follow_up_ps = ? " +
				" or (tt.follow_up_ps is null and cc.region_cde =CCA.AREA_CODE " +
				" and CC.OVERDUE_DD>=CCA.OD_DAYS_START " +
				" and CC.OVERDUE_DD<=CCA.OD_DAYS_END " +
				" and (CCA.OUTSOURCE_LITIGA_FLAG ='A' OR CCA.OUTSOURCE_LITIGA_FLAG=CC.OUTSOURCE_LITIGA_FLAG) " +
				" and cca.task_category='OUTSR_COLL' " +
				"    ) )" +
				
				" and tt.closed_time is null " +
				" group by cca.user_id,cc.case_id) group by user_id) outsourcecount " +
				" on outsourcecount.user_id=pscfvname.user_id " +
				" left join " +
				" (select collection_user ,count(case_id) AsOutCount from " +
				" (select bcc.case_id,bcc.collection_user from " +
				" bd_cust_collection bcc " +
				"where  bcc.create_datetime  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd') "+
				" group by bcc.case_id,bcc.collection_user)group by collection_user ) AsOutCount " +
				" on AsOutCount.collection_user=pscfvname.user_id " +
				" left join " +
				" (select collection_user,count(case_id) PCOUTcount from " +
				" (select bcc.case_id,bcc.collection_user from " +
				" bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('TNA','TC','IBC','HU','FVBC','FVCC','FVGC','FVRC','CDPP') " +
				" and bcc.create_datetime  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd') "+
				"group by  bcc.case_id,bcc.collection_user " +
				" )group by collection_user ) PCOUTcount " +
				" on PCOUTcount.collection_user=pscfvname.user_id " +
				" left join " +
				"(select assign_person,count(case_id) assignCount from " +
				"(select pm.assign_person,pm.case_id from " +
				"pm_outsource_case pm " +
				"where pm.PLAC_DATE = to_date('"+currDate+"','yyyy-mm-dd') and pm.status='A' " +
				"group by pm.assign_person,pm.case_id) group by assign_person) assignCount " +
				"on assignCount.assign_person=pscfvname.user_id " +
				"group by pscfvname.user_id,pscfvname.user_name_cn,preoutsourcecount.preoutsourcecount,outsourcecount.outsourcecount," +
				"AsOutCount.AsOutCount,PCOUTcount.PCOUTcount,assignCount.assignCount";
		break;
		//PsOutsourceMonitor
		case 4:monitorSqlStr="select psoutname.user_id,psoutname.user_name_cn,preoutsourcecount.preoutsourcecount,outsourcecount.outsourcecount," +
				"AsOutCount.AsOutCount,PCOUTcount.PCOUTcount,assignCount.assignCount  from " +
				"(select su.user_id,su.user_name_cn from sm_user su,sm_user_position sup,sm_role_position srp,sm_system_param ssp " +
				"where ssp.param_name=? and ssp.PARAM_VALUE=srp.role_id and srp.position_id=sup.position_id and su.user_id=sup.user_id " +
				"group by su.user_id,su.user_name_cn ) psoutname " +
				"left join " +
				"(select user_id,count(case_id)  as preoutsourcecount from " +
				"(select cca.user_id,cc.case_id from  ct_csuser_area cca , " +
				"cm_case_sum cc, th_ru_task tt where cc.case_id=tt.case_id  and tt.task_category_id ='PRE_OUTSOC' " +
				
                " and (tt.follow_up_ps = ? " +
				" or   (tt.follow_up_ps is null and cc.region_cde =CCA.AREA_CODE " +
				" and CC.OVERDUE_DD>=CCA.OD_DAYS_START " +
				" and CC.OVERDUE_DD<=CCA.OD_DAYS_END " +
				" and (cca.OUTSOURCE_LITIGA_FLAG ='A' OR cca.OUTSOURCE_LITIGA_FLAG=cc.OUTSOURCE_LITIGA_FLAG) " +
				" and cca.task_category='OUTSR_COLL' " +
				"      ) )" +
				
				" and tt.closed_time is null " +
				" group by cca.user_id,cc.case_id) group by  user_id ) preoutsourcecount " +
				" on psoutname.user_id = preoutsourcecount.user_id " +
				" left join " +
				" (select user_id,count(case_id)  as outsourcecount from " +
				" (select cca.user_id,cc.case_id from " +
				"ct_csuser_area cca , cm_case_sum cc, th_ru_task tt " +
				"where cc.case_id=tt.case_id " +
				" and tt.task_category_id !='PRE_OUTSOC' " +
				" and tt.task_category_id in (select task_category_id from th_task_category where case_type_id='OUTSR_COLL') " +
				
                " and (tt.follow_up_ps = ? " +
				"      or (tt.follow_up_ps is null and  cc.region_cde =CCA.AREA_CODE " +
				" and CC.OVERDUE_DD>=CCA.OD_DAYS_START " +
				" and CC.OVERDUE_DD<=CCA.OD_DAYS_END " +
				" and (cca.OUTSOURCE_LITIGA_FLAG ='A' OR cca.OUTSOURCE_LITIGA_FLAG=cc.OUTSOURCE_LITIGA_FLAG) " +
				" and cca.task_category='OUTSR_COLL' " +
				"         ) )" +
				
				" and tt.closed_time is null " +
				" group by cca.user_id,cc.case_id) group by user_id) outsourcecount " +
				" on outsourcecount.user_id=psoutname.user_id " +
				" left join " +
				" (select collection_user ,count(case_id) AsOutCount from " +
				" (select bcc.case_id,bcc.collection_user from " +
				" bd_cust_collection bcc " +
				"where bcc.create_datetime  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd') "+
				" group by bcc.case_id,bcc.collection_user)group by collection_user ) AsOutCount " +
				" on AsOutCount.collection_user=psoutname.user_id " +
				" left join " +
				" (select collection_user,count(case_id) PCOUTcount from " +
				" (select bcc.case_id,bcc.collection_user from " +
				" bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('TNA','TC','IBC','HU','FVBC','FVCC','FVGC','FVRC','CDPP') " +
				" and bcc.create_datetime  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd') "+
				"group by  bcc.case_id,bcc.collection_user " +
				" )group by collection_user ) PCOUTcount " +
				" on PCOUTcount.collection_user=psoutname.user_id " +
				" left join " +
				"(select assign_person,count(case_id) assignCount from " +
				"(select pm.assign_person,pm.case_id from " +
				"pm_outsource_case pm " +
				"where pm.PLAC_DATE = to_date('"+currDate+"','yyyy-mm-dd') and pm.status='A' " +
				"group by pm.assign_person,pm.case_id) group by assign_person) assignCount " +
				"on assignCount.assign_person=psoutname.user_id " +
				"group by psoutname.user_id,psoutname.user_name_cn,preoutsourcecount.preoutsourcecount,outsourcecount.outsourcecount," +
				"AsOutCount.AsOutCount,PCOUTcount.PCOUTcount,assignCount.assignCount";
		break;
		//PsLitigaMonitor
		case 5:monitorSqlStr="select pslitiganame.user_id,pslitiganame.user_name_cn,prelitigacount.prelitigacount,outlitigacount.outlitigacount,aslitigacount.aslitigacount," +
				"pclitigacount.pclitigacount,assignCount.assignCount,litigadatacount.litigadatacount from " +
				"(select su.user_id,su.user_name_cn from sm_user su,sm_user_position sup,sm_role_position srp,sm_system_param ssp " +
				"where ssp.param_name=? and ssp.PARAM_VALUE=srp.role_id and srp.position_id=sup.position_id and su.user_id=sup.user_id " +
				"group by su.user_id,su.user_name_cn ) pslitiganame " +
				"left join " +
				"(select user_id,count(case_id)  as prelitigacount from " +
				"(select cca.user_id,cc.case_id from  ct_csuser_area cca ," +
				" cm_case_sum cc, th_ru_task tt " +
				"where cc.case_id=tt.case_id  and tt.task_category_id ='PRE_LITIGA' " +
				
                " and (tt.follow_up_ps = ? " +
				"   or (tt.follow_up_ps is null and cc.region_cde =CCA.AREA_CODE and CC.OVERDUE_DD>=CCA.OD_DAYS_START " +
				" and CC.OVERDUE_DD<=CCA.OD_DAYS_END " +
				" and (cca.OUTSOURCE_LITIGA_FLAG ='A' OR cca.OUTSOURCE_LITIGA_FLAG=cc.OUTSOURCE_LITIGA_FLAG) " +
				" and cca.task_category='LITIG_COLL' " +
				"      ) )" +
				
				" and tt.closed_time is null " +
				" group by cca.user_id,cc.case_id) group by user_id ) prelitigacount " +
				"on pslitiganame.user_id = prelitigacount.user_id " +
				"left join " +
				" (select user_id,count(case_id)  as outlitigacount from " +
				" (select cca.user_id,cc.case_id from " +
				"ct_csuser_area cca , cm_case_sum cc, th_ru_task tt " +
				"where cc.case_id=tt.case_id " +
				" and tt.task_category_id !='PRE_LITIGA' " +
				" and tt.task_category_id in (select task_category_id from th_task_category where case_type_id='LITIG_COLL') " +
				
                " and (tt.follow_up_ps = ? " +
				"      or (tt.follow_up_ps is null and cc.region_cde =CCA.AREA_CODE " +
				" and CC.OVERDUE_DD>=CCA.OD_DAYS_START " +
				" and CC.OVERDUE_DD<=CCA.OD_DAYS_END " +
				" and (cca.OUTSOURCE_LITIGA_FLAG ='A' OR cca.OUTSOURCE_LITIGA_FLAG=cc.OUTSOURCE_LITIGA_FLAG) " +
				" and cca.task_category='LITIG_COLL' " +
				"         ) )" +
				
				" and tt.closed_time is null  group by cca.user_id,cc.case_id) group by user_id) outlitigacount " +
				"on pslitiganame.user_id = outlitigacount.user_id " +
				" left join " +
				" (select collection_user ,count(case_id) aslitigacount from " +
				" (select bcc.case_id,bcc.collection_user from " +
				" bd_cust_collection bcc " +
				"where  bcc.create_datetime  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd')  "+
				" group by bcc.case_id,bcc.collection_user)group by collection_user ) aslitigacount " +
				"on pslitiganame.user_id = aslitigacount.collection_user " +
				" left join " +
				" (select collection_user,count(case_id) pclitigacount from " +
				" (select bcc.case_id,bcc.collection_user from " +
				" bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('TNA','TC','IBC','HU','FVBC','FVCC','FVGC','FVRC','CDPP') " +
				" and bcc.create_datetime  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd')  "+
				"group by  bcc.case_id,bcc.collection_user " +
				" )group by collection_user ) pclitigacount " +
				" on pslitiganame.user_id = pclitigacount.collection_user " +
				" left join  " +
					" (select assign_person,count(case_id) assignCount from " +
				"(select pm.assign_person,pm.case_id from " +
				"pm_litiga_case pm " +
				"where pm.PLAC_DATE=to_date('"+currDate+"','yyyy-mm-dd') and pm.status='A' " +
				"group by pm.assign_person,pm.case_id) group by assign_person) assignCount " +
				" on pslitiganame.user_id = assignCount.assign_person " +
				"left join " +
				"(select collection_user,count(case_id) litigadatacount from " +
				" (select bcc.case_id,bcc.collection_user from " +
				" bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('OLFLD','PSLD')  " +
				" and bcc.create_datetime  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd') "+
				" )group by collection_user ) litigadatacount " +
				" on pslitiganame.user_id = litigadatacount.collection_user " +
				"group by pslitiganame.user_id,pslitiganame.user_name_cn,prelitigacount.prelitigacount,outlitigacount.outlitigacount," +
				"aslitigacount.aslitigacount,pclitigacount.pclitigacount,assignCount.assignCount,litigadatacount.litigadatacount";
		break;
		case 6:monitorSqlStr="select psremarketname.user_id,psremarketname.user_name_cn,assesscount.assesscount,buypricecount.buypricecount,carputcount.carputcount from " +
				"(select su.user_id,su.user_name_cn " +
				"from sm_user su,sm_user_position sup,sm_role_position srp,sm_system_param ssp " +
				"where ssp.param_name=? and ssp.PARAM_VALUE=srp.role_id " +
				"and srp.position_id=sup.position_id and su.user_id=sup.user_id ) psremarketname " +
				"left join " +
				"(select count(case_id) assesscount,operator from " +
				"(select  case_id ,OPERATOR from BD_ASSESS_ESTIMATE where add_time  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd')  group by case_id ,OPERATOR) group by operator) assesscount " +
				"on psremarketname.user_id=assesscount.OPERATOR " +
				"left join " +
				"(select count(case_id) buypricecount,operator from " +
				"(select  case_id ,OPERATOR from BD_BUYER_PRICE where add_time  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd')   group by case_id ,OPERATOR) group by operator)  buypricecount " +
				"on psremarketname.user_id=buypricecount.OPERATOR " +
				"left join " +
				"(select count(case_id) carputcount,put_Name from " +
				"(select case_id,put_Name from  BD_VEHICLE_PUT " +
				"where put_date = to_date('"+currDate+"','YYYY-MM-DD') group by case_id,put_Name) group by put_Name) carputcount " +
				"on psremarketname.user_id=carputcount.put_Name " +
				"group by psremarketname.user_id,psremarketname.user_name_cn,assesscount.assesscount,buypricecount.buypricecount,carputcount.carputcount";
		break;
		case 7:monitorSqlStr="select pswriteoffname.user_id,pswriteoffname.user_name_cn,writeoffcount.writeoffcount from " +
				"(select su.user_id,su.user_name_cn " +
				"from sm_user su,sm_user_position sup,sm_role_position srp,sm_system_param ssp " +
				"where ssp.param_name=? and ssp.PARAM_VALUE=srp.role_id " +
				"and srp.position_id=sup.position_id and su.user_id=sup.user_id) pswriteoffname " +
				"left join " +
				"(select USERID,count(case_id) writeoffcount from " +
				"(select bd.case_id ,bd.userid from BD_WRITEOFFS bd where bd.WRITE_OFF_FLAG !='W' " +
				" and  bd.approved_date  between to_date('"+currDate+"','yyyy-mm-dd') and to_date('"+nextDate+"','yyyy-mm-dd') "+
				"group by bd.case_id,bd.userid) group by userid) writeoffcount " +
				"on pswriteoffname.user_id=writeoffcount.userid " +
				"group by pswriteoffname.user_id,pswriteoffname.user_name_cn,writeoffcount.writeoffcount";
		break;
		}
		return monitorSqlStr;
	}
}
