package workbench.functions.reui.helper;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.RMCondition;
import workbench.entities.generated.RMConditionDef;
import workbench.entities.generated.RMResult;
import workbench.entities.generated.RMRow;
import workbench.entities.generated.RMTable;
import workbench.entities.generated.RuleSetInfo;
import workbench.functions.reui.BaseOperator;
import workbench.functions.reui.REUIConstant;
import workbench.functions.reui.bean.Attribute;
import workbench.functions.reui.bean.ConditionCell;
import workbench.functions.reui.bean.ConditionDef;
import workbench.functions.reui.bean.Entity;
import workbench.functions.reui.bean.ResultCell;
import workbench.functions.reui.bean.ResultDef;
import workbench.functions.reui.bean.Row;
import workbench.functions.reui.bean.RuleSetContent;
import workbench.functions.reui.bean.RuleSetDef;
import workbench.functions.reui.bean.Table;

public class RuleSetContentHelper implements REUIConstant{
	
	public static final String KEY = "KEY";
	public static final String SEQ = "SEQ";
	public static final String CONDITIONS = "CONDITIONS";
	public static final String RESULTS = "RESULTS";
	public static final String ENTITY_KEY = "ENTITY_KEY";
	public static final String ATTRIBUTE_KEY = "ATTRIBUTE_KEY";
	public static final String PARAMS = "PARAMS";
	public static final String OPERATIOR = "OPERATIOR";
	
	/**
	 * 
	 * @param content
	 * @return
	 */
	public static void content2Db(RuleSetInfo ruleSetInfo, RuleSetContent content){

		Table table = null;
		Row row = null;
		Object key = null;
		ResultCell resultCell = null;
		ConditionCell conditionCell = null;
		ConditionDef conditionDef = null;
		for (Iterator iter = content.getTables().keySet().iterator(); iter.hasNext();) {
			key = iter.next();
			table = (Table) content.getTables().get(key);
			RMTable rmTable = new RMTable();
			rmTable.setRuleSetInfo(ruleSetInfo);
			rmTable.setSortSeq(table.getSeq());
			rmTable.setTableName(table.getName());
			EntityManager.getInstance().save(rmTable);

			HashMap conditionDefMap = new HashMap();
			
			for (Iterator iterator = table.getConditionDefMap().keySet().iterator(); iterator
					.hasNext();) {
				key = iterator.next();
				
				conditionDef = (ConditionDef) table.getConditionDefMap().get(key);
				RMConditionDef rmConditionDef = new RMConditionDef();
				rmConditionDef.setAttributeKey(conditionDef.getAttribute().getAttr());
				rmConditionDef.setEntityKey(conditionDef.getAttribute().getEntity().getAlias());
				rmConditionDef.setSortSeq(conditionDef.getSeq());
				rmConditionDef.setTable(rmTable);
				EntityManager.getInstance().save(rmConditionDef);
				conditionDefMap.put(conditionDef.getKey(), rmConditionDef);
				
			}
			
			
			for (Iterator iterator = table.getRowMap().keySet().iterator(); iterator
					.hasNext();) {
				key = iterator.next();
				row = (Row) table.getRowMap().get(key);
				RMRow rmRow = new RMRow();
				rmRow.setSortSeq(row.getSeq());
				rmRow.setTable(rmTable);
				EntityManager.getInstance().save(rmRow);
				for (Iterator it = row.getResultCellMap().keySet().iterator(); it
						.hasNext();) {
					key = it.next();
					resultCell = (ResultCell) row.getResultCellMap().get(key);
					RMResult result = new RMResult();
					result.setValue(resultCell.getValue());
					result.setKey(resultCell.getKey());
					result.setRow(rmRow);
					EntityManager.getInstance().save(result);
				}

				for (Iterator it = row.getConditionCellMap().keySet().iterator(); it
						.hasNext();) {
					key = it.next();
					conditionCell = (ConditionCell) row.getConditionCellMap().get(key);
					
					RMConditionDef rmConditionDef = (RMConditionDef) conditionDefMap.get(conditionCell.getKey());
					RMCondition rmCondition = new RMCondition();
					rmCondition.setOperator(conditionCell.getOperator().getClass().getName());
					rmCondition.setRow(rmRow);
					rmCondition.setConditionDef(rmConditionDef);
					rmCondition.setValue(conditionCell.getValue());
					EntityManager.getInstance().save(rmCondition);
					
				}
				
			}
		}
		
	}
	
