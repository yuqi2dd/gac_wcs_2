package workbench.apps.cc.functions.agent.report;

import workbench.functions.report.services.DefaultReportParams;

public class TaskTypeCase_byWeekParams extends DefaultReportParams {
	public TaskTypeCase_byWeekParams(){
		super.REPORT_CURTIME="CREATE_TIME";
		super.REPORT_BEGIN_DATE="FROM_DATE";
		super.REPORT_END_DATE="TO_DATE";
	}
}
