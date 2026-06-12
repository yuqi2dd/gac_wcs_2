package workbench.apps.css.job;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.sys.SysParamHandler;
/**
 * PaymentResult check job
 * @author CN01350
 * 
 * Fresh new design and implementation Payment Check.
 * TODO Installment handling.
 * 
 * @author WangTao 2012-01-18
 * 
 * Tables RECEIVABLE_PAID,CONTRACT_RECEIVABLE_PAID,GIRO_FORMAT,
	业务原始需求：
	 “账户问题”的判断逻辑如下： 
	1、  当天账户若有成功的自动扣款记录(Receipt，据Payment Mode来区分是否为自动扣款)，就归为非账户问题 
	2、  若不满足情况1，则判断当天是否有扣款失败记录。
	a)若无，则归为非账户问题；
	b)若有，则取当天最后一条失败扣款记录来做逻辑判断:
	i)若STS_REASON中包含如下四种字符串中的一种，则归为非账户问题
	   （1）余额不足 
	 （2）未缴纳小额账户管理费 
	 （3）交易透支 
	 （4）账户未激活 
	ii)否则，归为账户问题。
	
	重新理解为：
	    所有账户默认为非账户问题：
	    如果当天有扣款失败记录，
	       如果最后一条包含非问题账户字串(not_bad_acct_token)情况之一
	           非账户问题
	       如果 当天有自动还款（auto_payment_mode）成功记录
	           非账户问题：
	       其他
	           账户问题；
 *
 */
public class TFSPaymentResultCheckJob extends JobTask {


	private static final String PARAM_NOT_BAD_ACCT_TOKENS="NOT_BAD_ACCT_TOKENS";
	private static final String PARAM_AUTO_PAYMENT_MODE="AUTO_PAYMENT_MODE";
	
	private int errorCount =0;
	private int errorTolerance=0;
	
	private final static int MAX_MSG_NUM=10;
	//CustActionMonitorManager custActionMonitorManager;
	//CollectionCaseATransHandler ccATransHandler;
	
	Logger logger = Logger.getLogger( TFSPaymentResultCheckJob.class );

	private int successCount=0;
	public  void run(JobExecutionContext context) throws Exception{
 		 errorCount=0;
 		 successCount=0;
//		 setTolerance();
		
		logger.info("-=TFSPaymentResultCheckJob Start...=-");
		
		String notBadAcctTokens = SysParamHandler.getInstance().getParamValue(PARAM_NOT_BAD_ACCT_TOKENS);
		String autoPaymentMode = SysParamHandler.getInstance().getParamValue(PARAM_AUTO_PAYMENT_MODE);
		if(notBadAcctTokens==null) {
			logger.info( PARAM_NOT_BAD_ACCT_TOKENS+" Not Setted, Using default [EMPTYTOKENS]");
			notBadAcctTokens="EMPTYTOKENS";
		}
		if(autoPaymentMode==null) {
			logger.info( PARAM_AUTO_PAYMENT_MODE+" Not Setted, Using default []");
			autoPaymentMode="";
		}
		
		logger.debug("-=findCaseGiroFormat=-");
		List caseGiroList = findCaseGiroFormat();
		logger.debug("-=findCaseAutoPayment=-");
		List caseAutoPayment=findCaseAutoPayment(autoPaymentMode);
		
		logger.debug("-=handleGiroBadAccount=-");
		Set badAcctContractIds = handleGiroBadAccount( caseGiroList,notBadAcctTokens);
		
		logger.debug("-=handleCaseAutoPayment=-");
		Set autoPaymentAcctContractIds= handleCaseAutoPayment(caseAutoPayment);
		
		badAcctContractIds.removeAll(autoPaymentAcctContractIds);
		
		logger.debug("-=updateCaseSum=-");
		updateCaseSum(badAcctContractIds);
		
		addMessage("Error count:"+errorCount);
		addMessage("Success count:"+badAcctContractIds.size());
		
		logger.info("-=TFSPaymentResultCheckJob Stop...=-");
	}
	


