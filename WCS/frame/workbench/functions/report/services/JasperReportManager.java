package workbench.functions.report.services;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

import javax.sql.DataSource;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import workbench.core.services.BeanLoader;
import workbench.exceptions.global.exceptions.Exceptions;

public class JasperReportManager implements IReportEngineInterface {

	public String resourcePath;

	private Connection conn;

	public String getResourcePath() {
		return resourcePath;
	}

	public void setResourcePath(String resourcePath) {
		this.resourcePath = resourcePath;
	}

	// *****************************************************************
	// * Defined by Xu Ning *
	// *****************************************************************
	/**
	 * 报表管理器实例化
	 */
	synchronized public static JasperReportManager getInstance() {
		if (BeanLoader.containsBean(JasperReportManager.class)) {
			return (JasperReportManager) BeanLoader
					.getBean(JasperReportManager.class);
		} else {
			return new JasperReportManager();
		}
	}

	/**
	 * 构造函数
	 * 
	 */
	public JasperReportManager() {
	}

	/**
	 * 获取DataSource的链接
	 * 
	 * @return
	 * @throws SQLException
	 * 
	 */
	public Connection getConnection() {
		DataSource dbSource = (DataSource) BeanLoader.getBean(DataSource.class);
		try {
			if (conn == null) {
				
				conn = dbSource.getConnection();
				
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			throw Exceptions.code("could_not_getConnection"+e.getMessage());
			
		}
		return conn;
	}
	
	public void closeConnection(){
		try {
			if(conn!=null)
			conn.close();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * 获取指定的报表jasper文件
	 * 
	 * @return
	 * @throws JRException
	 * @throws JRException
	 * @throws JRException
	 * @throws JRException
	 */
	public JasperReport getJasperReport(String jasperPath) throws JRException {
		JasperReport jasperReport = null;
		jasperReport = (JasperReport) JRLoader.loadObject(jasperPath);
		return jasperReport;
	}

	/**
	 * 对指定报表进行内容填充
	 * 
	 * @return
	 * @throws JRException
	 * @throws JRException
	 * @throws SQLException
	 */
	public JasperPrint getJasperPrinter(String jasperPath, Map params)
			throws JRException {
		JasperPrint jasperPrint = null;
		jasperPrint = JasperFillManager.fillReport(this
				.getJasperReport(jasperPath), params, this.getConnection());
		return jasperPrint;
	}
	// *************************edited by Xu Ning end******************

	// ***************original code by Ren Junhua & Lin Hai************
	/*
	 * private static ReportEntityHandler reportEntityHandler = null;
	 * 
	 * synchronized public static ReportEntityHandler getReportEntityHandler() {
	 * if (reportEntityHandler == null){ reportEntityHandler =
	 * (ReportEntityHandler) BeanLoader.getBean("reportEntityHandler");
	 * 
	 * reportEntityHandler.getAllReportCategory();
	 * reportEntityHandler.getAllReportEntitys();
	 * reportEntityHandler.setVecAllPosition(reportEntityHandler.getAllPositions()); }
	 * if(reportEntityHandler == null) throw
	 * Exceptions.code(JasperReportManager.class +
	 * ".err_missing_reportEntityHandler Setting");
	 * 
	 * return reportEntityHandler; }*?
	 * 
	 * 
	 * /** @param reportEntityHandler The reportEntityHandler to set.
	 */
	/*
	 * public void setReportEntityHandler(ReportEntityHandler
	 * reportEntityHandler) { this.reportEntityHandler = reportEntityHandler; }
	 */

	/*
	 * Get All ReportEntities
	 */
	/*
	 * public List getAllReportEntitys() { return
	 * getReportEntityHandler().getVecReportEntity(); }
	 */
	/*
	 * Get All ReportCategory
	 */

	/*
	 * public List getAllReportCategory() { return
	 * getReportEntityHandler().getVecReportCategory(); } public List
	 * getReportEntityByTypeId(String reportTypeId){ List returnList=new
	 * ArrayList(); List reports=this.getAllReportEntitys(); if(reports!=null &&
	 * reports.size()!=0) for(int i=0;i<reports.size();i++){
	 * if(((Report)reports.get(i)).getReportType().equals(reportTypeId))
	 * returnList.add(reports.get(i)); } return
	 * returnList!=null?returnList:null; }
	 */

	/*
	 * Get Report Entity by reportTypeId
	 */
	/*
	 * private List getReportEntitysByReportTypeId(String reportTypeId) {
	 * 
	 * return getReportEntityHandler().getReportEntitysByReportTypeId(
	 * reportTypeId); }
	 */

	// * Get DBsystem datetime
	/*
	 * private Object getDBSystemtime(){ return
	 * getReportEntityHandler().getDBSystemTime(); }
	 */
	/*
	 * Get All positions
	 */
	/*
	 * public List getAllPositions(){ return
	 * getReportEntityHandler().getVecAllPosition(); }
	 */
	/*
	 * Get reportEntity by user'sPositionId
	 */
	/*
	 * public List getReportEntitiesByPosition(String positionId){
	 * 
	 * return getReportEntityHandler().getReportEntitiesByPosition(positionId); }
	 */
	/*
	 * Get report Category By user'spositionId
	 */
	/*
	 * public List getReportCategoryByPositionId(String positionId){
	 * 
	 * return
	 * getReportEntityHandler().getReportCategoryByPositionId(positionId); }
	 */
	/*
	 * Get users by positionId
	 */
	/*
	 * public List getUsersByPositionId(String positionId){ return
	 * getReportEntityHandler().getUsersByPositionId(positionId); }
	 */
	/*
	 * Get Position Entity By PositionId
	 */
	/*
	 * public List getPositionEntityByPositionId(String positionId){ return
	 * getReportEntityHandler().getPositionEnityByPositionId(positionId); }
	 */
	/*
	 * Get position by userName
	 */
	/*
	 * public List getPositionByUserName(String userName){ return
	 * getReportEntityHandler().getPositionByUserName(userName); }
	 */
	/*
	 * Get user Org
	 */
	/*
	 * public List getUserOrgName(String userId){ return
	 * getReportEntityHandler().getUserOrgName(userId); } public List
	 * getReportEntitysByReportNumber(String reportNumber){ return
	 * getReportEntityHandler().getReportEntitysByReportNumber(reportNumber); }
	 * public Report getReportEntityByReportNumber(String reportNumber){ return
	 * getReportEntityHandler().getReportEntityByReportNumber(reportNumber); }
	 */
}
