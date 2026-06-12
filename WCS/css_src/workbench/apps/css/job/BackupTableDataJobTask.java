package workbench.apps.css.job;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;

import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;

public class BackupTableDataJobTask extends JobTask {

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		this.handleTable("tfs_rental_report", "tfs_rental_report_lastday");
	}

	private void handleTable(final String fromTable, final String toTable) {
		HibernateRunnable runnable = new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				String delete = "truncate table " + toTable;
				JdbcTemplateEx.getInstance().execute(delete);
				String insert = "insert /* + append */ into " + toTable + " select * from " + fromTable;
				JdbcTemplateEx.getInstance().execute(insert);
				return null;
			}
		};
		HibernateTemplateEx.getInstance().runInTransaction(runnable);
	}

}
