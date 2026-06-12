/*
 * Created on Dec 4, 2006
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.reui;

import java.io.IOException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;

import org.dom4j.DocumentException;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.entities.generated.RuleSetInfo;
import workbench.entities.generated.RuleSetTypeInfo;
import workbench.exceptions.global.exceptions.CommonException;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.reui.bean.Attribute;
import workbench.functions.reui.bean.ConditionCell;
import workbench.functions.reui.bean.ConditionDef;
import workbench.functions.reui.bean.ConditionInput;
import workbench.functions.reui.bean.ConditionViewCell;
import workbench.functions.reui.bean.Entity;
import workbench.functions.reui.bean.ResultCell;
import workbench.functions.reui.bean.ResultDef;
import workbench.functions.reui.bean.ResultInput;
import workbench.functions.reui.bean.ResultViewCell;
import workbench.functions.reui.bean.Row;
import workbench.functions.reui.bean.Row4View;
import workbench.functions.reui.bean.RuleSet;
import workbench.functions.reui.bean.Table;
import workbench.functions.reui.helper.DroolsHelper;
import workbench.functions.reui.helper.RuleSetHelper;
import workbench.functions.reui.helper.RuleSetStatusHelper;
import workbench.functions.reui.operator.Others;
import workbench.functions.reui.store.ContentStore;
import workbench.functions.rule.IRuleManager;
import workbench.utils.DateUtils;

/**
 * 该类为RuleSet对象的工具类 为WebAction层提供相关方法
 * 该类为单例模式 对所有规则集的编辑版本进行了缓存
 * 页面上对规则集的所有操作都是针对缓存中编辑版本的RuleSet对象
 * 
 * 该类的方法共分为五部分
 * 1.规则集编辑版缓存本相关
 * 2.获取规则集关信息相关
 * 3.规则集状态相关
 * 4.决策表状态相关
 * 5.规则集操作相关
 * 
 * @author Ivan Yang
 *
 */
public class RuleSetHandler implements Comparator, REUIConstant{
	
	
	private static RuleSetHandler handler = null;//单例对象

	private RuleSetHandler() {
		
	}
	
	/**
	 * 获得 RuleHandler 的单实例
	 * @return
	 */
	public static RuleSetHandler getInstance(){
		if(handler == null) handler = new RuleSetHandler();
		return handler;
	}
	

	/*********************************/
	/**     规则集编辑版本相关缓存      **/
	/*********************************/
	
	/*
	 * 规则集的缓存
	 * 仅对规则集的编辑版本进行缓存
	 * 所有规则集的编辑版本均缓存在此处
	 * 若操作员放弃编辑后即清除该缓存中的该规则集的内容
	 */
//	private static final HashMap cacheMap = new HashMap();
	private static CacheManager m;
	private static Cache mapCache1 = initMapCache("userCache");
	
	private static Cache initMapCache(String cacheName){
		if(m==null){
			m = CacheManager.create();
		}
		if(!m.cacheExists(cacheName)){
			m.addCache(cacheName); 
		}
		mapCache1 = m.getCache(cacheName);
		return mapCache1;
	}
	/**
	 * 获得一个当前版本的RuleSet对象用于查看
	 * 若没有当前版本则创建一个新的
	 * 
	 * @param ruleType
	 * @return
	 */
	public static RuleSet getCurrentRuleSet4View(String ruleType){
		RuleSet ruleSet = null;
		RuleSetTypeInfo ruleSetTypeInfo = (RuleSetTypeInfo) EntityManager.get(RuleSetTypeInfo.class, ruleType);
		RuleSetInfo ruleSetInfo = null;
		if(ruleSetTypeInfo.getCurRuleSetSeq() == null) 
			ruleSet = RuleSetHelper.getRuleSet(ruleSetTypeInfo, null, null);
		else{
			ruleSetInfo = (RuleSetInfo) EntityManager.get(RuleSetInfo.class, ruleSetTypeInfo.getCurRuleSetSeq());
			ruleSet = RuleSetHelper.getRuleSet(ruleSetTypeInfo, ruleSetInfo, null);
		}
		return ruleSet;
	}
	

	/**
	 * 获得一个编辑版本
	 * 
	 * @param ruleType
	 * @param ruleKey
	 * @return
	 */
	public static RuleSet getRuleSetFromHis4Edit(String ruleType, String ruleKey, String user){
		RuleSetTypeInfo ruleSetTypeInfo = (RuleSetTypeInfo) EntityManager.get(RuleSetTypeInfo.class, ruleType);
		RuleSetInfo ruleSetInfo = null;
//		RuleSet ruleSet = (RuleSet) cacheMap.get(ruleType);
		mapCache1 = initMapCache("userCache");
		Map ruleMap = new HashMap();
		if(mapCache1.isKeyInCache("RULECACHE")){
			ruleMap = (Map) mapCache1.get("RULECACHE").getValue();
		}
//		if(mapCache.isKeyInCache(ruleType))  throw new CommonException("已存在该规则集的编辑版本 请先放弃修改!");
		if(ruleMap.containsKey(ruleType))  throw new CommonException("已存在该规则集的编辑版本 请先放弃修改!");
//		RuleSet ruleSet =  (RuleSet)mapCache.get(ruleKey).getValue();
		if(ruleSetTypeInfo.getPreRuleSetSeq() != null) throw new CommonException("已存在待发布版本!");
			
		/*
		 * 若有指定某个版本号时则使用指定版本用以编辑
		 */
		ruleSetInfo = (RuleSetInfo) EntityManager.get(RuleSetInfo.class, ruleKey);
		RuleSet ruleSet = RuleSetHelper.getRuleSet(ruleSetTypeInfo, ruleSetInfo, user);
		RuleSetInfo tempRuleSetInfo = new RuleSetInfo();
		tempRuleSetInfo.setRuleSetType(ruleSet.getRuleSetTypeInfo());
		tempRuleSetInfo.setModifyUser(user);
		tempRuleSetInfo.setModifyTime(DateUtils.getSysTimestamp());
		ruleSet.setRuleSetInfo(tempRuleSetInfo);
//		cacheMap.put(ruleType, ruleSet);
//		Element  obj = new Element(ruleType,ruleSet); 
//		mapCache.put(obj);
		ruleMap.put(ruleType, ruleSet);
		Element  obj = new Element("RULECACHE",ruleMap); 
		mapCache1.put(obj);
		return ruleSet;
	}
	
