package workbench.apps.cc.functions.agent.report;

import workbench.functions.report.services.DefaultReportParams;
import workbench.functions.report.services.IReportParams;

public class CaseAssignResult_byDayParams extends DefaultReportParams implements IReportParams{
	public CaseAssignResult_byDayParams(){
		super.REPORT_CURTIME="CREATE_TIME";
		super.REPORT_BEGIN_DATE="FROM_DATE";
		super.REPORT_END_DATE="TO_DATE";
	}

}
