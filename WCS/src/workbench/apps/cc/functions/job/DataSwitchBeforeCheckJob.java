/**
 * 
 */
package workbench.apps.cc.functions.job;


import org.quartz.JobExecutionContext;

import workbench.functions.quartznew.JobTask;

/**
 * @author linhai
 * 
 */
public class DataSwitchBeforeCheckJob extends JobTask {
	public void run(JobExecutionContext context) throws Exception {
	}

	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#rollBack(org.quartz.JobExecutionContext)
	 */
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	
	 
}