	public static RuleSet getRuleSetFromHis4Export(String ruleType, String ruleKey, String user){
		RuleSetTypeInfo ruleSetTypeInfo = (RuleSetTypeInfo) EntityManager.get(RuleSetTypeInfo.class, ruleType);
		RuleSetInfo ruleSetInfo = (RuleSetInfo) EntityManager.get(RuleSetInfo.class, ruleKey);
		RuleSet ruleSet = RuleSetHelper.getRuleSet(ruleSetTypeInfo, ruleSetInfo, user);
		RuleSetInfo tempRuleSetInfo = new RuleSetInfo();
		tempRuleSetInfo.setRuleSetType(ruleSet.getRuleSetTypeInfo());
		tempRuleSetInfo.setModifyUser(user);
		tempRuleSetInfo.setModifyTime(DateUtils.getSysTimestamp());
		ruleSet.setRuleSetInfo(tempRuleSetInfo);
		return ruleSet;
	}
	
	/**
	 * 获得一个编辑版本
	 * 
	 * @param ruleType
	 * @param ruleKey
	 * @return
	 */

	public static RuleSet getRuleSet4Edit(String ruleType, String ruleKey, String user){
		return getRuleSet4Edit(ruleType, ruleKey, user, false);
	}


	public static RuleSet getRuleSet4Edit(String ruleType, String ruleKey, String user, boolean isApprove){

		RuleSetTypeInfo ruleSetTypeInfo = (RuleSetTypeInfo) EntityManager.get(RuleSetTypeInfo.class, ruleType);
		RuleSetInfo ruleSetInfo = null;
		RuleSetInfo tempRuleSetInfo = new RuleSetInfo();
		
		
		
		
		
		RuleSet ruleSet ;

		mapCache1 = initMapCache("userCache");
		
		Map ruleMap = new HashMap();
		if(mapCache1.isKeyInCache("RULECACHE")){
			ruleMap = (Map) mapCache1.get("RULECACHE").getValue();
		}
		
		if(ruleMap.containsKey(ruleType)){

//			ruleSet = (RuleSet) mapCache.get(ruleType).getValue();
//			Element obj = mapCache.get(ruleType);
			ruleSet = (RuleSet) (ruleMap.get(ruleType));
			
			
			if(ruleSet != null){
				
				if(isApprove && ruleSet.getRuleSetInfo().getModifyUser().equals(user))
					 throw new CommonException("禁止相同的操作员进行规则集审批!");
				if(!isApprove && !ruleSet.getRuleSetInfo().getModifyUser().equals(user)) 
					throw new CommonException("禁止多名操作员进行规则集编辑!");
				return ruleSet;
				
			} else if(ruleSetTypeInfo.getPreRuleSetSeq() != null) {
				/*
				 * 当有待发布版本时则使用待发布版本用以编辑
				 */
				ruleSetInfo = (RuleSetInfo) EntityManager.get(RuleSetInfo.class, ruleSetTypeInfo.getPreRuleSetSeq());
				ruleSet = RuleSetHelper.getRuleSet(ruleSetTypeInfo, ruleSetInfo, user);

				
				ruleSet.setStatus(RULE_STATUS_DEPLOY);
			} else if(ruleSetTypeInfo.getCurRuleSetSeq() == null){
				/*
				 * 当没有当前版本时则创建一个新的(不存库)用以编辑
				 */
				ruleSet = RuleSetHelper.getRuleSet(ruleSetTypeInfo, null, user);
			} 
		
		}else {
			/*
			 * 当有当前版本时则使用当前版本用以编辑
			 */
			ruleSetInfo = (RuleSetInfo) EntityManager.get(RuleSetInfo.class, ruleSetTypeInfo.getCurRuleSetSeq());
			ruleSet = RuleSetHelper.getRuleSet(ruleSetTypeInfo, ruleSetInfo, user);
		}
		
		ruleSet.setRuleSetInfo(tempRuleSetInfo);
		tempRuleSetInfo.setRuleSetType(ruleSet.getRuleSetTypeInfo());
		tempRuleSetInfo.setModifyUser(user);
		tempRuleSetInfo.setModifyTime(DateUtils.getSysTimestamp());
//		Element obj = new Element(ruleType,ruleSet);
//		mapCache.put(obj);

		ruleMap.put(ruleType, ruleSet);
		Element  obj = new Element("RULECACHE",ruleMap); 
		mapCache1.put(obj);
		return ruleSet;
		
	}
	
	
	/**
	 * 返会申请审批的规则集列表
	 * 
	 * @return
	 */
	public List getApproveRuleSetTypeInfos(){
		List list = new ArrayList();
		mapCache1 = initMapCache("userCache");
		Map ruleMap = new HashMap();
		
		if(mapCache1.isKeyInCache("RULECACHE")){
			ruleMap = (Map) mapCache1.get("RULECACHE").getValue();
		
		}
	
		for (Iterator iter = ruleMap.keySet().iterator(); iter.hasNext();) {
//			RuleSet ruleSet = (RuleSet) iter.next();
			RuleSet ruleSet = (RuleSet) ruleMap.get((String)iter.next());

			
			if(RULE_STATUS_DEPLOY_APPLIED.equals(ruleSet.getStatus()) || RULE_STATUS_CANCEL_DEPLOY_APPLIED.equals(ruleSet.getStatus()))
				list.add(ruleSet.getRuleSetTypeInfo());
		}
		return list;
	}
	
		
	
	
	
	
	/**
	 * 清除指定规则集的编辑版本
	 * 
	 * @param key
	 */
	public static void removeEditRuleSet(String key){
		mapCache1 = initMapCache("userCache");
		Map ruleMap = new HashMap();
		if(mapCache1.isKeyInCache("RULECACHE")){
			ruleMap = (Map) mapCache1.get("RULECACHE").getValue();
		}
		ruleMap.remove(key);
		Element obj = new Element("RULECACHE",ruleMap);
//		cacheMap.remove(key);
		
	}
	

