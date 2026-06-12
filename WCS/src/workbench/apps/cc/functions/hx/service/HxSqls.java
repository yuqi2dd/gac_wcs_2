package workbench.apps.cc.functions.hx.service;

import workbench.core.db.SQL;

public class HxSqls {
	/*
	 * 从cm_account中获取核销账户年、月时间 @param branchNumber @param accountNumber
	 */
	static SQL _getAcctBlockCodeDate(String branchNumber, String accountNumber) {
		return SQL.begin().sql(
				"select ACCTBLKDTE,ACCT_ENTITY_ID from cm_account t")
				.sql(" where t.ACCTNBR=?  ", accountNumber).sql(
						" and t.ACCTBANK=?", branchNumber).end();
	}
	/*
	 * 从cm_account中获去账户acct_entity_id
	 */
	static SQL _getAcctEntityId(String branchNumber, String accountNumber) {
		SQL hql = SQL.begin().sql(" from Account o where o.acctbank=?",branchNumber)
							.sql(" and o.acctnbr=?",accountNumber).end();
		return hql;
	}
	/*
	 * 根据myCase获取 其下所属的账户信息 @param case_id
	 */
	static SQL _getAcctByCaseId(String caseId) {
		return SQL.begin().sql("select * from CM_ACCOUNT t").sql(
				" where t.case_id=?  ", caseId).end();
	}
	/*
	 * 获取 核销调账单序号
	 */
	static SQL _getHxAdjustSequence(){
		return SQL.begin().sql("select nextval for hx_adjustement_sequence adjut_seq from sysibm.sysdummy1").end();
	}
	/*
	 * 获取 5为序列号
	 */
	static SQL _getHxSerialNumber(){
		return SQL.begin().sql("select nextval for HX_SEQUENCE hx_seq from sysibm.sysdummy1").end();
	}
}
