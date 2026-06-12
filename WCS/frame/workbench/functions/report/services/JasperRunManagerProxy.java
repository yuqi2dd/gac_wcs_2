/**
 * Created on 2007-8-17
 * Copyright Atos Origin. All rights reserved.
 *
 */
package workbench.functions.report.services;

import java.sql.Connection;
import java.util.Map;

import javax.sql.DataSource;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JasperRunManager;

import org.apache.log4j.Logger;
import org.springframework.jdbc.datasource.DataSourceUtils;

import workbench.core.services.BeanLoader;

/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-8-17
 */
public abstract class JasperRunManagerProxy {
	static Logger logger = Logger.getLogger(JasperRunManagerProxy.class);

	public static byte[] runReportToPdf(JasperReport jasperReport, Map params)
			throws JRException {
		DataSource dataSource = null;
		Connection conn = null;
		byte[] result = null;
		try {
			dataSource = (DataSource) BeanLoader.getBean(DataSource.class);
			conn = DataSourceUtils.getConnection(dataSource);
			result = JasperRunManager
					.runReportToPdf(jasperReport, params, conn);
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Jasper database error", ex);
		} finally {
			if (null != dataSource && null != conn) {
				DataSourceUtils.releaseConnection(conn, dataSource);
			}
		}
		return result;
	}

}
