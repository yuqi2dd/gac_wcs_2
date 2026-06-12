package workbench.apps.css.functions.query.web.SMEAgent;

import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;


import workbench.core.db.SQL;
import workbench.core.model.ds.EnumLoader;
import workbench.functions.query.QueryDefinition;
import workbench.functions.query.service.QueryService;
import workbench.functions.query.web.QueryWebAction;

public class SMEAgentCaseQueryWebaction extends QueryWebAction {
private QueryService queryService;
	
	public Object actView() {
		String queryType = request("queryType").stripedStringValue();
		QueryDefinition queryDefinition= queryService.findQueryDefinition(queryType);
		setTransientVar("queryDefinition", queryDefinition);
		queryDefinition.getQueryFields();
		setTransientVar("queryType", queryType);
		setTransientVar("asceDesList", EnumLoader.getInstance().loadByName(
				"List", "asceDesce").getData());
		return success();
	}
	
	public Object actDoQuery() {
		String queryType = request("queryType").stringValue();
		Map paramMap = getRequest().getParameterMap();
		Map<String, String> operatorMap = new HashMap();
		Map<String, String> valueMap = new HashMap();
		String orderField = null;
		String orderSort = null;
		for (Iterator iterator = paramMap.keySet().iterator(); iterator.hasNext();) {
			String key = (String) iterator.next();
			String value = request(key).stringValue();
			if (value != null && value.length() > 0) {
				value = value.trim();
			}
			if (key.startsWith("OP_")) {
				operatorMap.put(key.replaceAll("OP_", ""), value);
			} else if (key.startsWith("VALUE_")) {
				valueMap.put(key.replaceAll("VALUE_", ""), value);
			} else if (key.startsWith("ORDERBY_")) {
				orderField = value;
			} else if (key.startsWith("ORDERSORT_")) {
				if (value.equalsIgnoreCase("A"))
					orderSort = " asc ";
				else
					orderSort = " desc ";
			} else {
				// ignore
			}
		}
		QueryDefinition queryDefinition = queryService.findQueryDefinition(queryType);

		prepareQuery(operatorMap, valueMap, queryDefinition);

		SQL sql = queryService.buildCustomizedSQL(queryDefinition, operatorMap, valueMap, orderField, orderSort);

		sql = prepareSQL(sql, valueMap);
		
		getHttpSession().setAttribute("searchSQL",sql);
		getHttpSession().setAttribute("resultFields",queryDefinition.getResultFields());
		getHttpSession().setAttribute("queryType", queryType);
		
		
		SQL extOrderby=SQL.begin().sql(" objcm_case_sum.contract_No desc").end();
		sql=sql.extend(extOrderby);
		System.out.println("---------------sql:"+sql);
		makePagerNew_SQL(sql);
		syncItemPos();
		return success();
	}
	
	protected void prepareQuery(Map<String, String> operatorMap,
			Map<String, String> valueMap,
			QueryDefinition queryDefinition) {
		/*String condition = queryDefinition.getConditionExpression();
		StringBuffer conditionBuffer = new StringBuffer();
		if (org.apache.commons.lang.StringUtils.isNotBlank(valueMap.get("OutsourceCase.dueDate").toString())) {
			StringBuffer fromSqlSB = new StringBuffer(queryDefinition.getFromSQL());
			queryDefinition.setFromSQL(fromSqlSB.toString());
			StringBuffer whereSqlSB = new StringBuffer(queryDefinition.getConditionExpression());
			
			int existsIndex = whereSqlSB.indexOf("EXISTS (SELECT * FROM PM_OUTSOURCE_CASE po WHERE po.STATUS  = 'A'");
			int insertIndex = whereSqlSB.indexOf(")", existsIndex);
			
			whereSqlSB = whereSqlSB.insert(insertIndex, " and " + "to_char(po.due_date,'YYYY-MM-DD')='" + valueMap.get("OutsourceCase.dueDate") + "'");
			String finalString = whereSqlSB.toString();
			queryDefinition.setConditionExpression(finalString);
		}*/
	}
	
	protected SQL prepareSQL(SQL sql, Map<String, String> valueMap) {
		String sqltext = sql.getText();
		// 用于逾期范围查询
		sqltext=sqltext.replaceAll("OVERDUE_DD1", "OVERDUE_DD");
		if (org.apache.commons.lang.StringUtils.isNotBlank(valueMap.get("OutsourceCase.dueDate").toString())) {
			int whereIndex = sqltext.indexOf("objpm_outsource_case.DUE_DATE");
			int endIndex = sqltext.indexOf("and", whereIndex);
			String removeString = sqltext.substring(whereIndex, endIndex + 3);
			sqltext = sqltext.replace(removeString, " ");
			int existsIndex = sqltext.indexOf("EXISTS (SELECT * FROM PM_OUTSOURCE_CASE po WHERE po.STATUS  = 'A'");
			int insertIndex = sqltext.indexOf(")", existsIndex);
			StringBuffer stringBuffer = new StringBuffer(sqltext);
			stringBuffer = stringBuffer.insert(insertIndex, " and " + "to_char(po.due_date,'YYYY-MM-DD')='" + valueMap.get("OutsourceCase.dueDate") + "'");
			sqltext = stringBuffer.toString();
		}
		List list = sql.getParams();
		Object dateObject = null;
		for (Object object : list) {
			if (object instanceof Date) {
				dateObject = object;
				break;
			}
		}
		if (dateObject != null) {
			list.remove(dateObject);
			sql.setParams(list);
		}
		return new SQL(sqltext,sql.getParams());
	}

	public QueryService getQueryService()
	{
		return queryService;
	}
	public void setQueryService(QueryService queryService)
	{
		this.queryService = queryService;
	}
}
