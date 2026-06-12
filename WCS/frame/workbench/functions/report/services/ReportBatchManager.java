package workbench.functions.report.services;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;

import workbench.core.services.BeanLoader;
import workbench.entities.constants.ReportConstrainCond;
import workbench.entities.generated.Report;
import workbench.functions.quartznew.JobTask;
import workbench.functions.report.exporter.IReportExporter;
import workbench.utils.DateUtils;

/**
 * 处理报表跑批流程 *
 * 
 * @author CN01415
 * @since 20061006
 * 
 * @updator Xu Ning
 * @since 20070307
 */

public class ReportBatchManager {
	static Logger logger = Logger.getLogger(ReportBatchManager.class);
	/**
	 * 对ReportBatchManager实例化
	 * 
	 * @return
	 * @author Xu Ning
	 */
	public static ReportBatchManager getInstance() {
		if (BeanLoader.containsBean(ReportBatchManager.class)) {
			return (ReportBatchManager) BeanLoader
					.getBean("reportBatchManager");
		} else {
			return new ReportBatchManager();
		}
	}

	/**
	 * export report file to workbenchpath
	 * 
	 * @param preDate
	 * @param bizDates
	 */
	public Map executeReportExport(Date preDate, List bizDates) {
		Map updateMap = new HashMap();
		List reports = ReportHandler.getInstance().findReportIsExport();
		int j, m = bizDates.size();
		for (j = 0; j < m; j++) {
			Calendar c = Calendar.getInstance();
			Date date = (Date) bizDates.get(j);
			c.setTime(date);
			
			// 根据业务时间导出报表文件
			int i, n = reports.size();
			for (i = 0; i < n; i++) {
				Report report = (Report) reports.get(i);
				String reportParamClassName = report.getRpTemplateName()
						+ ReportConstrainCond.REPORT_PARAMS;
				IReportParams reportParam;
				if (BeanLoader.containsBean(reportParamClassName)) {
					reportParam = (IReportParams) BeanLoader
							.getBean(reportParamClassName);
				} else {
					reportParam = (IReportParams) BeanLoader
							.getBean("defaultParams");
				}
				// first export or fail to export report will export
				if (report.getIsSuccess().intValue() != 1) {
					try {
						reportParam.addReportCurDate(new Timestamp(date
								.getTime()));
						IReportExporter exporter = (IReportExporter) BeanLoader
								.getBean("reportExporter");
						if (report.getReportPeriod().equals(
								ReportConstrainCond.REPORT_BY_DAY)) {
							reportParam.addSQL(report);
							exporter.reportExporter(report, reportParam);
							if(!updateMap.containsKey(report.getReportNumber())){
								updateMap.put(report.getReportNumber(),report);
							}
						} else if (c.getActualMaximum(Calendar.DAY_OF_MONTH) == c
								.get(Calendar.DAY_OF_MONTH)
								&& report.getReportPeriod().equals(
										ReportConstrainCond.REPORT_BY_MONTH)) {
							reportParam
									.addParamsByMonthly(c.get(Calendar.YEAR), c
											.get(Calendar.MONTH));
							reportParam.addSQL(report);
							exporter.reportExporter(report, reportParam);
							if(!updateMap.containsKey(report.getReportNumber())){
								updateMap.put(report.getReportNumber(),report);
							}
						} else if (DateUtils.isDayOfWeekly(c
								.get(Calendar.DAY_OF_WEEK))
								&& report.getReportPeriod().equals(
										ReportConstrainCond.REPORT_BY_WEEK)) {
							reportParam.addParamsByWeekly(c.get(Calendar.YEAR),
									c.get(Calendar.MONTH), c
											.get(Calendar.WEEK_OF_MONTH));
							reportParam.addSQL(report);
							exporter.reportExporter(report, reportParam);
							if(!updateMap.containsKey(report.getReportNumber())){
								updateMap.put(report.getReportNumber(),report);
							}
						}
					} catch (Exception e) {
						if (report.getReportPeriod().equals(
								ReportConstrainCond.REPORT_BY_DAY)) {
						  
						    String reportType=report.getReportType().getReportTypeId();
						    while(i+1<n){
						    	Report nextReport = (Report) reports.get(i + 1);
						    	if(reportType.compareTo(nextReport.getReportType().getReportTypeId())!=0){
						    		break;
						    	}else {
						      logger.error("export_report_error_becauseof_dayReportError:name|"+nextReport.getReportName());
						      
						    		i=i+1;
						    	}
						    }
//							Report nextReport = (Report) reports.get(i + 1);
//							Report afterNextReport = (Report) reports
//									.get(i + 2);
//							if (nextReport.getReportType().getReportTypeId()
//									.equals(
//											report.getReportType()
//													.getReportTypeId())) {
//								i = i + 1;
//							}
//							if (afterNextReport.getReportType()
//									.getReportTypeId().equals(
//											report.getReportType()
//													.getReportTypeId())) {
//								i = i + 1;
//							}
//							i = i + 1;
//						} else if (report.getReportPeriod().equals(
//								ReportConstrainCond.REPORT_BY_WEEK)
//								|| report.getReportPeriod().equals(
//										ReportConstrainCond.REPORT_BY_MONTH)) {
//							i = i+1;
						}
						logger.error("export_report_error:name|"+report.getReportName()+" id|"+report.getReportNumber(),e);
					}
				}
			}
		}
//		IReportEngineInterface reportManager = (IReportEngineInterface) BeanLoader
//				.getBean("reportManager");
//		reportManager.closeConnection();
		return updateMap;
	}
}

