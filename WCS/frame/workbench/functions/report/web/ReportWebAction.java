package workbench.functions.report.web;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;

import net.sf.jasperreports.engine.JasperReport;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.core.web.CodeTableWebAction;
import workbench.entities.constants.ReportConstrainCond;
import workbench.entities.generated.Report;
import workbench.entities.generated.ReportCategory;
import workbench.entities.generated.ReportType;
import workbench.entities.generated.Role;
import workbench.functions.report.services.IReportParams;
import workbench.functions.report.services.JasperReportManager;
import workbench.functions.report.services.ReportAuthManager;
import workbench.functions.report.services.ReportBatchManager;
import workbench.functions.report.services.ReportHandler;
import workbench.functions.security.AuthenticateException;
import workbench.functions.user.helper.PositionHelper;
import workbench.utils.DateUtils;

public class ReportWebAction extends CodeTableWebAction {

	/**
	 * 获取当前角色可查看的reportType
	 * 
	 * @return
	 */
	public Object actGetReportTypeList() {
		String positionId = this.getPositionId();
		//String positionId = "TFS01A0000";
		//test
		Set roles = PositionHelper.getInstance().findRoleAuth(positionId);
		Iterator it = roles.iterator();
		HashMap reportTypes = new HashMap();
		while (it.hasNext()) {
			Role role = (Role) it.next();
			List categoryIds = new ArrayList();
			if (ReportHandler.getInstance().isAllCategory(role.getRoleId())) {
				categoryIds = ReportHandler.getInstance().findAllReportCategoryIds();
			} else {
				categoryIds = ReportHandler.getInstance().findReportCategoryByRole(role.getRoleId());
			}
			/*reportTypes.putAll(ReportAuthManager.getInstance()
					.getReportTypeReadable(role.getRoleId(), categoryIds));*/
			ReportAuthManager.getInstance().getReportTypeReadableNew(reportTypes,
					role.getRoleId(), categoryIds);
		}
		@SuppressWarnings("unchecked")
		List<ReportCategory> reportCategorys = ReportHandler.getInstance().findPositionReportCategory(positionId);
		SQL reportTypeSQL = SQL.begin().sql("select distinct rt from ReportType rt,RoleReport rr where rt.reportTypeId = rr.reportTypeId ")
							.sql(" and rr.roleId in (select rp.role.roleId from RolePosition rp where rp.position.positionId = ?)",positionId).end();
		List<ReportType> reportTypelist=HibernateTemplateEx.getInstance().findByHQL(reportTypeSQL);
		
		setTransientVar("reportCategorys", reportCategorys);
		setTransientVar("reportTypes", reportTypelist);
		return success();
	}

	/**
	 * 获取报表类型所具有的报表周期
	 * 
	 * @return
	 */
	public Object actReportPeriod() {
		String reportTypeId = request("reportTypeId").stripedStringValue();
		String reportCategoryId = request("reportCategoryId")
				.stripedStringValue();
		String positionId = this.getPositionId();
		//String positionId = "TFS01A0000";
		//test
		if(positionId==null){
			throw new AuthenticateException("auth.err_invalid_user");
		}
		Set roles = PositionHelper.getInstance().findRoleAuth(positionId);
		List<Report> reports = new ArrayList<Report>();
		Iterator it = roles.iterator();
		ReportType reportType = (ReportType) EntityManager.get(
				ReportType.class, reportTypeId);
		while (it.hasNext()) {
			Role role = (Role) it.next();
			if (ReportHandler.getInstance().isAllReport(role.getRoleId(),
					reportCategoryId, reportTypeId)) {
				
				Set rs = reportType.getReports();
				reports.clear();
				
				reports.addAll(rs);
				break;
			} else {
				List<Report> list = ReportHandler.getInstance().getReport(
						role.getRoleId(), reportCategoryId, reportTypeId);
				//reports.addAll(list);
				
				addReports(reports,list);
			}
		}
		ReportCategory rc = (ReportCategory) EntityManager.get(
				ReportCategory.class, reportCategoryId);
		Date curDate = DateUtils.getBusinessDate("0001");
		String time = DateUtils.format(curDate, DateUtils.DATE_PATTERN_S);
		Calendar endDate = parseWeeklyDate(curDate);
		setTransientVar("endDate", DateUtils.format(endDate.getTime(),
				DateUtils.DATE_PATTERN_S));
		endDate.add(Calendar.DAY_OF_WEEK, -6);
		endDate.set(Calendar.HOUR_OF_DAY, 0);
		endDate.set(Calendar.MINUTE, 0);
		endDate.set(Calendar.SECOND, 0);
		endDate.set(Calendar.MILLISECOND, 000);
		setTransientVar("beginDate", DateUtils.format(endDate.getTime(),
				DateUtils.DATE_PATTERN_S));
//		setTransientVar("period", new Integer(SysParamHandler.getInstance()
//				.getParam(ParamConstants.SYS_PARM_REPORT_WEEKLY_TIME)
//				.getParamValue()));
		setTransientVar("period", new Integer("6"));
		setTransientVar("reports", reports);
		setTransientVar("reportType", reportType);
		setTransientVar("time", time);
		
		// 月报只能选当前月和之前的4个月
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(curDate);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
		
		StringBuffer monthRtpOpts = new StringBuffer();
		for(int i=0;i<5;i++){
			String tmpD = sdf.format(calendar.getTime());
			monthRtpOpts.append("<option value='").append(tmpD).append("'>").append(tmpD).append("</option>");
			calendar.add(Calendar.MONTH, -1);
		}
		setTransientVar("monthRtpOpts", monthRtpOpts);
		
		return finish();
	}
	
