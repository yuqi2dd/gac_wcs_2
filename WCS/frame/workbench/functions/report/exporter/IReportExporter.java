package workbench.functions.report.exporter;

import net.sf.jasperreports.engine.JRException;
import workbench.entities.generated.Report;
import workbench.functions.report.services.IReportParams;


public interface IReportExporter {

	public static String IS_TXT = "txt";

	public static String IS_PDF = "pdf";

	public static String IS_XLS = "xls";
	
	public static String PATH_SLIP = "\\";

	public void reportExporter(Report report,IReportParams params) throws JRException;
	
}
