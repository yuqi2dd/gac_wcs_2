package workbench.functions.report.services;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.entities.constants.ReportConstrainCond;
import workbench.entities.generated.Report;
import workbench.utils.DateUtils;

public class DefaultReportParams implements IReportParams {
	/*
	 * Report Params Key
	 */
	public String REPORT_CURTIME = "record_date";

	public String REPORT_FILTER_USER = "User";

	public String REPORT_FILTER_POSITION = "Position";

	public String REPORT_FILTER_TASKTYPEiD = "TaskTypeId";

	public String REPORT_DATE = "Date";

	public String REPORT_BEGIN_DATE = "beginDate";

	public String REPORT_END_DATE = "endDate";
	
	public String REPORT_SYS_DATE = "sysDate";

	Map params = new HashMap();
	
	private Log logger = LogFactory.getLog(this.getClass());

	/**
	 * 是否具有其他数据权限控制
	 * 
	 * @return
	 */
	public boolean isFilter(String role, String reportCategoryId,
			String reportNumber) {
		if (reportNumber == null)
			return false;
		return false;
	}

	/**
	 * 获取参数名及参数值
	 * 
	 * @return
	 */
	public Map addReportCurDate(Timestamp curDate) {
		params.put(this.REPORT_CURTIME, DateUtils.format(new Date(curDate
				.getTime()), DateUtils.DATE_PATTERN_S));
		String sysDate = DateUtils.getSysDate(DateUtils.DEFAULT_PATTERN_S);
		params.put(REPORT_SYS_DATE, sysDate);
		return params;
	}

	/**
	 * 获取日报跨日情况下的开始和结束时间
	 */
	public Map addPeriodDaily(Date curDate, Date nextDate) {
		params.put(REPORT_BEGIN_DATE, DateUtils.format(curDate,
				DateUtils.DATE_PATTERN_S));
		params.put(REPORT_END_DATE, DateUtils.format(nextDate,
				DateUtils.DATE_PATTERN_S));
		return params;
	}

	/**
	 * 获取权限表中的filter字段
	 * 
	 * @return
	 */
	public Map getFilterField(String reportNumber) {
		Map map = new HashMap();
		// TODO YOU CAN EXTENDS THE FUNCTION IN ORDER TO ADD YOURSELF PARAMS
		return map;
	}

	/**
	 * 获取周报的开始时间和结束时间
	 * 
	 * @param params
	 * @param year
	 * @param month
	 * @param week
	 * @return
	 */
	public Map addParamsByWeekly(int year, int month, int week) {
		// 根据year,month,week和sysParams定义的周批跑批的星期几获取周报的endDate
		Calendar c = Calendar.getInstance();
		c.set(Calendar.YEAR, year);
		c.set(Calendar.MONTH, month);
		c.set(Calendar.WEEK_OF_MONTH, week);
		c.set(Calendar.HOUR_OF_DAY, 23);
		c.set(Calendar.MINUTE, 59);
		c.set(Calendar.SECOND, 59);
		c.set(Calendar.MILLISECOND, 999);
		c.set(Calendar.DAY_OF_WEEK, DateUtils.javaDayOfWeek());
		// SUNDAY = 1
		// MONDAY = 2
		// TUESDAY = 3
		// WEDNESDAY = 4
		// THURSDAY = 5
		// FRIDAY = 6
		// SATURDAY = 7
		// c.set(Calendar.DAY_OF_WEEK,6);//跑批时间为周五
		String endDate = DateUtils
				.format(c.getTime(), DateUtils.DATE_PATTERN_S);
		c.add(Calendar.DAY_OF_WEEK, -6);
		c.set(Calendar.HOUR_OF_DAY, 0);
		c.set(Calendar.MINUTE, 0);
		c.set(Calendar.SECOND, 0);
		c.set(Calendar.MILLISECOND, 000);
		String beginDate = DateUtils.format(c.getTime(),
				DateUtils.DATE_PATTERN_S);
		params.put(REPORT_BEGIN_DATE, beginDate);
		params.put(REPORT_END_DATE, endDate);
		String sysDate = DateUtils.getSysDate(DateUtils.DEFAULT_PATTERN_S);
		params.put(REPORT_SYS_DATE, sysDate);
		return params;
	}

