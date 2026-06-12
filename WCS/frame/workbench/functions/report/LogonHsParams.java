package workbench.functions.report;

import workbench.functions.report.services.DefaultReportParams;
import workbench.functions.report.services.IReportParams;

public class LogonHsParams extends DefaultReportParams implements IReportParams {

	public LogonHsParams() {
		super.REPORT_CURTIME="a.login_time";
		// TODO Auto-generated constructor stub
	}

}
