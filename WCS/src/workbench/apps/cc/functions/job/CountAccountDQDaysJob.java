package workbench.apps.cc.functions.job;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;

import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;


public class CountAccountDQDaysJob extends JobTask
{
	Logger logger = Logger.getLogger( CountAccountDQDaysJob.class );
	public void run(JobExecutionContext context) throws Exception{
		logger.info("CountAccountDQDaysJob Begin....");
		JdbcTemplateEx.getInstance().callProc("countDelinquentDays",null);
		logger.info("CountAccountDQDaysJob End Successfully");
	}

	public void rollBack(JobExecutionContext context) throws Exception{
		
	}

}
