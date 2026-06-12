package workbench.apps.cc.functions.agent.task;

import org.quartz.JobExecutionContext;

import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartznew.JobTask;

public class UpdateAgentDataTask extends JobTask {
    
	public void run(JobExecutionContext context) throws Exception {
		// 更新案件索引号（在催）
		String updateCaseSql = "update pm_agent_data_new a set casSat='0',a.case_id="
				+ "(select b.case_id from cm_account b where b.acctnbr=a.acct_nbr and b.crdnbr=a.card_num fetch first 1 rows only) "
				+ " where a.case_id is null and exists(select" +
						" 1 from cm_account c where a.acct_nbr=c.acctnbr and a.card_num=c.crdnbr)";
      
		int uInt = JdbcTemplateEx.getInstance().update(updateCaseSql);
		// 满意案件索引号
		updateCaseSql = "update pm_agent_data_new a set a.casSat='1',a.case_id="
				+ "(select  b.case_id from cm_account_hs b,cm_case_hs c where b.acctnbr=a.acct_nbr and b.crdnbr=a.card_num" +
						" and c.case_id=b.case_id and b.satisfy_date>='2007-11-05' fetch first 1 rows only) "
				+ " where a.case_id is null and exists(select 1 from " +
						"cm_account_hs d,cm_case_hs e where d.case_id=e.case_id " +
						"and a.acct_nbr=d.acctnbr and a.card_num=d.crdnbr and d.satisfy_date>='2007-11-05')";
	
	   uInt = uInt + JdbcTemplateEx.getInstance().update(updateCaseSql);
	   
		// 更新满意帐户而案件未满意的案件索引号（在催）
		updateCaseSql = "update pm_agent_data_new a set casSat='0',a.case_id="
				+ "(select  b.case_id from cm_account_hs b,cm_case c " +
						" where b.satisfy_date>='2007-11-05' and b.acctnbr=a.acct_nbr and b.crdnbr=a.card_num and" +
						" c.case_id=b.case_id fetch first 1 rows only) "
				+ " where a.case_id is null and exists(select 1 from " +
						"cm_account_hs d,cm_case e where d.case_id=e.case_id" +
						" and d.acctnbr=a.acct_nbr and d.crdnbr=a.card_num and d.satisfy_date>='2007-11-05')";
		uInt = uInt + JdbcTemplateEx.getInstance().update(updateCaseSql);

		addMessage("successfully update  caseIds:" + uInt);
		

		uInt = 0;
		// 更新帐户索引号(在催）
		String updateActIdSql = "update pm_agent_data_new a set a.actSat='0',a.acct_entity_id="
				+ "(select b.acct_entity_id from cm_account b where b.acctnbr=a.acct_nbr and b.crdnbr=a.card_num) "
				+ " where a.acct_entity_id is null and exists(select 1 from cm_account c where " +
						"c.acctnbr=a.acct_nbr and c.crdnbr=a.card_num)";
		uInt = JdbcTemplateEx.getInstance().update(updateActIdSql);
		// 满意帐户索引号
		updateActIdSql = "update pm_agent_data_new a set a.actSat='1',a.acct_entity_id="
				+ "(select b.acct_entity_id from cm_account_hs b where b.satisfy_date>='2007-11-05' and  b.acctnbr=a.acct_nbr and b.crdnbr=a.card_num fetch first 1 rows only)"
				+ " where acct_entity_id is null and exists(" +
						"select 1 from cm_account_hs c where c.satisfy_date>='2007-11-05' and c.acctnbr=a.acct_nbr and c.crdnbr=a.card_num)";
		uInt = uInt + JdbcTemplateEx.getInstance().update(updateActIdSql);
		addMessage("successfully update  accountIds:" + uInt);

		// 更新帐户类型区分是A1,A2,A3,A4
		// uInt=0;
		String typeSql = "update pm_agent_data_new a set a.type='A4' where a.type is null and a.actSat='1' and a.casSat='1' " +
				"and exists(select 1 from cm_case_hs b where b.case_id=a.case_id)";
		//方式2：
		//String typeSql = "update pm_agent_data_new set type='A4' where type is null and actSat='1' and casSat='1'";
		
		int uInt1 = JdbcTemplateEx.getInstance().update(typeSql);
		addMessage("更新002全部满意A4:" + uInt1);

		typeSql = "update pm_agent_data_new set type='A2'  where  type is null and  actSat='0' "
				+ " and casSat='0'  and case_id in("
				+ " select distinct t1.case_id from"
				+ " (select  case_id,seq from pm_agent_data_new where actSat='0') t1 inner join "
				+ "(select case_id,seq from pm_agent_data_new where actSat='1')  t2 on(t1.case_id=t2.case_id) )";
		int uInt2 = JdbcTemplateEx.getInstance().update(typeSql);
		addMessage("更新002部分在委A2:" + uInt2);

		typeSql = "update pm_agent_data_new set type='A3'  where  type is null and  actSat='1' "
				+ " and casSat='0' and case_id in("
				+ " select distinct t1.case_id from "
				+ " (select  case_id,seq from pm_agent_data_new where actSat='0') t1 inner join "
				+ "(select case_id,seq from pm_agent_data_new where actSat='1')  t2 on(t1.case_id=t2.case_id) )";
		int uInt3 = JdbcTemplateEx.getInstance().update(typeSql);
		addMessage("更新002部分满意A3:" + uInt3);

		typeSql = "update pm_agent_data_new set type='A1' where type is null and actSat='0' and casSat='0' and case_id not in(select case_id from pm_agent_data_new where actSat='1')";
		int uInt4 = JdbcTemplateEx.getInstance().update(typeSql);
		addMessage("更新002全部在委A1:" + uInt4);

		String countSql = "select count(1) from pm_agent_data_new";

		long total = JdbcTemplateEx.getInstance().queryForLong(countSql);
		addMessage("pm_agent_data_new size:" + total);

		countSql = "select count(1) from pm_agent_data_new where type is null";
		long notype = JdbcTemplateEx.getInstance().queryForLong(countSql);
		addMessage("no type size:" + notype);

		countSql = "select count(1) from pm_agent_data_new where case_id is null";
		long noCaseId = JdbcTemplateEx.getInstance().queryForLong(countSql);
		addMessage("no caseId size:" + noCaseId);

		countSql = "select count(1) from pm_agent_data_new where acct_entity_id is null";
		long noAcctId = JdbcTemplateEx.getInstance().queryForLong(countSql);
		addMessage("no AcctId size:" + noAcctId);
        
		countSql = "select count(1) from pm_agent_data_new where type='A1'";
		long A1 = JdbcTemplateEx.getInstance().queryForLong(countSql);
		addMessage("002全部在委A1:" + A1);
		
		countSql = "select count(1) from pm_agent_data_new where type='A2'";
		long A2 = JdbcTemplateEx.getInstance().queryForLong(countSql);
		addMessage("002部分在委A2:" + A2);
		
		countSql = "select count(1) from pm_agent_data_new where type='A3'";
		long A3 = JdbcTemplateEx.getInstance().queryForLong(countSql);
		addMessage("002部分满意A3:" + A3);
		
		countSql = "select count(1) from pm_agent_data_new where type='A4'";
		long A4 = JdbcTemplateEx.getInstance().queryForLong(countSql);
		addMessage("002全部满意A4:" + A4);
//		if ((A1 + A2 + A3+A4)!=total) {
//			throw Exceptions.code("total !=A1+A2+A3+A4");
//		}
		removeEmptyCaseIdAndAcctId();
		removeDuplicate();
// 		if ((noAcctId + noCaseId + notype) > 0) {
//			throw Exceptions.code("error!");
//		}
	}
	private void removeDuplicate(){
		String sql="delete from pm_agent_data_new b where b.seq not in( "+
				 "select a.seq from pm_agent_data_new a, " +
				 "(select acct_nbr,card_num,uniq_seq_num,max(oper_date)  as opdate " +
				 " from pm_agent_data_new group by acct_nbr,card_num,uniq_seq_num) tmp1 " +
				 " where tmp1.acct_nbr=a.acct_nbr and tmp1.card_num=a.card_num " +
				 " and tmp1.uniq_seq_num=a.uniq_seq_num and tmp1.opdate=a.oper_date)";
	int deleteDuplicate=JdbcTemplateEx.getInstance().update(sql);
	addMessage("delete duplicate size:" + deleteDuplicate);
	}
	
	private void removeEmptyCaseIdAndAcctId(){
		String sql="delete from pm_agent_data_new b where b.case_id is null or b.acct_entity_id is null or b.type is null";
	int deleteDuplicate=JdbcTemplateEx.getInstance().update(sql);
	addMessage("delete empty null case_id and acct_entity size:" + deleteDuplicate);
	}

	public void rollBack(JobExecutionContext context) throws Exception {

	}

}
