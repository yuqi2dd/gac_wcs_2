package workbench.apps.cc.functions.kpi;

import org.quartz.JobExecutionContext;

import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;

public class UpdateCaseUser4KPIJobTask extends JobTask  {
	private UpdateAcctInforOfKpiHandler updateAcctInforOfKpiHandler;
	public void run(JobExecutionContext context) throws Exception {
		JdbcTemplateEx.getInstance().update(SQLMapService.getSQLByName("UpdateCasePrevInfo"));
	}
	
	public void rollBack(JobExecutionContext context) throws Exception {
		
	}

	public UpdateAcctInforOfKpiHandler getUpdateAcctInforOfKpiHandler() {
		return updateAcctInforOfKpiHandler;
	}

	public void setUpdateAcctInforOfKpiHandler(
			UpdateAcctInforOfKpiHandler updateAcctInforOfKpiHandler) {
		this.updateAcctInforOfKpiHandler = updateAcctInforOfKpiHandler;
	}
}
