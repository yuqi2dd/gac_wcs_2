package workbench.apps.css.job.agent;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.core.services.IBeanLoader;
import workbench.functions.common.web.servlet.WorkbenchContextLoaderServlet;

public class AgentProcess implements AgentConstants {

	private static BufferedWriter logger = null;

	public static void main(String[] inputs) throws Exception {

		final ApplicationContext applicationContext = new ClassPathXmlApplicationContext("classpath:applicationContext4Agent.xml");

		BeanLoader.registerBeanLoader(new IBeanLoader() {
			public Object getBean(String name) { return applicationContext.getBean(name); }
			public boolean containsBean(String name) { return applicationContext.containsBean(name); }
		});

		WorkbenchContextLoaderServlet.setContext(applicationContext);

		reloadLogger();

		while (true) {

			Thread.sleep(1000L * 5);

			List<?> list = JdbcTemplateEx.getInstance().queryForList("select * from tmp_agent_log where valid_flag = 'Y'");

			if (list.isEmpty()) continue;

			AgentWorker.handleRecord((Map<?, ?>) list.get(0));

		}

	}

	private static void reloadLogger() throws IOException {
		File file = new File(FILE_PATH_LOG);
		if (logger == null)
			logger = new BufferedWriter(new FileWriter(file, true));
		if (file.length() / 1024 / 1024 > 10) {
			logger.flush();
			logger.close();
			String time = new SimpleDateFormat("yyMMddHHmmss").format(new Date());
			file.renameTo(new File(file.getPath() + "." + time + ".bak"));
			logger = new BufferedWriter(new FileWriter(file, true));
		}
	}

	public static void logger(String message, boolean dateFlag) throws IOException {
		reloadLogger();
		String time = new SimpleDateFormat("yy-MM-dd HH:mm:ss").format(new Date());
		logger.write(dateFlag ? time + " " + message + "\r\n" : message + "\r\n");
		logger.flush();
		System.out.println(message);
	}

	public static String getRecordKey(Map<?, ?> record) {
		Timestamp timestamp = (Timestamp) record.get("record_time");
		return getRecordKey(timestamp);
	}

	public static String getRecordKey(Date time) {
		return new SimpleDateFormat(PATTERN_TIME).format(time);
	}

}
