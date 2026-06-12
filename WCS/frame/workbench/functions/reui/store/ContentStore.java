/*
 * Created on Dec 5, 2006
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.reui.store;

import java.util.HashMap;

import com.opensymphony.module.propertyset.PropertySet;
import com.opensymphony.module.propertyset.PropertySetManager;

import workbench.entities.generated.RuleSetInfo;
import workbench.functions.reui.REUIConstant;
import workbench.functions.reui.bean.RuleSetContent;
import workbench.functions.reui.helper.RuleSetContentHelper;

/**
 * 对RuleSetContent类持久化的一个工具类
 * 
 * @author Ivan Yang
 *
 */
public class ContentStore {

	public void addContent(RuleSetInfo ruleSetInfo, RuleSetContent ruleSetContent) {
		RuleSetContentHelper.content2Db(ruleSetInfo, ruleSetContent);
//		HashMap args = new HashMap(1);
//		args.put(Constant.OS_GLOBALKEY, Constant.RS_GLOBALKEY);
//		PropertySet propertySet = PropertySetManager.getInstance(Constant.OS_JDBC, args);
//		propertySet.setAsActualType(ruleSetInfo.getSeq(), ruleSetContent);
	}
	
	public RuleSetContent getContent(RuleSetInfo ruleSetInfo) {
		RuleSetContent content = RuleSetContentHelper.db2content(ruleSetInfo.getSeq());
//		HashMap args = new HashMap(1);
//		args.put(Constant.OS_GLOBALKEY, Constant.RS_GLOBALKEY);
//		PropertySet propertySet = PropertySetManager.getInstance(Constant.OS_JDBC, args);
//		RuleSetContent content = (RuleSetContent) propertySet.getAsActualType(ruleSetInfo.getSeq());
		return content;
	}
}

