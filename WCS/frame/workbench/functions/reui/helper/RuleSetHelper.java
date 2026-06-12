/*
 * Created on Dec 4, 2006
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.reui.helper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;

import workbench.entities.generated.RuleSetInfo;
import workbench.entities.generated.RuleSetTypeInfo;
import workbench.functions.reui.REUIConstant;
import workbench.functions.reui.bean.Attribute;
import workbench.functions.reui.bean.Entity;
import workbench.functions.reui.bean.ResultDef;
import workbench.functions.reui.bean.RuleSet;
import workbench.functions.reui.bean.RuleSetContent;
import workbench.functions.reui.bean.RuleSetDef;
import workbench.functions.reui.bean.Table;
import workbench.functions.reui.store.ContentStore;

/**
 * 该类用于将规则集定义(RuleSetDef)对象与规则集内容(RuleSetContent)对象
 * 进行组合获得RuleSet对象；
 * 
 * @author Ivan Yang
 *
 */
public class RuleSetHelper implements REUIConstant{

	
	/**
	 * RuleSetDef + RuleSetContent => RuleSet
	 * 
	 * @param ruleSetDef
	 * @param content
	 * @return
	 */
	public static RuleSet getRuleSet(RuleSetTypeInfo ruleSetTypeInfo, RuleSetInfo ruleSetInfo, String user){

		RuleSet ruleSet = new RuleSet();
		HashMap entityMap = new HashMap();
		HashMap attributeMap = new HashMap();
		HashMap resultDefMap = new HashMap();

		RuleSetDef ruleSetDef = RuleSetDefHelper.getRuleSetDef(ruleSetTypeInfo.getSeq());
		
		ruleSet.setRuleSetDef(ruleSetDef);
		ruleSet.setRuleSetInfo(ruleSetInfo);
		ruleSet.setRuleSetTypeInfo(ruleSetTypeInfo);
		ruleSet.setEntityMap(entityMap);
		ruleSet.setAttributeMap(attributeMap);
		ruleSet.setResultDefMap(resultDefMap);
		ruleSet.setStatus(RULE_STATUS_UNMODIFIED);
		
		/*
		 * init entityMap & attributeMap
		 */
		for (Iterator iter = ruleSetDef.getEntitys().iterator(); iter.hasNext();) {
			Entity entity = (Entity) iter.next();
			if(entityMap.containsKey(entity.getAlias())) throw new IllegalArgumentException("Entity alias duplicate! alias : " + entity.getAlias());
			entityMap.put(entity.getAlias(), entity);
			for (Iterator iterator = entity.getAttrList().iterator(); iterator.hasNext();) {
				Attribute attribute = (Attribute) iterator.next();
				if(attributeMap.containsKey(attribute.getAttr())) throw new IllegalArgumentException("Attribute duplicate! alias : " + attribute.getAttr());
				attributeMap.put(attribute.getAttr(), attribute);
			}
		}
		
		/*
		 * init resultDefMap
		 */
		for (Iterator iter = ruleSetDef.getResultDefs().iterator(); iter.hasNext();) {
			ResultDef resultDef = (ResultDef) iter.next();
			resultDefMap.put(resultDef.getKey(), resultDef);
		}
		
		if(ruleSetInfo == null){
			ruleSetInfo = new RuleSetInfo();
			ruleSetInfo.setModifyUser(user);
			ruleSetInfo.setRuleSetType(ruleSetTypeInfo);
			ruleSet.setRuleSetContent(createRuleSetContent());
			return ruleSet;
		}
		
		ContentStore contentStore = new ContentStore();
		RuleSetContent ruleSetContent = contentStore.getContent(ruleSetInfo);
		
		/*
		 * 若数据库中没有持久化的ruleSetContent对象则创建一个新的ruleSetContent对象
		 */
		if(ruleSetContent == null){
			ruleSetContent = createRuleSetContent();
			ruleSet.setRuleSetContent(ruleSetContent);
		} else {
			for (Iterator iter = ruleSetContent.getTables().values().iterator(); iter.hasNext();) {
				Table table = (Table) iter.next();
				table.setRule(ruleSet);
			}
			ruleSet.setRuleSetContent(ruleSetContent);
		}
		
		return ruleSet;
	}

	/**
	 * 创建一个新的RuleSetContent对象
	 * 
	 * @param ruleSetInfo
	 * @return
	 */
	public static RuleSetContent createRuleSetContent(){
		RuleSetContent content = new RuleSetContent();
		content.setTables(new HashMap());
		return content;
	}

	public static String getDateStr(Date date){
		if(date == null) return "";
		SimpleDateFormat format = new SimpleDateFormat(DATE_TIME_FORMAT);
		return format.format(date);
	}
	
	public static Date getDate(String dateStr, String pattern) throws ParseException{
		SimpleDateFormat format = new SimpleDateFormat(DATE_TIME_FORMAT);
		return format.parse(dateStr);
	}
}

