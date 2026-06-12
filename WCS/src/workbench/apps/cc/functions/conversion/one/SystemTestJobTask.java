package workbench.apps.cc.functions.conversion.one;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.quartz.JobExecutionContext;

import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;

public class SystemTestJobTask extends JobTask implements ConversionConstants {

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	public void run(JobExecutionContext context) throws Exception {

		String sql = SQLMapService.getSQLByName(SQL_SYSTEM_ENVIRONMENT_QUERY);
		List list = JdbcTemplateEx.getInstance().queryForList(sql);

		for (Iterator iter = list.iterator(); iter.hasNext();) {
			Map map = (Map) iter.next();
			String type = map.get("TYPE").toString();
			String name = map.get("NAME").toString();
			String value = map.get("VALUE").toString();
			addMessage(type + "(" + name + ")" + ":=" + value);
		}

	}

}