	private void addReports(List<Report> listP, List<Report> listN){
		
		HashMap<String, Report> map1 = new HashMap<String, Report>();
		Iterator<Report> iter = listP.iterator();
		while(iter.hasNext()){
			Report report = iter.next();
			String reportNo = report.getReportNumber();
			map1.put(reportNo,report);
		}
		
		iter = listN.iterator();
		while(iter.hasNext()){
			Report report = iter.next();
			String reportNo = report.getReportNumber();
			if(map1.containsKey(reportNo))
				continue;
			map1.put(reportNo,report);
		}
		
		listP.clear();
		listP.addAll(map1.values());
		
	}

	/**
	 * get current weekly report period
	 * 
	 * @param date
	 * @return
	 */
	private Calendar parseWeeklyDate(Date date) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		int year = cal.get(Calendar.YEAR);
		int month = cal.get(Calendar.MONTH);
		int week = cal.get(Calendar.WEEK_OF_MONTH);
		int dayOfWeek = DateUtils.javaDayOfWeek();
		cal.set(Calendar.YEAR, year);
		cal.set(Calendar.MONTH, month);
		cal.set(Calendar.WEEK_OF_MONTH, week);
		cal.set(Calendar.DAY_OF_WEEK, dayOfWeek);
		cal.set(Calendar.HOUR_OF_DAY, 23);
		cal.set(Calendar.MINUTE, 59);
		cal.set(Calendar.SECOND, 59);
		cal.set(Calendar.MILLISECOND, 999);
		return cal;
	}

	/**
	 * 查询报表数据（包含数据权限）
	 * 
	 * @throws Exception
	 */
	public Object actQueryReport() throws Exception {
		String period = request("period").stripedStringValue();
		String reportId = request("reportId").stripedStringValue();
		//String reportId="11000003";
		//test
		Report report = (Report) EntityManager.get(Report.class, reportId);
		String reportParamClassName = report.getRpTemplateName() + "Params";
		IReportParams reportParams;
		if (BeanLoader.containsBean(reportParamClassName)) {
			reportParams = (IReportParams) BeanLoader
					.getBean(reportParamClassName);
		} else {
			reportParams = (IReportParams) BeanLoader.getBean("defaultParams");
		}
		this.getReportParams(reportParams, period);
		reportParams.addSQL(report);
		this.paramsAppend(reportParams.getParams(), report, reportParams
				.getSQL());
		String subPath = report.getReportType().getRpTemplatePath()
				+ report.getRpTemplateName() + ".jasper";
		String jasperPath = WorkbenchConfig.getResourcePath(subPath);
		JasperReport jasperReport = JasperReportManager.getInstance()
				.getJasperReport(jasperPath);
		setTransientVar("jasperReport", jasperReport);
		setTransientVar("params", reportParams.getParams());
//		setTransientVar("conn", JasperReportManager.getInstance()
//				.getConnection());
		String forward = this.getForward(report, request("showType")
				.stringValue());
		return forward(forward);
	}

	/**
	 * 根据导出类型，获取跳转页面
	 * 
	 * @param report
	 * @param showType
	 * @return
	 */
	private String getForward(Report report, String showType) {
		String forward = new String();
		if (ReportConstrainCond.REPORT_HTML_BUTTON.equals(showType)) {
			setTransientVar("htmlPxPath", WorkbenchConfig
					.getWorkbenchPath(report.getReportType().getRpHtmlpxPath()));
			forward = "/base/report/html.jsp";
		} else if (ReportConstrainCond.REPORT_EXCEL_BUTTON.equals(showType)) {
			forward = "/base/report/excel.jsp";
		} else if (ReportConstrainCond.REPORT_PDF_BUTTON.equals(showType)) {
			forward = "/base/report/pdf.jsp";
		} else if (ReportConstrainCond.REPORT_PIE_BUTTON.equals(showType)) {
			forward = "/base/report/pdf-pie.jsp";
		}

		return forward;
	}

	/**
	 * 获取报表参数
	 * 
	 * @param reportParams
	 * @param period
	 * @return
	 */
	private IReportParams getReportParams(IReportParams reportParams,
			String period) {
		if (period.equals(ReportConstrainCond.REPORT_BY_DAY)) {
			Date curDate = request("queryDate").dateValue();
			reportParams.addReportCurDate(new Timestamp(curDate.getTime()));
		} else if (period.equals(ReportConstrainCond.REPORT_BY_WEEK) || period.equals(ReportConstrainCond.REPORT_BY_DU)) {
			Date beginDate = request("beginDate").dateValue();
			Date endDate = request("endDate").dateValue();
			reportParams.addParamsByWeekly(beginDate, endDate);
		} else if (period.equals(ReportConstrainCond.REPORT_BY_MONTH)) {
			//int year = Integer.parseInt(request("year").stringValue());
			//int month = Integer.parseInt(request("month").stringValue()) - 1;
			//reportParams.addParamsByMonthly(year, month);
			//2012-02-23 liukaijun 月报表record_date 注：month为0-11，因此+1
			//reportParams.getParams().put("record_date", year+"-"+((month+1)<10?("0"+(month+1)):(month+1)));
			
			// monthRtpOpt 的格式为: yyyy-MM
			String monthRtpOpt = request("monthRtpOpt").stringValue();
			StringTokenizer st = new StringTokenizer(monthRtpOpt, "-");
			int year = Integer.parseInt(st.nextToken());
			int month = Integer.parseInt(st.nextToken());
			
			reportParams.addParamsByMonthly(year, month-1);
			reportParams.getParams().put("record_date", monthRtpOpt);
		}
		return reportParams;
	}

	/**
	 * 追加sql语句的筛选条件
	 * 
	 * @param reportParams
	 * @param report
	 * @return
	 */
	private Map<String, String> paramsAppend(Map<String, String> params, Report report, String sql) {
		String filterField = report.getReportType().getFilterField();
		List filters = new ArrayList();
		if (filterField != null && !filterField.equals("")) {
			filters = ReportAuthManager.getInstance().findFilterFields(
					this.getUserId(), this.getPositionId(), filterField);
			String sqlStr = ReportAuthManager.getInstance().reportAuthAppend(
					sql, filterField, filters);
			params.put(ReportConstrainCond.REPORT_SQL_PARAM, sqlStr);
		}
		return params;
	}

	public Object actTest() {
		List<Date> list = this.getBizDates();
		ReportBatchManager.getInstance().executeReportExport(this.getBizDate(),
				list);
		return success();
	}

	private LinkedList<Date> getBizDates() {
		LinkedList<Date> list = new LinkedList<Date>();
		Date bizDate = getBizDate();
		Date nextBizDate = getNextBizDate();
		if (nextBizDate.before(bizDate))
			return list;
		while (true) {
			list.add(bizDate);
			Calendar calendar = DateUtils.getCalendar(bizDate);
			calendar.add(Calendar.DATE, 1);
			bizDate = calendar.getTime();
			if (DateUtils.format(bizDate, "yyyyMMdd").equals(
					DateUtils.format(nextBizDate, "yyyyMMdd")))
				break;
		}
		return list;
	}

	private Date getBizDate() {
		Date bizDate = DateUtils.getPreBusinessDate("0001");
		return bizDate;
	}

	private Date getNextBizDate() {
		Date nextBizDate = DateUtils.getNextBusinessDate("0001");
		return nextBizDate;
	}

}
