package net.atos.wcs.batch.oddata;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.entities.generated.JobTaskInfo;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;

import com.atos.batch.BatchRunListener;

public class SummaryCaseJob extends JobTask implements GacBatchConstants {

	protected final Log logger = LogFactory.getLog(SummaryCaseJob.class);
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	/**
	 * 非web应用调用此函数开始任务
	 * @throws Exception
	 */
	public void summaryCase(ApplicationContext ctx) throws Exception {

		this.setSeq(2081);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_SUMMARY_CASE);
		this.setTaskName(GacBatchConstants.JOB_SUMMARY_CASE);
		
		HibernateTemplateEx templateEx = HibernateTemplateEx.getInstance();

		JobTaskInfo jobTaskInfo = BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_SUMMARY_CASE,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		
		run(null);

		jobTaskInfo.setStopTime(new Date());
		jobTaskInfo.setStatus(JOB_STATUS_STOPPED);
		templateEx.saveOrUpdate(jobTaskInfo);
		templateEx.flush();

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		if(GacBatchHandler.isHoliday()){
 			this.addMessage("今日为节假日，仅执行部分汇总任务！");
		}else{
			this.handleContractBasicInfo();
			this.handleContractOverdueInfo();
			this.handleContractAmtInfo();
			this.handleCustomerInfo();
		}
		