	/**
	 * 
	 * @param ruleKey
	 */
	public static RuleSetContent  db2content(String ruleKey){
		
		RuleSetInfo ruleSetInfo = (RuleSetInfo) EntityManager.get(RuleSetInfo.class, ruleKey);
		RuleSetDef ruleSetDef = ruleSetDef = RuleSetDefHelper.getRuleSetDef(ruleSetInfo.getRuleSetType().getSeq());
		
		HashMap entityMap = new HashMap();
		HashMap attributeMap = new HashMap();
		HashMap resultDefMap = new HashMap();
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
		
		
		
		
		List tableList = HibernateTemplateEx.getInstance().find("from RMTable t where t.ruleSetInfo.seq = '" + ruleKey + "'");
		RuleSetContent content = new RuleSetContent();
		content.setTables(new HashMap());
		
		
		Table table = null;
		Row row = null;
		ResultCell resultCell = null;
		ConditionCell conditionCell = null;
		ConditionDef conditionDef = null;
		RMTable rmTable = null;
		RMRow rmRow = null;
		RMResult rmResult = null;
		RMCondition rmCondition = null;
		RMConditionDef rmConditionDef = null;
		ResultDef resultDef = null;
		for (Iterator iter = tableList.iterator(); iter.hasNext();) {
			rmTable = (RMTable) iter.next();
			table = new Table();
			table.setKey(rmTable.getSeq());
			table.setStatus(TABLE_STATUS_UNMODIFIED);
			table.setConditionDefMap(new HashMap());
			table.setName(rmTable.getTableName());
			table.setRowMap(new HashMap());
			table.setSeq(rmTable.getSortSeq());
			content.getTables().put(table.getKey(), table);
			
			Set conditionDefs = rmTable.getConditionDefs();

			for (Iterator iterator = conditionDefs.iterator(); iterator
					.hasNext();) {
				rmConditionDef = (RMConditionDef) iterator.next();
				Attribute attribute = (Attribute) attributeMap.get(rmConditionDef.getAttributeKey());
				conditionDef = new ConditionDef();
				conditionDef.setKey(rmConditionDef.getSeq());
				conditionDef.setSeq(rmConditionDef.getSortSeq());
				conditionDef.setAttribute(attribute);
				table.getConditionDefMap().put(conditionDef.getKey(), conditionDef);
			}
			
			
			
			Set rowSet = rmTable.getRows();
			for (Iterator iterator = rowSet.iterator(); iterator
					.hasNext();) {
				rmRow = (RMRow) iterator.next();
				row = new Row();
				row.setConditionCellMap(new HashMap());
				row.setKey(rmRow.getSeq());
				row.setResultCellMap(new HashMap());
				row.setSeq(rmRow.getSortSeq());
				row.setTable(table);
				table.getRowMap().put(rmRow.getSeq(), row);
				for (Iterator it = rmRow.getResults().iterator(); it
						.hasNext();) {
					rmResult = (RMResult) it.next();
					resultDef = (ResultDef) resultDefMap.get(rmResult.getKey());
					resultCell = new ResultCell();
					resultCell.setValue(rmResult.getValue());
					resultCell.setResultDef(resultDef);
					row.getResultCellMap().put(resultCell.getKey(), resultCell);
				}
				for (Iterator it = rmRow.getConditions().iterator(); it
						.hasNext();) {
					rmCondition = (RMCondition) it.next();
					BaseOperator operator = null;
					try {
						operator = (BaseOperator) Class.forName(rmCondition.getOperator()).newInstance();
					} catch (Exception e) {
						e.printStackTrace();
					}
					conditionDef = (ConditionDef) table.getConditionDefMap().get(rmCondition.getConditionDef().getSeq());
					
					conditionCell = new ConditionCell();
					conditionCell.setConditionDef(conditionDef);
					conditionCell.setOperator(operator);
					conditionCell.setValue(rmCondition.getValue());
					
					row.getConditionCellMap().put(conditionCell.getKey(), conditionCell);
				}
			}
			
			
		}
		
		return content;
		
	}
}
