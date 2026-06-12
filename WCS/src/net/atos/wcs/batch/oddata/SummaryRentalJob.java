package net.atos.wcs.batch.oddata;

import java.util.Date;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.util.Assert;

import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;

public class SummaryRentalJob extends JobTask implements GacBatchConstants {

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		if(GacBatchHandler.isHoliday()){
 			this.addMessage("今日为节假日，不执行该任务！");
 			return;
		}
		this.handleRentalReport();
		this.validateRentalReport();
	}
	
	private void handleRentalReport() {

		this.addMessage("开始处理合同账户分期信息...");

		final String procName = PROC_HANDLE_RENTAL_REPORT;

		Date processingDate = GacBatchHandler.queryCmsDate();
		boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(procName,processingDate);

		if (runFlag) {
			this.addMessage("当日任务已处理,忽略跳过!");
			return;
		}

		HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				JdbcTemplateEx.getInstance().callProc(procName, null);
				return null;
			}
		};

		HibernateTemplateEx.getInstance().runInTransaction(callback);

		this.addMessage("处理合同账户分期信息结束! ");

	}
	
	protected void addMessage(String message){
		super.addMessage(message);
	}

	private void validateRentalReport() {
		//String sql = "select c.contract_id from ( select contract_id, max(overdue_dd_flag) as overdue_dd from gac_rental_report group by contract_id ) tmp, contract c where tmp.contract_id = c.contract_id and tmp.overdue_dd != c.overdue_dd and c.writeoff_flag != 'T'";
		String sql = "select c.contract_id from ( select contract_id, max(overdue_dd_flag) as overdue_dd from gac_rental_report group by contract_id ) tmp, contract c where tmp.contract_id = c.contract_id and tmp.overdue_dd != c.overdue_dd";
		Assert.isTrue(JdbcTemplateEx.getInstance().queryForList(sql).size() == 0, "OverdueDD Error!");
	}

}
