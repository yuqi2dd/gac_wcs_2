package workbench.apps.cc.functions.conversion.one;

import java.util.ArrayList;

import org.quartz.JobExecutionContext;

import workbench.apps.cc.functions.job.PlatCustomerUpdateJob;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.JdbcTemplateEx;

public class ExtPlatCustUpdJobTask extends PlatCustomerUpdateJob implements ConversionConstants {

	@Override
	public void run(JobExecutionContext context) throws Exception {

		String actRecFile = ConversionHandler.getDirectPath(DATFILE_DB_PLAT_CUST_REC);
		addMessage("原始数据文件:" + actRecFile);

		String errFile = ConversionHandler.getDirectPath(DATFILE_DB_PLAT_CUST_LOAD_ERR);
		addMessage("错误记录文件:" + errFile);

		String msgFile = ConversionHandler.getDirectPath(LOGFILE_DB_PLAT_CUST_LOAD_ERR);
		addMessage("装载日志文件:" + msgFile);

		String[] strArray = new String[] { "'" + actRecFile + "'", errFile, msgFile };
		ArrayList<String> params = ConversionHandler.strArray2List(strArray);
		String load = SQLMapService.getSQL(SQL_LOAD_OF_LOAD_PLAT_CUST, params).toString();

		ConversionHandler.writeMessage(load);

		addMessage("开始装载文件...");

		DB2LoadProc loadProc = new DB2LoadProc("", load);
		loadProc.execute(ConversionHandler.getConnection(), ConversionHandler.getLoadVersion());

		try {
			addMessage("装载文件完成,开始检查日志...");
			ConversionHandler.addTaskMessages(this, loadProc.getResultMap());
		} catch (Exception e) {
			addMessage("执行脚本错误,请查看日志文件!");
			throw new Exception("装载文件错误!", e);
		}

		JdbcTemplateEx.getInstance().execute("DELETE FROM CM_PLAT_CUST");

		String insert = "INSERT INTO CM_PLAT_CUST (CUSTIDTYPE, CUSTIDNBR) SELECT DISTINCT CUSTIDTYPE, CUSTIDNBR FROM CM_PLAT_CUST_TEMP";
		JdbcTemplateEx.getInstance().execute(insert);

		super.run(context);

	}

}
