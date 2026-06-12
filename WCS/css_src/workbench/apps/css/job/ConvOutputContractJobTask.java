package workbench.apps.css.job;

import org.quartz.JobExecutionContext;

import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;

public class ConvOutputContractJobTask extends JobTask {

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		String sql = "UPDATE TFS_SPECIAL_CONTRACT SET VALID_FLAG = 'N' WHERE SPECIAL_CODE = 'CV' AND VALID_FLAG = 'Y'";
		JdbcTemplateEx.getInstance().update(sql);
	}

}
