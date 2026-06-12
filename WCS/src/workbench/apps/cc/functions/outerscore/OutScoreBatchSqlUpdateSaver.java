package workbench.apps.cc.functions.outerscore;

import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.jdbc.object.BatchSqlUpdate;

import workbench.apps.cc.functions.outerscore.OutScoreLoader.RecordBean;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;

public class OutScoreBatchSqlUpdateSaver implements DataSaver {

	public void init() {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException();
	}

	public void save(List saved, Map customerInfo) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException();
	}

	public void close() {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException();
	}

	public Map getCustomerInfo() {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException();
	}/*
	
	protected final Log logger = LogFactory.getLog(getClass());
	private JdbcTemplateEx jdbcTemplateEx ;
	BatchSqlUpdate sqlUpdate  =null;
	Counter saveCounter=null; 
	Counter matchCounter = null;
	private static final int BATCH_SIZE = 5000;
	public void init() {
		jdbcTemplateEx=JdbcTemplateEx.getInstance();
		sqlUpdate= new BatchSqlUpdate();
		sqlUpdate.setBatchSize(BATCH_SIZE);
		sqlUpdate.setDataSource(jdbcTemplateEx.getDataSource());
		sqlUpdate.setSql("update cm_case_sum set " +
				" CASE_SCORE_O=?, CASE_ACTION_O=?"+
				" where cm_case_sum.case_id =?");
		sqlUpdate.setTypes(new int[] {Types.INTEGER,Types.CHAR,Types.CHAR});
		saveCounter = new Counter();
		matchCounter = new Counter();
	}

	public void save(Map saveInfo,Map customerInfo) {
//		Map customerInfo = getCustomerInfo();
		saveCounter.setTotal(saveInfo.size());
		matchCounter.setTotal(saveInfo.size());
		update(saveInfo, customerInfo);
	}

	void update(Map saveInfo, Map customerInfo) {
		List saveList=new ArrayList();
		for (Iterator iter = saveInfo.keySet().iterator(); iter.hasNext();) {
			String key = (String) iter.next();
			String caseId=(String) customerInfo.get(key);
			RecordBean bean = (RecordBean) saveInfo.get(key);
			if(caseId==null) {
				matchCounter.setError(matchCounter.getError()+1);
				logger.error("Unmatched customer Info:"+
						"custbank:["+key.split("\\|")[0]+"]" +
						"custnbr:["+key.split("\\|")[1]+"]"+"\n"
						+"content:"+bean.toString());
				continue;
			}
			matchCounter.setSuccess(matchCounter.getSuccess()+1);
			Object[] params=null;
			try {
				params =new Object[] {Integer.valueOf(bean.getScore()),bean.getAction(),caseId};
			} catch (Exception e) {
				saveCounter.setError(saveCounter.getError()+1);
				logger.error(" Parsing Score Failed. content:"+bean, e);
				continue;
			}
			saveList.add(params);
			if(saveList.size()>BATCH_SIZE)
//				update2DB(saveList);
				update2DB(saveList);
		}
		update2DB(saveList);
	
	}
	
	void update2DB(List saveList) {
		try {
			batchUpdate( saveList);
		} catch (Exception e) {
			logger.error("Batch update failed",e);
			sqlUpdate.reset();
			singleUpdate(saveList);
		}
		logger.info("updated size:"+saveList.size());
		saveList.clear();
	}
	
	void batchUpdate(List saveList) {
		for (Iterator iter = saveList.iterator(); iter.hasNext();) {
			Object[] element = (Object[]) iter.next();
			sqlUpdate.update(element);
		}
		sqlUpdate.flush();
		saveCounter.setSuccess(saveCounter.getSuccess()+saveList.size());
	}
	
	void singleUpdate(List saveList) {
		for (Iterator iter = saveList.iterator(); iter.hasNext();) {
			Object[] element = (Object[]) iter.next();
			try {
				sqlUpdate.update(element);
				sqlUpdate.flush();
				saveCounter.setSuccess(saveCounter.getSuccess()+1);
			} catch (Exception e) {
				logger.error("Single update failed: params:"+
						"["+element[0]+"],"+
						"["+element[1]+"],"+
						"["+element[2]+"]"
						, e);
				saveCounter.setError(saveCounter.getSuccess()+1);
			}
		}
		
	}
	
	public Map getCustomerInfo() {
		SQL sql = SQL.begin()
				.sql("select case_id,custnbr,custbank from cm_customer cc join cm_case_sum ccs on (cc.cust_entity_id =ccs.cust_entity_id) where case_id is not null").end();
		List customerInfo= jdbcTemplateEx.find(sql);
		Map customerInfoMap= new HashMap();
		for (Iterator iter = customerInfo.iterator(); iter.hasNext();) {
			Map map = (Map) iter.next();
			String custnbr = (String) map.get("custnbr");
			String custbank = (String) map.get("custbank");
			String caseId = (String) map.get("case_id");
			customerInfoMap.put(custbank.trim()+"|"+custnbr.trim(), caseId);
		}
		logger.info("Customer Info Size:"+customerInfoMap.size());
		return customerInfoMap;
	}

	public void close() {
		sqlUpdate=null;
	}

	public JdbcTemplateEx getJdbcTemplateEx() {
		return jdbcTemplateEx;
	}

	public BatchSqlUpdate getSqlUpdate() {
		return sqlUpdate;
	}

	public void setJdbcTemplateEx(JdbcTemplateEx jdbcTemplateEx) {
		this.jdbcTemplateEx = jdbcTemplateEx;
	}

	public void setSqlUpdate(BatchSqlUpdate sqlUpdate) {
		this.sqlUpdate = sqlUpdate;
	}

	public Counter getMatchCounter() {
		return matchCounter;
	}

	public Counter getSaveCounter() {
		return saveCounter;
	}

	public void setMatchCounter(Counter matchCounter) {
		this.matchCounter = matchCounter;
	}

	public void setSaveCounter(Counter saveCounter) {
		this.saveCounter = saveCounter;
	}
	
*/}