// try {
// Logger logger = Logger.getLogger(this.getClass());
// List reports = new ArrayList();
// // 每天跑日报的批
// reports = ReportHandler.getInstance().findReportByDayList();
// Calendar c = Calendar.getInstance();
// for (int j = 0; j < bizDates.size(); j++) {
// Date date = (Date) bizDates.get(j);
// c.setTime(date);
// logger.info(new Integer(c.get(Calendar.DAY_OF_MONTH))
// .toString());
// logger
// .info(new Integer(c.get(Calendar.DAY_OF_WEEK))
// .toString());
// // 当前日期为本周的最后一天，生成周报的报表
// if (DateUtils.isDayOfWeekly(c.get(Calendar.DAY_OF_WEEK))) {
// reports.addAll(ReportHandler.getInstance()
// .findReportByWeekList());
// }
// // 当前日期为本月的最后一天,生成月报的报表
// if (c.getActualMaximum(Calendar.DAY_OF_MONTH) == c
// .get(Calendar.DAY_OF_MONTH)) {
// reports.addAll(ReportHandler.getInstance()
// .findReportByMonthList());
// }
// }
// int i, n = reports.size();
// for (i = 0; i < n; i++) {
// Report report = (Report) reports.get(i);
// String reportId = report.getReportNumber().trim();
// String reportParamClassName = report.getRpTemplateName()
// + ReportConstrainCond.REPORT_PARAMS;
// IReportParams reportParam;
// if (BeanLoader.containsBean(reportParamClassName))
// reportParam = (IReportParams) BeanLoader
// .getBean(reportParamClassName);
// else
// reportParam = (IReportParams) BeanLoader
// .getBean("defaultParams");
//
// if (report.getReportPeriod().equals(
// ReportConstrainCond.REPORT_BY_DAY)) {
// if (bizDates.size() > 1) {
// //遇到业务时间与下一业务时间跨多日的情况，针对每日生成日报的报表
// while (bizDates.iterator().hasNext()) {
// reportParam.addReportCurDate(new Timestamp(bizDate
// .getTime()));
// reportParam.addSQL(reportId, true);
// IReportExporter exporter = (IReportExporter) BeanLoader
// .getBean("reportExporter");
// exporter.reportExporter(reportId, reportParam);
// }
// } else {
// //如果不是业务时间与下一业务时间跨多日的情况，只生成当日报表
// reportParam.addReportCurDate(new Timestamp(preDate
// .getTime()));
// reportParam.addSQL(reportId, true);
// IReportExporter exporter = (IReportExporter) BeanLoader
// .getBean("reportExporter");
// exporter.reportExporter(reportId, reportParam);
// }
// } else {
// reportParam.addReportCurDate(new Timestamp(preDate
// .getTime()));
// if (report.getReportPeriod().equals(
// ReportConstrainCond.REPORT_BY_WEEK)) {
// reportParam.addParamsByWeekly(c.get(Calendar.YEAR), c
// .get(Calendar.MONTH), c
// .get(Calendar.WEEK_OF_MONTH));
// reportParam.addSQL(reportId, false);
// }
// if (report.getReportPeriod().equals(
// ReportConstrainCond.REPORT_BY_MONTH)) {
// reportParam.addParamsByMonthly(c.get(Calendar.YEAR), c
// .get(Calendar.MONTH));
// reportParam.addSQL(reportId, false);
// }
// IReportExporter exporter = (IReportExporter) BeanLoader
// .getBean("reportExporter");
// exporter.reportExporter(reportId, reportParam);
// }
// }
// } catch (JRException e) {
// e.printStackTrace();
// }
// }
// }
