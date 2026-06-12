package net.atos.wcs.batch.risk;

import java.sql.SQLException;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.rule.help.RuleExecuteHelper;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.springframework.orm.hibernate3.HibernateCallback;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;

public class RiskClassifyWorkerThread extends Thread{
	
	static Logger logger = Logger.getLogger(RiskClassifyWorkerThread.class);
	
	private RiskCaseQueue queue = null;
	private volatile Throwable ex = null;
	private volatile boolean terminateFlag = false;
	private RiskClassifyJob riskClassifyJob;
	
	public RiskClassifyWorkerThread(String name,RiskCaseQueue queue){
		super(name);
		this.queue = queue;
	}
	
	public void run() {
		try {
			HibernateTemplateEx.getInstance().executeWithSession(
					new HibernateCallback() {
						public Object doInHibernate(Session session) throws HibernateException, SQLException {
							List idList;
							while (true) {
								if (terminateFlag) {
									logger.info(getName() + " is terminated!");
									break;
								}
								try {
									idList = (List) queue.getIdList();
								} catch (NoSuchElementException e) {
									// the queue is empty, break current thread
									break;
								}
								riskCase(idList);
								idList.clear();
							}
							return null;
						}
					});
		} catch (Throwable e) {
			e.printStackTrace();
			ex = e;
			logger.fatal("Risk classify faild!", e);
		}
	}
	public void riskCase(final List idList){
		final List<CaseSumNew> caseList = prepareCaseInfo(idList);
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session)
					throws HibernateException {
				
				for (Iterator<CaseSumNew> it = caseList.iterator(); it.hasNext();) {
					CaseSumNew caseSum = it.next();
					//执行M1风险规则
					String risk = RuleExecuteHelper.getInstance().calcRiskRule(caseSum);
					//执行M2风险规则
					String m2RiskLevel = RuleExecuteHelper.getInstance().calcRiskM2Rule(caseSum);
					//执行外包诉讼标识规则
					String outsourceLitigaFlag = RuleExecuteHelper.getInstance().calcOutLitFlagRule(caseSum);
					caseSum.setRiskLevel(risk);
					caseSum.setM2RiskLevel(m2RiskLevel);
					if(outsourceLitigaFlag != null){
						caseSum.setOutsourceLitigaFlag(outsourceLitigaFlag);
						caseSum.setOutsourceLitigaType(CCaseConstants.OUT_LIT_TYPE_SYSTEM);
					}
					HibernateTemplateEx.getInstance().update(caseSum);
				}
				caseList.clear();
				HibernateTemplateEx.getInstance().flush();
				HibernateTemplateEx.getInstance().clear();
				return null;
			}
		});
	}
	private List<CaseSumNew> prepareCaseInfo(List caseIdList){
		SQL caseSql = SQL.begin()
			.sql("select cs from CaseSumNew cs where cs.caseId ")
			.in(caseIdList).end();
		
		List queryList = HibernateTemplateEx.getInstance().findByHQL(caseSql);
		
		List<CaseSumNew> caseList = new LinkedList<CaseSumNew>();
		for (Iterator it = queryList.iterator(); it.hasNext();) {
			CaseSumNew caseSum = (CaseSumNew) it.next();
			caseList.add(caseSum);
		}
		queryList.clear();
		return caseList;
	}

	public Throwable getEx() {
		return ex;
	}

	public void setEx(Throwable ex) {
		this.ex = ex;
	}

	public boolean isTerminateFlag() {
		return terminateFlag;
	}

	public void setTerminateFlag(boolean terminateFlag) {
		this.terminateFlag = terminateFlag;
	}

	public RiskClassifyJob getRiskClassifyJob() {
		return riskClassifyJob;
	}

	public void setRiskClassifyJob(RiskClassifyJob riskClassifyJob) {
		this.riskClassifyJob = riskClassifyJob;
	}
	
}
