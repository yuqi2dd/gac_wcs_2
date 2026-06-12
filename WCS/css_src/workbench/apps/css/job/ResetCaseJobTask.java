package workbench.apps.css.job;

import org.quartz.JobExecutionContext;

import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;

public class ResetCaseJobTask extends JobTask implements TfsBatchConstants {

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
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
