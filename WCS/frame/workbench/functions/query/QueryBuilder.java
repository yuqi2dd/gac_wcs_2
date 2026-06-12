package workbench.functions.query;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.query.QueryInput.QueryCondition;
import workbench.utils.DateUtils;

/**
 * Document ME!!!
 * @author WangTao 
 * @date 2011-12-26
 */
public class QueryBuilder {
	public SQL build(QueryDefinition queryDefinition,QueryInput queryInput) {
		StringBuffer sqlBuffer = new StringBuffer();
		Map<String,String> entityAliasMap=new HashMap<String, String>();
		List<String> resultFields=queryDefinition.getResultFields();
		List<String> resultFieldsAll= new ArrayList();
		resultFieldsAll.addAll(resultFields);
		resultFieldsAll.addAll(queryDefinition.getResultFieldsHide());
		buildSelect(sqlBuffer, entityAliasMap, resultFieldsAll);
		List<QueryInput.QueryCondition> conditions=queryInput.getQueryConditionList();
		
		List<Object> params= new ArrayList<Object>();
		Map<String,QueryField> queryFieldMap= queryDefinition.getQueryFieldMap();
		
		buildFrom(sqlBuffer, entityAliasMap, conditions,queryFieldMap,queryDefinition.getFromEntities());
		
		String conditionExpression=queryDefinition.getConditionExpression();

		buildWhere(sqlBuffer, entityAliasMap, conditions, params,
				queryFieldMap, conditionExpression);
		
		List orderFields = queryInput.getOrderFields();
		buildOrder(sqlBuffer, entityAliasMap, orderFields,queryInput.getOrderSort());
		String sqltext=sqlBuffer.toString();
		
		sqltext = sqltext.replaceAll("> =", ">=");
		sqltext = sqltext.replaceAll("< =", "<=");
		SQL sql  = new SQL(sqltext,params);
		
		return sql;
	}

	private void buildSelect(StringBuffer sqlBuffer,
			Map<String, String> entityAliasMap, List<String> resultFields) {
		sqlBuffer.append("select distinct ");
		for (Iterator iterator = resultFields.iterator(); iterator.hasNext();) {
			String resultField = (String) iterator.next();
			String fieldNameAlias = getFieldNameAlias(entityAliasMap, resultField);
			sqlBuffer.append(fieldNameAlias).append(",");
		}
		sqlBuffer.deleteCharAt(sqlBuffer.length()-1);
	}

	private void buildFrom(StringBuffer sqlBuffer,
			Map<String, String> entityAliasMap,
			List<QueryInput.QueryCondition> conditions,Map<String, QueryField> queryFieldMap,List<String> fromEntities) {
		for (Iterator iterator = conditions.iterator(); iterator.hasNext();) {
			QueryInput.QueryCondition queryCondition = (QueryInput.QueryCondition) iterator.next();
			String fieldName = queryCondition.getFieldName();
			if(queryFieldMap.get(fieldName).getExtraCondition()!=null){
				fromEntities.add(fieldName);
				if (queryFieldMap.get(fieldName).getExtraFromEntity()!=null) {
					fromEntities.addAll(queryFieldMap.get(fieldName).getExtraFromEntity());
				}
			}
		}
		for (Iterator iterator = fromEntities.iterator(); iterator.hasNext();) {
			String entityName = (String) iterator.next();
			getFieldNameAlias(entityAliasMap,entityName);
		}
		
		sqlBuffer.append(" from ");
		for (Iterator iterator = entityAliasMap.keySet().iterator(); iterator.hasNext();) {
			String entityName = (String) iterator.next();
			String entityNameAlias = entityAliasMap.get(entityName);
			sqlBuffer.append( entityName).append(" ").append(entityNameAlias).append(",");
		}
		
		sqlBuffer.deleteCharAt(sqlBuffer.length()-1);
	}
	
	
	/*add by YuQi
	 * 
	 * 催收案件查询的查询方法
	 */
	public String justBuildWhere(QueryDefinition queryDefinition,QueryInput queryInput){
		Map<String,QueryField> queryFieldMap= queryDefinition.getQueryFieldMap();
		List<QueryInput.QueryCondition> conditions=queryInput.getQueryConditionList();
		String wheresql="";
		StringBuffer sqlBuffer=new StringBuffer();
		sqlBuffer.append(" where casesumnew3_.CASE_ID=litigadeta2_.CASE_ID and cityregion0_.REGION_CODE=casesumnew3_.REGION_CDE ");
		
		for (Iterator<QueryCondition> iterator = conditions.iterator(); iterator.hasNext();) {
			
		QueryInput.QueryCondition queryCondition = (QueryInput.QueryCondition) iterator.next();
		QueryField queryField2=queryFieldMap.get(queryCondition.getFieldName());
			String value = queryCondition.getValue();
			
			if(queryField2!=null) {
				if(queryField2.getExtraCondition()!=null) {
					/*String extraCondition =" and Property_Type_Code.property_Type_Cde=Address_Property.property_Type_Cde and Address_Property.bussiness_Partner_Id=cm_Case_Sum.bussiness_Partner_Id ";
					sqlBuffer.append(extraCondition);*/
				}
				sqlBuffer.append(" and ");
				sqlBuffer.append(getSqlRepalce(queryField2.getRealFieldName()));
				sqlBuffer.append(" ");
				sqlBuffer.append(queryCondition.getOperator());
				sqlBuffer.append(" ");
				
				if(QueryField.OPERATOR_LIKE.equals(queryCondition.getOperator())){
					
					value="'%"+value+"%'";
					sqlBuffer.append(value);
				}
				
				else if (QueryField.FIELD_TYPE_DATE.equals(queryField2.getDataType())) {
					if (queryField2.getRealFieldName().equals("LitigaDetail.courtOpentimeFst")) {
						value="'"+value+"'";
						sqlBuffer.append(value);
					} 
					else {
						try {
							value = "to_Date(" + "'" + value + "'" + "," + "'"
									+ DateUtils.DATE_PATTERN_S + "'" + ")";
							sqlBuffer.append(value);
						} catch (Exception e) {
							throw Exceptions.source(e);
						}
					}
				}
				
				else if(QueryField.OPERATOR_IN.equals(queryCondition.getOperator())){
						sqlBuffer.append("(");
						String[] valueArray=value.split(",");
						for (int i = 0; i < valueArray.length; i++) {
							value="'"+valueArray+"'"+",";
							sqlBuffer.append(value);
						}
						sqlBuffer.deleteCharAt(sqlBuffer.length()-1);
						sqlBuffer.append(")");
				}
				
				else if (QueryField.FIELD_TYPE_DATETIME.equals(queryField2.getDataType())){
					try {
						value="to_Date("+"'"+value+"'"+","+"'"+DateUtils.DEFAULT_PATTERN_S+"'"+")";
						sqlBuffer.append(value);
					} 
					catch (Exception e) {
						throw Exceptions.source(e);
					}
				}
				
				else {
					value="'"+value+"'";
					sqlBuffer.append(value);
				}
			
			}
		}
		
		wheresql=sqlBuffer.toString();
		return wheresql;
}
	