	/*********************************/
	/**      获取规则集关信息相关       **/
	/*********************************/
	
	/**
	 * 获得指定规则集的指定决策表的条件定义列表
	 * 
	 * @param ruleName
	 * @param tableName
	 * @return 
	 */
	public List getConditionDefs(RuleSet ruleSet, String tableName) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		Table table = getInstance().getTable(ruleSet, tableName);
		ArrayList attrList = new ArrayList(table.getConditionDefMap().values());
		Collections.sort(attrList, this);
		return attrList;
	}
	
	/**
	 * 获得所有的静态常量
	 * 
	 * @return
	 */
	public REUIConstant getConstant(){
		return new REUIConstant(){};
	}
	
	/**
	 * 在页面提交的参数集合中根据给定的条件定义列表进行过滤
	 * 获得所需的条件输入信息
	 * 
	 * @param conditionDefs
	 * @param rqstAttrMap
	 * @return
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 */
//	public List getConditionInputs(List conditionDefs, Map rqstAttrMap) throws InstantiationException, IllegalAccessException{
//		ArrayList list = new ArrayList();
//		for (Iterator iter = conditionDefs.iterator(); iter.hasNext();) {
//			ConditionInput conditionInput = new ConditionInput((ConditionDef) iter.next(), rqstAttrMap);
//			list.add(conditionInput);
//		}
//		return list;
//	}
	
	
	/**
	 * 在页面提交的参数集合中根据给定的结果定义列表进行过滤
	 * 获得所需的结果输入信息
	 * 
	 * @param results
	 * @param rqstAttrMap
	 * @return
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 */
	public List getResultInputs(List results, Map rqstAttrMap) throws InstantiationException, IllegalAccessException{
		ArrayList list = new ArrayList();
		for (Iterator iter = results.iterator(); iter.hasNext();) {
			ResultInput resultInput = new ResultInput((ResultDef) iter.next(), rqstAttrMap);
			list.add(resultInput);
		}
		return list;
	}
	
	/**
	 * 获得所有TaskType分类信息
	 * 
	 * @return
	 */
	public static List getRuleSetTypeInfos(){
		//List list = TaskHandler.getInstance().getHibernateTemplateEx().find("from RuleSetTypeInfo r");
		List list = HibernateTemplateEx.getInstance().find("from RuleSetTypeInfo r");
		return list;
	}
	
	/**
	 * 获得指定规则集的所有版本
	 * 
	 * @param ruleTypeSeq
	 * @return
	 */
	public static List getRuleSetInfos(String ruleTypeSeq){
		RuleSetTypeInfo ruleSetTypeInfo = (RuleSetTypeInfo) EntityManager.get(RuleSetTypeInfo.class, ruleTypeSeq);
		return new ArrayList(ruleSetTypeInfo.getRuleSets());
	}
	
	
	
	/**
	 * 获得指定的决策表
	 * 
	 * @param ruleName 规则集名称
	 * @param tableName 决策表名称
	 * @return
	 * @throws IOException
	 * @throws ClassNotFoundException
	 * @throws DocumentException
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 */
	public Table getTable(RuleSet ruleSet, String tableName) {
		return (Table) ruleSet.getTableMap().get(tableName);
	}
	
	/**
	 * 获得指定规则集的所有可用实体
	 * 
	 * @param ruleName 规则集名称
	 * @return
	 * @throws IOException
	 * @throws ClassNotFoundException
	 * @throws DocumentException
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 */
	public List getEntities(RuleSet rule) {
		ArrayList entities = new ArrayList(rule.getEntityMap().values());
		Collections.sort(entities, new Comparator(){
			public int compare(Object o1, Object o2) {
				return ((Entity) o1).getAlias().compareTo(((Entity) o2).getAlias());
			}
		});
		return entities;
	}
	
	/**
	 * 获得指定规则集的结果定义列表
	 * 按seq排序
	 * 
	 * @param ruleName 规则集名称
	 * @return
	 * @throws IOException
	 * @throws ClassNotFoundException
	 * @throws DocumentException
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 */
	public List getResultDefs(RuleSet rule) {
		ArrayList results = new ArrayList(rule.getResultDefMap().values());
		Collections.sort(results, this);
		return results;
	}
	
	/**
	 * 获得知道规则集的所有决策表
	 * 按seq排序
	 * 
	 * @param ruleName
	 * @return
	 * @throws IOException
	 * @throws ClassNotFoundException
	 * @throws DocumentException
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 */
	public List getTables(RuleSet rule) {
		ArrayList tables = new ArrayList(rule.getTableMap().values());
		Collections.sort(tables, this);
		return tables;
	}
	

	/**
	 * 获得条件列表
	 * 按seq排序
	 * 
	 * @param conditionDefs
	 * @param conditionCellMap
	 * @return
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 * @throws ClassNotFoundException 
	 */
	public List getConditionInputs(List conditionDefs, HashMap conditionCellMap) throws InstantiationException, IllegalAccessException, ClassNotFoundException{
		ArrayList list = new ArrayList();
		for (Iterator iter = conditionDefs.iterator(); iter.hasNext();) {
			ConditionInput conditionInput = null;
			ConditionDef conditionDef = (ConditionDef) iter.next();
			ConditionCell cell = (ConditionCell) conditionCellMap.get(conditionDef.getKey());
			if(cell == null) conditionInput = new ConditionInput(conditionDef, new HashMap());
			else conditionInput = new ConditionInput(cell);
			list.add(conditionInput);
		}
		Collections.sort(list, this);
		return list;
	}
	
	/**
	 * 获得结果列表
	 * 按seq排序
	 * 
	 * @param resultCells
	 * @return
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 */
	public List getResultInputs(List resultCells) throws InstantiationException, IllegalAccessException{
		ArrayList list = new ArrayList();
		for (Iterator iter = resultCells.iterator(); iter.hasNext();) {
			ResultInput resultInput = new ResultInput((ResultCell) iter.next());
			list.add(resultInput);
		}
		Collections.sort(list, this);
		return list;
	}
	
	/**
	 * 获得指定规则集指定决策表指定行
	 * 用以显示
	 * 
	 * @param ruleName
	 * @param tableName
	 * @param rowKey
	 * @return
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 * @throws IOException
	 * @throws ClassNotFoundException
	 * @throws DocumentException
	 */
	public Row4View getEditRow(RuleSet ruleSet, String tableName, String rowKey) throws InstantiationException, IllegalAccessException, IOException, ClassNotFoundException, DocumentException{
		Table table = getTable(ruleSet, tableName);
		Row4View row4View = new Row4View((Row) table.getRowMap().get(rowKey));
		List cList = new ArrayList(row4View.getRow().getConditionCellMap().values());
		List rList = new ArrayList(row4View.getRow().getResultCellMap().values());
		Collections.sort(cList, this);
		Collections.sort(rList, this);
		row4View.setConditionList(getConditionInputs(new ArrayList(table.getConditionDefMap().values()), row4View.getRow().getConditionCellMap()));
		row4View.setResultList(getResultInputs(rList));
		return row4View;
	}
	
	/**
	 * 获得指定规则集指定决策表的所有条件行
	 * 用以页面显示
	 * 
	 * @param ruleName
	 * @param tableName
	 * @param condDefs
	 * @param results
	 * @return
	 * @throws IOException
	 * @throws ClassNotFoundException
	 * @throws DocumentException
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 */
	public List getRows(RuleSet ruleSet, String tableName, List condDefs, List results){
		Table table = getTable(ruleSet, tableName);
		ArrayList list = new ArrayList();
		ArrayList tempRows = new ArrayList(table.getRowMap().values());
		Collections.sort(tempRows, this);
		for (Iterator iter = tempRows.iterator(); iter.hasNext();) {
			Row4View row4View = new Row4View((Row) iter.next());
			ArrayList conditionList = new ArrayList();
			ArrayList resultList = new ArrayList();
			for (Iterator iterator = condDefs.iterator(); iterator.hasNext();) {
				ConditionDef conditionDef = (ConditionDef) iterator.next();
				ConditionCell cell = (ConditionCell) row4View.getRow().getConditionCellMap().get(conditionDef.getKey());
				if(cell == null){
					cell = new ConditionCell();
					cell.setConditionDef(conditionDef);
					cell.setOperator(new Others());
				}
//				else conditionList.add(cell.getOperator().getViewStr(cell.getValue()));
				else conditionList.add(new ConditionViewCell(row4View.getRow().getKey(), cell));
			}
			for (Iterator iterator = results.iterator(); iterator.hasNext();) {
				ResultDef resultDef = (ResultDef) iterator.next();
				ResultCell cell = (ResultCell) row4View.getRow().getResultCellMap().get(resultDef.getKey());
				if(cell == null){
					resultList.add("");
					continue;
				}
//				else resultList.add(cell.getValue() + cell.getResultDef().getUnit());
				else resultList.add(new ResultViewCell(row4View.getRow().getKey(), cell));
			}
			row4View.setConditionList(conditionList);
			row4View.setResultList(resultList);
			list.add(row4View);
		}
		return list;
	}
	
	
	
	/*********************************/
	/**        规则集状态相关          **/
	/*********************************/
	
	/**
	 * 规则集  A.修改
	 * 
	 * @param ruleKey
	 */
