package workbench.functions.query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Document ME!!!
 * @author WangTao 
 * @date 2011-12-26
 */
public class QueryDefinition {
	private String queryName;
	private List<QueryField> queryFields;
	private Map<String, QueryField> queryFieldMap=new HashMap<String, QueryField>();
	private List<String> resultFields;
	private List<String> orderByFields;
	private String conditionExpression;
	private String resultSQL;
	private String fromSQL;
	private List<String> fromEntities; 
	private List<String> resultFieldsHide=new ArrayList<String>();// for  field with specific display requirements, default hide.
	
	public QueryDefinition getClone() {
		 QueryDefinition queryDefinition= new QueryDefinition();
		queryDefinition.setQueryName(queryName);
		queryDefinition.setQueryFields(new ArrayList(queryFields));
		queryDefinition.setQueryFieldMap(new HashMap(queryFieldMap));
		queryDefinition.setResultFields(new ArrayList(resultFields));
		queryDefinition.setResultFieldsHide(new ArrayList(resultFieldsHide));
		queryDefinition.setOrderByFields(new ArrayList(orderByFields));
		queryDefinition.setFromEntities(new ArrayList(fromEntities));
		queryDefinition.setConditionExpression(conditionExpression);
		queryDefinition.setResultSQL(resultSQL);
		queryDefinition.setFromSQL(fromSQL);
		// TODO Auto-generated method stub
		return queryDefinition;
	}
	
	public String getQueryName() {
		return queryName;
	}

	public void setQueryName(String queryName) {
		this.queryName = queryName;
	}

	public List<QueryField> getQueryFields() {
		return queryFields;
	}

	public void setQueryFields(List<QueryField> queryFields) {
		this.queryFields = queryFields;
		for (Iterator iterator = queryFields.iterator(); iterator.hasNext();) {
			QueryField queryField = (QueryField) iterator.next();
			queryFieldMap.put(queryField.getFieldName(), queryField);
		}
	}

	public Map<String, QueryField> getQueryFieldMap() {
		return queryFieldMap;
	}

	public void setQueryFieldMap(Map<String, QueryField> queryFieldMap) {
		this.queryFieldMap = queryFieldMap;
	}

	public List<String> getResultFields() {
		return resultFields;
	}

	public void setResultFields(List<String> resultFields) {
		this.resultFields = resultFields;
	}

	public List<String> getOrderByFields() {
		return orderByFields;
	}

	public void setOrderByFields(List<String> orderByFields) {
		this.orderByFields = orderByFields;
	}

	public String getConditionExpression() {
		return conditionExpression;
	}

	public void setConditionExpression(String conditionExpression) {
		this.conditionExpression = conditionExpression;
	}

	public String getResultSQL()
	{
		return resultSQL;
	}

	public void setResultSQL(String resultSQL)
	{
		this.resultSQL = resultSQL;
	}

	public String getFromSQL()
	{
		return fromSQL;
	}

	public void setFromSQL(String fromSQL)
	{
		this.fromSQL = fromSQL;
	}

	public void addQueryField(QueryField queryField) {
		this.queryFields.add(queryField);
		this.setQueryFields(this.queryFields);
	}

	public List<String> getFromEntities() {
		return fromEntities;
	}

	public void setFromEntities(List<String> fromEntities) {
		this.fromEntities = fromEntities;
	}

	public List<String> getResultFieldsHide() {
		return resultFieldsHide;
	}

	public void setResultFieldsHide(List<String> resultFieldsHide) {
		this.resultFieldsHide = resultFieldsHide;
	}
	
	
}
