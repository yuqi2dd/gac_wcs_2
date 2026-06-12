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

public class OutScoreBatchInsertSqlupdateSaver implements DataSaver {
	
	protected final Log logger = LogFactory.getLog(getClass());
	private JdbcTemplateEx jdbcTemplateEx ;
	BatchSqlUpdate sqlUpdate  =null;
	Counter saveCounter=null; 
	Counter matchCounter = null;
	private static final int BATCH_SIZE = 10000;
	private static final int STRATEGY_LIMIT=100000;
	public void init() {
		jdbcTemplateEx=JdbcTemplateEx.getInstance();
		sqlUpdate= new BatchSqlUpdate();
		sqlUpdate.setBatchSize(BATCH_SIZE);
		sqlUpdate.setDataSource(jdbcTemplateEx.getDataSource());
		
		saveCounter = new Counter();
		matchCounter = new Counter();
	}

	public void save(List saveInfo,Map customerInfo) {
		if(saveInfo.size()>STRATEGY_LIMIT) {
			this.clear();
//			Map customerInfo = getCustomerInfo();
			saveCounter.setTotal(saveCounter.getTotal()+saveInfo.size());
			matchCounter.setTotal(matchCounter.getTotal()+saveInfo.size());
			sqlUpdate= new BatchSqlUpdate();
			sqlUpdate.setBatchSize(BATCH_SIZE);
			sqlUpdate.setDataSource(jdbcTemplateEx.getDataSource());

			sqlUpdate.setSql("insert into TMP_OUT_SCORE VALUES(?,?,?)");
			sqlUpdate.setTypes(new int[] {Types.CHAR,Types.INTEGER,Types.CHAR});
			insert(saveInfo, customerInfo);
			insertTmp();
			updateCaseSum();
			this.clear();
		}
		else {
			saveCounter.setTotal(saveCounter.getTotal()+saveInfo.size());
			matchCounter.setTotal(matchCounter.getTotal()+saveInfo.size());
			sqlUpdate= new BatchSqlUpdate();
			sqlUpdate.setBatchSize(BATCH_SIZE);
			sqlUpdate.setDataSource(jdbcTemplateEx.getDataSource());

			sqlUpdate.setSql("update cm_case_sum set case_action_o=?,case_score_o=? where case_id =?");
			sqlUpdate.setTypes(new int[] {Types.CHAR,Types.INTEGER,Types.CHAR});
			update(saveInfo, customerInfo);
		}
	}
	
