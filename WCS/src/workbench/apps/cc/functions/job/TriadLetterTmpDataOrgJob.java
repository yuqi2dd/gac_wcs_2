package workbench.apps.cc.functions.job;

import java.util.Calendar;
import java.util.Date;

import org.quartz.JobExecutionContext;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;

public class TriadLetterTmpDataOrgJob extends JobTask {
	

	@Override
	public void run(JobExecutionContext context) throws Exception {
		
		//Step 1 -- delete data 3 biz days ago
		Calendar cal = DateUtils.getBusinessCalendar("0001");
		if (cal == null) {
			addMessage("Job failed, can't get current business date.");
			return;
		}
		cal.set(Calendar.MILLISECOND, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.HOUR, 0);
		
		Date dateToGetData = cal.getTime();
		
		cal.add(Calendar.DATE, -3);
		Date dateToDel = cal.getTime();
		
		SQL sqlToDelete = SQL.begin()
							.sql("delete from TMP_TRIAD_LETTER_ACTION where TRIAD_RECORD_DATE < ? ", dateToDel)
							.sql(" or TRIAD_RECORD_DATE = ?", dateToGetData)
							.end();
		JdbcTemplateEx.getInstance().update(sqlToDelete);
		
		//Step 2 -- Put data (letter action related) from CM_TRIAD_RECORD into TMP_TRIAD_LETTER_ACTION
		SQL sqlToStoreData = SQL.begin()
							.sql("insert into tmp_triad_letter_action(case_id,banknbr,acctnbr,custnbr,scenario_id,timed_action_3,triad_record_date) ")
							.sql("select case_id,banknbr,acctnbr,custnbr,scenario_id,timed_action_3,triad_record_date ")
							.sql("from cm_triad_record ")
							.sql("where triad_record_date = ?", dateToGetData)
							.sql(" and (timed_action_3 like 'L%' or timed_action_3 like 'B%')")
							.end();
		int insertCount = JdbcTemplateEx.getInstance().update(sqlToStoreData);
		addMessage(insertCount + " records have been updated.");
		addMessage("Job execeuted successfully.");
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}
}
