package workbench.functions.query.web;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.model.ds.EnumLoader;
import workbench.core.web.DaoWebAction;
import workbench.functions.query.QueryDefinition;
import workbench.functions.query.service.QueryService;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.CSVWriter;
import workbench.utils.DateUtils;
import workbench.utils.ResourceBundleUtil;
import workbench.utils.StringUtils;

/**
 * Document ME!!!
 * @author WangTao 
 * @date 2011-12-27
 */
public class QueryWebAction extends DaoWebAction {
	private QueryService queryService;
	private boolean noConditionQueryAllow = false;
	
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
		int valueSize=0;
		for (Iterator iterator = valueMap.values().iterator(); iterator.hasNext();) {
			String value = (String) iterator.next();
			if(value!=null&&value.length()>=1) {
				valueSize++;
			}
		}
		
		/*if(valueSize==0 && !noConditionQueryAllow) {
			getHttpSession().setAttribute("resultFields",queryDefinition.getResultFields());
			setTransientVar("queryType", queryType);
			setTransientVar("noCondition", "query.noConditions");
			return success();
		}*/
		prepareQuery(operatorMap, valueMap, queryDefinition);
		
		 SQL sql=queryService.buildSQL(queryDefinition, operatorMap,valueMap,orderField,orderSort);
		getHttpSession().setAttribute("searchSQL",sql);
		System.out.println(queryDefinition.getResultFields());
		getHttpSession().setAttribute("resultFields",queryDefinition.getResultFields());
		//setTransientVar("queryType", queryType);
		getHttpSession().setAttribute("queryType", queryType);
		getHttpSession().setAttribute("bussineesDate", DateUtils.getBusinessDate("yyyy-MM-dd","0001"));
		/*SQL extOrderby=SQL.begin().sql(",rownum asc").end();*/
		SQL extOrderby=SQL.begin().sql(" rownum asc").end();
		sql=sql.extend(extOrderby);
		
		makePager(sql);
		syncItemPos();
		return success();
	}
	
	protected void prepareQuery(Map<String, String> operatorMap,
			Map<String, String> valueMap,
			QueryDefinition queryDefinition) {
		
	}
	
	public Object actExport() {

		this.setContentType("application/vnd.ms-excel;charset=GBK");
		this.setHeader("Content-disposition", "attachment;filename=export.csv");

		String limitStr = SysParamHandler.getInstance().getExportLimit();
		int limit = Integer.valueOf(limitStr).intValue();

		SQL sql = (SQL) getHttpSession().getAttribute("searchSQL");
		List data = this.getEntityDao().getHibernateTemplateEx()
				.findPartByHql(sql, 1, limit);

		if (limit > data.size()) {
			limit = data.size();
		}
		List titleShowNameList = (List) getHttpSession().getAttribute(
				"resultFields");

		// spectively handle different export type
		exportToCSV(data, limit, titleShowNameList, 0);
		return success();
	}
	
	private void exportToCSV(List contentList,int limit,List titleList,int fromIndex){
		CSVWriter out = new CSVWriter(this.getOut());
		if (limit == 0 || out == null)
			return;
		List titleCnList= new ArrayList();
		if (titleList != null) {
			for (Iterator iterator = titleList.iterator(); iterator.hasNext();) {
				String title = (String) iterator.next();
				String titleCn=ResourceBundleUtil.getString(title);
				titleCnList.add(titleCn==null?title:titleCn);
			}
			out.writeln(titleCnList);
		}
		// out.writeln("------------------------------------------");
		for (int k = 0; k < limit; k++) {
			Object[] obj = (Object[]) contentList.get(k);
			out.writeln(StringUtils.objectArrToStringArr(obj, fromIndex));
			// out.writeln(obj);
		}
		out.close();
	}
	
	public QueryService getQueryService() {
		return queryService;
	}
	public void setQueryService(QueryService queryService) {
		this.queryService = queryService;
	}
	public boolean isNoConditionQueryAllow() {
		return noConditionQueryAllow;
	}
	public void setNoConditionQueryAllow(boolean noConditionQueryAllow) {
		this.noConditionQueryAllow = noConditionQueryAllow;
	}
	
}
