package net.atos.wcs.batch.oddata;

import java.util.Calendar;
import java.util.Date;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;

import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.entities.generated.JobTaskInfo;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import com.atos.batch.BatchRunListener;

public class ResetCaseJob extends JobTask implements GacBatchConstants {

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void resetCase(ApplicationContext ctx){
		Calendar calStart = Calendar.getInstance();
		
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		Date bizDate = wcsCutOver.getCurrDate();
		HibernateTemplateEx templateEx = (HibernateTemplateEx) ctx
				.getBean("hibernateTemplateEx");
		JdbcTemplateEx jdbcTemplate = (JdbcTemplateEx) ctx
				.getBean("jdbcTemplateEx");
		
		
		this.setSeq(2061);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_RESET_CASE);
		this.setTaskName(GacBatchConstants.JOB_RESET_CASE);
		
		JobTaskInfo jobTaskInfo = BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_RESET_CASE,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		
		boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(
				JOB_RESET_CASE, bizDate);

		if (runFlag) {
			this.addMessage("当日任务已处理,忽略跳过!");
			jobTaskInfo.setStopTime(new Date());
			jobTaskInfo.setStatus(JOB_STATUS_STOPPED);
			templateEx.saveOrUpdate(jobTaskInfo);
			templateEx.flush();
			return;
		}
		if(GacBatchHandler.isHoliday()){
			this.addMessage("今日为节假日，不执行该任务！");
			jobTaskInfo.setStopTime(new Date());
			jobTaskInfo.setStatus(JOB_STATUS_STOPPED);
			templateEx.saveOrUpdate(jobTaskInfo);
 			return;
		}		
		
		SQL querySql = SQL.begin().sql("SELECT COUNT(1) AS COUNT_NUMBER FROM CM_CASE_SUM CCS WHERE exists (SELECT 1 FROM GAC_COLLECT_CONTRACT TCC WHERE CCS.CONTRACT_ID = TCC.CONTRACT_ID and TCC.SME_FLAG='N' ) AND CCS.OUTPUT_DATE IS NOT NULL").end();
		int queryNum = jdbcTemplate.queryForInt(querySql.getText());
		this.addMessage("零售需要处理案件数量: " + queryNum);
		SQL updateSql = SQL.begin().sql("UPDATE CM_CASE_SUM CCS SET INPUT_DATE = (SELECT CURR_DATE FROM SM_CUTOVER WHERE CASE_TYPE_ID = '0001' ), OUTPUT_DATE = NULL, UPDATE_FLAG = 'A', DISPLAY_FLAG = 'Y', COLLECT_SEQ = COLLECT_SEQ + 1, OUTSOURCE_LITIGA_FLAG = 'N', ")
				.sql(" (CCS.REASON_CODE,CCS.SPECIAL_CODE) = ")
				.sql("(SELECT TCC.REASON_CODE,TCC.SPECIAL_CODE FROM GAC_COLLECT_CONTRACT TCC WHERE CCS.CONTRACT_ID = TCC.CONTRACT_ID and TCC.SME_FLAG='N' and rownum=1)  ")
				.sql(" WHERE exists ( SELECT 1 FROM GAC_COLLECT_CONTRACT TCC WHERE CCS.CONTRACT_ID = TCC.CONTRACT_ID and TCC.SME_FLAG='N' ) AND CCS.OUTPUT_DATE IS NOT NULL").end();
	
		int updateNum = jdbcTemplate.update(updateSql);
		this.addMessage("零售实际处理案件数量: " + updateNum);
		
		SQL smequerySql = SQL.begin().sql("SELECT COUNT(1) AS COUNT_NUMBER FROM CM_CASE_SUM CCS WHERE exists (SELECT 1 FROM GAC_COLLECT_CONTRACT TCC WHERE CCS.UNION_CERTIFICATE = TCC.UNION_CERTIFICATE and TCC.SME_FLAG='Y' ) AND CCS.OUTPUT_DATE IS NOT NULL").end();
		int smequeryNum = jdbcTemplate.queryForInt(smequerySql.getText());
		this.addMessage("SME需要处理案件数量: " + smequeryNum);
		SQL smeupdateSql = SQL.begin().sql("UPDATE CM_CASE_SUM CCS SET INPUT_DATE = (SELECT CURR_DATE FROM SM_CUTOVER WHERE CASE_TYPE_ID = '0001' ), OUTPUT_DATE = NULL, UPDATE_FLAG = 'A', DISPLAY_FLAG = 'Y', COLLECT_SEQ = COLLECT_SEQ + 1, OUTSOURCE_LITIGA_FLAG = 'N', ")
				.sql(" (CCS.REASON_CODE,CCS.SPECIAL_CODE) = ")
				.sql("(SELECT TCC.REASON_CODE,TCC.SPECIAL_CODE FROM GAC_COLLECT_CONTRACT TCC WHERE CCS.UNION_CERTIFICATE = TCC.UNION_CERTIFICATE and TCC.SME_FLAG='Y' and rownum=1)  ")
				.sql(" WHERE exists ( SELECT 1 FROM GAC_COLLECT_CONTRACT TCC WHERE CCS.UNION_CERTIFICATE = TCC.UNION_CERTIFICATE and TCC.SME_FLAG='Y' ) AND CCS.OUTPUT_DATE IS NOT NULL").end();
	
		int smeupdateNum = jdbcTemplate.update(smeupdateSql);
		this.addMessage("SME实际处理案件数量: " + smeupdateNum);
		//更新批次任务状态
		jobTaskInfo.setStopTime(new Date());
		jobTaskInfo.setStatus(JOB_STATUS_STOPPED);
		templateEx.saveOrUpdate(jobTaskInfo);

		Calendar calEnd = Calendar.getInstance();

		BatchRunListener.updateGacDataTaskLog(templateEx, JOB_RESET_CASE, bizDate, calStart, calEnd, JOB_RESET_CASE);
	}
	
	@Override
	public void run(JobExecutionContext context) throws Exception {
		if(GacBatchHandler.isHoliday()){
 			this.addMessage("今日为节假日，不执行该任务！");
 			return;
		}
		SQL querySql = SQLMapService.getSQLClassByName(SQL_BATCH_RESET_CASE_QUERY);
		int queryNum = JdbcTemplateEx.getInstance().queryForInt(querySql.getText());
		this.addMessage("需要处理案件数量: " + queryNum);
		SQL updateSql = SQLMapService.getSQLClassByName(SQL_BATCH_RESET_CASE_HANDLE);
		int updateNum = JdbcTemplateEx.getInstance().update(updateSql);
		this.addMessage("实际处理案件数量: " + updateNum);
	}

	protected void addMessage(String message) {
		super.addMessage(message);
	}

}
