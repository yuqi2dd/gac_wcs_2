/**
 * Created on 2007-8-16
 * Copyright Atos Origin. All rights reserved.
 *
 */
package workbench.functions.report.services;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

import javax.sql.DataSource;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

import org.apache.log4j.Logger;
import org.hibernate.Session;
import org.springframework.jdbc.datasource.DataSourceUtils;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;

/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-8-16
 */
public abstract class JasperFillManagerProxy {
	static Logger logger = Logger.getLogger(JasperFillManagerProxy.class);

	public static JasperPrint fillReport(JasperReport report, Map params)
			throws JRException {

		DataSource dataSource = null;
		Connection conn = null;
		JasperPrint print = null;
		try {
			dataSource = (DataSource) BeanLoader.getBean(DataSource.class);
			conn = DataSourceUtils.getConnection(dataSource);
			print = JasperFillManager.fillReport(report, params, conn);
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Jasper database error", ex);
		} finally {
			if (null != dataSource && null != conn) {
				DataSourceUtils.releaseConnection(conn, dataSource);
			}
		}
		return print;
	}


	/**
	 * 批次不能用BeanLoader
	 * @param report
	 * @param params
	 * @return
	 * @throws JRException
	 */
	public static JasperPrint fillReportJdbcTemplateEx(JasperReport report, Map params)
			throws JRException {
		DataSource dataSource = null;
		Connection conn = null;
		JasperPrint print = null;
		try {
			dataSource = JdbcTemplateEx.getInstance().getDataSource();
			conn = DataSourceUtils.getConnection(dataSource);
			print = JasperFillManager.fillReport(report, params, conn);
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Jasper database error", ex);
		} finally {
			if (null != dataSource && null != conn) {
				DataSourceUtils.releaseConnection(conn, dataSource);
			}
		}
		return print;
	}

}
