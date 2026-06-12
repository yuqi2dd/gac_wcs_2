package workbench.functions.common.web.servlet;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;

import net.atos.wcs.batch.GacBatchHandler;
import net.atos.wcs.taskstat.TaskDataStatManager;

import org.quartz.SchedulerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.web.context.ContextLoaderServlet;
import org.springframework.web.context.WebApplicationContext;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.core.services.IBeanLoader;
import workbench.entities.generated.CutOver;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartznew.SchedulerMonitorService;
import workbench.functions.quartznew.SchedulerService;
import workbench.functions.reui.helper.DroolsHelper;

import java.util.List;

public class WorkbenchContextLoaderServlet extends ContextLoaderServlet
{

	private static final Logger logger = LoggerFactory.getLogger(WorkbenchContextLoaderServlet.class);
	private static ServletContext workbenchServletContext;

	/**
	 *
	 */
	private static final long serialVersionUID = -7633031429837525832L;
	static ApplicationContext context;
	static{
		BeanLoader.registerBeanLoader(new IBeanLoader(){
			public Object getBean(String name){
				return WorkbenchContextLoaderServlet.getBean(name);
			}
			public boolean containsBean(String name){
				return context.containsBean(name);
			}
		});
	}

	public void init() throws ServletException {
		super.init();
		context = (ApplicationContext) getServletContext().getAttribute
			(WebApplicationContext.ROOT_WEB_APPLICATION_CONTEXT_ATTRIBUTE);
		setWorkbenchServletContext(getServletContext());

		// 检查4个数据库数据源连接
		//validateAllDatabaseConnections();

		try{
			initSystem();
//			JobScheduler.getInstance(JobScheduler.DEFAULT_JOB_SCHEDULER).start();
//			JobScheduler.getInstance(JobScheduler.PERSIST_JOB_SCHEDULER).start();
			TaskDataStatManager.getInstance();
//			RuleManager.getInstance();
		}catch(Exception e){
			e.printStackTrace();
			throw Exceptions.source(e);
		}
	}

	/**
	 * 验证所有4个数据库数据源的连接
	 * 如果任意一个连接失败，则抛出异常终止启动
	 */
	private void validateAllDatabaseConnections() throws ServletException {
		logger.info("开始验证数据库连接...");

		try {
			// 1. 验证主数据库连接 (hibernateTemplateEx)
			logger.info("验证主数据库连接...");
            CutOver cutOver = (CutOver) HibernateTemplateEx.getInstance().find("from CutOver where caseTypeId ='0001'").get(0);
            logger.info("当前业务日期(current): " + cutOver.getCurrDate()
                + ", 上一业务日期(pre): " + cutOver.getPreDate()
                + ", 下一业务日期(next): " + cutOver.getNextDate());
            logger.info("主数据库连接验证成功");

			// 2. 验证备份数据库连接 (hibernateTemplateExBackup)
			logger.info("验证备份数据库连接...");
			HibernateTemplateEx.getInstanceBackup().find("from CutOver");
			logger.info("备份数据库连接验证成功");

			// 3. 验证WCS MD数据库连接 (hibernateTemplateExWcsMd)
			logger.info("验证WCS MD数据库连接...");
			HibernateTemplateEx.getInstanceWcsMd().find("from CutOver");
			logger.info("WCS MD数据库连接验证成功");

			// 4. 验证WCS MD备份数据库连接 (hibernateTemplateExWcsMdBackup)
			logger.info("验证WCS MD备份数据库连接...");
			HibernateTemplateEx.getInstanceWcsMdBackUp().find("from CutOver");
			logger.info("WCS MD备份数据库连接验证成功");

			logger.info("所有数据库连接验证完成！");

		} catch (Exception e) {
			String errorMsg = "数据库连接验证失败，系统启动终止: " + e.getMessage();
			logger.error(errorMsg, e);

			// 抛出ServletException终止启动
			throw new ServletException(errorMsg, e);
		}
	}

	public static void initSystem() throws SchedulerException, IllegalArgumentException, InstantiationException, IllegalAccessException, ClassNotFoundException {
		SchedulerService.getInstance();
		//TaskStatManager.getInstance();
		TaskDataStatManager.getInstance();
		DroolsHelper.deployAll();
		//BeanLoader.getBean(ClearWebCache.class);
		BeanLoader.getBean(SchedulerMonitorService.class);//in case of bean defined, and auto schedule by the web container ability.
		GacBatchHandler.checkInterfaceDb();
	}

	public static Object getBean(String name)
	{
		return context.getBean(name);
	}

	public static ApplicationContext getContext() {
		return context;
	}

	public static void setContext(ApplicationContext context) {
		WorkbenchContextLoaderServlet.context = context;
	}

	public static ServletContext getWorkbenchServletContext() {
		return workbenchServletContext;
	}

	public static void setWorkbenchServletContext(
			ServletContext workbenchServletContext) {
		WorkbenchContextLoaderServlet.workbenchServletContext = workbenchServletContext;
	}
}
