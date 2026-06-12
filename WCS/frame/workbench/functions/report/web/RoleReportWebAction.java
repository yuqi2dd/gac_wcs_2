package workbench.functions.report.web;

import workbench.core.db.SQL;
import workbench.core.web.CodeTableWebAction;

public class RoleReportWebAction extends CodeTableWebAction {
	
	public Object actQuery(){
		
		SQL sql=SQL.begin()
				.sql("select rr.id,role.roleName,rc.reportCategoryName,rt.reportTypeName,r.reportName ")
				.sql("from RoleReport rr,Role role,ReportCategory rc,ReportType rt,Report r ")
				.sql("where rr.roleId=role.roleId ")
				.sql("and rr.reportCategoryId=rc.reportCategoryId ")
				.sql("and rr.reportTypeId=rt.reportTypeId ")
				.sql("and rr.reportNumber=r.reportNumber ")
				.sql("order by rr.id desc ")
				.end();
		this.makePager(sql);
		return success();
	}
}
