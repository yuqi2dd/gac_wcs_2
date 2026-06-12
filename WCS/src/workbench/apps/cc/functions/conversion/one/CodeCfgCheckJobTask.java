package workbench.apps.cc.functions.conversion.one;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.quartz.JobExecutionContext;
import org.springframework.util.Assert;

import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;

public class CodeCfgCheckJobTask extends JobTask {

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	private boolean checkLostCodeList() {

		addMessage("检查丢失的CPM行动代码配置...");

		String sql = "SELECT TMP.AACACTCDE FROM ( SELECT DISTINCT AACACTCDE FROM CV_ACTIVE_ACT ) TMP LEFT JOIN CV_CPM_ACT_CODE CDE ON TMP.AACACTCDE = CDE.AACACTCDE WHERE CDE.AACACTCDE IS NULL";
		List list = JdbcTemplateEx.getInstance().queryForList(sql);

		if (list.isEmpty()) {
			addMessage("没有丢失的CPM行动代码配置");
			return true;
		}

		addMessage("丢失的CPM行动代码列表:");

		ArrayList showList = new ArrayList();

		for (Iterator iter = list.iterator(); iter.hasNext();) {
			Map map = (Map) iter.next();
			showList.add(map.get("AACACTCDE"));

			if (showList.size() > 10) {
				addMessage(showList.toString());
				showList.clear();
			}
		}

		if (showList.size() > 0) {
			addMessage(showList.toString());
			showList.clear();
		}

		return false;

	}

	private boolean checkErrCodeList() {

		addMessage("检查错误的CPM行动代码配置...");

//		String tmp = "SELECT AACACTCDE, '配置错误' AS RSN FROM CV_CPM_ACT_CODE WHERE (AACACTCDE = 'DBAJ' OR AACACTCDE = 'BPR ' OR AACACTCDE = 'PYMT' OR AACACTCDE = 'UPDT') AND (ACTION_TYPE_ID != '00000100' OR PERFORMANCE_ID != '00000008' OR ACTION_CODE_ID IS NOT NULL) ";
//		tmp += "UNION ALL SELECT AACACTCDE, '配置错误' AS RSN FROM CV_CPM_ACT_CODE WHERE (AACACTCDE != 'DBAJ' AND AACACTCDE != 'BPR ' AND AACACTCDE != 'PYMT' AND AACACTCDE != 'UPDT') AND (ACTION_TYPE_ID != '00000001' OR PERFORMANCE_ID != '00000001' OR ACTION_CODE_ID IS NULL) ";
//		tmp += "UNION ALL SELECT AACACTCDE, '匹配错误' AS RSN FROM CV_CPM_ACT_CODE WHERE (AACACTCDE != 'DBAJ' AND AACACTCDE != 'BPR ' AND AACACTCDE != 'PYMT' AND AACACTCDE != 'UPDT') AND (ACTION_TYPE_ID = '00000001' AND PERFORMANCE_ID = '00000001' AND ACTION_CODE_ID IS NOT NULL AND ACTION_CODE_ID NOT IN (SELECT ACTION_CODE_ID FROM CM_ACTION_CODE))";

		String tmp = "SELECT CDE.AACACTCDE, ";
		tmp += "CASE ";
		tmp += "WHEN CDE.ACTION_TYPE_ID = '00000100' AND ( CDE.PERFORMANCE_ID != CTYPE.PERFORMANCE_ID OR CDE.ACTION_CODE_ID IS NOT NULL OR CDE.ACTION_CODE_NAME IS NOT NULL ) THEN '配置错误' ";
		tmp += "WHEN CDE.ACTION_TYPE_ID = '00000001' AND ( CDE.PERFORMANCE_ID != CTYPE.PERFORMANCE_ID OR CDE.ACTION_CODE_ID IS NULL OR CDE.ACTION_CODE_NAME IS NULL ) THEN '配置错误' ";
		tmp += "WHEN CDE.ACTION_TYPE_ID = '00000001' AND ( CDE.PERFORMANCE_ID = CTYPE.PERFORMANCE_ID AND CDE.ACTION_CODE_ID IS NOT NULL AND CDE.ACTION_CODE_NAME IS NOT NULL AND CDE.ACTION_CODE_NAME != CCODE.ACTION_CODE_NAME ) THEN '匹配错误' ";
		tmp += "WHEN CDE.ACTION_TYPE_ID != '00000100' AND CDE.ACTION_TYPE_ID != '00000001' THEN '配置错误' ";
		tmp += "ELSE '配置正确' ";
		tmp += "END AS RSN ";
		tmp += "FROM CV_CPM_ACT_CODE CDE ";
		tmp += "LEFT JOIN CM_ACTION_CODE CCODE ON CDE.ACTION_CODE_ID = CCODE.ACTION_CODE_ID ";
		tmp += "LEFT JOIN CT_ACTION_TYPE CTYPE ON CDE.ACTION_TYPE_ID = CTYPE.ACTION_TYPE_ID";

		String sql = "SELECT * FROM (" + tmp + ")TMP WHERE TMP.RSN != '配置正确' ORDER BY TMP.AACACTCDE";
		List list = JdbcTemplateEx.getInstance().queryForList(sql);

		if (list.isEmpty()) {
			addMessage("没有错误的CPM行动代码配置");
			return true;
		}

		ArrayList cErrList = new ArrayList(), mErrList = new ArrayList();

		for (Iterator iter = list.iterator(); iter.hasNext();) {
			Map map = (Map) iter.next();

			if ("配置错误".equals(map.get("RSN")))
				cErrList.add(map.get("AACACTCDE"));

			if ("匹配错误".equals(map.get("RSN")))
				mErrList.add(map.get("AACACTCDE"));

		}

		list.clear();

		if (!cErrList.isEmpty()) {

			addMessage("配置错误的CPM行动代码列表:");

			for (int srt = 0, step = 10, size = cErrList.size(); srt < size; srt += step) {
				List subList = cErrList
						.subList(srt, Math.min(srt + step, size));
				addMessage(subList.toString());
			}
		}

		if (!mErrList.isEmpty()) {

			addMessage("匹配错误的CPM行动代码列表:");

			for (int srt = 0, step = 10, size = mErrList.size(); srt < size; srt += step) {
				List subList = mErrList
						.subList(srt, Math.min(srt + step, size));
				addMessage(subList.toString());
			}
		}

		return false;

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {

		boolean checkResult = this.checkLostCodeList();

		checkResult = this.checkErrCodeList() && checkResult;

		Assert.isTrue(checkResult, "CPM行动代码配置错误!");

	}

}
