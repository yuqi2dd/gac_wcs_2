package workbench.apps.css.job.agent;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.JdbcTemplateEx;

public class AgentWorker implements AgentConstants {

	public static void handleRecord(Map<?, ?> record) throws IOException {

		String recordKey = AgentProcess.getRecordKey(record);
		
		AgentProcess.logger(recordKey + "请求处理开始...", true);

		Process runtimeProcess = null;

		BufferedReader reader = null;

		try {

			setStartInfo(recordKey);

			runtimeProcess = Runtime.getRuntime().exec(WORKER_SCRIPT);

			InputStream is = runtimeProcess.getErrorStream();

			reader = new BufferedReader(new InputStreamReader(is));

			String line = null;

			while ((line = reader.readLine()) != null) {
				if (line.trim().length() == 0) continue;
				appendDetailInfo(recordKey, line);
				AgentProcess.logger(line, true);
			}

			runtimeProcess.waitFor();

			setStopInfo(recordKey, runtimeProcess.exitValue());

		} catch (Exception e) {
			AgentProcess.logger(recordKey + "请求处理异常!", true);
			loggerException(e);
			runtimeProcess.destroy();
			setStopInfo(recordKey, -1);
		} finally {
			reader.close();
		}

		AgentProcess.logger(recordKey + "请求处理结束!", true);

	}

	private static void loggerException(Exception e) throws IOException {
		StackTraceElement[] se = e.getStackTrace();
		AgentProcess.logger(e.toString(), false);
		for (int i = 0; i < se.length; i++)
			AgentProcess.logger("\t" + "at " + se[i].toString(), false);
	}

	private static void setStartInfo(String recordKey) {
		String text = "update tmp_agent_log set start_time = systimestamp where to_char(record_time,'" + PATTERN_TIME_DB + "') = ?";
		JdbcTemplateEx.getInstance().update(new SqlBuilder().sql(text, recordKey).end());
	}

	private static void setStopInfo(String recordKey, Integer exitCode) {
		String text = "update tmp_agent_log set stop_time = systimestamp, exit_code = ?, valid_flag= 'N' where to_char(record_time,'" + PATTERN_TIME_DB + "') = ?";
		JdbcTemplateEx.getInstance().update(new SqlBuilder().sql(text, exitCode, recordKey).end());
	}

	private static void appendDetailInfo(String recordKey, String message) {
		String query = "select detail_msg from tmp_agent_log where to_char(record_time,'" + PATTERN_TIME_DB + "') = ?";
		Map<?, ?> map = JdbcTemplateEx.getInstance().queryForMap(query, new Object[] { recordKey });
		message = new SimpleDateFormat(PATTERN_TIME).format(new Date()) + " " + message;
		String detailMsg = (map.get("detail_msg") == null ? "" : map.get("detail_msg").toString()) + message + "\n";
		String update = "update tmp_agent_log set detail_msg = ? where to_char(record_time,'" + PATTERN_TIME_DB + "') = ?";
		JdbcTemplateEx.getInstance().update(update, new Object[] { detailMsg, recordKey });
	}

}