	private void update(List saveInfo, Map customerInfo) {
		for (Iterator iter = saveInfo.iterator(); iter.hasNext();) {
			RecordBean bean = (RecordBean) iter.next();
			String caseId= (String) customerInfo.get(bean.getKey());
			bean.setCaseId(caseId);
		}
		List saveList=new ArrayList();
		for (Iterator iter = saveInfo.iterator(); iter.hasNext();) {
			RecordBean bean = (RecordBean) iter.next();
			String key = bean.getKey();
			String caseId = bean.getCaseId();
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
				params =new Object[] {bean.getAction(),(bean.getScore()),caseId};
			} catch (Exception e) {
				saveCounter.setError(saveCounter.getError()+1);
				logger.error(" Parsing Score Failed. content:"+bean, e);
				continue;
			}
			saveList.add(params);
			if(saveList.size()>BATCH_SIZE) {
				long start = System.currentTimeMillis();
				update2DB(saveList);
				System.out.println("update to db "+BATCH_SIZE+ " time cost:"
						+ (System.currentTimeMillis() - start) + "ms");
			}
		}
		update2DB(saveList);
	
	}

	/**
	 * update cm_case_sum ccs set CASE_SCORE_O=(select out_score from tmp_out_score where case_id = ccs.case_id)
	 *,CASE_action_O=(select out_action from tmp_out_score where case_id = ccs.case_id) where exists(select case_id from tmp_out_score where case_id =ccs.case_id);
	 */

	void clear() {
		long start = System.currentTimeMillis();
		SQL sql = SQL.begin().sql("delete from tmp_out_score").end();
		jdbcTemplateEx.update(sql);
		System.out.println("delete tmp_out_score time cost:" + (System.currentTimeMillis() - start)
				+ "ms");
		String sql2 ="delete from tmp_case_score";
		jdbcTemplateEx.update(sql2);
		System.out.println("delete tmp_case_score time cost:" + (System.currentTimeMillis() - start)
				+ "ms");
	}

	/**
	 * insert into tmp_case_score select ccs.case_id,(case when tos.out_score is null then ccs.case_score_o else tos.out_score end ) as out_score,
	 	(case when tos.out_action is null then ccs.case_action_o else tos.out_action end ) as out_action
	 	from cm_case_sum ccs left join tmp_out_score  tos on ccs.case_id = tos.case_id;
	 */
	void insertTmp() {
		long start = System.currentTimeMillis();

		String sql ="insert into tmp_case_score select ccs.case_id,(case when tos.out_score is null then ccs.case_score_o else tos.out_score end ) as out_score,"+
			"(case when tos.out_action is null then ccs.case_action_o else tos.out_action end ) as out_action"+
			" from cm_case_sum ccs left join tmp_out_score  tos on ccs.case_id = tos.case_id";
		jdbcTemplateEx.execute(sql);
		System.out.println("insert into tmp_case_score time cost:" + (System.currentTimeMillis() - start)
				+ "ms");
	}
	
	void updateCaseSum() {
		long start = System.currentTimeMillis();

		String sql ="UPDATE CM_CASE_SUM CCS SET (CASE_ACTION_O,CASE_SCORE_O)=(SELECT CASE_ACTION_O,CASE_SCORE_O FROM TMP_CASE_SCORE TCS WHERE TCS.CASE_ID =CCS.CASE_ID)";
		jdbcTemplateEx.execute(sql);
		System.out.println("UPDATE CM_CASE_SUM time cost:" + (System.currentTimeMillis() - start)
				+ "ms");
	}

	void insert(List saveInfo, Map customerInfo) {
		for (Iterator iter = saveInfo.iterator(); iter.hasNext();) {
			RecordBean bean = (RecordBean) iter.next();
			String caseId= (String) customerInfo.get(bean.getKey());
			bean.setCaseId(caseId);
		}
		List saveList=new ArrayList();
		for (Iterator iter = saveInfo.iterator(); iter.hasNext();) {
			RecordBean bean = (RecordBean) iter.next();
			String key = bean.getKey();
			String caseId = bean.getCaseId();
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
				params =new Object[] {caseId,(bean.getScore()),bean.getAction()};
			} catch (Exception e) {
				saveCounter.setError(saveCounter.getError()+1);
/*				logger.error(" Parsing Score Failed. content:"+bean, e);
*/				continue;
			}
			saveList.add(params);
			if(saveList.size()>BATCH_SIZE) {
				long start = System.currentTimeMillis();
				update2DB(saveList);
				System.out.println("insert to db "+BATCH_SIZE+ " time cost:"
						+ (System.currentTimeMillis() - start) + "ms");
			}
		}
		update2DB(saveList);
	
	}
	
	void update2DB(List saveList) {
		try {
			batchUpdate( saveList);
		} catch (Exception e) {
			logger.error("Batch update failed",e);
//			sqlUpdate.reset();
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
//		logger.info("Getting customer Info");
//		logger.info(sql.toString());
		List customerInfo= jdbcTemplateEx.find(sql);
		Map customerInfoMap= new HashMap();
		for (Iterator iter = customerInfo.iterator(); iter.hasNext();) {
			Map map = (Map) iter.next();
			String custnbr = (String) map.get("custnbr");
			String custbank = (String) map.get("custbank");
			String caseId = (String) map.get("case_id");
			customerInfoMap.put(custbank.trim()+"|"+custnbr.trim(), caseId);
		}
//		logger.info("Customer Info Size:"+customerInfoMap.size());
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
	
}