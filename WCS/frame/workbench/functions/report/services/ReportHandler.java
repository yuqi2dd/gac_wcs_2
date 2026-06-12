package workbench.functions.report.services;

import java.util.ArrayList;
import java.util.List;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.entities.constants.ReportConstrainCond;
import workbench.entities.generated.Report;
import workbench.entities.generated.ReportType;

public class ReportHandler extends EntityDao {
	/**
	 * ReportHandler实例化
	 * 
	 * @return
	 */
	public static ReportHandler getInstance() {
		if (BeanLoader.containsBean(ReportHandler.class))
			return (ReportHandler) BeanLoader.getBean(ReportHandler.class);
		return new ReportHandler();
	}

	/**
	 * 获取日报列表
	 * 
	 * @return
	 */
	public List findReportByDayList() {
		SQL hql = SQL.begin().sql(" from Report r where r.reportPeriod = ?",
				ReportConstrainCond.REPORT_BY_DAY).end();
		List list = this.getHibernateTemplateEx().findByHQL(hql);
		if (list == null)
			return null;
		return list;
	}

	/**
	 * 获取周报列表
	 * 
	 * @return
	 */
	public List findReportByWeekList() {
		SQL hql = SQL.begin().sql(" from Report r where r.reportPeriod = ?",
				ReportConstrainCond.REPORT_BY_WEEK).end();
		List list = this.getHibernateTemplateEx().findByHQL(hql);
		if (list == null)
			return null;
		return list;
	}

	/**
	 * 获取月报列表
	 * 
	 * @return
	 */
	public List findReportByMonthList() {
		SQL hql = SQL.begin().sql(" from Report r where r.reportPeriod = ?",
				ReportConstrainCond.REPORT_BY_MONTH).end();
		List list = this.getHibernateTemplateEx().findByHQL(hql);
		if (list == null)
			return null;
		return list;
	}
	/**
	 * 获取可导出报表列表
	 * @return
	 */
	public List findReportIsExport() {
		SQL hql = SQL
				.begin()
				.sql(
						" select r from Report r, ReportType rt where r.reportType.reportTypeId=rt.reportTypeId and rt.isExport= 0 order by r.reportType.reportTypeId")
						.sql(",r.reportPeriod asc")
				.end();
		List list = this.getHibernateTemplateEx().findByHQL(hql);
		if (list == null)
			return null;
		return list;
	}

	/**
	 * 角色是否可以查看全部reportCategory
	 * 
	 * @param roleId
	 * @return
	 */
	public boolean isAllCategory(String roleId) {
		SQL hql = SQL.begin().sql(" from RoleReport rr where rr.roleId = ?",
				roleId).sql(" and rr.reportCategoryId = ?",
				ReportConstrainCond.REPORT_CATEGORY_ALL).end();
		return this.getHibernateTemplateEx().existsByHQL(hql);
	}

	/**
	 * 根据角色查找可以查看的全部reportCategory
	 * 
	 * @param roleId
	 * @return
	 */
	public List findReportCategoryByRole(String roleId) {
		SQL hql = SQL
				.begin()
				.sql(
						" select rr.reportCategoryId from RoleReport rr where rr.roleId= ?",
						roleId).end();
		List list = this.getHibernateTemplateEx().findByHQL(hql);
		if (list == null)
			return null;
		return list;
	}

	/**
	 * 该角色和该category是否可以查看全部的reportType
	 * 
	 * @param roleId
	 * @param categoryId
	 * @return
	 */
	public boolean isAllReportType(String roleId, String categoryId) {
		if (this.isAllCategory(roleId)) {
			return true;
		} else {
			SQL hql = SQL.begin().sql(
					" from RoleReport rr where rr.roleId = ?", roleId).sql(
					" and rr.reportCategoryId =?", categoryId).sql(
					" and rr.reportTypeId = ?",
					ReportConstrainCond.REPORT_TYPE_ALL).end();
			return this.getHibernateTemplateEx().existsByHQL(hql);
		}
	}

