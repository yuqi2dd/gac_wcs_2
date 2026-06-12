package net.atos.wcs.batch.report;


import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;
import net.atos.wcs.entity.phoneCollPerf.PhoneCollPerformanceHis;
import net.atos.wcs.entity.phoneCollRecord.PhoneCollRecordHis;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;

import com.atos.batch.BatchRunListener;

/**
 * 
 *	电催报表处理
 */
public class CollRecordReportJob extends JobTask implements GacBatchConstants {

	static Logger logger = Logger.getLogger(JobTask.class);

 

 	@Override
 	public void rollBack(JobExecutionContext context) throws Exception {
 		// TODO Auto-generated method stub

 	}
 	
 	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
 	public void collRecordReport(ApplicationContext ctx) throws Exception{
 		this.setSeq(3099);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_COLLRECORD_REPORT);
		this.setTaskName(GacBatchConstants.JOB_COLLRECORD_REPORT);
		
 		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_COLLRECORD_REPORT,
 				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
 		run(null);
 	
 		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_COLLRECORD_REPORT,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
 	}

 	@Override
 	public void run(JobExecutionContext context) throws Exception {
 		//如果两个时间一致，则需要从中间库同步数据
 		this.errorList.clear();
 		this.threadList.clear();
 		//处理报表数据
 		this.getWorkThread("collRportopen").start();
 	
 		
 		// this.importBusinessDataJob();
 		while (this.threadList.size() != 0) {
 			this.clearList();
 			Thread.sleep(1000L * 5);
 		}

 		StringBuffer buffer = new StringBuffer();
 		for (Iterator<WorkThread> iter = this.errorList.iterator(); iter.hasNext();) {
 			buffer.append(iter.next().getErrorDesc()).append("\r\n");
 		}

 		if (buffer.toString().length() > 0)
 			throw new Exception(buffer.toString());

 	}

 	private int threadNum = 1;

 	private List<WorkThread> threadList = new ArrayList<WorkThread>();
 	
 	private List<WorkThread> errorList = new ArrayList<WorkThread>();

 	private synchronized void clearList() {
 		for (Iterator<WorkThread> iter = this.threadList.iterator(); iter.hasNext();) {
 			WorkThread thread = iter.next();
 			String workStatus = thread.getWorkStatus();
 			if (WorkThread.PENDING.equals(workStatus)) continue;
 			else if (WorkThread.RUNNING.equals(workStatus)) continue;
 			if (WorkThread.FAILURE.equals(workStatus)) errorList.add(thread);
 			iter.remove();
 		}
 	}

 	private synchronized WorkThread getWorkThread(String tableName) throws Exception {
 		while (this.threadList.size() == this.threadNum) {
 			this.clearList();
 			Thread.sleep(1000L * 5);
 		}
 		WorkThread thread = new WorkThread(this, tableName);
 		this.threadList.add(thread);
 		return thread;
 	}

 	class WorkThread extends Thread {

 		public static final String PENDING = "P";
 		public static final String RUNNING = "R";
 		public static final String SUCCESS = "S";
 		public static final String FAILURE = "F";

 		private JobTask jobTask;

 		private String tableName;

 		private String workStatus;

 		private String errorDesc;

 		public WorkThread(JobTask jobTask, String tableName) {
 			super();
 			this.jobTask = jobTask;
 			this.tableName = tableName;
 			this.workStatus = PENDING;
 		}

 		public void run() {
 			try {
 				this.workStatus = RUNNING;
 				CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
 				Date bizDate = wcsCutOver.getCurrDate();
 				Date preDate = wcsCutOver.getPreDate();
 				boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(tableName,bizDate);

 				if (runFlag) {
 					this.addMessage(tableName+"表当日已导入,忽略跳过!");
 					this.workStatus = SUCCESS;
 				}else{
 				Calendar calStart = Calendar.getInstance();
 	 			this.addMessage("-------开始处理生成催收报表明细与绩效数据---wusj-bizDate= " + new SimpleDateFormat("yyyy-MM-dd").format(bizDate));
 				this.handleTable(tableName,preDate);
 				this.handlePorfTable(preDate);
 				this.addMessage("成功处理催收报表数量!");
 				//写入执行成功日志
 				Calendar calEnd = Calendar.getInstance();
 				
 				HibernateTemplateEx templateEx = HibernateTemplateEx.getInstance();
 				BatchRunListener.updateGacDataTaskLog(templateEx, tableName, bizDate, calStart, calEnd, "Gen collRport Open");
 				
 				this.workStatus = SUCCESS;
 				}
 			} catch (Exception e) {
 				e.printStackTrace();
 				this.workStatus = FAILURE;
 				this.errorDesc = e.getMessage() != null ? e.getMessage() : e.toString();
 			}
 		}

 		private void handleTable(final String tableName,final Date preDate) {
 		final	String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(preDate);
 		final	String dateStrTime =dateStr+" 08:00:00" ;
 			HibernateRunnable callback = new HibernateRunnable(){
 				public Object doInHibernate(Session session) throws HibernateException {
 					//清除对应业务日期的报表数据
 					SQL sqlCollReport = SQL.begin().sql("select id from  PHONE_COLL_RECORD_HIS pcrh where pcrh.BIZ_DATE=to_date('"+dateStr+"', 'YYYY-MM-DD')").end();
 					List<String> idsList=new ArrayList();
 					List listStr = JdbcTemplateEx.getInstance().find(sqlCollReport);
 					if(listStr!=null&&listStr.size()>0){
 						for(int i=0;i<listStr.size();i++){
 						Map map=(Map) listStr.get(i);
 						idsList.add(map.get("id")+"");
 						}
 					}
 					StringBuffer logContent = new StringBuffer();
					logContent.append("*********CollRecordReportJob backToNormal contract*****"+ dateStr +"****start*********\n");
 					//获取每一个电催人员的日结时报表信息，并进行更新
 					if(idsList!=null&&idsList.size()>0){
 						for(int i=0;i<idsList.size();i++){
 							//获取对象
 							PhoneCollRecordHis reportHis = (PhoneCollRecordHis)HibernateTemplateEx.getInstance().get(PhoneCollRecordHis.class, idsList.get(i));
							logContent.append("backToNormal-【"+ reportHis.getUserId() +"】\n");
 							//查询其userI名下新增的任务数量
 							String addCountSqlStr="select sum(remainPrincipalMonth) as remainPrincipalMonth,"
 								+ "	sum(AllOutAmtMonth) as AllOutAmtMonth,  "
 								+ "    sum(TotalOdAmtMonth) as TotalOdAmtMonth, "
 								+ "    sum(ContractNumMonth) as ContractNumMonth "
 								+ "       from "
 								+ " ( SELECT "
 								+ "   sum(case when (to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and tt.closed_time is null) or ( "
 								+ "  to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and (select count(*) as receiptFlag from  CONTRACT_RECEIVABLE_PAID crp "
 								+ "     LEFT JOIN receivable_paid rp  "
 								+ "    on crp.RECEIPT_ID = RP.RECEIPT_ID "
 								+ "     where crp.CONTRACT_ID = cs.CONTRACT_ID     "      
 								+ "      )  >0 "
 								+ "    ) "
 								+ "       then cs.RESIDE_DUE_PRINCIPAL_AMT else 0 end) AS remainPrincipalMonth, "
 								+ "   sum(case when (to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and tt.closed_time is null) or ( "
 								+ "  to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and (select count(*) as receiptFlag from  CONTRACT_RECEIVABLE_PAID crp "
 								+ "   LEFT JOIN receivable_paid rp  "
 								+ "    on crp.RECEIPT_ID = RP.RECEIPT_ID "
 								+ "     where crp.CONTRACT_ID = cs.CONTRACT_ID       "    
 								+ "   )  >0 "
 								+ "  ) then cs.RESIDUAL_TOTAL_AMT else 0 end) AS AllOutAmtMonth, "
 								+ "  sum(case when (to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and tt.closed_time is null) or ( "
 								+ "   to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and (select count(*) as receiptFlag from  CONTRACT_RECEIVABLE_PAID crp "
 								+ "   LEFT JOIN receivable_paid rp  "
 								+ "    on crp.RECEIPT_ID = RP.RECEIPT_ID "
 								+ "   where crp.CONTRACT_ID = cs.CONTRACT_ID     "      
 								+ "    )  >0 "
 								+ "    ) then cs.TOTAL_OD_AMT else 0 end) AS TotalOdAmtMonth, "
 								+ "   sum(case when (to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and tt.closed_time is null) or ( "
 								+ "   to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and (select count(*) as receiptFlag from  CONTRACT_RECEIVABLE_PAID crp "
 								+ "   LEFT JOIN receivable_paid rp  "
 								+ "   on crp.RECEIPT_ID = RP.RECEIPT_ID "
 								+ "   where crp.CONTRACT_ID = cs.CONTRACT_ID     "      
 								+ "     )  >0 "
 								+ "  ) then 1 else 0 end) AS ContractNumMonth "
 								+ "   FROM TH_RU_TASK tt "
 								+ "    LEFT JOIN CM_CASE_SUM CS ON tt.CASE_ID = cs.CASE_ID  "
 								+ "   LEFT JOIN TH_TASK_CATEGORY tc ON Tt.TASK_CATEGORY_ID = TC.TASK_CATEGORY_ID  "
 								+ "  WHERE (tt.user_id = '"+reportHis.getUserId()+"' and tt.IS_ENTRUSTMENT != 'Y'  "
 								+ "       and TT.CLOSED_TIME IS NULL AND TC.CASE_TYPE_ID = 'PHONE_COLL')    "        
 								+ "      UNION all "
 								+ "     SELECT  "
 								+ "     sum(case when (to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and tt.closed_time is null) or ( "
 								+ "     to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and (select count(*) as receiptFlag from  CONTRACT_RECEIVABLE_PAID crp "
 								+ "   LEFT JOIN receivable_paid rp  "
 								+ "     on crp.RECEIPT_ID = RP.RECEIPT_ID "
 								+ "   where crp.CONTRACT_ID = cs.CONTRACT_ID    "       
 								+ "          )  >0 "
 								+ "   ) then cs.RESIDE_DUE_PRINCIPAL_AMT else 0 end) AS remainPrincipalMonth, "
 								+ "  sum(case when (to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and tt.closed_time is null) or ( "
 								+ "    to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and (select count(*) as receiptFlag from  CONTRACT_RECEIVABLE_PAID crp "
 								+ "   LEFT JOIN receivable_paid rp  "
 								+ "   on crp.RECEIPT_ID = RP.RECEIPT_ID "
 								+ "    where crp.CONTRACT_ID = cs.CONTRACT_ID     "      
 								+ "   )  >0 "
 								+ "    ) then cs.RESIDUAL_TOTAL_AMT else 0 end) AS AllOutAmtMonth, "
 								+ " sum(case when (to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and tt.closed_time is null) or ( "
 								+ "     to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and (select count(*) as receiptFlag from  CONTRACT_RECEIVABLE_PAID crp "
 								+ "  LEFT JOIN receivable_paid rp  "
 								+ "    on crp.RECEIPT_ID = RP.RECEIPT_ID "
 								+ "       where crp.CONTRACT_ID = cs.CONTRACT_ID     "      
 								+ "  )  >0 "
 								+ "   ) then cs.TOTAL_OD_AMT else 0 end) AS TotalOdAmtMonth, "
 								+ "  sum(case when (to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and tt.closed_time is null) or ( "
 								+ "   to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and (select count(*) as receiptFlag from  CONTRACT_RECEIVABLE_PAID crp "
 								+ "     LEFT JOIN receivable_paid rp  "
 								+ "    on crp.RECEIPT_ID = RP.RECEIPT_ID "
 								+ "    where crp.CONTRACT_ID = cs.CONTRACT_ID     "      
 								+ "  )  >0 "
 								+ "  ) then 1 else 0 end) AS ContractNumMonth "
 								+ "   FROM TH_RU_TASK tt "
 								+ "      LEFT JOIN BD_CASE_ENTRUSTMENT ce ON tt.TASK_ID = ce.TASK_ID "
 								+ "      LEFT JOIN CM_CASE_SUM CS ON tt.CASE_ID = cs.CASE_ID  "
 								+ "   LEFT JOIN TH_TASK_CATEGORY tc ON Tt.TASK_CATEGORY_ID = TC.TASK_CATEGORY_ID      "      
 								+ "   WHERE (tt.user_id ='"+reportHis.getUserId()+"' AND tt.IS_ENTRUSTMENT = 'Y' AND CE.ARTCANCEL_DATE IS NULL "
 								+ "   and TT.CLOSED_TIME IS NULL AND TC.CASE_TYPE_ID = 'PHONE_COLL')    "    
 								+ "   ) tmp";
 							SQL addCountSql = SQL.begin().sql(addCountSqlStr).end();
 							List listAddAccount = JdbcTemplateEx.getInstance().find(addCountSql);
 		 					if(listAddAccount!=null&&listAddAccount.size()>0){
 		 						Map map=(Map) listAddAccount.get(0);
 		 						reportHis.setRemainprincipalmonth(map.get("REMAINPRINCIPALMONTH")==null?0.0D:Double.parseDouble(map.get("REMAINPRINCIPALMONTH")+""));
 		 						reportHis.setAlloutamtmonth(map.get("ALLOUTAMTMONTH")==null?0.0D:Double.parseDouble(map.get("ALLOUTAMTMONTH")+""));
 		 						reportHis.setTotalodamtmonth(map.get("TOTALODAMTMONTH")==null?0.0D:Double.parseDouble(map.get("TOTALODAMTMONTH")+""));
 		 						reportHis.setContractnummonth(map.get("CONTRACTNUMMONTH")==null?"0":map.get("CONTRACTNUMMONTH")+"");
 		 					}
 		 					//获取统计回归正常还款合同数量
 		 					//1.统计非代管回归正常的合同数量2.统计代管回归正常的合同数量
 		 					String countNotEnSql=" select cs.contract_id from ( "
 		 						+ "    select trt.* FROM TH_RU_TASK trt ,(select max(tt.create_time) as create_time,tt.case_id from th_ru_task tt "
 		 						+ "   where tt.user_id='"+reportHis.getUserId()+"' group by tt.case_id) trta "
 		 						+ "    where trt.case_id=trta.case_id and trt.create_time =trta.create_time and trt.user_id='"+reportHis.getUserId()+"' "
 		 						+ "      and trt.closed_time is not null "
 		 						+ "       and  to_date('"+dateStrTime+"', 'YYYY-MM-DD  HH24:mi:SS') between  trt.create_time and trt.closed_time " 
 		 						+ "          AND   trt.IS_ENTRUSTMENT != 'Y' "
 		 						+ "  UNION "
 		 						+ "  select tht.* FROM TH_HI_TASK tht ,(select max(tth.create_time) as create_time,tth.case_id from TH_HI_TASK tth "
 		 						+ "    where tth.user_id='"+reportHis.getUserId()+"'  group by tth.case_id) thta "
 		 						+ "      where tht.case_id=thta.case_id and tht.create_time =thta.create_time  and tht.user_id='"+reportHis.getUserId()+"' "
 		 						+ "    and tht.closed_time is not null "
 		 						+ "    and  to_date('"+dateStrTime+"', 'YYYY-MM-DD  HH24:mi:SS') between  tht.create_time and tht.closed_time "
 		 						+ "    AND    tht.IS_ENTRUSTMENT != 'Y' "
 		 						+ "  UNION "
 		 						+ "  select trt.* FROM TH_RU_TASK trt ,(select max(tt.create_time) as create_time,tt.case_id from th_ru_task tt "
 		 						+ "  where tt.user_id='"+reportHis.getUserId()+"' group by tt.case_id) trta "
 		 						+ "     where trt.case_id=trta.case_id and trt.create_time =trta.create_time and trt.user_id='"+reportHis.getUserId()+"' "
 		 						+ "     and trt.closed_time is  null "
 		 						+ "    and    to_date(to_char(trt.create_time, 'YYYY-MM-DD'),'YYYY-MM-DD')< =to_date('"+dateStr+"', 'YYYY-MM-DD') "
 		 						+ "    AND trt.IS_ENTRUSTMENT != 'Y' "                        
 		 						+ "    UNION "
 		 						+ "    select tht.* FROM TH_HI_TASK tht ,(select max(tth.create_time) as create_time,tth.case_id from TH_HI_TASK tth "
 		 						+ "      where tth.user_id='"+reportHis.getUserId()+"'  group by tth.case_id) thta "
 		 						+ "     where tht.case_id=thta.case_id and tht.create_time =thta.create_time  and tht.user_id='"+reportHis.getUserId()+"' "
 		 						+ "       and tht.closed_time is  null "
 		 						+ "      and   to_date(to_char(tht.create_time, 'YYYY-MM-DD'),'YYYY-MM-DD')<=to_date('"+dateStr+"', 'YYYY-MM-DD')  "
 		 						+ "   AND   tht.IS_ENTRUSTMENT != 'Y' "                                    
 		 						+ "        ) t1  "
 		 						+ "    LEFT JOIN BD_CASE_ENTRUSTMENT ce ON t1.TASK_ID = ce.TASK_ID "
 		 						+ "     LEFT JOIN TH_TASK_CATEGORY tc ON t1.TASK_CATEGORY_ID = tc.TASK_CATEGORY_ID  "
 		 						+ "      LEFT JOIN CM_CASE_SUM cs ON T1.case_id = cs.case_id               "     
 		 						+ "     where tc.case_Type_id='PHONE_COLL' "
 		 						+ "        AND CS.TOTAL_OD_AMT=0 AND cs.WRITE_OFF_FLAG!='Y'  ";
 		 					SQL countNotEnSqlStr = SQL.begin().sql(countNotEnSql).end();
 		 					List<String> contractIds=new ArrayList();
 		 					List listNotEn = JdbcTemplateEx.getInstance().find(countNotEnSqlStr);
 		 					if(listNotEn!=null&&listNotEn.size()>0){
 		 						for(int k=0;k<listNotEn.size();k++){
 		 						Map map=(Map) listNotEn.get(k);
 		 						contractIds.add(map.get("contract_id")+"");
 		 						}	
 		 					}
 		 					logContent.append("1、not ENTRUSTMENT only("+ contractIds.size() +")：" + contractIds.toString()+"\n");
 		 					String countEnSql=" select cs.contract_id from bd_case_entrustment ce "
 		 						+ "  left join th_ru_task trt on trt.task_id=ce.task_id "
 		 						+ "     LEFT JOIN TH_TASK_CATEGORY tc ON trt.TASK_CATEGORY_ID = tc.TASK_CATEGORY_ID  "
 		 						+ "   LEFT JOIN CM_CASE_SUM cs ON ce.case_id = cs.case_id   "
 		 						+ "       where ce.newuser_id='"+reportHis.getUserId()+"' "
 		 						+ "     and to_date('"+dateStr+"', 'YYYY-MM-DD')  between  to_date(to_char(ce.entrustment_date, 'YYYY-MM-DD'),'YYYY-MM-DD') "
 		 						+ "    and  to_date(to_char(ce.entrustment_end_date, 'YYYY-MM-DD'),'YYYY-MM-DD') "
 		 						+ "  and   CE.ARTCANCEL_DATE IS NULL "
 		 						+ "     and   tc.case_Type_id='PHONE_COLL' "
 		 						+ "   AND CS.TOTAL_OD_AMT=0 AND cs.WRITE_OFF_FLAG!='Y'  "
 		 						+ "   and trt.closed_time is null "
 		 						+ "  and trt.is_entrustment='Y'";
 		 					SQL countEnSqlStr = SQL.begin().sql(countEnSql).end();
 		 					List listEn = JdbcTemplateEx.getInstance().find(countEnSqlStr);
 		 					if(listEn!=null&&listEn.size()>0){
 		 						for(int k=0;k<listEn.size();k++){
 		 						Map map=(Map) listEn.get(k);
 		 						contractIds.add(map.get("contract_id")+"");
 		 						}	
 		 					}
 		 					logContent.append("2、total("+ contractIds.size() +")：" + contractIds.toString()+"\n");
 		 					reportHis.setPayoffcontractcount(contractIds.size()+"");
 		 				//	String[] idStr=new String[]{};
 		 					String[] idStr = contractIds.toArray(new String[contractIds.size()]);    

 		 					SqlBuilder sb = SQL.begin().sql("select sum(rp.receipt_amt) as PAYOFFTOTALSELAMOUNT from CONTRACT_RECEIVABLE_PAID crp ")
 		 					.sql(" left join  receivable_paid rp  on crp.RECEIPT_ID = RP.RECEIPT_ID")
 		 				    .sql(" where crp.contract_id  in (")
 		 				    .sql(countNotEnSql+" union "+countEnSql+")")
 		 				    .sql(" and RP.receipt_dte = to_date('"+dateStr+"', 'YYYY-MM-DD')");
 		 						SQL sqlPayOffSettled = sb.end();
 		 						List listReceipt= JdbcTemplateEx.getInstance().find(sqlPayOffSettled);
 	 		 					if(listReceipt!=null&&listReceipt.size()>0){
 	 		 						Map map=(Map) listReceipt.get(0);
 	 		 						reportHis.setPayofftotalselamount(map.get("PAYOFFTOTALSELAMOUNT")==null?0.0D:Double.parseDouble(map.get("PAYOFFTOTALSELAMOUNT")+""));
 	 		 					}
 	 		 					HibernateTemplateEx.getInstance().saveOrUpdate(reportHis);
 						}
 					}
					logContent.append("*********CollRecordReportJob backToNormal contract*********end*********\n");

 					File file = new File("D:/CollRecordReportLog/"+dateStr+"_log.txt");
 					try {
						FileWriter fw = null;
						BufferedWriter bw = null;
						if(!file.getParentFile().exists()){
							file.getParentFile().mkdirs();
						}
						if(!file.exists()){		//文件不存在
							file.createNewFile();
							fw = new FileWriter(file.getAbsoluteFile());
							bw = new BufferedWriter(fw);
							bw.write(logContent.toString());
							bw.close();

						}
						else{
							fw = new FileWriter(file.getAbsoluteFile(),true);
							bw = new BufferedWriter(fw);
							bw.write("\r\n"+"\r\n"+logContent.toString());
							bw.close();
							fw.close();
						}
					}catch (Exception e){
 						e.printStackTrace();
					}

 					return null;
 				}};
			HibernateTemplateEx.getInstance().runInTransaction(callback);
 		}

		public void saveFile(File file, String content)throws Exception{
			FileWriter fw = null;
			BufferedWriter bw = null;
			if(!file.getParentFile().exists()){
				file.getParentFile().mkdirs();
			}
			if(!file.exists()){		//文件不存在
				file.createNewFile();
				fw = new FileWriter(file.getAbsoluteFile());
				bw = new BufferedWriter(fw);
				bw.write(content);
				bw.close();

			}
			else{
				fw = new FileWriter(file.getAbsoluteFile(),true);
				bw = new BufferedWriter(fw);
				bw.write("\r\n"+"\r\n"+content);
				bw.close();
				fw.close();
			}
			/*bw.close();
		    fw.close();*/
		}
 		/**更新电催绩效记录（用于电话催收绩效报表功能）
 		 * add by YuQi
 		 * */
 		private void handlePorfTable(final Date preDate) {
 	 		final	String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(preDate);
 	 		final	String dateStrTime =dateStr+" 08:00:00" ;
 	 			HibernateRunnable callback = new HibernateRunnable(){
 	 				public Object doInHibernate(Session session) throws HibernateException {
 	 					//清除对应业务日期的报表数据
 	 					SQL sqlCollReport = SQL.begin().sql("select RECORD_ID from  PHONE_COLL_PERFORMANCE_HIS pcph where pcph.BIZ_DATE=to_date('"+dateStr+"', 'YYYY-MM-DD')").end();
 	 					List<String> idsList=new ArrayList();
 	 					List listStr = JdbcTemplateEx.getInstance().find(sqlCollReport);
 	 					if(listStr!=null&&listStr.size()>0){
 	 						for(int i=0;i<listStr.size();i++){
 	 						Map map=(Map) listStr.get(i);
 	 						idsList.add(map.get("RECORD_ID")+"");
 	 						}
 	 					}
 	 					//获取每一个电催人员的日结时报表信息，并进行更新
 	 					if(idsList!=null&&idsList.size()>0){
 	 						for(int i=0;i<idsList.size();i++){
 	 							//获取对象
 	 							PhoneCollPerformanceHis reportHis = (PhoneCollPerformanceHis)HibernateTemplateEx.getInstance().get(PhoneCollPerformanceHis.class, idsList.get(i));
 	 							//查询其userId名下新增的任务数量
 	 							String addCountSqlStr="select sum(new_Count_Day) as new_count_day,sum(new_amt_Day)  as new_amt_day " +
 	 									"from (select  sum(case when (to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and tt.closed_time is null)  then 1 else 0 end) AS new_Count_Day," +
 	 									"sum(case when (to_char(tt.CREATE_TIME,'YYYY-mm-dd') = '"+dateStr+"' and tt.closed_time is null)  then cs.TOTAL_OD_AMT else 0 end)  as new_amt_Day " +
 	 									"FROM TH_RU_TASK tt " +
 	 									"LEFT JOIN CM_CASE_SUM CS ON tt.CASE_ID = cs.CASE_ID  " +
 	 									"LEFT JOIN TH_TASK_CATEGORY tc ON Tt.TASK_CATEGORY_ID = TC.TASK_CATEGORY_ID  " +
 	 									"WHERE (tt.user_id = '"+reportHis.getUserId()+"'  " +
 	 									"and TT.CLOSED_TIME IS NULL AND TC.CASE_TYPE_ID = 'PHONE_COLL') " +
 	 									" ) tmp"; 
 	 							SQL addCountSql = SQL.begin().sql(addCountSqlStr).end();
 	 							List listAddAccount = JdbcTemplateEx.getInstance().find(addCountSql);
 	 		 					if(listAddAccount!=null&&listAddAccount.size()>0){
 	 		 						Map map=(Map) listAddAccount.get(0);
  	 		 						reportHis.setNewAmtDay(map.get("new_amt_day")==null?0.0D:Double.parseDouble(map.get("new_amt_day")+""));
 	 		 						reportHis.setNewCountDay(map.get("new_Count_Day")==null? "" :map.get("new_Count_Day")+"");
   	 		 					}
 	 		 					//获取统计收回账户数量、收回账户金额、收回部分账户
 	 		 					
 	 		 					String countNotEnSql="select sum(part_count) as part_count,sum(Recover_Count) as Recover_Count, sum(Recover_amt) as Recover_amt " +
 	 		 							"from (select sum(case when cs.TOTAL_OD_AMT>0 then 1 else 0 end) as part_Count," +
 	 		 							"sum(case when cs.TOTAL_OD_AMT=0 then 1 else 0 end) as Recover_Count," +
 	 		 							"sum(case when cs.TOTAL_OD_AMT=0 then RP.receipt_amt else 0 end) as Recover_amt  from " +
 	 		 							"(select * FROM TH_RU_TASK UNION all select * FROM TH_HI_TASK) t1 " +
 	 		 							"LEFT JOIN TH_TASK_CATEGORY tc ON t1.TASK_CATEGORY_ID = tc.TASK_CATEGORY_ID " +
 	 		 							"LEFT JOIN CM_CASE_SUM cs ON T1.case_id = cs.case_id " +
 	 		 							"LEFT JOIN CONTRACT_RECEIVABLE_PAID crp ON cs.CONTRACT_ID = crp.CONTRACT_ID " +
 	 		 							"LEFT JOIN receivable_paid rp on crp.RECEIPT_ID = RP.RECEIPT_ID " +
 	 		 							"left join  (SELECT case_id, max(closed_time) as max_closed_time FROM (select * FROM TH_RU_TASK UNION all " +
 	 		 							"select * FROM TH_HI_TASK) WHERE TASK_CATEGORY_ID in " +
 	 		 							"(SELECT TASK_CATEGORY_ID FROM TH_TASK_CATEGORY WHERE case_Type_id='PHONE_COLL') " +
 	 		 							"AND CLOSED_TIME IS NOT NULL group by case_id) t2 on t1.case_id=t2.case_id  " +
 	 		 							"where  T1.CLOSED_TIME IS NOT NULL AND tc.case_Type_id='PHONE_COLL'  and t1.user_id ='"+reportHis.getUserId()+"' " +
 	 		 							"AND RP.receipt_dte = to_date('"+dateStr+"', 'YYYY-MM-DD') and cs.WRITE_OFF_FLAG!='Y'  " +//and ru_task.IS_ENTRUSTMENT != 'Y'
 	 		 							"and t1.closed_time = t2.max_closed_time ) temp";
 	 		 					SQL countNotEnSqlStr = SQL.begin().sql(countNotEnSql).end();
 	 		 					List<String> contractIds=new ArrayList();
 	 		 					List listNotEn = JdbcTemplateEx.getInstance().find(countNotEnSqlStr);
 	 		 					if(listNotEn!=null&&listNotEn.size()>0){
 	 		 						Map map=(Map) listNotEn.get(0);
 	 		 						reportHis.setRecoverAmt(map.get("Recover_amt")==null?0.0D:Double.parseDouble(map.get("Recover_amt")+""));
 	 		 						reportHis.setRecoverCount(map.get("Recover_Count")==null? "" :map.get("Recover_Count")+"");
 	 		 						reportHis.setPartCount(map.get("part_count")==null? "" :map.get("new_Count_Day")+"");
 	 		 						}	
 	 		 					
 	 		 				//获取统计承诺还款账户、承诺未还款账户、承诺兑现还款
 	 		 					String countPTPSqlStr=" select sum(ptp_count) as ptp_count,sum(no_ptp_count) as no_ptp_count,sum(ptp_count_day) as ptp_count_day " +
 	 		 							"from (select count(1) as ptp_count," +
 	 		 							"(count(1) -sum(case when COLLECTION_RESULT='S' then 1 else 0 end) ) as  no_ptp_count," +
 	 		 							"sum(case when COLLECTION_RESULT='S' then 1 else 0 end) as ptp_count_day " +
 	 		 							"from  BD_CUST_COLLECTION bc " +
 	 		 							"left join (select * from th_ru_task union all select * from th_hi_task) ru_task " +
 	 		 							"on bc.task_id=ru_task.task_id " +
 	 		 							"left join cm_case_sum ccs on ccs.case_id=ru_task.case_id and ccs.WRITE_OFF_FLAG !='Y' " +
 	 		 							"left join TH_TASK_CATEGORY cate on ru_task. TASK_CATEGORY_ID=cate.TASK_CATEGORY_ID " +
 	 		 							"where CATE.CASE_TYPE_ID='PHONE_COLL' and BC.COLLECTION_RESULT!='C' and BC.COLLECTION_CODE_ID = '00000001' " +
 	 		 							"and ru_task.user_id ='"+reportHis.getUserId()+"'  and ru_task.CLOSED_TIME IS NULL " +//and ru_task.IS_ENTRUSTMENT != 'Y'
 	 		 							"and to_char(bc.commit_date,'YYYY-MM-DD')= '"+dateStr+"' " +
 	 		 							") temp ";
 	 		 					SQL countPTPSql = SQL.begin().sql(countPTPSqlStr).end();
 	 		 					List listPtp = JdbcTemplateEx.getInstance().find(countPTPSql);
 	 		 					if(listPtp!=null&&listPtp.size()>0){ 	 		 						
 	 		 						Map map=(Map) listPtp.get(0);
 	 		 						reportHis.setPtpCount(map.get("ptp_count")==null? "" :map.get("ptp_count")+"");
 	 		 						reportHis.setNoPtpCount(map.get("no_ptp_count")==null? "" :map.get("no_ptp_count")+"");
 	 		 						reportHis.setPtpCountDay(map.get("ptp_count_day")==null? "" :map.get("ptp_count_day")+"");
 	 		 					}
 	 		 					
 	 	 		 					HibernateTemplateEx.getInstance().saveOrUpdate(reportHis);
 	 						}
 	 						
 	 					}
 	 			
 	 					return null;
 	 				}};
 	 			HibernateTemplateEx.getInstance().runInTransaction(callback);
 	 		}
 		
 	    public  String listToString(List<String> stringList){    
 	    	if (stringList==null) {         
 	    		return null;     
 	    		}      
 	    	StringBuilder result=new StringBuilder();     
 	    	boolean flag=false;      
 	    	for (String string : stringList) {    
 	       if (flag) {           
 	    	   result.append(",");         
 	    	   }else {         
 	    		   flag=true;     
 	    		   }           
 	       result.append(string);  
 	       }      
 	    	return result.toString();   
 	    	}
 		private String getRemoteTableName(String tableName) {
 			return tableName + "@" + DBLINK_NAME_INTERFACE;
 		}

 		protected void addMessage(String message) {
 			this.jobTask.addMessages(message);
 		}

 		public String getWorkStatus() {
 			return this.workStatus;
 		}

 		public String getErrorDesc() {
 			return errorDesc;
 		}

 	}




}

