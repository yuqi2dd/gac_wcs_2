package workbench.apps.css.functions.SMECaseQuery.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.model.ds.EnumLoader;
import workbench.functions.query.QueryDefinition;
import workbench.functions.query.service.QueryService;
import workbench.functions.query.web.QueryWebAction;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.CSVWriter;
import workbench.utils.ResourceBundleUtil;
import workbench.utils.StringUtils;

public class SMECaseQueryWebAction extends QueryWebAction {
	private QueryService queryService;

	public Object actView() {
		String queryType = request("queryType").stripedStringValue();
		QueryDefinition queryDefinition = queryService.findQueryDefinition(queryType);
		setTransientVar("queryDefinition", queryDefinition);
		queryDefinition.getQueryFields();
		setTransientVar("queryType", queryType);
		setTransientVar("asceDesList", EnumLoader.getInstance().loadByName("List", "asceDesce").getData());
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

		sql = prepareSQL(sql);

		getHttpSession().setAttribute("searchSQL", sql);

//		System.out.println(queryDefinition.getResultFields());

		getHttpSession().setAttribute("resultFields1", queryDefinition.getResultFields());
		getHttpSession().setAttribute("queryType", queryType);

		SQL extOrderby = SQL.begin().sql(", rownum asc").end();
		sql = sql.extend(extOrderby);

//		System.out.println("---------------sql:" + sql);

		makePager_SQL(sql);
		syncItemPos();
		return success();
	}

	public Object actExport() {
		this.setContentType("application/vnd.ms-excel;charset=GBK");
		this.setHeader("Content-disposition", "attachment;filename=export.csv");

		String limitStr = SysParamHandler.getInstance().getExportLimit();
		int limit = Integer.valueOf(limitStr).intValue();

		SQL sql = (SQL) getHttpSession().getAttribute("searchSQL");
//		List data = this.getEntityDao().getHibernateTemplateEx().findBySql(sql, 1, limit);
		List data = this.getEntityDao().getJdbcTemplateEx().find(sql);//TODO
		
		if (limit > data.size()) {
			limit = data.size();
		}
		List titleShowNameList = (List) getHttpSession().getAttribute("resultFields1");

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
//			for (Iterator iterator = titleList.iterator(); iterator.hasNext();) {
			for (int i=2;i<titleList.size();i++) {
				String title = (String) titleList.get(i);
				String titleCn=ResourceBundleUtil.getString(title);
				titleCnList.add(titleCn==null?title:titleCn);
			}
			out.writeln(titleCnList);
		}
		// out.writeln("------------------------------------------");
		for (int k = 0; k < limit; k++) {
//			Object[] obj = (Object[]) contentList.get(k);
			Map map = (Map) contentList.get(k);
			
			map.remove("CASE_ID");
			if(map.containsKey("PTP_RESULT") && map.get("PTP_RESULT") !=null && !"".equals(map.get("PTP_RESULT").toString())){
				String ptpName = ResourceBundleUtil.getString(map.get("PTP_RESULT").toString());
				map.put("PTP_RESULT", ptpName);
			}
			out.writeln(StringUtils.MapToStringArr(map));
			// out.writeln(obj);
		}
		out.close();
	}
	protected SQL prepareSQL(SQL sql) {
		String sqltext = sql.getText();
		// 用于逾期范围查询
		sqltext = sqltext.replaceAll("OVERDUE_DD1", "OVERDUE_DD");

		return new SQL(sqltext, sql.getParams());
	}

	public QueryService getQueryService() {
		return queryService;
	}

	public void setQueryService(QueryService queryService) {
		this.queryService = queryService;
	}

}
