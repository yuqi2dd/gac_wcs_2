package workbench.apps.cc.functions.ss;

import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.apps.cc.functions.cases.services.BackUpCaseHandler;

public class FetchData4SASService {

	private static final long serialVersionUID = -8090437971607571654L;

	protected final Log logger = LogFactory.getLog(getClass());

	private static Map map = new TreeMap();

	static final String PROC_GENERATE_UPDATE_ACCT = "PRC_GENERATE_UPDATE_ACCT";

	static final String PROC_GENERATE_SATISFY_ACCT = "PRC_GENERATE_SATISFY_ACCT";

	static final String PROC_GENERATE_ACTION = "PRC_GENERATE_ACTION";
	
	static final String PROC_GENERATE_AGENT = "PRC_GENERATE_AGENT";

	static final String PROC_READY = "PRC_GENERATE_READY";

	static final String PROC_CLEAR_SS_DATE = "PRC_CLEAR_SS_DATA";

	static {
		map.put("1generateUpdateAccount", PROC_GENERATE_UPDATE_ACCT);
		map.put("2generateSatisfyAccount", PROC_GENERATE_SATISFY_ACCT);
		map.put("3generateAction", PROC_GENERATE_ACTION);
		map.put("4generateAgentAccount", PROC_GENERATE_AGENT);
//		map.put("5ready", PROC_READY);
	}

	public String[] generateData(Date bizDate) throws Exception {
		String key = "";
		String[] result = new String[5];
		long start = 0l, end = 0l;
		int i = 0;
		for (Iterator it = map.keySet().iterator(); it.hasNext();) {
			try {
				key = it.next().toString();
				start = System.currentTimeMillis();
				executeProcedure(key, map.get(key).toString(), bizDate);
				end = System.currentTimeMillis();
				result[i] = new StringBuffer("[procedure-").append(key).append(
						"] execute : ").append((end - start)).append(" ms")
						.toString();
				i++;
			} catch (Exception ex) {
				throw ex;
			}
		}
		return result;
	}

	private void executeProcedure(String key, String sql, Date bizDate)
			throws Exception {
		Object[] params = { bizDate };
		try {
			BackUpCaseHandler.getInstance().runProc(sql, params);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(key, e);
			throw e;
		}
	}

	public void cleanData(Date bizDate) throws Exception {
		Object[] params = { bizDate };
		try {
			BackUpCaseHandler.getInstance().runProc(PROC_CLEAR_SS_DATE, params);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(PROC_CLEAR_SS_DATE, e);
			throw e;
		}
	}

}
