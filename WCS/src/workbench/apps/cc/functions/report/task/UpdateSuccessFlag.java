package workbench.apps.cc.functions.report.task;

import java.util.Iterator;
import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;

import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.Report;
import workbench.functions.quartznew.JobTask;
import workbench.functions.report.services.ReportHandler;

public class UpdateSuccessFlag extends JobTask{

	public void run(JobExecutionContext context) throws Exception {
		List updateList = ReportHandler.getInstance().findReportIsExport();
		save(updateList);
		
	}

	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}
	
	private void save(final List updateList) throws Exception{
		getJobHibernateTemplate().runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(Session session) throws HibernateException {
				Iterator it = updateList.iterator();
				while(it.hasNext()) {
					Report report=(Report)it.next();
					report.setIsSuccess(new Integer(0));
					EntityManager.getInstance().saveOrUpdate(report);
				}
				return null;
			}
		});
		updateList.clear();
		HibernateTemplateEx.getInstance().clear();
	}

}
