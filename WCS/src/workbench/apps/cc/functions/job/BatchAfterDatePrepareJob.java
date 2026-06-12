/**
 * 
 */
package workbench.apps.cc.functions.job;


import org.quartz.JobExecutionContext;

import workbench.core.model.ds.EnumLoader;
import workbench.functions.quartznew.JobTask;
import workbench.functions.reui.helper.DroolsHelper;
import workbench.utils.DateUtils;

/**
 * @author WangTao
 * @date 2010-10-09
 * 
 */
public class BatchAfterDatePrepareJob extends JobTask {
	public void run(JobExecutionContext context) throws Exception {
		addMessage("Preparing Batch");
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
		// TODO Auto-generated method stub

	}

	
	 
}