	public String justBuildFrom(QueryDefinition queryDefinition,QueryInput queryInput){
		Map<String,QueryField> queryFieldMap= queryDefinition.getQueryFieldMap();
		List<QueryInput.QueryCondition> conditions=queryInput.getQueryConditionList();
		String formsql="";
		
		for (Iterator<QueryCondition> iterator = conditions.iterator(); iterator.hasNext();) {
			
		QueryInput.QueryCondition queryCondition = (QueryInput.QueryCondition) iterator.next();
		QueryField queryField2=queryFieldMap.get(queryCondition.getFieldName());
			
			if(queryField2!=null) {
				if(queryField2.getExtraCondition()!=null) {
					formsql =" left join Address_Property ap on ap.business_Partner_Id=casesumnew3_.business_Partner_Id "+
		 		"left join Property_Type_Code ptc on ap.Property_Type_Cde=ptc.Property_Type_Cde";
				}
			
			}}
		return formsql;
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
				if(queryField.getExtraCondition()!=null) {
					String extraCondition = handleConditionAlias(entityAliasMap,
							queryField.getExtraCondition());
					sqlBuffer.append(extraCondition);
					sqlBuffer.append(" and ");
				}
				sqlBuffer.append(getFieldNameAlias(entityAliasMap, queryField.getRealFieldName()));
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
	private String getFieldNameAlias2(Map<String, String> entityAliasMap,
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
	
	
	/*
	 * add by YuQi 2014-6-3
	 * 用于诉讼案件查询，将查询字段值转换为SQL语句中的字段
	 */
	public String  getSqlRepalce(String str){
		if(str.indexOf("LitigaCourt.courtName")!=-1){
			return str="litigacour4_.COURT_NAME";
		}
		else if(str.indexOf("LitigaDetail.caseAcceptedTime")!=-1){
			return str="litigadeta2_.CASE_ACCEPTED_TIME";
		}
		else if(str.indexOf("LitigaDetail.courtOpentimeFst")!=-1){
			return str="to_char(litigadeta2_.COURT_OPENTIME_FST,'YYYY-MM-DD')";
		}
		else if(str.indexOf("CaseSumNew.businessPartnerName")!=-1){
			return str="casesumnew3_.BUSINESS_PARTNER_NME";
		}
		else if(str.indexOf("CaseSumNew.contractNo")!=-1){
			return str="casesumnew3_.CONTRACT_NO";
		}
		else if(str.indexOf("CaseSumNew.regionCde")!=-1){
			return str="casesumnew3_.REGION_CDE";
		}
		else if(str.indexOf("CaseSumNew.stateNme")!=-1){
			return str="casesumnew3_.STATE_NME";
		}
		else if(str.indexOf("CaseSumNew.cityNme")!=-1){
			return str="casesumnew3_.CITY_NME";
		}
		else if(str.indexOf("LitigaDetail.lawsuitSn")!=-1){
			return str="litigadeta2_.LAWSUIT_SN";
		}
		else if(str.indexOf("LitigaDetail.caseNbrFst")!=-1){
			return str="litigadeta2_.CASE_NBR_FST";
		}
		else if(str.indexOf("GacContract.proposalNbr")!=-1){
			return str="contract5_.PROPOSAL_NBR";
		}
		else if(str.indexOf("GacBpMain.businessPartnerNbr")!=-1){
			return str="BP_MAIN.BUSINESS_PARTNER_NBR";
		}
		else if(str.indexOf("AgentInfomation.agentName")!=-1){
			return str="BD_AGENT_INFOMATION.AGENT_NAME";
		}
		else if(str.indexOf("LitigaDetail.operatorLawyerName")!=-1){
			return str="litigadeta2_.OPERATOR_LAWYER_NAME";
		}
		else if(str.indexOf("PropertyTypeCode.propertyTypeCde")!=-1){
			return str="ptc.property_Type_Cde";
		}
		
		else if(str.indexOf("CaseSumNew.signJurisdictionFlag")!=-1){
			return str="casesumnew3_.sign_jurisdiction_flag";
		}
		else if(str.indexOf("LitigaCase.status")!=-1){
			return str="lc.status";
		}
		else if(str.indexOf("CaseSumNew.residueTotalAmt")!=-1){
			return str="casesumnew3_.WRITE_OFF_FLAG !='Y' and casesumnew3_.residual_total_amt";
		}
		else{
			return "";
		}
	}
}
