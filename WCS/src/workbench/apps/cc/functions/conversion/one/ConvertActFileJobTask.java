package workbench.apps.cc.functions.conversion.one;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.quartz.JobExecutionContext;
import org.springframework.util.Assert;

import workbench.apps.cc.functions.triad.CSVReaderNew;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.utils.CSVWriter;
import workbench.utils.DateUtils;

public class ConvertActFileJobTask extends JobTask implements ConversionConstants {

	private Log logger = LogFactory.getLog(getClass());

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	private int remindSize = 1000000;

	@Override
	@SuppressWarnings("unchecked")
	public void run(JobExecutionContext context) throws Exception {

		addMessage("开始文件检查...");

		String subPath = ConversionHandler.getPropValue(CFG_PROPFILE_INTERFACE, CFG_CONV_APP_SUBPATH, false, null);

		String actRecSub = subPath + File.separator + DATFILE_APP_ACTIVE_ACT_REC;
		File actRecFile = new File(ConversionHandler.getPBFullPath(actRecSub, false, true));
		Assert.isTrue(actRecFile.isFile(), "找不到文件" + actRecFile.getPath());
		addMessage("原始数据文件:" + actRecFile.getPath());

		String outputSub = subPath + File.separator + DATFILE_APP_ACTIVE_ACT_CONV_OUT;
		File outputFile = new File(ConversionHandler.getPBFullPath(outputSub, true, true));
		addMessage("有效数据文件输出:" + outputFile.getPath());

		String errMsgSub = subPath + File.separator + LOGFILE_APP_ACTIVE_ACT_CONV_ERR;
		File errMsgFile = new File(ConversionHandler.getPBFullPath(errMsgSub, true, true));
		addMessage("错误数据记录日志:" + errMsgFile.getPath());

		addMessage("开始初始关联配置...");
		HashMap cacheMap = this.initCache();

		addMessage("开始加载文件记录...");
		CSVReaderNew csvReader = new CSVReaderNew(new FileInputStream(actRecFile));
		CSVWriter outWriter = new CSVWriter(new FileWriter(outputFile, false));
		outWriter.setForceQuotest(true);
		BufferedWriter errWriter = new BufferedWriter(new FileWriter(errMsgFile, false));

		try {
			addMessage(handleRecord(csvReader, outWriter, errWriter, cacheMap));
		} catch (Exception e) {
			logger.error("", e); throw e;
		} finally {
			csvReader.close(); outWriter.close(); errWriter.close(); cacheMap.clear();
		}

	}

	@SuppressWarnings("unchecked")
	private String handleRecord(CSVReaderNew csvReader, CSVWriter outWriter, BufferedWriter errWriter, HashMap cacheMap) throws IOException {

		String[] input = null;

		long warn = 0, error = 0, normal = 0;

		while ((input = csvReader.readLine()) != null) {

//			if (normal != 0 && normal % 1000 == 0) outWriter.flush();

			if ((warn + error) != 0 && (warn + error) % 1000 == 0) errWriter.flush();

			String index = String.valueOf(csvReader.getCurrentLineNum());

			while (index.length() < 10) index = "0" + index;

			String warnMsg = null;

			try {
				HashMap values = this.formatLine(input);
				warnMsg = this.validateLine(values, cacheMap);
				outWriter.writeln(this.parseLine(values));
				if (warnMsg == null) {
					normal++;
				} else {
					warn++;
					errWriter.write(index + " 警告 " + warnMsg + CFG_CARRIAGE_RETURN);
				}
			} catch (RuntimeException e) {
				error++;
				String errMsg = e.getMessage() == null ? e.toString() : e.getMessage();
				errWriter.write(index + " 错误 " + errMsg + CFG_CARRIAGE_RETURN);
				if (errMsg.indexOf(" ") != -1) errMsg = errMsg.substring(0, errMsg.indexOf(" "));
				ConvTaskHandler.getInstance().handle(ConvTaskHandler.UPDATE, null, errMsg);
			}

			if (Integer.parseInt(index) % remindSize == 0) {
				addMessage("当前已处理记录:" + index);
			}

		}

		long handle = csvReader.getCurrentLineNum();
		return "处理:" + handle + "正常:" + normal + "警告:" + warn + "错误:" + error;

	}

