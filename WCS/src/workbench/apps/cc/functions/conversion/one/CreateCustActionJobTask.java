package workbench.apps.cc.functions.conversion.one;

import java.util.ArrayList;
import java.util.HashMap;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.quartz.JobExecutionContext;

import workbench.core.db.SQLMapService;
import workbench.functions.quartznew.JobTask;

public class CreateCustActionJobTask extends JobTask implements ConversionConstants {

	private Log logger = LogFactory.getLog(getClass());

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		this.createCustActionTable();
	}

	private void createCustActionTable() throws Exception {

		addMessage("开始加载初始化...");

		String msgFile = ConversionHandler.getDirectPath(LOGFILE_DB_CREATE_CUST_ACTION_ERR);
		addMessage("日志记录文件:" + msgFile);

		String cursor = SQLMapService.getSQLByName(SQL_CURSOR_OF_CREATE_CUST_ACTION);
		ConversionHandler.writeMessage(cursor);

		ArrayList<String> params = ConversionHandler.strArray2List(new String[] { msgFile });
		String load = SQLMapService.getSQL(SQL_LOAD_OF_CREATE_CUST_ACTION, params).toString();
		ConversionHandler.writeMessage(load);

		addMessage("开始加载催收自定义行动...");

		DB2LoadProc loadProc = new DB2LoadProc(cursor, load);
		loadProc.execute(ConversionHandler.getConnection(), ConversionHandler.getLoadVersion());

		addMessage("加载完成,开始检查日志...");

		ConversionHandler.addTaskMessages(this, loadProc.getResultMap());

		addMessage("开始对数据表解锁...");

		HashMap<String, Exception> errorMap = ConversionHandler.unlockCustActionTable();

		if (ConversionHandler.recordErrMsgs(this, logger, errorMap))
			throw new Exception("数据表解锁异常!");

	}

}
