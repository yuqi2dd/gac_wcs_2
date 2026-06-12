package workbench.apps.cc.functions.conversion.one;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.quartz.JobExecutionContext;

import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;

public class HealthCheckJobTask extends JobTask implements ConversionConstants {

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	public void run(JobExecutionContext context) throws Exception {

		addMessage("系统前置检查开始!");

		String schema = ConversionHandler.getAppDatabaseSchema();
		ArrayList<String> params = ConversionHandler.strArray2List(new String[] { schema });
		String sql = SQLMapService.getSQL(SQL_SYSTEM_ENVIRONMENT_CHECK, params).toString();

		List results = JdbcTemplateEx.getInstance().queryForList(sql);

		boolean successFlag = true;

		for (Iterator iter = results.iterator(); iter.hasNext();) {
			Map array = (Map) iter.next();
			String type = array.get("TYPE").toString();
			String name = array.get("NAME").toString();
			boolean result = "Y".equals(array.get("RESULT").toString());
			successFlag = successFlag && result;
			addMessage(type + (result ? "成功" : "失败") + " " + name);
		}

		if (!successFlag)
			throw new RuntimeException("系统前置检查失败!");

		addMessage("系统前置检查成功!");

	}

}
