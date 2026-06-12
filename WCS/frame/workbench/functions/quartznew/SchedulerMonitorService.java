package workbench.functions.quartznew;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Properties;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.SchedulerException;

import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.utils.DateUtils;
import workbench.utils.PropertiesFileUtil;

public class SchedulerMonitorService {
	private static final int CHECKING_PERIOD = 1000*5;
	private static Logger logger = Logger.getLogger(SchedulerMonitorService.class);
	private StandAloneSchedulerService schedulerService;
	public StandAloneSchedulerService getSchedulerService() {
		return schedulerService;
	}
	public void setSchedulerService(StandAloneSchedulerService schedulerService) {
		this.schedulerService = schedulerService;
	}
	public void monitorJobStatus() throws UnknownHostException {

		String hostName = InetAddress.getLocalHost().getHostName();
		Properties props = PropertiesFileUtil.loadProperties("Interface.properties", 5);
		if (!hostName.equalsIgnoreCase(props.getProperty("BATCH_SERVER_HOSTNAME"))) {
			logger.info("机器名称和配置不同，批次程序未启动!");
			return;
		}
		final String initTime = DateUtils.getSysDate("yyMMddHHmmssSSS");
		StandAloneSchedulerService.setRunningMode(true);
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {

			public Object doInHibernate(Session session)
					throws HibernateException {
				schedulerService.validateJobControlStatus();
				return null;
			}
		});
		HibernateTemplateEx.getInstance().clear();
		Thread thread= new Thread(new Runnable(){
			public void run() {
				logger.info("[" + initTime + "] Start monitoring!");
				while(true) {
					try {
						logger.info("[" + initTime + "] Checking!");
						Thread.sleep(CHECKING_PERIOD);
						HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
							public Object doInHibernate(Session session)
									throws HibernateException {
								try {
									schedulerService.checkAndScheduleJob();
								} catch (SchedulerException e) {
									logger.error("", e);
								}
								return null;
							}
						});
						HibernateTemplateEx.getInstance().clear();
					} catch (Exception e) {
						logger.error("", e);
					}
				}
			}
		});
		thread.start();
		logger.warn("Monitor Thread Started!");
	}
}
