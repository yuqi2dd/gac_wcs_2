package workbench.apps.cc.functions.job;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.quartz.JobExecutionContext;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;

public class SsOutScoreJob extends JobTask {
	
	@Override
	public void run(JobExecutionContext context) throws Exception {
		
		//Step 1: delete data in ss_out_score 3 days ago
		Date currBizDate = DateUtils.getBusinessDate("0001");
		if (currBizDate == null) {
			addMessage("Job failed, can't get current business date.");
			return;
		}
		java.sql.Date dateToDel = new java.sql.Date(currBizDate.getTime() - 3*24*60*60*1000);
		SQL sqlToDelete = SQL.begin().sql("delete from ss_out_score where record_date <= ?", dateToDel).end();
		JdbcTemplateEx.getInstance().update(sqlToDelete);
		
		//Setp2: check whether to update score
		SQL sqlToCheck = SQL.begin().sql("select is_ready from ss_out_control where bizdate = ?",currBizDate).end();
		List<Map<String, Object>> flagList = JdbcTemplateEx.getInstance().find(sqlToCheck);
		if (flagList == null || flagList.size() <= 0) {
			addMessage("No data to update today.");
			return;
		}
		String toUpdate = (String)(flagList.get(0).get("IS_READY"));
		if ("Y".equals(toUpdate)) {
			//Step 3, update score to cm_case_sum
			SQL sqlToUpdate = SQL.begin().sql("update cm_case_sum ccs set ccs.case_rule_score=(select outscore from ss_out_score sos ")
										.sql("where ccs.case_acctbank = sos.custbank and ccs.custnbr = sos.custnbr and date(sos.record_date) =?) ", currBizDate)
										.sql("where exists (select 1 from ss_out_score b where ccs.case_acctbank = b.custbank and ccs.custnbr = b.custnbr and date(b.record_date) = ? )", currBizDate)
									    .end();
			int count = JdbcTemplateEx.getInstance().update(sqlToUpdate);
			addMessage(count + " records have been updated.");
			addMessage("Job execeuted successfully.");
			return;
		} else {
			addMessage("Job finished, loading data not completed, no need to update today.");
			return;
		}
	}
	
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		
	}

}
