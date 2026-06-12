package workbench.functions.report.exporter;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.export.JRTextExporter;
import net.sf.jasperreports.engine.export.JRTextExporterParameter;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.services.BeanLoader;
import workbench.entities.constants.ReportConstrainCond;
import workbench.entities.generated.Report;
import workbench.functions.report.services.IReportEngineInterface;
import workbench.functions.report.services.IReportParams;
import workbench.utils.DateUtils;

public class DefaultReportExport implements IReportExporter {

	private Map output;

	/**
	 * 导出报表内容到txt或pdf文件 也可导出图表到文件中。
	 * 
	 * @throws
	 */
	public void reportExporter(Report report, IReportParams reportParams) throws JRException {
		String jasperName = report.getRpTemplateName();

		String jasperPath = report.getReportType().getRpTemplatePath()+jasperName + ".jasper";
		String jasperAbsolutePath = WorkbenchConfig.getResourcePath(jasperPath);
		String outputPath = this.parseReportOutputPath(report, reportParams,getOutputType());
		if (IS_TXT.equals(this.getOutputType())) {

				exportTXT(jasperAbsolutePath, outputPath, reportParams);
			} else if (IS_PDF.equals(this.getOutputType())) {
				exportPdf(jasperAbsolutePath, outputPath, reportParams);
			} else if (this.getOutputChart()) {
				exportChart();
			}
	}

	/**
	 * 导出报表到一个txt文件中
	 * 
	 * @param reportName
	 * @param jasperPath
	 * @throws JRException
	 */
	public void exportTXT(String jasperPath, String outputPath, IReportParams reportParams)
			throws JRException {
		JRTextExporter exporter = new JRTextExporter();
		File outputFile = new File(outputPath);
		JasperPrint printer = getReportManager().getJasperPrinter(jasperPath, reportParams.getParams());
		exporter.setParameter(JRExporterParameter.JASPER_PRINT,printer);
		exporter.setParameter(JRExporterParameter.OUTPUT_FILE, outputFile);
		exporter.setParameter(JRExporterParameter.CHARACTER_ENCODING, "UTF-8");
        exporter.setParameter(JRTextExporterParameter.CHARACTER_HEIGHT, Integer.valueOf("5"));
        exporter.setParameter(JRTextExporterParameter.PAGE_WIDTH, new Integer(printer.getPageWidth()));
		exporter.setParameter(JRTextExporterParameter.PAGE_HEIGHT, new Integer(printer.getPageHeight()));
		exporter.exportReport();
	}

	/**
	 * 导出报表到一个pdf文件中
	 * 
	 * @param reportName
	 * @param jasperPath
	 * @throws JRException
	 */
	public void exportPdf(String jasperPath, String outputPath, IReportParams reportParams)
			throws JRException {
		JRPdfExporter exporter = new JRPdfExporter();
		File file = new File(outputPath);
		exporter.setParameter(JRExporterParameter.JASPER_PRINT,
				getReportManager().getJasperPrinter(jasperPath, reportParams.getParams()));
		exporter.setParameter(JRExporterParameter.OUTPUT_FILE, file);
		exporter.setParameter(JRExporterParameter.CHARACTER_ENCODING, "UTF-8");
		exporter.exportReport();
	}

	/**
	 * 导出图表到一个文件中
	 * 
	 */
	public void exportChart() {

	}

	public Map getOutput() {
		return output;
	}

	public void setOutput(Map output) {
		this.output = output;
	}

	/**
	 * 获取spring文件中定义的输出文件的路径
	 * 
	 * @return
	 */
	private File getOutputPath() {
		String outputPath = WorkbenchConfig.getWorkbenchPath((String) output.get("outputPath"));
		File file = new File(outputPath);
		if (!file.exists())
			file.mkdir();
		return file;
	}

	/**
	 * 获取spring文件中定义的输出文件的类型txt或pdf
	 * 
	 * @return
	 */
	private String getOutputType() {
		return (String) output.get("outputType");
	}

	/**
	 * 获取spring文件中定义的是否导出图表的属性值
	 * 
	 * @return
	 */
	private boolean getOutputChart() {
		if (output.get("outputChart").equals("false")
				|| output.get("outputChart") == null)
			return false;
		return true;
	}

	/**
	 * 获取spring中定义的日报目录名称
	 * 
	 * @return
	 */
	private String getDailyReportFolder() {
		return (String) output.get("dailyReportFolder");
	}

	/**
	 * 获取spring中定义的周报目录名称
	 * 
	 * @return
	 */
	private String getWeekReportFolder() {
		return (String) output.get("weekReportFolder");
	}

	/**
	 * 获取spring中定义的月报目录名称
	 * 
	 * @return
	 */
	private String getMonthReportFolder() {
		return (String) output.get("monthReportFolder");
	}

	/**
	 * 获取报表管理器
	 */
	public IReportEngineInterface getReportManager() {
		IReportEngineInterface reportManager = (IReportEngineInterface) BeanLoader
				.getBean("reportManager");
		return reportManager;
	}

	/**
	 * 获取报表输出路径
	 * 
	 * @return
	 * @throws ParseException
	 */
	public String parseReportOutputPath(Report report,IReportParams reportParams,String type) {
		SimpleDateFormat sdf = new SimpleDateFormat(DateUtils.DATE_PATTERN_S);
		String outputPath = getOutputPath().getPath();
		try {
			Date curDate = sdf.parse(reportParams.getCurDate());
			if (ReportConstrainCond.REPORT_BY_DAY.equals(report.getReportPeriod())) {
				File file = new File(outputPath + File.separatorChar
						+ this.getDailyReportFolder()+"_"+reportParams.getCurDate());
				if (!file.exists()) {
					file.mkdir();
				}
				outputPath = file.getPath()
						+ File.separatorChar+File.separatorChar
						+ report.getReportName()
						+ "."+type;
			}
			if (ReportConstrainCond.REPORT_BY_WEEK.equals(report.getReportPeriod())) {
				File file = new File(outputPath + File.separatorChar
						+ this.getWeekReportFolder()+"_"+ new Integer(DateUtils.getYear(curDate)).toString()
						+ "-"+ (new Integer(DateUtils.getMonthOfYear(curDate)+1).toString()+ "-"
						+ DateUtils.getWeekOfMonth(curDate)).toString());
				if (!file.exists()) {
					file.mkdir();
				}
				outputPath = file.getPath()
						+ File.separatorChar
						+ report.getReportName()
						+ "."+type;
			}
			if (ReportConstrainCond.REPORT_BY_MONTH.equals(report.getReportPeriod())) {
				File file = new File(outputPath + File.separatorChar
						+ this.getMonthReportFolder()+ "_"+ new Integer(DateUtils.getYear(curDate)).toString()
						+ "-"+ new Integer(DateUtils.getMonthOfYear(curDate)+1)	.toString());
				if (!file.exists()) {
					file.mkdir();
				}
				outputPath = file.getPath()
						+ File.separatorChar
						+ report.getReportName()
						 + "."+type;
			}
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return outputPath;
	}
}
