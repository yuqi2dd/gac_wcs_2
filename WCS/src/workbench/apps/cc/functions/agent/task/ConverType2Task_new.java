package workbench.apps.cc.functions.agent.task;

import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;

public class ConverType2Task_new extends JobTask {
	private Logger logger = Logger.getLogger(ConverType2Task_new.class);
    
	public void run(JobExecutionContext context) throws Exception {
		clearData();
		Map allCase = getAgentCaseHand();//取出目前最新的委外案件信息（手别，委外金额）
		Map agentCaseHsMap = getAgentCaseHs();//取出历史委外帐户信息（分案件存放）
		Map agetnCaseMap = getAgentCaseAccount();
		Iterator it = allCase.keySet().iterator();
		int b1=0,b2=0;
		while (it.hasNext()) {
			String caseId = (String) it.next();
			Map content = (Map) allCase.get(caseId);
			String hand = content.get("HAND").toString();
			String plac_date = DateUtils.format(
					(Date) content.get("PLAC_DATE"), "yyyy-MM-dd");
			String plac_amt = content.get("PLAC_AMT").toString();
			String agentCaseId=content.get("AGENT_CASE_ID").toString();
			
			List acctList = (List) agetnCaseMap.get(caseId);
			List acctHsList = (List) agentCaseHsMap.get(caseId);
			String type = getType(acctList, acctHsList);
			if (type.equals("B1")) {
				String agentSeq=(String)content.get("AGENT_SEQ");
				if(agentSeq==null){
					agentSeq=" ";
				}
				String agent_id=(String)content.get("AGENT_ID");
				if(agent_id==null){
					agent_id="1234567890";
				}
				if(acctHsList!=null&&acctHsList.size()>0)
				   b1=b1+insertOne003_B1(acctHsList, caseId, plac_date, plac_amt, hand,agentSeq,agent_id,agentCaseId);
			} else if (type.equals("B23")) {
				if(acctHsList!=null&&acctHsList.size()>0)
				   b2=b2+insertOne003_B2(acctHsList, caseId, plac_date, plac_amt, hand,agentCaseId);
			}
		}
		
		logger.info("B1："+b1+"|B2:"+b2);
		this.addMessage("B1："+b1+"|B2:"+b2);
	}

	public int insertOne003_B1(List acctList, String oldCaseId,
			String plac_date, String plac_amt, String hand,String agent_seq,String agent_id,String agent_case_id) {
		SQL sql = SQL
				.begin()
				.sql(
						"insert into SAT_003_TABLE(OLD_CASE_ID,acct_entity_id,type,"
								+ "acctnbr,crdnbr,agent_amount,currency,plac_date,plac_amt,hand,agent_seq,agent_id," +
										"agent_case_id,bank)"
								+ " select ac.case_id,ac.acct_entity_id,'B1',"
								+ "ac.acctnbr,ac.crdnbr,ac.acctoutbal,ac.acctcurr,'"
								+ plac_date + "'," + plac_amt + "," + hand+",'"+agent_seq+"','"+agent_id+"',"
								+agent_case_id +",ac.acctbank from cm_account_hs ac "
								+ " where ac.acct_entity_id ").in(acctList)
				.end();
		return JdbcTemplateEx.getInstance().update(sql);

	}

	public int insertOne003_B2(List acctList, String oldCaseId,
			String plac_date, String plac_amt, String hand,String agentCaseId) {
		SQL sql = SQL
				.begin()
				.sql(
						"insert into SAT_003_TABLE(OLD_CASE_ID,new_case_id,acct_entity_id,type,"
								+ "acctnbr,crdnbr,agent_amount,plac_date,plac_amt,hand,currency,agent_case_id,bank) "
								+ "select ac.case_id,ac.case_id,ac.acct_entity_id,'B2',"
								+ "ac.acctnbr,ac.crdnbr,ac.acctoutbal,'"
								+ plac_date + "'," + plac_amt + "," + hand
								+ ",ac.acctcurr," +agentCaseId+",ac.acctbank from cm_account_hs ac "
								+ " where ac.acct_entity_id ").in(acctList)
				.end();
		return JdbcTemplateEx.getInstance().update(sql);

	}
	public int updateCCFlag(List acctList){
	String today=DateUtils.getBusinessDate("yyyy-MM-dd","0001");
	SQL sql=SQL.begin().sql("update cm_account set cc_flag='MA' , cc_flag_date='"+today+"' where cc_flag!='MA' and acct_entity_id ").in(acctList).end();
	return JdbcTemplateEx.getInstance().update(sql);
	}
	public int updateCCFlagAll(){
		String today=DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		String sql="update cm_account set cc_flag='MA' , cc_flag_date='"+today +
				"' where cc_flag!='MA' and case_id in(select case_id from pm_agent_case)";
		return JdbcTemplateEx.getInstance().update(sql);
	}