//	public synchronized void ruleSetModify(RuleSet ruleSet){
//		RuleSetStatusHelper.modifyRuleSetStatus(ruleSet, RULE_ACTION_MODIFY, null);
//	}
	
	/**
	 * 规则集  B.提交部署审批
	 * @param ruleKey
	 * @throws ParseException 
	 */
	public synchronized void ruleSetDeployApply(RuleSet ruleSet, String deployMethod, String deployDate,String ruleType) throws ParseException{
		ruleSet.getRuleSetInfo().setDeployMethod(deployMethod);
		if(deployDate != null && deployDate.trim().length() != 0)
			ruleSet.getRuleSetInfo().setPreDeployTime(new Timestamp(DateUtils.parse(deployDate, "yyyy-MM-dd").getTime()));
		RuleSetStatusHelper.modifyRuleSetStatus(ruleSet, RULE_ACTION_DEPLOY_APPLY, null,ruleType);
	}
	/**
	 * @author Song Chaoqun
	 * @param ruleSet
	 * @return
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 * @throws ClassNotFoundException
	 */
	public RuleSet cleanStatusCode(RuleSet ruleSet) throws InstantiationException, IllegalAccessException, ClassNotFoundException{
		HashMap tables = ruleSet.getTableMap();
		List tableList=new ArrayList(tables.values());
		for(Iterator it = tableList.iterator();it.hasNext();){
			Table table=(Table)it.next();
			HashMap rows = table.getRowMap();
			List rowList = new ArrayList(rows.values());
			int size = rowList.size();
			for(int i=0;i<size;i++){
				Row row = (Row)rowList.get(i);
				if(row.getStatusCode()!=null){
					//colin modify start
					if(row.getStatusCode().equals("delete")){
						rows.remove(row.getKey());
					}
					//colin modify end
					row.setStatusCode(null);
				}
			}
		}
		return ruleSet;
	}
	/**
	 * 规则集  C.审批通过
	 * 
	 * @param ruleKey
	 * @throws ClassNotFoundException 
	 * @throws IllegalAccessException 
	 * @throws InstantiationException 
	 */
	public synchronized void ruleSetApprove(RuleSet ruleSet, String user,String ruleType) throws InstantiationException, IllegalAccessException, ClassNotFoundException{
		ruleSet=cleanStatusCode(ruleSet);
		if(RULE_STATUS_DEPLOY_APPLIED.equals(ruleSet.getStatus())){
			
			RuleSetTypeInfo ruleSetTypeInfo = (RuleSetTypeInfo) EntityManager.get(RuleSetTypeInfo.class, ruleSet.getRuleSetTypeInfo().getSeq());
			RuleSetInfo ruleSetInfo = ruleSet.getRuleSetInfo();
			
			IRuleManager ruleManager = (IRuleManager) BeanLoader.getBean("ruleManager");
			String content = DroolsHelper.getDrl(ruleSet);
			//System.out.println(content);


			if(DEPLOY_METHOD_IMMEDIATELY.endsWith(ruleSet.getRuleSetInfo().getDeployMethod())){
				boolean flag = ruleManager.deploy(ruleSet.getRuleSetTypeInfo().getSeq(), content);
				if (!flag) throw new RuntimeException("rule deploy faild!");
				ruleSetInfo.setApproveTime(DateUtils.getSysTimestamp());
				ruleSetInfo.setApproveUser(user);
				ruleSetInfo.setDeployMethod(ruleSet.getRuleSetInfo().getDeployMethod());
				ruleSetInfo.setPreDeployTime(ruleSet.getRuleSetInfo().getDeployTime());
				ruleSetInfo.setRuleSetType(ruleSetTypeInfo);
				ruleSetInfo.setDeployTime(new Timestamp(System.currentTimeMillis()));
				EntityManager.getInstance().save(ruleSetInfo);
				ruleSetTypeInfo.setCurRuleSetSeq(ruleSetInfo.getSeq());
				ruleSetTypeInfo.setScriptContent(content);
				ruleSetTypeInfo.setPreRuleSetSeq(null);
				EntityManager.getInstance().save(ruleSetTypeInfo);
				ContentStore contentStore = new ContentStore();
				contentStore.addContent(ruleSet.getRuleSetInfo(), ruleSet.getRuleSetContent());
				RuleSetStatusHelper.modifyRuleSetStatus(ruleSet, RULE_ACTION_APPROVE, null,ruleType);
				EntityManager.getInstance().save(ruleSetInfo);
				EntityManager.getInstance().save(ruleSetTypeInfo);
				RuleSetStatusHelper.modifyRuleSetStatus(ruleSet, RULE_ACTION_DEPLOY, null,ruleType);
			} else {
				ruleSetInfo.setApproveTime(DateUtils.getSysTimestamp());
				ruleSetInfo.setApproveUser(user);
				ruleSetInfo.setDeployMethod(ruleSet.getRuleSetInfo().getDeployMethod());
				ruleSetInfo.setPreDeployTime(ruleSet.getRuleSetInfo().getDeployTime());
				ruleSetInfo.setRuleSetType(ruleSetTypeInfo);
				EntityManager.getInstance().save(ruleSetInfo);
				ruleSetTypeInfo.setPreRuleSetSeq(ruleSetInfo.getSeq());
				EntityManager.getInstance().save(ruleSetTypeInfo);
				ContentStore contentStore = new ContentStore();
				contentStore.addContent(ruleSet.getRuleSetInfo(), ruleSet.getRuleSetContent());
				RuleSetStatusHelper.modifyRuleSetStatus(ruleSet, RULE_ACTION_APPROVE, null,ruleType);
			}
		} else {
			RuleSetStatusHelper.modifyRuleSetStatus(ruleSet, RULE_ACTION_APPROVE, null,ruleType);
			RuleSetTypeInfo ruleSetTypeInfo = (RuleSetTypeInfo) EntityManager.get(RuleSetTypeInfo.class, ruleSet.getRuleSetTypeInfo().getSeq());
			ruleSetTypeInfo.setPreRuleSetSeq(null);
			removeEditRuleSet(ruleSetTypeInfo.getSeq());
			EntityManager.getInstance().save(ruleSetTypeInfo);
		}
		HibernateTemplateEx.getInstance().flush();
	}
	
	/**
	 * 规则集  D.审批拒绝
	 * @param ruleKey
	 */
	public synchronized void ruleSetReject(RuleSet ruleSet,String ruleType){
		RuleSetStatusHelper.modifyRuleSetStatus(ruleSet, RULE_ACTION_REJECT, null,ruleType);
		HibernateTemplateEx.getInstance().flush();
	}
	
	/**
	 * 规则集  E.提交撤销部署审批
	 * @param ruleKey
	 */
	public synchronized void ruleSetCancelDeployApply(RuleSet ruleSet,String ruleType){
		RuleSetStatusHelper.modifyRuleSetStatus(ruleSet, RULE_ACTION_CANCEL_DEPLOY_APPLY, null,ruleType);
	}
	
	

	/*********************************/
	/**         决策表状态相关         **/
	/*********************************/
	
	/**
	 * 决策表  A.修改
	 * @param ruleKey
	 */
	public synchronized void tableModify(RuleSet ruleSet, String tableKey,String ruleType){
		Table table = getInstance().getTable(ruleSet, tableKey);
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_MODIFY, null,ruleType);
	}
	
	/**
	 * 决策表  B.删除
	 * @param ruleKey
	 */
	public synchronized void tableRemove(RuleSet ruleSet, String tableKey,String ruleType){
		Table table = getInstance().getTable(ruleSet, tableKey);
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_REMOVE, null,ruleType);
	}
	
	/**
	 * 决策表  C.新增
	 * @param ruleKey
	 */
	public synchronized void tableAdd(RuleSet ruleSet, String tableKey,String ruleType){
		Table table = getInstance().getTable(ruleSet, tableKey);
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_ADD, null,ruleType);
	}
	

	/*********************************/
	/**        规则集操作相关         **/
	/*********************************/
	
	public synchronized void addTable(RuleSet ruleSet, String name,String ruleType) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		Table table = new Table();
		table.setConditionDefMap(new HashMap());
		table.setKey(getSortAbleKey(PREFIX_TABLE, ruleSet.getTableMap()));
		table.setSeq(getSortAbleSeq(ruleSet.getTableMap()));
		table.setName(name);
		table.setRowMap(new HashMap());
		table.setRule(ruleSet);
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_ADD, null,ruleType);
		ruleSet.getTableMap().put(table.getKey(), table);
	}
	
	public synchronized void removeTable(final RuleSet ruleSet, final String tableName,final String ruleType) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		Table table = getTable(ruleSet, tableName);
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_REMOVE, null,ruleType);
		ruleSet.getTableMap().remove(tableName);
	}
	
	public synchronized void removeConditionDef(RuleSet ruleSet, String tableName, String conditionKey,String ruleType) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		Table table = getInstance().getTable(ruleSet, tableName);
		HashMap map = table.getConditionDefMap();
		map.remove(conditionKey);
		Row row = null;
		for (Iterator iter = table.getRowMap().values().iterator(); iter.hasNext();) {
			row = (Row) iter.next();
			row.getConditionCellMap().remove(conditionKey);
		}
		List list = new ArrayList(map.values());
		Collections.sort(list, this);
		mapSort(map, list);
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_MODIFY, null,ruleType);
	}

	public synchronized void addConditionDef(RuleSet ruleSet, String tableName, String attr,String ruleType) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		Table table = getInstance().getTable(ruleSet, tableName);
		ConditionDef conditionDef = new ConditionDef();
		conditionDef.setSeq(getSortAbleSeq(table.getConditionDefMap()));
		conditionDef.setKey(getSortAbleKey(PREFIX_CONDITION_DEF, table.getConditionDefMap()));
		conditionDef.setAttribute((Attribute) table.getRule().getAttributeMap().get(attr));
		table.getConditionDefMap().put(conditionDef.getKey(), conditionDef);

		Row row = null;
		ConditionCell conditionCell = null;
		for (Iterator iter = table.getRowMap().values().iterator(); iter.hasNext();) {
			row = (Row) iter.next();
			conditionCell = new ConditionCell();
			conditionCell.setConditionDef(conditionDef);
			conditionCell.setOperator(new Others());
			row.getConditionCellMap().put(conditionDef.getKey(), conditionCell);
		}
		
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_MODIFY, null,ruleType);
	}
	
	public synchronized void removeRow(RuleSet ruleSet, String tableName, String rowKey,String ruleType) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		/*Table table = getInstance().getTable(ruleSet, tableName);
		HashMap map = table.getRowMap();
		map.remove(rowKey);
		List list = new ArrayList(map.values());
		Collections.sort(list, this);
		mapSort(map, list);
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_MODIFY, null);*/
		//colin modify start
		Table table = getInstance().getTable(ruleSet, tableName);
		Row row = (Row) table.getRowMap().get(rowKey);
		if(row == null) return;
		else if(null != row.getStatusCode() && !"".equals(row.getStatusCode())){
			HashMap map = table.getRowMap();
			map.remove(rowKey);
			List list = new ArrayList(map.values());
			Collections.sort(list, this);
			mapSort(map, list);
		}else{
			row.setStatusCode("delete");
		}
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_MODIFY, null,ruleType);
		//colin modify end
	}
	
	//colin modify start
	public synchronized void recoverRow(RuleSet ruleSet, String tableName, String rowKey,String ruleType) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		Table table = getInstance().getTable(ruleSet, tableName);
		Row row = (Row) table.getRowMap().get(rowKey);
		if(row == null || !"delete".equals(row.getStatusCode())) return;
		else{
			row.setStatusCode(null);
		}
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_MODIFY, null,ruleType);
	}
	//colin modify end

	public synchronized void modifyTableName(RuleSet ruleSet, String tableName, String tableNote,String ruleType) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		Table table = (Table) ruleSet.getTableMap().get(tableName);
		table.setName(tableNote);
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_MODIFY, null, ruleType);
	}
	
	
	public synchronized void addRow(RuleSet ruleSet, String tableName, HashMap attrMap,String ruleType) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		Table table = getTable(ruleSet, tableName);
		Row row = new Row();
		row.setKey(getSortAbleKey(PREFIX_ROW, table.getRowMap()));
		row.setSeq(getSortAbleSeq(table.getRowMap()));
		row.setTable(table);
		row.setStatusCode("create");
		HashMap conditionCellMap = new HashMap();
		for (Iterator iter = table.getConditionDefMap().values().iterator(); iter.hasNext();) {
			ConditionCell cell = new ConditionCell();
			ConditionDef conditionDef = (ConditionDef) iter.next();
			String operatorKey = ConditionInput.getOperatorSelectBoxName(conditionDef);
			String operatorValue = ((String[]) attrMap.get(operatorKey))[0];
			BaseOperator operator = BaseParamType.getOperator(operatorValue);
			cell.setConditionDef(conditionDef);
			cell.setOperator(operator);
			cell.setValue(operator.parseValue(conditionDef, attrMap));
			conditionCellMap.put(conditionDef.getKey(), cell);
		}
		HashMap resultCellMap = new HashMap();
		for (Iterator iter = table.getRule().getResultDefMap().values().iterator(); iter.hasNext();) {
			ResultCell cell = new ResultCell();
			ResultDef resultDef = (ResultDef) iter.next();
			String resultKey = ResultInput.getResultInputName(resultDef);
			String resultValue = ((String[]) attrMap.get(resultKey))[0];
			cell.setResultDef(resultDef);
			cell.setValue(resultValue);
			resultCellMap.put(resultDef.getKey(), cell);
		}
		row.setConditionCellMap(conditionCellMap);
		row.setResultCellMap(resultCellMap);
		table.getRowMap().put(row.getKey(), row);
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_MODIFY, null, ruleType);
	}
	public synchronized void copyRow(RuleSet ruleSet, String tableName,HashMap copyInfor,String ruleType) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		Table table = getTable(ruleSet, tableName);
		Row newRow = new Row();
		HashMap rowMap = table.getRowMap();
		Object copyKey=copyInfor.get("copyKey");
		Object pasteSeq=copyInfor.get("pasteSeq");
		Object pasteKey=copyInfor.get("pasteKey");
		if(copyKey==null){
			throw Exceptions.code("Copy key is lost");
		}
		if(pasteKey==null){
			throw Exceptions.code("Paste key is lost");
		}
		Row copyRow = (Row)rowMap.get(copyKey.toString());
		//newRow=copyRow;
		newRow.setKey(getSortAbleKey(PREFIX_ROW, rowMap));
		newRow.setSeq(pasteSeq.toString());
		newRow.setConditionCellMap(copyRow.getConditionCellMap());
		newRow.setResultCellMap(copyRow.getResultCellMap());
		newRow.setStatusCode("create");
		newRow.setTable(copyRow.getTable());
		
		int pasteSeqInt=new Integer(pasteSeq.toString()).intValue();
		ArrayList rowList=new ArrayList(rowMap.values());
		for(Iterator it = rowList.iterator();it.hasNext();){
			Row row = (Row)it.next();
			int seqInt=Integer.parseInt(row.getSeq());
			if(seqInt>pasteSeqInt){
				row.setSeq(""+(seqInt+1));
			}
			
		}
		
		Collections.sort(rowList, this);
		rowList.add(pasteSeqInt-1, newRow);
		this.mapSort(rowMap, rowList);
		
		/*Iterator rowKeys = rowMap.entrySet().iterator();
		
		while(rowKeys.hasNext()){
			Map.Entry key=(Map.Entry)rowKeys.next();
			Row row = (Row)rowMap.get(key.getKey());
			int seqInt=new Integer(row.getSeq()).intValue();
			if(seqInt>pasteSeqInt){
				row.setSeq(""+(seqInt+1));
			}
			//row.setSeq(row.getSeq()+1);
			
		}
		table.getRowMap().put(newRow.getKey(), newRow);*/
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_MODIFY, null, ruleType);
	}
	public synchronized void conditionDefUp(RuleSet ruleSet, String tableName, String conditionKey,String ruleType) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		Table table = getTable(ruleSet, tableName);
		mapSort(table.getConditionDefMap(), conditionKey, true);
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_MODIFY, null, ruleType);
	}
	
	public synchronized void conditionDefDown(RuleSet ruleSet, String tableName, String conditionKey,String ruleType) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		Table table = getTable(ruleSet, tableName);
		mapSort(table.getConditionDefMap(), conditionKey, false);
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_MODIFY, null, ruleType);
	}
	
	public synchronized void moveTo(RuleSet ruleSet, String tableName, String rowKey, int targetRowNum,String ruleType) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		Table table = getTable(ruleSet, tableName);
		Row row = (Row) table.getRowMap().get(rowKey);
		int rowNumber = Integer.parseInt(row.getSeq());
		
		if(rowNumber == targetRowNum) return;
		
		else if(rowNumber > targetRowNum)
			
			for (int i = 0; i< rowNumber - targetRowNum;i++)
				mapSort(table.getRowMap(), rowKey, true);
		
		else if(rowNumber < targetRowNum)

			for (int i = 0; i< targetRowNum - rowNumber;i++)
				mapSort(table.getRowMap(), rowKey, false);
		
		
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_MODIFY, null, ruleType);
	}
	
	public synchronized void rowUp(RuleSet ruleSet, String tableName, String rowKey,String ruleType) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		Table table = getTable(ruleSet, tableName);
		mapSort(table.getRowMap(), rowKey, true);
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_MODIFY, null, ruleType);
	}
	
	public synchronized void rowDown(RuleSet ruleSet, String tableName, String rowKey, String ruleType) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		Table table = getTable(ruleSet, tableName);
		mapSort(table.getRowMap(), rowKey, false);
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_MODIFY, null, ruleType);
	}
	

	public synchronized void updateRow(RuleSet ruleSet, String tableName, String rowKey, HashMap attrMap,String ruleType) throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		Table table = getTable(ruleSet, tableName);
		Row row = (Row) table.getRowMap().get(rowKey);
		if(row == null) return;
		HashMap conditionCellMap = new HashMap();
		for (Iterator iter = table.getConditionDefMap().values().iterator(); iter.hasNext();) {
			ConditionCell cell = new ConditionCell();
			ConditionDef conditionDef = (ConditionDef) iter.next();
			String operatorKey = ConditionInput.getOperatorSelectBoxName(conditionDef);
			String operatorValue = ((String[]) attrMap.get(operatorKey))[0];
			BaseOperator operator = BaseParamType.getOperator(operatorValue);
			cell.setConditionDef(conditionDef);
			cell.setOperator(operator);
			cell.setValue(operator.parseValue(conditionDef, attrMap));
			conditionCellMap.put(conditionDef.getKey(), cell);
		}
		HashMap resultCellMap = new HashMap();
		for (Iterator iter = table.getRule().getResultDefMap().values().iterator(); iter.hasNext();) {
			ResultCell cell = new ResultCell();
			ResultDef resultDef = (ResultDef) iter.next();
			String resultKey = ResultInput.getResultInputName(resultDef);
			String resultValue = ((String[]) attrMap.get(resultKey))[0];
			cell.setResultDef(resultDef);
			cell.setValue(resultValue);
			resultCellMap.put(resultDef.getKey(), cell);
		}
		row.setConditionCellMap(conditionCellMap);
		row.setResultCellMap(resultCellMap);
		if(row.getStatusCode()!=null){
			if(row.getStatusCode().equals("create")||row.getStatusCode().equals("newAndUpdate")){
				row.setStatusCode("newAndUpdate");
			}
		}
		else{
			row.setStatusCode("modify");
		}
		
		RuleSetStatusHelper.modifyTableStatus(table, TABLE_ACTION_MODIFY, null, ruleType);
	}

	
	public void mapSort(HashMap map, String key, boolean isUp){
		ISortAble sortAble = (ISortAble) map.get(key);
		if(isUp && START_SEQ.toString().equals(sortAble.getSeq())) return;
		if(!isUp && String.valueOf(map.size()).equals(sortAble.getSeq())) return;
		ArrayList list = new ArrayList(map.values());
		Collections.sort(list, this);
		list.remove(sortAble);
		if(isUp) list.add(Integer.parseInt(sortAble.getSeq()) - START_SEQ.intValue() - 1, sortAble);
		else list.add(Integer.parseInt(sortAble.getSeq()) - START_SEQ.intValue() + 1, sortAble);
		mapSort(map, list);
	}
	

	public void mapSort(HashMap map, List list){
		map.clear();
		for (int i = 0; i < list.size(); i++) {
			ISortAble sortAble = (ISortAble) list.get(i);
			sortAble.setSeq(String.valueOf(i + START_SEQ.intValue()));
			map.put(sortAble.getKey(), sortAble);
		}
	}

	private String getSortAbleSeq(int seq){
		return String.valueOf(seq + START_SEQ.intValue());
	}
	
	private String getSortAbleSeq(Map map){
		return getSortAbleSeq(map.size());
	}
	
	private String getSortAbleKey(final String prefix, Map map){
		String key = null;
		ArrayList list = new ArrayList();
		for (Iterator iter = map.keySet().iterator(); iter.hasNext();) {
			key = (String) iter.next();
			if(key.startsWith(prefix)) list.add(key);
		}
		Collections.sort(list, new Comparator(){
			public int compare(Object o1, Object o2) {
				String k1 = o1.toString();
				String k2 = o2.toString();
				if(! k1.startsWith(prefix)) throw new IllegalArgumentException("Prefix error! key:" + k1);
				if(! k2.startsWith(prefix)) throw new IllegalArgumentException("Prefix error! key:" + k2);
				k1 = k1.substring(prefix.length(), o1.toString().length());
				k2 = k2.substring(prefix.length(), o2.toString().length());
				return Integer.parseInt(k1) - Integer.parseInt(k2);
			}
		});
		key = null;
		if(list.size() > 0) key = (String) list.get(list.size() - 1);
		else key = prefix + "0";
		int max = Integer.parseInt(key.substring(prefix.length(), key.length()));
		while(true){
			key = prefix + String.valueOf(max++);
			if(!map.containsKey(key)) return key;
		}
	}
	
	
	/**
	 * 默认的排序算子
	 * 
	 */
	public int compare(Object o1, Object o2) {
		return (new Integer(((ISortAble) o1).getSeq())).compareTo(new Integer(((ISortAble) o2).getSeq()));
	}
}
