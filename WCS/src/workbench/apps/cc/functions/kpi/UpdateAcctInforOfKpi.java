package workbench.apps.cc.functions.kpi;

import java.util.List;

import org.quartz.JobExecutionContext;

import workbench.functions.quartznew.JobTask;

public class UpdateAcctInforOfKpi extends JobTask  {
	private UpdateAcctInforOfKpiHandler updateAcctInforOfKpiHandler;
	public void run(JobExecutionContext context) throws Exception {
		List rePatmentCase = updateAcctInforOfKpiHandler.selectRePaymentCase();
		if(rePatmentCase!=null&&rePatmentCase.size()>0){
			updateAcctInforOfKpiHandler.startUpdate(rePatmentCase);
		}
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
