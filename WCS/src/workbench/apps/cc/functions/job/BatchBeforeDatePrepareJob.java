/**
 * 
 */
package workbench.apps.cc.functions.job;


import org.quartz.JobExecutionContext;

import workbench.core.model.ds.EnumLoader;
import workbench.functions.quartznew.BatchJobControlUtil;
import workbench.functions.quartznew.JobTask;
import workbench.functions.reui.helper.DroolsHelper;

/**
 * @author WangTao
 * @date 2010-10-09
 * 
 */
public class BatchBeforeDatePrepareJob extends JobTask {
	public void run(JobExecutionContext context) throws Exception {
		
		if (!BatchJobControlUtil.beforeDateSwitchCheck()) {
			addMessage("Error: Before Date Job isn't finish.");
			throw new Exception("Error: Before Date Job isn't finish.");
		}
		BatchJobControlUtil.updateStatus(BatchJobControlUtil.BEFORE_DATE_SWITCH_JOB_RUNNING);
		
		addMessage("Preparing");
		addMessage("Deploying Rules");
		DroolsHelper.deployAll();
		addMessage("Clearing cache");
		EnumLoader.getInstance().clearCache();
		Thread.sleep(1000*10);
	}

	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#rollBack(org.quartz.JobExecutionContext)
	 */
	public void rollBack(JobExecutionContext context) throws Exception {

	}

	
	 
}
