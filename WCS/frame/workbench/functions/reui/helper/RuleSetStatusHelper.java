/*
 * Created on Dec 11, 2006
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.reui.helper;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;

import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.reui.REUIConstant;
import workbench.functions.reui.IStatusModifiable;
import workbench.functions.reui.bean.RuleSet;
import workbench.functions.reui.bean.StatusItem;
import workbench.functions.reui.bean.Table;

/**
 * @author Ivan Yang
 *
 */
public class RuleSetStatusHelper implements REUIConstant{


	public final static ArrayList ruleStatus = new ArrayList();//规则集状态机集合
	public final static ArrayList tableStatus = new ArrayList();//决策表状态机集合
	
	/*
	 * 初始化状态机
	 */
	static{

		tableStatus.add(new StatusItem(TABLE_STATUS_UNMODIFIED, TABLE_ACTION_MODIFY, TABLE_STATUS_MODIFIED, false));
		tableStatus.add(new StatusItem(TABLE_STATUS_MODIFIED, TABLE_ACTION_REMOVE, TABLE_STATUS_REMOVED, false));
		tableStatus.add(new StatusItem(TABLE_STATUS_UNMODIFIED, TABLE_ACTION_REMOVE, TABLE_STATUS_REMOVED, false));
		tableStatus.add(new StatusItem(TABLE_STATUS_REMOVED, TABLE_ACTION_MODIFY, TABLE_STATUS_MODIFIED, false));
		tableStatus.add(new StatusItem(null, TABLE_ACTION_ADD, TABLE_STATUS_ADDED, false));
		tableStatus.add(new StatusItem(TABLE_STATUS_ADDED, TABLE_ACTION_REMOVE, null, true));
		tableStatus.add(new StatusItem(TABLE_STATUS_ADDED, TABLE_ACTION_MODIFY, TABLE_STATUS_ADDED, false));
		tableStatus.add(new StatusItem(TABLE_STATUS_MODIFIED, TABLE_ACTION_MODIFY, TABLE_STATUS_MODIFIED, false));
		tableStatus.add(new StatusItem(TABLE_STATUS_REMOVED, TABLE_ACTION_REMOVE, TABLE_STATUS_REMOVED, false));

		ruleStatus.add(new StatusItem(RULE_STATUS_UNMODIFIED, RULE_ACTION_MODIFY, RULE_STATUS_MODIFIED, false));
		ruleStatus.add(new StatusItem(RULE_STATUS_MODIFIED, RULE_ACTION_MODIFY, RULE_STATUS_MODIFIED, false));
		ruleStatus.add(new StatusItem(RULE_STATUS_MODIFIED, RULE_ACTION_DEPLOY_APPLY, RULE_STATUS_DEPLOY_APPLIED, false));
		ruleStatus.add(new StatusItem(RULE_STATUS_DEPLOY_APPLIED, RULE_ACTION_APPROVE, RULE_STATUS_DEPLOY, false));
		ruleStatus.add(new StatusItem(RULE_STATUS_DEPLOY_APPLIED, RULE_ACTION_REJECT, RULE_STATUS_MODIFIED, false));
		ruleStatus.add(new StatusItem(RULE_STATUS_DEPLOY, RULE_ACTION_CANCEL_DEPLOY_APPLY, RULE_STATUS_CANCEL_DEPLOY_APPLIED, false));
		ruleStatus.add(new StatusItem(RULE_STATUS_CANCEL_DEPLOY_APPLIED, RULE_ACTION_REJECT, RULE_STATUS_DEPLOY, false));
		ruleStatus.add(new StatusItem(RULE_STATUS_CANCEL_DEPLOY_APPLIED, RULE_ACTION_APPROVE, RULE_STATUS_MODIFIED, false));
		ruleStatus.add(new StatusItem(RULE_STATUS_DEPLOY, RULE_ACTION_DEPLOY, RULE_STATUS_UNMODIFIED, false));
		
	}
	

	/**
	 * 根据状态机修改决策表的状态
	 * 
	 * @param table
	 * @param action
	 * @param runnable
	 */
	public static void modifyTableStatus(Table table, String action, Runnable runnable, String ruleType){
		modifyRuleSetStatus(table.getRule(), RULE_ACTION_MODIFY, runnable, ruleType);
		modifyStatus(table, tableStatus, action, runnable);		
		
	}

	/**
	 * 根据状态机修改规则集的状态
	 * 
	 * @param rule
	 * @param action
	 * @param runnable
	 */
	public static void modifyRuleSetStatus(RuleSet rule, String action, Runnable runnable, String ruleType){
		modifyStatus(rule, ruleStatus, action, runnable);
		CacheManager m = null;
		Cache mapCache1 ;
		if(m==null){
			m = CacheManager.create();
		}
		if(!m.cacheExists("userCache")){
			m.addCache("userCache"); 
		}
		mapCache1 = m.getCache("userCache");
		Map mapRule = new HashMap();
		if(mapCache1.isKeyInCache("RULECACHE")){
			mapRule = (Map) mapCache1.get("RULECACHE").getValue();
			if(mapRule.containsKey(ruleType)){
				RuleSet rule1 = (RuleSet)mapRule.get(ruleType);
				rule1.setStatus(rule.getStatus());
				mapRule.put(ruleType, rule1);
				Element e = new Element("RULECACHE",mapRule);
				mapCache1.put(e);
			}
		}
		rule.getRuleSetInfo().setModifyTime(new Timestamp(System.currentTimeMillis()));
	}
	
	/**
	 * 修改状态
	 * 若状态机中execute为TRUE则执行runnable
	 * 
	 * @param modifiable
	 * @param statusList 	状态机列表
	 * @param action		执行的操作
	 * @param runnable
	 * @return 
	 */
	public static void modifyStatus(IStatusModifiable modifiable, List statusList, String action, Runnable runnable){
		StatusItem statusItem = null;
		for (Iterator iter = statusList.iterator(); iter.hasNext();) {
			StatusItem item = (StatusItem) iter.next();
			if(modifiable.getStatus() != null){
				if(modifiable.getStatus().equals(item.getFrom()) && action.equals(item.getAction())) statusItem = item;
			} else { 
				if(item.getFrom() == null && action.equals(item.getAction())) statusItem = item;
			}
		}
		
		if(statusItem == null) {
			System.out.println("err.rule.status_error:" + modifiable.getStatus() + " action:" + action);
			throw Exceptions.code("err.rule.status_error");
		}
		modifiable.setStatus(statusItem.getTo());
		if(statusItem.isExecute() && runnable != null) runnable.run();
	}
}