package workbench.apps.cc.functions.conversion.one;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.util.Assert;

import workbench.app.cc.entities.generated.CustomerField;
import workbench.app.cc.entities.generated.CustomerFieldId;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;

public class SummarizeCustFieldJobTask extends JobTask implements ConversionConstants {

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	private String VAR_BANKNBR = "ACCTBANK";
	private String VAR_ACCTNBR = "ACCTNBR";
	private String VAR_CUSTNBR = "CUSTNBR";
	private String VAR_REC_NO = "RECORD";
	private String VAR_MF_DATE = "MEMDATE";
	private String VAR_COLL_ID = "MEMCOLLID";
	private String VAR_COMMENT = "COLLMEMO";
	private String VAR_AC_STATUS = "ACCTSTATUS";
	private String VAR_REC_STATUS = "RECORDSTATUS";

	@Override
	public void run(JobExecutionContext context) throws Exception {

		String propValue = ConversionHandler.getPropValue(CFG_PROPFILE_INTERFACE, CFG_CONV_APP_SUBPATH, false, null);
		String subPath = propValue + File.separator + LOGFILE_APP_COLL_MEMO_SUM_ERR;
		String filePath = ConversionHandler.getPSFullPath(subPath, true, true);
		addMessage("日志记录文件:" + filePath);

		BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, false));

		String sql = SQLMapService.getSQLByName(SQL_SELECT_OF_QUERY_COLL_MEMO);
		List list = JdbcTemplateEx.getInstance().queryForList(sql);

		Map<CustomerFieldId, CustomerField> custFieldMap = new HashMap<CustomerFieldId, CustomerField>();
		CustomerFieldId id = null, previousId = null;

		long handledNumber = 0, summarizeNumber = 0;

		for (Iterator iter = list.iterator(); iter.hasNext();) {

			handledNumber++;

			if (handledNumber % 50000 == 0 || handledNumber == list.size())
				addMessage("处理CPM账户催收备注 " + handledNumber);

			Map<String, Object> map = (Map<String, Object>) iter.next();

			try {
				String warnMsg = this.validate(map);
				if (warnMsg != null) {
					writer.write(formatMessage(map, "警告信息:" + warnMsg));
					writer.write(CFG_CARRIAGE_RETURN);
					writer.flush();
					ConvTaskHandler.getInstance().handle(ConvTaskHandler.UPDATE, null, "警告信息:" + warnMsg);
				}
			} catch (Exception e) {
				writer.write(formatMessage(map, "错误信息:" + e.getMessage()));
				writer.write(CFG_CARRIAGE_RETURN);
				writer.flush();
				ConvTaskHandler.getInstance().handle(ConvTaskHandler.UPDATE, null, "错误信息:" + e.getMessage());
				continue;
			}

			id = new CustomerFieldId(map.get(VAR_CUSTNBR).toString(), map.get(VAR_BANKNBR).toString());

			if (!id.equals(previousId) && custFieldMap.size() > 5000) {
				batchSave(new ArrayList<CustomerField>(custFieldMap.values()));
				summarizeNumber += custFieldMap.size();
				custFieldMap.clear();
			}

			CustomerField custField = custFieldMap.get(id);
			custField = this.handleCustField(custField, map);

			custField.setId(id);
			custFieldMap.put(id, custField);

			previousId = id;

		}

		this.batchSave(new ArrayList<CustomerField>(custFieldMap.values()));
		summarizeNumber += custFieldMap.size();
		custFieldMap.clear();

		addMessage("汇总WCS客户催收备注 " + summarizeNumber);

	}

	private String validate(Map<String, Object> map) {

		StringBuffer warn = new StringBuffer();

		if (!"Y".equals(map.get(VAR_AC_STATUS)))
			throw new RuntimeException("账户不能匹配客户");

		if (!"N".equals(map.get(VAR_REC_STATUS)))
			throw new RuntimeException("客户催收备注已汇总");

		try {
			String input = map.get(VAR_MF_DATE).toString(), ptn = CFG_PATTERN_LONGDATE;
			String output = DateUtils.format(DateUtils.parse(input, ptn), ptn);
			Assert.isTrue(output.equals(input), "备注日期有误");
		} catch (Exception e) {
			warn.append(e.getMessage() + " " + map.get(VAR_MF_DATE) + ";");
			map.put(VAR_MF_DATE, CFG_DEFAULT_DATE);
		}

		return warn.toString().length() == 0 ? null : warn.toString();

	}

	private String formatMessage(Map<String, Object> values, String message) {
		StringBuffer buf = new StringBuffer();
		buf.append("记录号:" + values.get(VAR_REC_NO) + " ");
		buf.append("银行号:" + values.get(VAR_BANKNBR) + " ");
		buf.append("账户号:" + values.get(VAR_ACCTNBR) + " ");
		buf.append("客户号:" + values.get(VAR_CUSTNBR) + " ");
		buf.append(message);
		return buf.toString();
	}

	private void batchSave(final List<CustomerField> list) {
		HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				for (Iterator<CustomerField> iter = list.iterator(); iter.hasNext();) {
					CustomerField entity = iter.next();
					try {
						HibernateTemplateEx.getInstance().save(entity);
					} catch (Exception e) {
						String errMsg = "BANKNBR:" + entity.getBanknbr();
						errMsg += " " + "CUSTNBR:" + entity.getCustnbr();
						errMsg += " " + "COMMENT:" + entity.getCustomerComment();
						throw new HibernateException(errMsg, e);
					}
				}
				return null;
			}
		};
		HibernateTemplateEx.getInstance().runInTransaction(callback);
		HibernateTemplateEx.getInstance().clear();
	}

	private CustomerField handleCustField(CustomerField custField, Map<String, Object> map) {

		String collId = map.get(VAR_COLL_ID).toString();
		String collMemo = map.get(VAR_COMMENT).toString();
		Timestamp memoTime = parseTimestamp(map.get(VAR_MF_DATE).toString());

		if (custField == null) {
			custField = new CustomerField();
			custField.setActionUser(collId);
			custField.setModifyDatetime(memoTime);
			custField.setBanknbr(map.get(VAR_BANKNBR).toString());
			custField.setCustnbr(map.get(VAR_CUSTNBR).toString());
			custField.setCustomerComment(collMemo);
		} else {
			Timestamp prevMemoTime = custField.getModifyDatetime();
			if (prevMemoTime.before(memoTime)) {
				custField.setActionUser(collId);
				custField.setModifyDatetime(memoTime);
			}
			String prevComment = custField.getCustomerComment();
			custField.setCustomerComment(prevComment + collMemo);
		}
		
		return custField;
	}

	private Timestamp parseTimestamp(String date) {
		date = CFG_EPVALUE_LONGDATE.equals(date) ? CFG_DEFAULT_DATE : date;
		String format = date.substring(0, 4) + "-" + date.substring(4, 6) + "-" + date.subSequence(6, 8);
		return Timestamp.valueOf(format + " " + CFG_EPVALUE_FULLTIME + ".000000");
	}

}
