package net.atos.wcs.agent.cs.web;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.model.ds.EnumLoader;
import workbench.functions.query.QueryDefinition;
import workbench.functions.query.service.QueryService;
import workbench.functions.query.web.QueryWebAction;

public class AgentCaseQueryWebAction extends QueryWebAction
{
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
		Map<String,String>  operatorMap = new HashMap(); 
		Map<String,String>  valueMap = new HashMap(); 
		String orderField=null;
		String orderSort=null;
		for (Iterator iterator = paramMap.keySet().iterator(); iterator.hasNext();) {
			String key = (String) iterator.next();
			String value = request(key).stringValue();
			if(value!=null&&value.length()>0){
				value=value.trim();
			}
			if(key.startsWith("OP_")) {
				operatorMap.put(key.replaceAll("OP_", ""), value);
			}else if(key.startsWith("VALUE_")) {
				valueMap.put(key.replaceAll("VALUE_", ""), value);
			}else if (key.startsWith("ORDERBY_")) {
				orderField=value;
			}else if (key.startsWith("ORDERSORT_")) {
				if(value.equalsIgnoreCase("A"))
					orderSort=" asc ";
				else
					orderSort=" desc ";
			}else {
				//ignore
			}
		}
		QueryDefinition queryDefinition=queryService.findQueryDefinition(queryType);

		prepareQuery(operatorMap, valueMap, queryDefinition);
		
		SQL sql=queryService.buildCustomizedSQL(queryDefinition, operatorMap,valueMap,orderField,orderSort);
		
		sql = prepareSQL(sql);
		
		getHttpSession().setAttribute("searchSQL",sql);
		System.out.println(queryDefinition.getResultFields());
		getHttpSession().setAttribute("resultFields",queryDefinition.getResultFields());
		getHttpSession().setAttribute("queryType", queryType);
		
		SQL extOrderby=SQL.begin().sql(" rownum asc").end();
		sql=sql.extend(extOrderby);
		System.out.println("---------------sql:"+sql);
		makePager_SQL(sql);
		syncItemPos();
		return success();
	}
	
	protected void prepareQuery(Map<String, String> operatorMap,
			Map<String, String> valueMap,
			QueryDefinition queryDefinition) {
	}
	
	protected SQL prepareSQL(SQL sql) {
		String sqltext = sql.getText();
		// 用于逾期范围查询
		sqltext=sqltext.replaceAll("OVERDUE_DD1", "OVERDUE_DD");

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