	private void updateCaseSum(final Set contractSet) {
		// TODO Auto-generated method stub
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				// TODO Auto-generated method stub
				SQL updateGoodCase = SQL.begin().sql(" update CaseSum set badAcctFlag='N'").end();
				HibernateTemplateEx.getInstance().executeUpdate(updateGoodCase);
				Set updateSet= new HashSet();
				for (Iterator iterator = contractSet.iterator(); iterator.hasNext();) {
					String contractId = (String) iterator.next();
					updateSet.add(Long.parseLong(contractId));
					if(updateSet.size()>=100) {
						SQL updateBadCase = SQL.begin().sql(" update CaseSum set badAcctFlag='Y' where contractId ").in(updateSet).end();
						HibernateTemplateEx.getInstance().executeUpdate(updateBadCase);
						updateSet.clear();
					}
				}
				if(updateSet.size()>0) {
					SQL updateBadCase = SQL.begin().sql(" update CaseSum set badAcctFlag='Y' where contractId ").in(updateSet).end();
					HibernateTemplateEx.getInstance().executeUpdate(updateBadCase);
				}
				return null;
			}
		});
    	
	}

	Set handleGiroBadAccount(List caseGiroList, String badAcctTokens) {
    	
    	String[] badAcctTokenArray= badAcctTokens.split(",");
    	Set<String> notBadcontractIdSet= new HashSet<String>();
    	Set<String> allContractIds= new HashSet<String>();
    	for (Iterator iterator = caseGiroList.iterator(); iterator.hasNext();) {
			Map giro = (Map) iterator.next();
			String stsReason= (String) giro.get("STS_REASON");
			String contractId=  giro.get("CONTRACT_ID").toString();
			if(allContractIds.contains(contractId)) {//process only one giro and skip all next.
				continue;
			}
			allContractIds.add(contractId);
			for (int i = 0; i < badAcctTokenArray.length; i++) {//not bad account for containning such token.
				if(stsReason!=null) {
					if(stsReason.indexOf(badAcctTokenArray[i])>=0) {
						notBadcontractIdSet.add(contractId);
					}
				}
			}
		}
    	allContractIds.removeAll(notBadcontractIdSet);
    	return allContractIds;
	}
	
	Set handleCaseAutoPayment(List caseAutoPayment) {
		Set<String> autoPaymentContractIds= new HashSet<String>();
		for (Iterator iterator = caseAutoPayment.iterator(); iterator.hasNext();) {
			Map autoPayment = (Map) iterator.next();
			String contractId= autoPayment.get("CONTRACT_ID").toString();
			autoPaymentContractIds.add(contractId);
		}
		return autoPaymentContractIds;
	}
	
	private List findCaseGiroFormat() {
		Date prevDate=getPreBizDate();
		prevDate.setHours(0);
		prevDate.setMinutes(0);
		prevDate.setSeconds(0);
		SQL giroSql = SQL.begin().sql(" SELECT STS_REASON ,CCS.CONTRACT_ID from GIRO_FORMAT GF, CM_CASE_SUM CCS ")
								.sql(" WHERE CCS.CONTRACT_NO=GF.CONTRACT_NBR ")
								.sql(" AND  UPDATE_FLAG in('A','U') AND  GF.EXECUTION_DTE=? ",prevDate)
								.sql(" ORDER BY GIRO_FILE_ID DESC")
								.end();
		List giroResult =JdbcTemplateEx.getInstance().find(giroSql);
		
		 
		return giroResult;
	}
	
    private List findCaseAutoPayment(String autoPaymentMode) {

    	Date prevDate=getPreBizDate();
		prevDate.setHours(0);
		prevDate.setMinutes(0);
		prevDate.setSeconds(0);
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
		String[] autoPaymentModeCode= autoPaymentMode.split(",");
		SQL autoPaymentSql = SQL.begin().sql(" SELECT distinct RP.CONTRACT_ID from  RECEIVABLE_PAID RP, CM_CASE_SUM CCS ")
						.sql(" WHERE CCS.CONTRACT_ID=RP.CONTRACT_ID ")
						.sql(" AND  UPDATE_FLAG in('A','U') AND to_char(RP.EXECUTION_DTE,'YYYY-MM-DD')=? ",simpleDateFormat.format(prevDate))
						.sql(" AND RP.PAYMENT_MODE_CDE ").in(autoPaymentModeCode)
						.end();
		List autoPaymentResult =JdbcTemplateEx.getInstance().find(autoPaymentSql);
    	
    	return autoPaymentResult;
	}
 
	public  void rollBack(JobExecutionContext context) throws Exception{
		
	}
 
 

 
}
