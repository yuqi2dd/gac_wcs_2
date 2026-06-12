package workbench.functions.report.services;

import java.sql.Timestamp;
import java.util.Date;
import java.util.Map;

import workbench.entities.generated.Report;

public interface IReportParams {

	/*
	 * 是否具有其他数据权限控制
	 */
	public boolean isFilter(String role, String reportCategoryId,
			String reportNumber);
	/*
	 * 为当前业务日期赋值
	 */
	public Map addReportCurDate(Timestamp curDate);
	/*
	 * 当日报是跨日时，为beginDate和endDate赋值
	 */
	public Map addPeriodDaily(Date curDate, Date nextDate);

	/*
	 * 获取权限表中的filter字段
	 */
	public Map getFilterField(String reportId);
	/*
	 * 为周报的开始时间和结束日期赋值
	 */
	public Map addParamsByWeekly(int year, int month, int week);
	
	public Map addParamsByWeekly(Date beginDate, Date endDate);
	/*
	 * 为月报的开始时间和结束日期赋值
	 */
	public Map addParamsByMonthly(int year, int month);
	/*
	 * 当报表的sql配到了sqlMap中时，获取sql内容，并向sql参数赋值
	 */
	public Map addSQL(Report report)throws Exception;
	/*
	 * 获取参数中sql的值
	 */
	public String getSQL();
	/*
	 * 获取参数map
	 */
	public Map getParams();
	/*
	 * 获取参数中的当前业务时间
	 */
	public String getCurDate();
	/*
	 * 获取参数中的开始时间
	 */
	public String getBeginDate();
	/*
	 * 获取参数中的结束时间
	 */
	public String getEndDate();
}
