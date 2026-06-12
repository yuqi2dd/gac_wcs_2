package workbench.apps.cc.functions.conversion.one;

import java.util.ArrayList;

import org.quartz.JobExecutionContext;

import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;

public class LoadCollMemoJobTask extends JobTask implements ConversionConstants {

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {

		addMessage("开始文件检查...");

		String actRecFile = ConversionHandler.getDirectPath(DATFILE_DB_COLL_MEMO_REC);
		addMessage("原始数据文件:" + actRecFile);

		String errFile = ConversionHandler.getDirectPath(DATFILE_DB_COLL_MEMO_LOAD_ERR);
		addMessage("错误记录文件:" + errFile);

		String msgFile = ConversionHandler.getDirectPath(LOGFILE_DB_COLL_MEMO_LOAD_ERR);
		addMessage("日志记录文件:" + msgFile);

		String[] strArray = new String[] { "'" + actRecFile + "'", errFile, msgFile };
		ArrayList<String> params = ConversionHandler.strArray2List(strArray);
		String load = SQLMapService.getSQL(SQL_LOAD_OF_LOAD_COLL_MEMO, params).toString();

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

		String sql = SQLMapService.getSQLByName(SQL_UPDATE_OF_COLL_MEMO);
		JdbcTemplateEx.getInstance().update(sql);

	}

}
