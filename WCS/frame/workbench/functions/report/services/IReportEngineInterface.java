package workbench.functions.report.services;

import java.sql.Connection;
import java.util.Map;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

public interface IReportEngineInterface {
	/*public List getAllPositions();
	public List getAllReportCategory();
	public List getReportEntityByTypeId(String reportTypeId);
	public Report getReportEntityByReportNumber(String reportNumber);
	public List getReportEntitysByReportNumber(String reportNumber);
	public List getUsersByPositionId(String positionId);
	public List getUserOrgName(String userId);
	public List getPositionByUserName(String userName);
	public List getReportCategoryByPositionId(String positionId);
	public List getPositionEntityByPositionId(String positionId);*/
	public Connection getConnection();
	public void closeConnection();
	public JasperReport getJasperReport(String jasperPath)throws JRException;
	public JasperPrint getJasperPrinter(String jasperPath,Map params)throws JRException;
	
}