		this.handleCaseInfo();
		this.printScoreCardLog();//用于排查催收评分为空的问题	by wusj 2024-8-22
		//TODO
		//this.handleContractPaidInfo();
	}

	private void printScoreCardLog(){

		SQL sql_id = SQL.begin().sql("SELECT ccs.CONTRACT_ID  FROM CM_CONTRACT_SUM ccs WHERE ccs.SCORE_CARD IS NULL")
				.sql(" AND EXISTS (SELECT 1 FROM cm_case_sum cs WHERE ccs.case_id = cs.case_id")
				.sql(" AND cs.input_date = ( SELECT s.curr_date FROM sm_cutover s WHERE s.case_type_id = '0001'))").end();
		List list_id = JdbcTemplateEx.getInstance().find(sql_id);
		logger.info("======SCORE_CARD check logs start========");
		if(list_id!=null && list_id.size()>0){
			Map resultMap = null;
			String contractId = null;
			for(int i=0; i<list_id.size(); i++){
				resultMap =(Map) list_id.get(i);
				contractId = resultMap.get("CONTRACT_ID").toString();
				logger.info("--the SCORE_CARD is null, CONTRACT_ID=" + contractId);
				SQL sql_count = SQL.begin().sql("SELECT count(*) FROM bl_rtl_con_clt_scr_fact WHERE CONTRACT_ID = ?",contractId).end();
				int count = JdbcTemplateEx.getInstance().findInt(sql_count);
				logger.info("bl_rtl_con_clt_scr_fact totalNum="+ count +", CONTRACT_ID=" + contractId);
				if(count >0){
					SQL sql_detail = SQL.begin().sql("SELECT PERIOD_ID ,TTL_SCR ,to_char(ETL_DATE,'yyyy-MM-dd HH:mm:ss') ETL_DATE FROM bl_rtl_con_clt_scr_fact WHERE TTL_SCR IS NOT NULL AND CONTRACT_ID = ?",contractId).end();
					List list_detail = JdbcTemplateEx.getInstance().find(sql_detail);
					logger.info("bl_rtl_con_clt_scr_fact notNullNum="+ list_detail.size() +", CONTRACT_ID=" + contractId);
					if(list_detail!=null && list_detail.size()>0){
						for(int j=0; j<list_detail.size(); j++){
							resultMap = (Map)list_detail.get(j);
							logger.info("bl_rtl_con_clt_scr_fact detail, CONTRACT_ID=" + contractId + ",PERIOD_ID=" + resultMap.get("PERIOD_ID").toString() + ",TTL_SCR=" + resultMap.get("TTL_SCR").toString() + ",ETL_DATE=" + resultMap.get("ETL_DATE").toString());
						}
					}
				}
			}
		}
		logger.info("======SCORE_CARD check logs end========");
	}
	
	private void handleContractBasicInfo() {

		final CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		this.addMessage("开始更新案件合同基本信息...");
		final  HibernateTemplateEx templateEx = HibernateTemplateEx.getInstance();
		final JdbcTemplateEx jdbcTemplate = JdbcTemplateEx.getInstance();
		final String procName = PROC_UPDATE_CONTRACT_BASIC_INFO;

		Date processingDate = GacBatchHandler.queryCmsDate();
		boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(
				procName+"_Proc", processingDate);

		if (runFlag) {
			this.addMessage("当日更新案件合同基本信息任务已处理,忽略跳过!");
			return;
		}

		HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session)
					throws HibernateException {
				Calendar calStart = Calendar.getInstance();
				
				Date bizDate = wcsCutOver.getCurrDate();
				
				jdbcTemplate.callProc(procName, null);
				
				Calendar calEnd = Calendar.getInstance();
				
				BatchRunListener.updateGacDataTaskLog(templateEx, procName, bizDate, calStart, calEnd, "UPDATE_CONTRACT_BASIC_INFO");
				return null;
			}
		};

		templateEx.runInTransaction(callback);
		this.addMessage("更新案件合同基本信息结束! ");
	}
	
	private void handleContractOverdueInfo() {

		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		final Date bizDate = wcsCutOver.getCurrDate();
		
		
		final HibernateTemplateEx templateEx = HibernateTemplateEx.getInstance();
		final JdbcTemplateEx jdbcTemplate = JdbcTemplateEx.getInstance();
		
		this.addMessage("开始更新案件合同逾期信息...");

		final String procName = PROC_UPDATE_CONTRACT_OVERDUE_INFO;

		Date processingDate = GacBatchHandler.queryCmsDate();
		boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(
				procName+"_Proc", processingDate);

		if (runFlag) {
			this.addMessage("当日更新案件合同逾期信息任务已处理,忽略跳过!");
			return;
		}
		String sql ="UPDATE cm_contract_sum SET RENTAL_TERMS = (SELECT COUNT(1) FROM REPAYMENT_PLAN WHERE CONTRACT_ID = cm_contract_sum.CONTRACT_ID GROUP BY CONTRACT_ID) WHERE DISPLAY_FLAG = 'Y'";
		//jdbcTemplate.execute(sql);
		int n =jdbcTemplate.update(sql);
		this.addMessage("更新RENTAL_TERMS数据："+n);
		
		HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session)
					throws HibernateException {
				Calendar calStart = Calendar.getInstance();
				
				jdbcTemplate.callProc(procName, null);
				
				Calendar calEnd = Calendar.getInstance();
				
				BatchRunListener.updateGacDataTaskLog(templateEx, procName, bizDate, calStart, calEnd, "UPDATE_CONTRACT_OVERDUE_INFO");
				return null;
			}
		};

		templateEx.runInTransaction(callback);
		this.addMessage("更新案件合同逾期信息结束!");
		


	}
	
	private void handleContractAmtInfo() {

		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		final Date bizDate = wcsCutOver.getCurrDate();
		
		
		final HibernateTemplateEx templateEx = HibernateTemplateEx.getInstance();
		final JdbcTemplateEx jdbcTemplate = JdbcTemplateEx.getInstance();
		
		this.addMessage("开始更新案件合同金额信息...");

		final String procName = PROC_UPDATE_CONTRACT_AMT_INFO;

		Date processingDate = GacBatchHandler.queryCmsDate();
		boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(
				procName+"_Proc", processingDate);

		if (runFlag) {
			this.addMessage("当日任务更新案件合同金额信息已处理,忽略跳过!");
			return;
		}

		HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session)
					throws HibernateException {
				
				Calendar calStart = Calendar.getInstance();
				
				jdbcTemplate.callProc(procName, null);
				
				Calendar calEnd = Calendar.getInstance();

				BatchRunListener.updateGacDataTaskLog(templateEx, procName, bizDate, calStart, calEnd, "UPDATE_CONTRACT_AMT_INFO");
				return null;
			}
		};

		templateEx.runInTransaction(callback);
		this.addMessage("更新案件合同金额信息结束! ");
	}

	private void handleCaseInfo(){
		
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		final Date bizDate = wcsCutOver.getCurrDate();
		
		
		final HibernateTemplateEx templateEx = HibernateTemplateEx.getInstance();
		final JdbcTemplateEx jdbcTemplate = JdbcTemplateEx.getInstance();
		
		this.addMessage("开始更新案件信息...");

		final String procName = PROC_UPDATE_CASE_INFO;

		Date processingDate = GacBatchHandler.queryCmsDate();
		boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(
				procName+"_Proc", processingDate);

		if (runFlag) {
			this.addMessage("当日更新案件信息已处理,忽略跳过!");
			return;
		}

		HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session)
					throws HibernateException {
				Calendar calStart = Calendar.getInstance();
				
				jdbcTemplate.callProc(procName, null);
				
				Calendar calEnd = Calendar.getInstance();

				BatchRunListener.updateGacDataTaskLog(templateEx, procName, bizDate, calStart, calEnd, "UPDATE_CASE_INFO");
				return null;
			}
		};

		templateEx.runInTransaction(callback);
		this.addMessage("更新案件信息结束!");

	}

	private void handleCustomerInfo(){
		
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		final Date bizDate = wcsCutOver.getCurrDate();
		
		
		final HibernateTemplateEx templateEx = HibernateTemplateEx.getInstance();
		final JdbcTemplateEx jdbcTemplate = JdbcTemplateEx.getInstance();
		
		this.addMessage("开始更新客户维护信息...");

		final String procName = PROC_UPDATE_CUSTOMER_INFO;

		Date processingDate = GacBatchHandler.queryCmsDate();
		boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(
				procName+"_Proc", processingDate);

		if (runFlag) {
			this.addMessage("当日更新客户维护信息任务已处理,忽略跳过!");
			return;
		}

		HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session)
					throws HibernateException {
				Calendar calStart = Calendar.getInstance();
				
				jdbcTemplate.callProc(procName, null);
				
				Calendar calEnd = Calendar.getInstance();

				BatchRunListener.updateGacDataTaskLog(templateEx, procName, bizDate, calStart, calEnd, "HANDLE_CMS_CUSTOMER_INFO");
				return null;
			}
		};

		templateEx.runInTransaction(callback);
		this.addMessage("更新客户维护信息结束!");
		

	}

	private void handleContractPaidInfo() {

		this.addMessage("开始更新案件合同还款信息...");

		final String procName = PROC_UPDATE_CONTRACT_PAID_INFO;

		Date processingDate = GacBatchHandler.queryCmsDate();
		boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(
				procName, processingDate);

		if (runFlag) {
			this.addMessage("当日任务已处理,忽略跳过!");
			return;
		}

		HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session)
					throws HibernateException {
				JdbcTemplateEx.getInstance().callProc(procName, null);
				return null;
			}
		};

		HibernateTemplateEx.getInstance().runInTransaction(callback);

		this.addMessage("更新案件合同还款信息结束! ");

	}

	protected void addMessage(String message){
		super.addMessage(message);
	}

}
