package workbench.apps.cc.functions.job;

import org.quartz.JobExecutionContext;

import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;

public class UpdateChargeOffInterestJobTask extends JobTask {

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

		String text = "UPDATE CM_HX_ACCOUNT A SET A.HX_INTEREST = A.HX_INTEREST + ( SELECT TMP.INTEREST FROM ( SELECT HX_SEQ, ( CASE WHEN HX_INTEREST_RATE * (HX_FEE + CHARGEOFF_BAL) IS NULL THEN 0 ELSE HX_INTEREST_RATE * (HX_FEE + CHARGEOFF_BAL) END) * (CURR_DATE - LAST_UPDATE_DATE) AS INTEREST FROM CM_HX_ACCOUNT, SM_CUTOVER WHERE CHARGEOFF_STATUS = 'H' ) TMP WHERE TMP.HX_SEQ = A.HX_SEQ ), A.LAST_UPDATE_DATE = ( SELECT CURR_DATE FROM SM_CUTOVER WHERE CASE_TYPE_ID = '0001' ) WHERE A.CHARGEOFF_STATUS = 'H' AND A.LAST_UPDATE_DATE != ( SELECT CURR_DATE FROM SM_CUTOVER WHERE CASE_TYPE_ID = '0001' )";
		JdbcTemplateEx.getInstance().update(text);
	}

}
