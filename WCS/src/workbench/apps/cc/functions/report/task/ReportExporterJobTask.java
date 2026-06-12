package workbench.apps.cc.functions.report.task;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;

import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.Report;
import workbench.functions.quartznew.JobTask;
import workbench.functions.report.services.ReportBatchManager;

public class ReportExporterJobTask extends JobTask {

	public void run(JobExecutionContext context) throws Exception {
		try {
			List list = getBizDates();
			Map updateMap = ReportBatchManager.getInstance().executeReportExport(this.getPreBizDate(),list);
			save(updateMap);
		} catch (Exception e) {
			this.addMessage("Error!Produce report Error");
			e.printStackTrace();
		    throw e;
		}
	}

	public void rollBack(JobExecutionContext context) throws Exception {
		//this.addMessage("报表文件导出出错！");

	}
	private void save(final Map updateMap) throws Exception{
		getJobHibernateTemplate().runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(Session session) throws HibernateException {
				Iterator it = updateMap.keySet().iterator();
				while(it.hasNext()) {
					String reportNbr = (String)it.next();
					Report report =(Report) updateMap.get(reportNbr);
					report.setIsSuccess(new Integer(1));
					EntityManager.getInstance().saveOrUpdate(report);
				}
				return null;
			}
		});
		updateMap.clear();
		HibernateTemplateEx.getInstance().clear();
	}

}
