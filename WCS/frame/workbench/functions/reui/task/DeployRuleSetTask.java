/*
 * Created on Apr 6, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.reui.task;

import java.sql.Timestamp;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;

import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.entities.generated.RuleSetInfo;
import workbench.entities.generated.RuleSetTypeInfo;
import workbench.functions.quartznew.JobTask;
import workbench.functions.reui.REUIConstant;
import workbench.functions.reui.bean.RuleSet;
import workbench.functions.reui.helper.DroolsHelper;
import workbench.functions.reui.helper.RuleSetHelper;
import workbench.functions.rule.IRuleManager;
import workbench.utils.DateUtils;

/**
 * @author Ivan Yang
 *
 */
public class DeployRuleSetTask extends JobTask implements REUIConstant {

	static Logger logger = Logger.getLogger(JobTask.class);
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#run(org.quartz.JobExecutionContext)
	 */
	public void run(JobExecutionContext context) throws Exception {

		IRuleManager ruleManager = (IRuleManager) BeanLoader.getBean("ruleManager");
		
		List list = HibernateTemplateEx.getInstance().find("from RuleSetTypeInfo rst, RuleSetInfo rs " +
				" where rst.seq = rs.ruleSetType.seq " +
				" and rst.preRuleSetSeq != null " +
				" and rs.deployMethod = '" + DEPLOY_METHOD_DELAY + "' " +
				" and TO_DATE(rs.preDeployTime, 'yyyy-MM-dd') <= TO_DATE('" + DateUtils.format(getBizDate(), "yyyy-MM-dd") + "', 'yyyy-MM-dd') ");
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			RuleSet ruleSet = null;
			try {
				Object[] array = (Object[]) iter.next();
				final RuleSetTypeInfo ruleSetTypeInfo = (RuleSetTypeInfo) array[0];
				final RuleSetInfo ruleSetInfo = (RuleSetInfo) array[1];
				ruleSet = RuleSetHelper.getRuleSet(ruleSetInfo.getRuleSetType(), ruleSetInfo, null);
				final String content = DroolsHelper.getRuleStr(ruleSetInfo);
				ruleManager.parseCheck(content);
				ruleSetTypeInfo.setCurRuleSetSeq(ruleSet.getRuleSetTypeInfo().getPreRuleSetSeq());
				ruleSetTypeInfo.setPreRuleSetSeq(null);
				ruleSet.getRuleSetInfo().setDeployTime(new Timestamp(System.currentTimeMillis()));
				getJobHibernateTemplate().runInTransaction(new HibernateRunnable(){
					public Object doInHibernate(Session session) throws HibernateException {
						EntityManager.getInstance().save(ruleSetTypeInfo);
						EntityManager.getInstance().save(ruleSetInfo);
						return null;
					}
				});
				ruleManager.deploy(ruleSetTypeInfo.getSeq(), content);
				addMessage("Deploy Successfully!  " + ruleSetTypeInfo.getRuleSetName());
			} catch (Exception e) {
				addMessage("Deploy Faild! " + ruleSet.getRuleSetTypeInfo().getRuleSetName());
				logger.fatal("deploy faild!  " + ruleSet.getRuleSetTypeInfo().getRuleSetName(), e);
			}
		}
		
		
	}

	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#rollBack(org.quartz.JobExecutionContext)
	 */
	public void rollBack(JobExecutionContext context) throws Exception {

	}

	/**
	 * @param args
	 * @throws Exception 
//	 */
//	public static void toBeDel(String[] args) throws Exception {
//		DeployRuleSetTask task = new DeployRuleSetTask();
//		task.run(null);
//	}

}