	/**
	 * 获取该角色、category下可查看的全部reportType
	 * 
	 * @param roleId
	 * @param categoryId
	 * @return
	 */
	public List findReportTypeByRoleAndCategory(String roleId, String categoryId) {
		SQL hql = SQL
				.begin()
				.sql(
						"select rr.reportTypeId from RoleReport rr where rr.roleId = ?",
						roleId).sql(" and rr.reportCategoryId =?", categoryId)
				.end();
		List list = this.getHibernateTemplateEx().findByHQL(hql);
		List reportTypes = new ArrayList();
		int i, n = list.size();
		for (i = 0; i < n; i++) {
			String reportTypeId = (String) list.get(i);
			ReportType reportType = (ReportType) EntityManager.get(
					ReportType.class, reportTypeId);
			if(reportType == null) continue;
			reportTypes.add(reportType);
		}
		return reportTypes;
	}

	/**
	 * 查找全部的ReportCategoryIds
	 * 
	 * @return
	 */
	public List findAllReportCategoryIds() {
		SQL hql = SQL.begin().sql(
				" select rc.reportCategoryId from ReportCategory rc").end();
		List list = this.getHibernateTemplateEx().findByHQL(hql);
		if (list == null)
			return null;
		return list;
	}

	/**
	 * 查找全部的ReportCategory
	 * 
	 * @return
	 */
	public List findAllReportCategory() {
		SQL hql = SQL.begin().sql(" from ReportCategory rc").end();
		List list = this.getHibernateTemplateEx().findByHQL(hql);
		if (list == null)
			return null;
		return list;
	}

	/**
	 * 获取授权的报表大类
	 * @return
	 */
	public List findPositionReportCategory(String positionId) {
		//SQL hql = SQL.begin().sql(" from ReportCategory rc").end();
		SQL reportTypeSQL = SQL.begin().sql("select distinct rt from ReportCategory rt,RoleReport rr where rt.reportCategoryId = rr.reportCategoryId ")
		.sql(" and rr.roleId in (select rp.role.roleId from RolePosition rp where rp.position.positionId = ?)",positionId).end();
		List list = this.getHibernateTemplateEx().findByHQL(reportTypeSQL);
		if (list == null)
			return null;
		return list;
	}
	/**
	 * 查找reportCategory下全部的ReportType
	 * 
	 * @param reportCategoryId
	 * @return
	 */
	public List findAllReportTypeByCategory(String reportCategoryId) {
		SQL hql = SQL.begin().sql(
				" from ReportType rt where rt.reportCategoryId =?",
				reportCategoryId).end();
		List list = this.getHibernateTemplateEx().findByHQL(hql);
		if (list == null)
			return null;
		return list;
	}

	/**
	 * 该角色是否可以访问reportType下的全部报表
	 * 
	 * @param roleId
	 * @param reportCategoryId
	 * @param reportTypeId
	 * @return
	 */
	public boolean isAllReport(String roleId, String reportCategoryId,
			String reportTypeId) {
		if (this.isAllReportType(roleId, reportCategoryId)) {
			return true;
		} else {
			SQL hql = SQL.begin().sql(
					" from RoleReport rr where rr.roleId = ?", roleId).sql(
					" and rr.reportCategoryId = ?", reportCategoryId).sql(
					" and rr.reportTypeId = ?", reportTypeId).sql(
					" and rr.reportNumber = ?", ReportConstrainCond.REPORT_ALL)
					.end();
			return this.getHibernateTemplateEx().existsByHQL(hql);
		}
	}

	/**
	 * 获取该角色可以访问reportType下的全部报表
	 * 
	 * @param roleId
	 * @param reportCategoryId
	 * @param reportTypeId
	 * @return
	 */
	public List getReport(String roleId, String reportCategoryId,
			String reportTypeId) {
		SQL hql = SQL
				.begin()
				.sql(
						"select rr.reportNumber from RoleReport rr where rr.roleId = ?",
						roleId).sql(" and rr.reportCategoryId = ?",
						reportCategoryId).sql(" and rr.reportTypeId = ?",
						reportTypeId).end();
		List list = this.getHibernateTemplateEx().findByHQL(hql);
		List reports = new ArrayList();
		int i, n = list.size();
		for (i = 0; i < n; i++) {
			String reportId = (String) list.get(i);
			Report report = (Report) EntityManager.get(Report.class, reportId);
			reports.add(report);
		}

		return reports;

	}

}
