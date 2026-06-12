package workbench.functions.quartz.job;

import workbench.core.services.BeanLoader;
import workbench.core.services.IBeanLoader;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class JobScheduler {
	//public static final String BEAN_DEFAULT_JOB_SCHEDULER = "defaultJobScheduler";
	
	public static final String DEFAULT_JOB_SCHEDULER = "default";
	public static final String PERSIST_JOB_SCHEDULER = "persist";
	
	public static final String JOB_SCHEDULER_POSTFIX = "JobScheduler";
	
	static IBeanLoader _loader = BeanLoader.postfix(JOB_SCHEDULER_POSTFIX);
	
	public static IJobScheduler getInstance(){
		return getInstance(DEFAULT_JOB_SCHEDULER);
	}
	
	public static IJobScheduler getInstance(String name){
		IJobScheduler sched = (IJobScheduler)_loader.getBean(name);
		if(sched == null)
			throw Exceptions.code("wf.err_no_job_scheduler").param(name);
		sched.setName(name);
		return sched;
	}
	
	public static void schedule(JobDescriptor jd){
		getInstance(jd.getSchedulerName()).schedule(jd);
	}
}