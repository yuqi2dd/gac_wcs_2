/*
 * Created on Sep 29, 2004
 */
package workbench.functions.quartznew;

import org.quartz.JobDetail;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.FileSystemXmlApplicationContext;

/**
 * @author robh
 */
public class SimpleSpringQuartzIntegrationExample {

	public static void toBeDel(String[] args) throws SchedulerException {
		ApplicationContext ctx = new FileSystemXmlApplicationContext(
				"/src/spring_quartz_new.xml");

		Scheduler scheduler = (Scheduler) ctx.getBean("schedulerFactory");
		JobDetail job = (JobDetail) ctx.getBean("otherJob3");
		System.out.println(job.getName());
		job.setName("otherJob3");
		
		Trigger trigger = (Trigger) ctx.getBean("cronTrigger");
		
		job.getJobDataMap().put("message", "This is another message");
//		Trigger trigger = new SimpleTrigger("simpleTrigger",
//				Scheduler.DEFAULT_GROUP, new Date(), null,
//				0, 3000);
		scheduler.scheduleJob(job, trigger);

	}
}
