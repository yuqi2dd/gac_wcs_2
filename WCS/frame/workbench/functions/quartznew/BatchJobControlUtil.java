package workbench.functions.quartznew;

import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.constants.ParamConstants;

public class BatchJobControlUtil {

	public static int BEFORE_DATE_SWITCH_JOB_RUNNING = 1;
	public static int BEFORE_DATE_SWITCH_JOB_STOPPED = 2;
	public static int BEFORE_OPEN_DATE_JOB_RUNNING = -1;
	public static int BEFORE_OPEN_DATE_JOB_STOPPED = -2;
	
	public static void updateStatus(int status) {
		SQL sqlUpdate = SQL.begin().sql("update SM_SYSTEM_PARAM set param_value = ?",status)
							.sql(" where param_name=?",ParamConstants.BATCH_JOB_STATUS)
							.end();
		JdbcTemplateEx.getInstance().update(sqlUpdate);
	}
	
	private static int getStatus() {
		SQL sqlQuery = SQL.begin().sql("select param_value from SM_SYSTEM_PARAM")
								.sql(" where param_name=?",ParamConstants.BATCH_JOB_STATUS)
								.end();
		int paraValue = 0;
		List<Map> resultList = JdbcTemplateEx.getInstance().find(sqlQuery);
		if (resultList != null && resultList.get(0) != null
				&& resultList.get(0).get("PARAM_VALUE") != null) {
			paraValue = Integer.parseInt(String.valueOf(resultList.get(0).get("PARAM_VALUE")));
		}
		return paraValue;
	}
	
	public static boolean beforeDateSwitchCheck() {
		boolean runnable = false;
		if (getStatus() == BEFORE_OPEN_DATE_JOB_STOPPED) {
			runnable = true;
		} 
		return runnable;
	}
	
	public static boolean beforeOpenDateCheck() {
		boolean runnable = false;
		if (getStatus() == BEFORE_DATE_SWITCH_JOB_STOPPED) {
			runnable = true;
		} 
		return runnable;
	}
	
}
