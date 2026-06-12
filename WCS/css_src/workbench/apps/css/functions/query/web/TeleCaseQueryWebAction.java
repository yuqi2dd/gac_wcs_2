package workbench.apps.css.functions.query.web;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.functions.query.QueryDefinition;
import workbench.functions.query.service.QueryService;
import workbench.functions.query.web.QueryWebAction;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.CSVWriter;
import workbench.utils.ResourceBundleUtil;
import workbench.utils.StringUtils;

public class TeleCaseQueryWebAction extends QueryWebAction {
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



	public Object actQueryForCcbar() {
		String queryType = "CollectionCase";
		String phoneNum = request("phoneNum").stringValue();
		String phoneArea = request("phoneArea").stringValue();
		try {
			phoneArea = URLDecoder.decode(phoneArea,"UTF-8");
		} catch (UnsupportedEncodingException e) {
			phoneArea = "归属地转码异常";
			e.printStackTrace();
		}
		QueryDefinition queryDefinition = queryService.findQueryDefinition(queryType);

		SQL sql = SQL.begin().sql("SELECT * from (")
				.sql("SELECT t1.case_id, t1.business_partner_nme, t1.contract_no, t1.jl_flag, t1.overdue_dd, t1.total_od_amt," +
						"t1.city_nme, t1.last_collection_code, t1.ptp_result, t1.request_status_dsc, t1.balloon_restructure_status," +
						"(case when t1.last_hand is not null and t3.status = 'A' then 'Y' else 'N' end) outSourceFlag," +
						"t1.abs_flag, t1.write_off_flag ")
				.sql("FROM CM_CASE_SUM t1 ")
				.sql("LEFT JOIN BD_CMS_CUSTOMER_PHONE_INFO t2 ON t1.CONTRACT_ID = t2.CONTRACT_ID ")
				.sql("LEFT JOIN PM_OUTSOURCE_CASE t3 ON t1.CASE_ID = t3.CASE_ID ")
				.sql("WHERE t2.PHONE_NBR= ? ",phoneNum)
				.sql("UNION ALL ")
				.sql("SELECT t4.case_id, t4.business_partner_nme, t4.contract_no, t4.jl_flag, t4.overdue_dd, t4.total_od_amt," +
						"t4.city_nme, t4.last_collection_code, t4.ptp_result, t4.request_status_dsc, t4.balloon_restructure_status," +
						"(case when t4.last_hand is not null and t6.status = 'A' then 'Y' else 'N' end) outSourceFlag," +
						"t4.abs_flag, t4.write_off_flag ")
				.sql("FROM CM_CASE_SUM t4 ")
				.sql("LEFT JOIN BD_WCS_CUSTOMER_PHONE_INFO t5 ON t4.CONTRACT_ID = t5.CONTRACT_ID ")
				.sql("LEFT JOIN PM_OUTSOURCE_CASE t6 ON t4.CASE_ID = t6.CASE_ID ")
				.sql("WHERE t5.PHONE_NBR= ? ",phoneNum)
				.sql(")").end();

		SQL sql2 = SQL.begin().sql("SELECT MEMO FROM BD_TELNBR_MEMO WHERE TEL_NBR =?",phoneNum).end();
        Map m = JdbcTemplateEx.getInstance().findFirst(sql2);
        String phoneMemo = m==null?"":(m.get("MEMO")==null?"":(String)m.get("MEMO"));

		getHttpSession().setAttribute("searchSQL", sql);
		getHttpSession().setAttribute("resultFields1", queryDefinition.getResultFields());
		this.setTransientVar("phoneMemo",phoneMemo);
		this.setTransientVar("phoneArea",phoneArea);
		makePager_SQL(sql);
		syncItemPos();
		return success();
	}
}
