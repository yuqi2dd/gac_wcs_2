package net.atos.wcs.batch.oddata;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;

import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import com.atos.batch.BatchRunListener;

public class UpdateCaseJob extends JobTask implements GacBatchConstants {
	private static JdbcTemplateEx jdbcTemplateEx = null;

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
	}

	public void updateData(ApplicationContext ctx) throws Exception {
		this.setSeq(2062);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_UPDATE_CASE);
		this.setTaskName(GacBatchConstants.JOB_UPDATE_CASE);

		if (jdbcTemplateEx == null) {
			jdbcTemplateEx = (JdbcTemplateEx) ctx.getBean("jdbcTemplateEx");
		}

		// System.out.println("111111StartUpdateData");
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_UPDATE_CASE, SchedulerConstant.JOB_STATUS_RUNNING, "1");

		run(null);

		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_UPDATE_CASE, SchedulerConstant.JOB_STATUS_STOPPED, "2");
	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		// System.out.println("2222222StartRun");

		if (GacBatchHandler.isHoliday()) {
			this.addMessage("今日为节假日，不执行该任务！");
			return;
		} else {
			// System.out.println("3333333333不是节假日开始执行");
		}

		try {
			SQL updateSql = SQL.begin()
					.sql("update cm_case_sum t set t.gap_cost_ind = 'N' where t.overdue_dd >(SELECT t.param_value  FROM sm_system_param t where t.param_name = 'MAX_DUE_DAYS')")
					.end();

			// System.out.println("updateSql:" + updateSql);

			int updateNum = jdbcTemplateEx.update(updateSql);
			System.out.println("共更新" + updateNum + "条案件的GAP标识为N.");
			this.addMessage("实际更新案件GAP标识为N的数量: " + (updateNum));

			updateSql = SQL.begin()
					.sql("update cm_case_sum t set t.gap_cost_ind = 'Y' where t.overdue_dd <=(SELECT t.param_value  FROM sm_system_param t where t.param_name = 'MAX_DUE_DAYS')")
					.end();

			// System.out.println("updateSql:" + updateSql);

			int updateNum2 = jdbcTemplateEx.update(updateSql);
			System.out.println("共更新" + updateNum2 + "条案件的GAP标识为Y.");
			this.addMessage("实际更新案件GAP标识为Y的数量: " + (updateNum2));

		} catch (Exception e) {
			this.addMessage("更新案件GAP标识出错，错误内容： " + e.getMessage());
			throw e;
		}

	}
}
