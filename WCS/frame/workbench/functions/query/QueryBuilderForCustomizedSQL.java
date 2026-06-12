package workbench.functions.query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.query.QueryInput.QueryCondition;
import workbench.utils.DateUtils;

/**
 * 用于生成自定义查询语句
 * 
 * @author li yuntian 
 * @date 2014-7-1
 */
public class QueryBuilderForCustomizedSQL extends QueryBuilder {
	public SQL build(QueryDefinition queryDefinition,QueryInput queryInput) {
		StringBuffer sqlBuffer = new StringBuffer();
		Map<String,String> entityAliasMap=new HashMap<String, String>();

		buildSelect(sqlBuffer, queryDefinition.getResultSQL());
		List<QueryInput.QueryCondition> conditions=queryInput.getQueryConditionList();
		
		List<Object> params= new ArrayList<Object>();
		Map<String,QueryField> queryFieldMap= queryDefinition.getQueryFieldMap();
		
		buildFrom(sqlBuffer, entityAliasMap, conditions,queryFieldMap,queryDefinition.getFromSQL());
		
		String conditionExpression=queryDefinition.getConditionExpression();

		buildWhere(sqlBuffer, entityAliasMap, conditions, params,
				queryFieldMap, conditionExpression);
		
		List orderFields = queryInput.getOrderFields();
		buildOrder(sqlBuffer, entityAliasMap, orderFields,queryInput.getOrderSort());
		String sqltext=sqlBuffer.toString();
		
		
		SQL sql  = new SQL(sqltext,params);
		
		return sql;
	}

	private void buildSelect(StringBuffer sqlBuffer, String resultSQL) {
		sqlBuffer.append("SELECT ").append(resultSQL);
	}

	private void buildFrom(StringBuffer sqlBuffer,
			Map<String, String> entityAliasMap,
			List<QueryInput.QueryCondition> conditions,Map<String, QueryField> queryFieldMap, String fromSQL) {
		
		sqlBuffer.append(" from ").append(fromSQL);
		
		for (Iterator iterator = conditions.iterator(); iterator.hasNext();) {
			QueryInput.QueryCondition queryCondition = (QueryInput.QueryCondition) iterator.next();
			String fieldName = queryCondition.getFieldName();
			if(queryFieldMap.get(fieldName).getExtraFrom()!=null){
				sqlBuffer.append(queryFieldMap.get(fieldName).getExtraFrom());
			}
		}
	}
	
	private void buildWhere(StringBuffer sqlBuffer,
			Map<String, String> entityAliasMap,
			List<QueryInput.QueryCondition> conditions, List<Object> params,
			Map<String, QueryField> queryFieldMap, String conditionExpression) {
		sqlBuffer.append(" where  ");
		
		for (Iterator iterator = queryFieldMap.values().iterator(); iterator.hasNext();) {
			QueryField field= (QueryField) iterator.next();
			getFieldNameAlias(entityAliasMap, field.getFieldName());
		}
		
		for (Iterator<QueryCondition> iterator = conditions.iterator(); iterator.hasNext();) {
			QueryInput.QueryCondition queryCondition = (QueryInput.QueryCondition) iterator.next();
			QueryField queryField=queryFieldMap.get(queryCondition.getFieldName());
			if(queryField!=null) {

				sqlBuffer.append(getFieldNameAlias(entityAliasMap, queryField.getLabelName()));
				sqlBuffer.append(" ");
				sqlBuffer.append(queryCondition.getOperator());
				sqlBuffer.append(" ");
				String value = queryCondition.getValue();
				if(QueryField.OPERATOR_LIKE.equals(queryCondition.getOperator())){
					sqlBuffer.append("?");
					value="%"+value+"%";
					params.add(value);
				}else if(QueryField.OPERATOR_BETWEEN.equals(queryCondition.getOperator())){
					String[] valueArray=value.split(",");
					sqlBuffer.append("?");
					sqlBuffer.append(" and ");
					sqlBuffer.append("?");
					params.add(valueArray[0]);
					params.add(valueArray[1]);
				}else if(QueryField.OPERATOR_IN.equals(queryCondition.getOperator())){
					sqlBuffer.append("(");
					String[] valueArray=value.split(",");
					for (int i = 0; i < valueArray.length; i++) {
						sqlBuffer.append("?");
						sqlBuffer.append(",");
						params.add(valueArray[i]);
					}
					sqlBuffer.deleteCharAt(sqlBuffer.length()-1);
					sqlBuffer.append(")");
				}else if(QueryField.FIELD_TYPE_DATE.equals(queryField.getDataType())){
					sqlBuffer.append("?");
					try {
						params.add(DateUtils.parse(queryCondition.getValue(), DateUtils.DATE_PATTERN_S));
					} catch (Exception e) {
						throw Exceptions.source(e);
					}
				}else if (QueryField.FIELD_TYPE_DATETIME.equals(queryField.getDataType())){
					sqlBuffer.append("?");
					try {
						params.add(DateUtils.parse(queryCondition.getValue(), DateUtils.DEFAULT_PATTERN_S));
					} catch (Exception e) {
						throw Exceptions.source(e);
					}
				}else {
					sqlBuffer.append("?");
					params.add(value);
				}
				sqlBuffer.append(" and ");
			}
		}
		if(conditionExpression==null)
			sqlBuffer.delete(sqlBuffer.length()-4,sqlBuffer.length()-1);
		else {
			conditionExpression = handleConditionAlias(entityAliasMap,
					conditionExpression);
			sqlBuffer.append(" "+conditionExpression);
		}
	}

	private String handleConditionAlias(Map<String, String> entityAliasMap,
			String conditionExpression) {
		conditionExpression=conditionExpression.replaceAll("=", " = ");
		for (Iterator iterator = entityAliasMap.keySet().iterator(); iterator.hasNext();) {
			String entityName = (String) iterator.next();
			String entityAliasName=entityAliasMap.get(entityName);
			conditionExpression=conditionExpression.replaceAll(" "+entityName+"\\.", " "+entityAliasName+".");
		}
		return conditionExpression;
	}

	private void buildOrder(StringBuffer sqlBuffer,
			Map<String, String> entityAliasMap, List orderFields,String orderSort) {
		sqlBuffer.append(" order by ");
		for (Iterator iterator = orderFields.iterator(); iterator.hasNext();) {
			String orderField = (String) iterator.next();
			String[] orderFieldArray = orderField.split(",");
			for (int i = 0; i < orderFieldArray.length; i++) {
				sqlBuffer.append(getFieldNameAlias(entityAliasMap, orderFieldArray[i]));
				if(orderSort!=null)
					sqlBuffer.append(orderSort);
				sqlBuffer.append(",");
			};
		}
		sqlBuffer.deleteCharAt(sqlBuffer.length()-1);
	}

	private String getFieldNameAlias(Map<String, String> entityAliasMap,
			String resultField) {
		if(resultField.indexOf(".") != -1){
			String entityName=resultField.substring(0, resultField.indexOf("."));
			String fieldName=resultField.substring(resultField.indexOf("."));
			if(!entityAliasMap.containsKey(entityName)) {
				entityAliasMap.put(entityName, "obj"+entityName.toLowerCase());
			}
			String fieldNameAlias=entityAliasMap.get(entityName)+fieldName;
			return fieldNameAlias;
		}
		else{
			String entityName=resultField;
			if(!entityAliasMap.containsKey(entityName)) {
				entityAliasMap.put(entityName, "obj"+entityName.toLowerCase());
			}
			return null;
		}
	}
}
