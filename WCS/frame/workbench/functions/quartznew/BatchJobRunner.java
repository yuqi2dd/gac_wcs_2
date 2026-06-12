package workbench.functions.quartznew;

import java.net.UnknownHostException;

import org.apache.log4j.Logger;
import org.quartz.SchedulerException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import workbench.core.services.BeanLoader;
import workbench.core.services.IBeanLoader;
import workbench.functions.common.web.servlet.WorkbenchContextLoaderServlet;

public class BatchJobRunner {
	
	private static Logger logger = Logger.getLogger(BatchJobRunner.class);
	
	public static void main(String[] args) throws IllegalArgumentException, SchedulerException, InstantiationException, IllegalAccessException, ClassNotFoundException, UnknownHostException {
		initContext();
		//取消批次侦听
		//monitorJobStatus();
	}

	private static void monitorJobStatus() throws UnknownHostException {
		SchedulerMonitorService schedulerMonitorService = (SchedulerMonitorService) BeanLoader.getBean(SchedulerMonitorService.class);
		schedulerMonitorService.monitorJobStatus();
	}

	private static void initContext() throws IllegalArgumentException, SchedulerException, InstantiationException, IllegalAccessException, ClassNotFoundException {
		final ApplicationContext applicationContext= new ClassPathXmlApplicationContext("classpath:applicationContext4StandaloneBatch.xml");
		BeanLoader.registerBeanLoader(new IBeanLoader() {
			public Object getBean(String name) {
				return applicationContext.getBean(name);
			}

			public boolean containsBean(String name) {
				return applicationContext.containsBean(name);
			}
		});

		logger.debug(" registerWorkbenchContext ");
		WorkbenchContextLoaderServlet.setContext(applicationContext);
		WorkbenchContextLoaderServlet.initSystem();
		logger.debug(" initialize WorkbenchContextLoaderServlet's context");
		logger.info("Batch Job Runner started successfully");
	}

}