	public Map addParamsByWeekly(Date beginDate, Date endDate){
		Calendar c1 = Calendar.getInstance();
		c1.setTime(beginDate);
		c1.set(Calendar.HOUR_OF_DAY, 0);
		c1.set(Calendar.MINUTE, 0);
		c1.set(Calendar.SECOND, 0);
		c1.set(Calendar.MILLISECOND, 000);
		Calendar c2 = Calendar.getInstance();
		c2.setTime(endDate);
		c2.set(Calendar.HOUR_OF_DAY, 23);
		c2.set(Calendar.MINUTE, 59);
		c2.set(Calendar.SECOND, 59);
		c2.set(Calendar.MILLISECOND, 999);
		params.put("beginDate",DateUtils
			.format(c1.getTime(), DateUtils.DATE_PATTERN_S));
		params.put("endDate",DateUtils
				.format(c2.getTime(), DateUtils.DATE_PATTERN_S));
		
		String sysDate = DateUtils.getSysDate(DateUtils.DEFAULT_PATTERN_S);
		params.put(REPORT_SYS_DATE, sysDate);	
		
	return params;	
	}

	/**
	 * 获取月报的开始时间和结束时间
	 * 
	 * @param params
	 * @param year
	 * @param month
	 * @return
	 */
	public Map addParamsByMonthly(int year, int month) {
		// 根据year,month获取月报的endDate
		Calendar c = Calendar.getInstance();
		c.set(Calendar.YEAR, year);
		c.set(Calendar.MONTH, month);
		c.set(Calendar.DAY_OF_MONTH, 1);
		c.set(Calendar.HOUR_OF_DAY, 0);
		c.set(Calendar.MINUTE, 0);
		c.set(Calendar.SECOND, 0);
		c.set(Calendar.MILLISECOND, 0);
		String beginDate = DateUtils.format(c.getTime(),
				DateUtils.DATE_PATTERN_S);
		c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
		c.set(Calendar.HOUR_OF_DAY, 23);
		c.set(Calendar.MINUTE, 59);
		c.set(Calendar.SECOND, 59);
		c.set(Calendar.MILLISECOND, 999);
		String endDate = DateUtils
				.format(c.getTime(), DateUtils.DATE_PATTERN_S);
		params.put(REPORT_BEGIN_DATE, beginDate);
		params.put(REPORT_END_DATE, endDate);
		String sysDate = DateUtils.getSysDate(DateUtils.DEFAULT_PATTERN_S);
		params.put(REPORT_SYS_DATE, sysDate);
		return params;
	}

	/**
	 * 添加sql的参数
	 * 
	 * @throws Exception
	 */
	public Map addSQL(Report report) throws Exception{
		String sql = report.getSqlKey();
		if (sql != null && !"".equals(sql)) {
			SQL hql = SQLMapService.getSQLClassByName(sql, params);
				String hq = hql.getText();
				logger.info(hq);
				params.put(ReportConstrainCond.REPORT_SQL_PARAM, hq);
		}
		return params;
	}

	public String getCurDate() {
		if (params.containsKey(REPORT_CURTIME))
			return (String) params.get(REPORT_CURTIME);
		return null;
	}

	public String getBeginDate() {
		if (params.containsKey(REPORT_BEGIN_DATE))
			return (String) params.get(REPORT_BEGIN_DATE);
		return null;
	}

	public String getEndDate() {
		if (params.containsKey(REPORT_END_DATE))
			return (String) params.get(REPORT_END_DATE);
		return null;
	}

	public String getSQL() {
		if (params.containsKey(ReportConstrainCond.REPORT_SQL_PARAM))
			return (String) params.get(ReportConstrainCond.REPORT_SQL_PARAM);
		return null;

	}

	public Map getParams() {
		return params;
	}

}