	public String getType(List acctList, List acctHsList) {
		if (acctList == null && acctHsList == null) {
			return "ER";
		}
		if (acctList == null && acctHsList != null) {
			return "B1";// 全部满意
		}
		if (acctList != null && acctHsList == null) {
			return "B4";// 全部在催
		}
		if (acctList != null && acctHsList != null) {
			return "B23";// B2：部分满意；B3：部分在催
		}
		return "ER";
	}

	private Map getAgentCaseHs() {
		String sql = "select distinct a.case_id,a.acct_entity_id from cm_account_hs a,cm_case_hs c,pm_agent_case b "
				+ "where b.plac_date>='2007-11-05' and a.case_id=b.case_id and c.case_id=a.case_id";
		List list = JdbcTemplateEx.getInstance().queryForList(sql);
		if (list == null) {
			return null;
		}
		Map caseMap = new HashMap(list.size());
		Iterator it = list.iterator();
		while (it.hasNext()) {
			Map map = (Map) it.next();
			String caseId = (String) map.get("CASE_ID");
			List acctlist = (List) caseMap.get(caseId);
			if (acctlist == null) {
				acctlist = new LinkedList();
				caseMap.put(caseId, acctlist);
			}
			acctlist.add((String) map.get("ACCT_ENTITY_ID"));
		}
		return caseMap;
	}

	private Map getAgentCaseAccount() {
		String sql = "select distinct a.case_id,acct_entity_id from cm_account a,cm_case c,pm_agent_case b "
				+ "where b.plac_date>='2007-11-05' and a.case_id=b.case_id and c.case_id=a.case_id";
		List list = JdbcTemplateEx.getInstance().queryForList(sql);
		if (list == null) {
			return null;
		}
		Map caseMap = new HashMap(list.size());
		Iterator it = list.iterator();
		while (it.hasNext()) {
			Map map = (Map) it.next();
			String caseId = (String) map.get("CASE_ID");
			List acctlist = (List) caseMap.get(caseId);
			if (acctlist == null) {
				acctlist = new LinkedList();
				caseMap.put(caseId, acctlist);
			}
			acctlist.add((String) map.get("ACCT_ENTITY_ID"));
		}
		return caseMap;
	}

	public Map getAgentCaseHand() {
		String sql = "select case_id,hand, plac_amt, plac_date,agent_id,batchnumber," +
				"due_date,agent_seq,agent_case_id from  pm_agent_case where  (case_id,plac_date) in( "
				+ "select case_id,max(plac_date)from pm_agent_case where plac_date>='2007-11-05'"
				+ " group by case_id)";
		List list = JdbcTemplateEx.getInstance().queryForList(sql);
		if (list == null) {
			return null;
		}
		Map caseMap = new HashMap(list.size());
		Iterator it = list.iterator();
		while (it.hasNext()) {
			Map map = (Map) it.next();
			String caseId = (String) map.get("CASE_ID");
			caseMap.put(caseId, map);
		}
		return caseMap;
	}

	public int countAll() {
		String sql = "select count(1) from pm_agent_case a where plac_date>='2007-11-05'";
		return JdbcTemplateEx.getInstance().queryForInt(sql);
	}
	public void clearData(){
		 String delSql="delete from SAT_003_TABLE";

		 JdbcTemplateEx.getInstance().execute(delSql);
	}

	public void rollBack(JobExecutionContext context) throws Exception {
	        
	}

}