	@SuppressWarnings("unchecked")
	private HashMap initCache() {
		HashMap cacheMap = new HashMap();
		String sql = "SELECT ACCTBANK, ACCTNBR, ACCT_ENTITY_ID, CASE_ID, CUSTNBR, TASK_ID, TASK_TYPE_ID FROM CV_ACCT_SUM";
		List list = JdbcTemplateEx.getInstance().queryForList(sql);
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			Map map = (Map) iter.next();
			cacheMap.put(generateKey(map.get("ACCTBANK"), map.get("ACCTNBR")), map);
		}
		list.clear();
		return cacheMap;
	}

	@SuppressWarnings("unchecked")
	private HashMap formatLine(String[] line) {

		HashMap values = new HashMap();

		values.put(AACAPPLID, line[0]);
		values.put(AACBNKID, ConversionHandler.formatValue(line[1], 4, '0', 4));
		values.put(AACACCTNBR, line[2]);
		values.put(AACRECSEQ, line[3]);
		values.put(AACACTDTE, ConversionHandler.formatValue(line[4], 8, '0', 8));
		values.put(AACACTTIME, ConversionHandler.formatValue(line[5], 8, '0', 6));
		values.put(AACACTCDE, line[6]);
		values.put(AACWRKCOLL, line[7]);
		values.put(AACORGCOLL, line[8]);
		values.put(AACCONTPLC, line[9]);
		values.put(AACCONTPER, line[10]);
		values.put(AACCMTDTE, ConversionHandler.formatValue(line[11], 8, '0', 8));
		values.put(AACACTAMT, line[12]);
		values.put(AACRVWDTE, ConversionHandler.formatValue(line[13], 8, '0', 8));
		values.put(AACRVWTME, ConversionHandler.formatValue(line[14], 8, '0', 6));
		values.put(AACRVWAMT, line[15]);
		values.put(AACMEMOLN1, line[16].trim());
		values.put(AACMEMOLN2, line[17].trim());
		values.put(AACMEMOLN3, line[18].trim());
		values.put(AACMEMOLN4, line[19].trim());
		values.put(AACMEMOLN5, line[20].trim());
		values.put(AACMEMOLN6, line[21].trim());
		values.put(AACMEMOLN7, line[22].trim());
		values.put(AACMEMOLN8, line[23].trim());
		values.put(AACFILBUF, line[24].trim());
		values.put(AACFLDTE, ConversionHandler.formatValue(line[25], 8, '0', 8));

		return values;
	}

	@SuppressWarnings("unchecked")
	private String validateLine(Map values, Map cacheMap) {

		StringBuffer warn = new StringBuffer();

		String key = generateKey(values.get(AACBNKID), values.get(AACACCTNBR));
		if (!cacheMap.containsKey(key))
			throw new RuntimeException("账户号不匹配 " + values.get(AACBNKID) + "/" + values.get(AACACCTNBR));

		try {
			BigDecimal output = new BigDecimal(values.get(AACACTAMT).toString());
			output.add(new BigDecimal("0.00"));
		} catch (Exception e) {
			throw new RuntimeException("行动金额无法解析 " + values.get(AACACTAMT));
		}

		try {
			BigDecimal output = new BigDecimal(values.get(AACRVWAMT).toString());
			output.add(new BigDecimal("0.00"));
		} catch (Exception e) {
			throw new RuntimeException("约会金额无法解析 " + values.get(AACRVWAMT));
		}

		StringBuffer buffer = new StringBuffer();

		try {
			String input = values.get(AACACTDTE).toString();
			String output = format(parse(input, CFG_PATTERN_LONGDATE), CFG_PATTERN_LONGDATE);
			Assert.isTrue(output.equals(input), "行动日期有误");
		} catch (Exception e) {
			warn.append(e.getMessage() + " " + values.get(AACACTDTE) + ";");
			values.put(AACACTDTE, CFG_DEFAULT_DATE);
			buffer.append(e.getMessage()).append(" ");
		}

		try {
			String input = values.get(AACACTTIME).toString();
			String output = format(parse(input, CFG_PATTERN_LONGTIME), CFG_PATTERN_LONGTIME);
			Assert.isTrue(output.equals(input) || CFG_EPVALUE_LONGTIME.equals(input), "行动时间有误");
		} catch (Exception e) {
			warn.append(e.getMessage() + " " + values.get(AACACTTIME) + ";");
			values.put(AACACTTIME, CFG_EPVALUE_LONGTIME);
			buffer.append(e.getMessage()).append(" ");
		}

		try {
			String input = values.get(AACCMTDTE).toString();
			String output = format(parse(input, CFG_PATTERN_LONGDATE), CFG_PATTERN_LONGDATE);
			Assert.isTrue(output.equals(input) || CFG_EPVALUE_LONGDATE.equals(input), "提交日期有误");
		} catch (Exception e) {
			warn.append(e.getMessage() + " " + values.get(AACCMTDTE) + ";");
			values.put(AACCMTDTE, CFG_DEFAULT_DATE);
			buffer.append(e.getMessage()).append(" ");
		}

		try {
			String input = values.get(AACRVWDTE).toString();
			String output = format(parse(input, CFG_PATTERN_LONGDATE), CFG_PATTERN_LONGDATE);
			Assert.isTrue(output.equals(input) || CFG_EPVALUE_LONGDATE.equals(input), "约会日期有误");
		} catch (Exception e) {
			warn.append(e.getMessage() + " " + values.get(AACRVWDTE) + ";");
			values.put(AACRVWDTE, CFG_DEFAULT_DATE);
			buffer.append(e.getMessage()).append(" ");
		}

		try {
			String input = values.get(AACRVWTME).toString();
			String output = format(parse(input, CFG_PATTERN_LONGTIME), CFG_PATTERN_LONGTIME);
			Assert.isTrue(output.equals(input) || CFG_EPVALUE_LONGTIME.equals(input), "约会时间有误");
		} catch (Exception e) {
			warn.append(e.getMessage() + " " + values.get(AACRVWTME) + ";");
			values.put(AACRVWTME, CFG_EPVALUE_LONGTIME);
			buffer.append(e.getMessage()).append(" ");
		}

		if (values.get(AACRVWDTE).equals(CFG_EPVALUE_LONGDATE) && !values.get(AACRVWTME).equals(CFG_EPVALUE_LONGTIME)) {
			warn.append("约会日期时间不匹配 " + values.get(AACRVWDTE) + " " + values.get(AACRVWTME) + ";");
			values.put(AACRVWTME, CFG_EPVALUE_LONGTIME);
			buffer.append("约会日期时间不匹配").append(" ");
		}

		if (values.get(AACACTCDE).toString().trim().length() == 0) {
			warn.append("行动代码无效 " + values.get(AACACTCDE) + ";");
			values.put(AACACTCDE, CFG_DEFAULT_CPM_CODE);
			buffer.append("行动代码无效").append(" ");
		}

		values.put(AACACTAMT, formatAmount(values.get(AACACTAMT).toString()));
		values.put(AACRVWAMT, formatAmount(values.get(AACRVWAMT).toString()));
		values.put(AACACTDTE, formatDate(values.get(AACACTDTE).toString()));
		values.put(AACACTTIME, formatTime(values.get(AACACTTIME).toString()));
		values.put(AACCMTDTE, formatDate(values.get(AACCMTDTE).toString()));
		values.put(AACRVWDTE, formatDate(values.get(AACRVWDTE).toString()));
		values.put(AACRVWTME, formatTime(values.get(AACRVWTME).toString()));

		String msg = buffer.toString().trim();
		String type = ConvTaskHandler.UPDATE;

		if (msg.length() > 0)
			ConvTaskHandler.getInstance().handle(type, null, msg);

		return warn.toString().length() == 0 ? null : warn.toString();

	}

	private String formatDate(String date) {
		return date.substring(0, 4) + "-" + date.substring(4, 6) + "-" + date.substring(6, 8);
	}

	private String formatTime(String time) {
		return time.substring(0, 2) + ":" + time.substring(2, 4) + ":" + time.substring(4, 6);
	}

	private String formatAmount(String amount) {
		return new BigDecimal(amount).toString();
	}

	@SuppressWarnings("unchecked")
	private String[] parseLine(HashMap values) {

		String[] array = new String[26];

		array[0] = values.get(AACAPPLID).toString();
		array[1] = values.get(AACBNKID).toString();
		array[2] = values.get(AACACCTNBR).toString();
		array[3] = values.get(AACRECSEQ).toString();
		array[4] = values.get(AACACTDTE).toString();
		array[5] = values.get(AACACTTIME).toString();
		array[6] = values.get(AACACTCDE).toString();
		array[7] = values.get(AACWRKCOLL).toString();
		array[8] = values.get(AACORGCOLL).toString();
		array[9] = values.get(AACCONTPLC).toString();
		array[10] = values.get(AACCONTPER).toString();
		array[11] = values.get(AACCMTDTE).toString();
		array[12] = values.get(AACACTAMT).toString();
		array[13] = values.get(AACRVWDTE).toString();
		array[14] = values.get(AACRVWTME).toString();
		array[15] = values.get(AACRVWAMT).toString();
		array[16] = values.get(AACMEMOLN1).toString();
		array[17] = values.get(AACMEMOLN2).toString();
		array[18] = values.get(AACMEMOLN3).toString();
		array[19] = values.get(AACMEMOLN4).toString();
		array[20] = values.get(AACMEMOLN5).toString();
		array[21] = values.get(AACMEMOLN6).toString();
		array[22] = values.get(AACMEMOLN7).toString();
		array[23] = values.get(AACMEMOLN8).toString();
		array[24] = values.get(AACFILBUF).toString();
		array[25] = values.get(AACFLDTE).toString();

		return array;
	}

	private String AACAPPLID = "AACT_APPL_ID";
	private String AACBNKID = "AACT_ACCT_BANK_ID";
	private String AACACCTNBR = "AACT_ACCT_NBR";
	private String AACRECSEQ = "AACT_REC_SEQ_NBR";
	private String AACACTDTE = "AACT_ACTION_DATE";
	private String AACACTTIME = "AACT_ACTION_TIME";
	private String AACACTCDE = "AACT_ACTION_CODE";
	private String AACWRKCOLL = "AACT_WORK_COLL_USER_ID";
	private String AACORGCOLL = "AACT_ORIG_COLL_ASSIGNED";
	private String AACCONTPLC = "AACT_CONTACT_PLACE";
	private String AACCONTPER = "AACT_CONTACT_PERSON";
	private String AACCMTDTE = "AACT_COMMIT_DATE";
	private String AACACTAMT = "AACT_ACTION_AMT";
	private String AACRVWDTE = "AACT_REVIEW_DATE";
	private String AACRVWTME = "AACT_REVIEW_TIME";
	private String AACRVWAMT = "AACT_REVIEW_AMT";
	private String AACMEMOLN1 = "AACT_MEMO_LINE1";
	private String AACMEMOLN2 = "AACT_MEMO_LINE2";
	private String AACMEMOLN3 = "AACT_MEMO_LINE3";
	private String AACMEMOLN4 = "AACT_MEMO_LINE4";
	private String AACMEMOLN5 = "AACT_MEMO_LINE5";
	private String AACMEMOLN6 = "AACT_MEMO_LINE6";
	private String AACMEMOLN7 = "AACT_MEMO_LINE7";
	private String AACMEMOLN8 = "AACT_MEMO_LINE8";
	private String AACFILBUF = "AACT_FILE_BUFFER";
	private String AACFLDTE = "AACT_FILE_DATE";

	private String generateKey(Object acctbankid, Object acctnbr) {
		return acctbankid.toString() + acctnbr.toString();
	}

	private String format(Date date, String pattern) {
		return DateUtils.format(date, pattern);
	}

	private Date parse(String date, String pattern) throws ParseException {
		return DateUtils.parse(date, pattern);
	}

}
