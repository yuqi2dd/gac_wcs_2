package workbench.functions.query;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.ecs.storage.Array;

/**
 * Document ME!!!
 * @author WangTao 
 * @date 2011-12-26
 */
public class QueryInput {
	
	public QueryInput() {
		// TODO Auto-generated constructor stub
	}
	
	public QueryInput(Map<String, String> operatorMap,
			Map<String, String> valueMap, String orderField, String orderSort) {
		for (Iterator iterator = valueMap.keySet().iterator(); iterator.hasNext();) {
			String fieldName = (String) iterator.next();
			String value = valueMap.get(fieldName);
			String operator= operatorMap.get(fieldName);
			if(value==null||"".equals(value.trim())) {
			}else {
				QueryCondition queryCondition= new QueryCondition();
				queryCondition.setFieldName(fieldName);
				queryCondition.setOperator(operator);
				queryCondition.setValue(value);
				queryConditionList.add(queryCondition);
			}
		}
		if(orderField!=null)
			orderFields.add(orderField);
		this.setOrderSort(orderSort);
	}

	private List<QueryCondition> queryConditionList=new ArrayList<QueryInput.QueryCondition>();
	private List<String> orderFields=new ArrayList<String>();
	private String orderSort;
	

	public List<String> getOrderFields() {
		return orderFields;
	}

	public void setOrderFields(List<String> orderFields) {
		this.orderFields = orderFields;
	}

	public List<QueryCondition> getQueryConditionList() {
		return queryConditionList;
	}

	public void setQueryConditionList(List<QueryCondition> queryConditionList) {
		this.queryConditionList = queryConditionList;
	}

	public String getOrderSort() {
		return orderSort;
	}

	public void setOrderSort(String orderSort) {
		this.orderSort = orderSort;
	}
	
	public static class QueryCondition{
		private String fieldName;
		private String operator;
		private String value;
		public String getFieldName() {
			return fieldName;
		}
		public void setFieldName(String fieldName) {
			this.fieldName = fieldName;
		}
		public String getOperator() {
			return operator;
		}
		public void setOperator(String operator) {
			this.operator = operator;
		}
		public String getValue() {
			return value;
		}
		public void setValue(String value) {
			this.value = value;
		}
	}
}
