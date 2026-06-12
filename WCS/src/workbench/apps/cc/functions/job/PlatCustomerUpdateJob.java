package workbench.apps.cc.functions.job;

import org.quartz.JobExecutionContext;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;

public class PlatCustomerUpdateJob extends JobTask {
	
	@Override
	public void run(JobExecutionContext context) throws Exception {
		
		SQL sqlToInit = SQL.begin()
						   .sql("update cm_case_sum set PLAT_CARD_FLAG = 'N'")
						   .end();
		int caseCount = JdbcTemplateEx.getInstance().update(sqlToInit);
		addMessage(caseCount + " cases total.");
		SQL sqlToUpdate = SQL.begin()
							 .sql("update cm_case_sum set PLAT_CARD_FLAG = 'Y' ")
							 .sql("where (CASE_CUSTIDTYPE,CASE_CUSTIDNBR) in (select CUSTIDTYPE,CUSTIDNBR from cm_plat_cust)")
							 .end();
		int count = JdbcTemplateEx.getInstance().update(sqlToUpdate);
		addMessage(count + " records have been updated.");
		addMessage("Job execeuted successfully.");
		return;
	} 
	
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		
	}

}
