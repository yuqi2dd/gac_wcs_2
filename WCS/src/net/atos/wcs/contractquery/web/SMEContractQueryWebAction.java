package net.atos.wcs.contractquery.web;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.app.common.utils.JsonDateValueProcessor;
import net.sf.json.JSONArray;
import net.sf.json.JsonConfig;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.ListPageViewer;
import workbench.core.model.view.Pager;
import workbench.functions.query.QueryDefinition;
import workbench.functions.query.service.QueryService;
import workbench.functions.query.web.QueryWebAction;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.CSVWriter;
import workbench.utils.ResourceBundleUtil;
import workbench.utils.StringUtils;

public class SMEContractQueryWebAction extends QueryWebAction {
	private QueryService queryService;
	public static final int PAGE_SIZE = 5;
	public Object actView() {
		String queryType = request("queryType").stripedStringValue();
		QueryDefinition queryDefinition = queryService.findQueryDefinition(queryType);
		setTransientVar("queryDefinition", queryDefinition);
		queryDefinition.getQueryFields();
		setTransientVar("queryType", queryType);
		setTransientVar("asceDesList", EnumLoader.getInstance().loadByName("List", "asceDesce").getData());
		return success();
	}

	// 合同查询中的查询当事人字段
	protected void prepareQueryName(String operation, String valueMap, QueryDefinition queryDefinition) {
		String condition = queryDefinition.getConditionExpression();
		StringBuffer conditionBuffer = new StringBuffer();
		if (valueMap != null && valueMap.length() > 0) {
			List<String> contractIdList = HibernateTemplateEx.getInstance().find(
					"select gcb.id.contractId from GacContractBp gcb,GacBpMain gb where" + " gcb.id.businessPartnerId=gb.businessPartnerId and gb.businessPartnerNme " + operation
							+ "?", valueMap);

			if (contractIdList.size() > 0) {
				String contractIdListString = "(";
				for (int i = 0; i < contractIdList.size(); i++) {

					String a = contractIdList.get(i);

					if (i == (contractIdList.size() - 1)) {
						contractIdListString = contractIdListString + a + ")";
					} else {
						contractIdListString = contractIdListString + a + ",";
					}

				}
				conditionBuffer.append(" and GacContract.contractId in" + contractIdListString);
			} else {
				conditionBuffer.append(" and GacContract.contractId in (-0000000000000000)");
			}

		}
		queryDefinition.setConditionExpression(condition + conditionBuffer.toString());
	}

	// 合同查询中的查询电话字段
	protected void prepareQueryPhone(String operation, String valueMap, QueryDefinition queryDefinition) {
		String condition = queryDefinition.getConditionExpression();
		StringBuffer conditionBuffer2 = new StringBuffer();
		if (valueMap != null && valueMap.length() > 0) {
			List<String> contractIdList = HibernateTemplateEx.getInstance().find(
					"select gcb.id.contractId from GacContractBp gcb,GacBpPhone gbp where" + " gcb.id.businessPartnerId=gbp.id.bpMain.businessPartnerId and gbp.phoneNbr "
							+ operation + "?", valueMap);

			if (contractIdList.size() > 0) {
				String contractIdListString = "(";
				for (int i = 0; i < contractIdList.size(); i++) {

					String a = contractIdList.get(i);

					if (i == (contractIdList.size() - 1)) {
						contractIdListString = contractIdListString + a + ")";
					} else {
						contractIdListString = contractIdListString + a + ",";
					}

				}
				conditionBuffer2.append(" and GacContract.contractId in" + contractIdListString);
			} else {
				conditionBuffer2.append(" and GacContract.contractId in (-0000000000000000)");
			}
		}
		queryDefinition.setConditionExpression(condition + conditionBuffer2.toString());
	}

	public Object actQueryRelatedContract(){
		String contractId = request("contractId").stripedStringValue();
		SQL sqlRelatedContract = SQL.begin()
				.sql("select   ct.contract_id,ct.external_contract_nbr ,ct.proposal_nbr,bp.business_partner_nme,bp.business_partner_nbr, bc.role_dsc, case  when  sm.display_flag ='Y' then  sm.case_id   else '' end as case_id from CONTRACT ct  left join cm_case_sum sm on sm.contract_id = ct.contract_id left join CONTRACT_BP cb on ct.contract_id = cb.contract_id  left join bp_main bp on bp.business_partner_id =cb.business_partner_id LEFT JOIN BP_ROLE_CODE bc ON cb.ROLE_CDE = bc.ROLE_CDE ")
				.sql(" where cb.ROLE_CDE in ('00003', '00004', '00005') and ct.external_contract_nbr is not null  and  ct.contract_id != ?", contractId)
				.sql("  and cb.BUSINESS_PARTNER_ID in (select cb.BUSINESS_PARTNER_ID  from CONTRACT ct  left join CONTRACT_BP cb on ct.contract_id = cb.contract_id where cb.ROLE_CDE in ('00003', '00004', '00005') ")
				.sql(" and ct.contract_id = ? " ,contractId).sql(" )").end();
		List<?> relatedContracts = JdbcTemplateEx.getInstance().find(sqlRelatedContract);
		if (!relatedContracts.isEmpty())
			this.setTransientVar("relatedContracts", relatedContracts);

		return success();
	}
	public Object actQueryContractList(){
		String query_field = request("query_field").stripedStringValue();
		String query_value = request("query_value").stripedStringValue();
		//1、已核销的合同信息列表2、已经收车的合同列表
		String query_obj = request("query_obj").stripedStringValue();
		String caseId = request("caseId").stripedStringValue();
		SqlBuilder sqlContractBuilder = SQL.begin()
				.sql("select case_id,contract_id,contract_no,total_od_amt,overdue_dd,vin_nbr,last_paid_date from CM_CONTRACT_SUM where case_id = ? " ,caseId);
		if(query_value!=null&&query_value.trim()!=""){
			if(query_field.equals("contractNo")){
				sqlContractBuilder.sql(" and contract_no = ? " ,query_value);
			}if(query_field.equals("VinNbr")){
				sqlContractBuilder.sql(" and vin_nbr like ? " ,"%"+query_value+"%");
			}
		}
		if(query_obj!=null&&query_obj.trim()!=""){
			if(query_obj.equals("writeOffFlag")){
				sqlContractBuilder.sql(" and WRITE_OFF_FLAG = 'Y' ");
			}if(query_obj.equals("repossStatus")){
				sqlContractBuilder.sql(" and REPOSS_STATUS like 'Y' ");
			}
		}
		SQL sqlContract = sqlContractBuilder.sql(" order by overdue_dd desc ").end();
		List<?> contractList = JdbcTemplateEx.getInstance().find(sqlContract);
		IPageViewer viewer = new ListPageViewer(contractList);
		Pager pager = new Pager(viewer, PAGE_SIZE);
		thisObj.put(PAGER_NAME, pager);
		this.setTransientVar("query_field", query_field);
		this.setTransientVar("query_value", query_value);
		this.setTransientVar("query_obj", query_obj);
		return success();
	}
	public Object actPageMovePrev(){
		return super.actPageMovePrev();
	}
	public Object actPageMoveNext(){
		return super.actPageMoveNext();
	}
	public Object actPageMoveTo(){
		return super.actPageMoveTo();
	}
	
	public Object actLoadContract(){
		String caseId = request("caseId").stripedStringValue();
		String contractId = request("contractId").stripedStringValue();
		String contractNo = request("contractNo").stripedStringValue();
		SQL sqlContract = SQL.begin()
				.sql("select * from CM_CONTRACT_SUM where case_id = ? and contract_id = ? and contract_no = ? order by overdue_dd desc" ,caseId,contractId,contractNo).end();
		List<?> contract = JdbcTemplateEx.getInstance().find(sqlContract);
		String format ="yyyy-MM-dd"; 
		JsonConfig jsonConfig = new JsonConfig();
		jsonConfig.registerJsonValueProcessor(Date.class,new JsonDateValueProcessor(format));
		jsonConfig.registerJsonValueProcessor(java.sql.Date.class,new JsonDateValueProcessor(format));
		jsonConfig.registerJsonValueProcessor(java.sql.Timestamp.class,new JsonDateValueProcessor(format));
		logger.info(contract);
		JSONArray jsonContract = JSONArray.fromObject(contract,jsonConfig);
		this.setTransientVar("ajaxString", jsonContract);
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

		String absQStr = "CaseSumNew.absFlag";// 合同ABS标识key串
		if (valueMap != null && valueMap.containsKey(absQStr) && !"".equals(valueMap.get(absQStr))) {// 合同ABS标识特殊处理
			String absFlag = valueMap.get(absQStr);
			valueMap.remove(absQStr);
			valueMap.remove(absQStr);
			
			if ("Y".equals(absFlag)) {
				queryDefinition.setConditionExpression(queryDefinition.getConditionExpression() + " and(upper(objgaccontract.abs_project) = 'ABS') ");
			}else{
				queryDefinition.setConditionExpression(queryDefinition.getConditionExpression() + " and(upper(objgaccontract.abs_project) != 'ABS' or objgaccontract.abs_project is null) ");
			}
		}

		prepareQuery(operatorMap, valueMap, queryDefinition);

		SQL sql = queryService.buildCustomizedSQL(queryDefinition, operatorMap, valueMap, orderField, orderSort);

		sql = prepareSQL(sql);

		getHttpSession().setAttribute("searchSQL", sql);

		// System.out.println(queryDefinition.getResultFields());

		getHttpSession().setAttribute("resultFields", queryDefinition.getResultFields());
		getHttpSession().setAttribute("queryType", queryType);

		/*SQL extOrderby = SQL.begin().sql(", rownum asc").end();
		sql = sql.extend(extOrderby);*/

		// System.out.println("---------------sql:" + sql);
		List<?> contractList = JdbcTemplateEx.getInstance().find(sql);
		IPageViewer viewer = new ListPageViewer(contractList);
		Pager pager = new Pager(viewer, getPageSize());
		thisObj.put(PAGER_NAME, pager);
		syncItemPos();
		return success();
	}

	protected SQL prepareSQL(SQL sql) {
		String sqltext = sql.getText();
		// 用于逾期范围查询
		sqltext = sqltext.replaceAll("OVERDUE_DD1", "OVERDUE_DD");

		return new SQL(sqltext, sql.getParams());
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
		List titleShowNameList = (List) getHttpSession().getAttribute("resultFields");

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
			for (int i=1;i<titleList.size();i++) {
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
			map.remove("CONTRACTID");//移除合同ID
			out.writeln(StringUtils.MapToStringArr(map));
			// out.writeln(obj);
		}
		out.close();
	}
	
	public Object actDoQuery20150421() {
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
		String businessPartnerNme = valueMap.get("GacBpMain.businessPartnerNme");
		String BPNoperation = operatorMap.get("GacBpMain.businessPartnerNme");
		String phoneNbr = valueMap.get("GacBpPhone.phoneNbr");
		String PNoperation = operatorMap.get("GacBpPhone.phoneNbr");

		Iterator<Map.Entry<String, String>> valueMapEntry = valueMap.entrySet().iterator();
		Iterator<Map.Entry<String, String>> operatorMapEntry = operatorMap.entrySet().iterator();
		while (valueMapEntry.hasNext()) {
			Map.Entry<String, String> entry = valueMapEntry.next();
			String key = entry.getKey();
			if (key.equals("GacBpMain.businessPartnerNme") || key.equals("GacBpPhone.phoneNbr")) {
				valueMapEntry.remove();
			}
		}
		while (operatorMapEntry.hasNext()) {
			Map.Entry<String, String> entry = operatorMapEntry.next();
			String key = entry.getKey();
			if (key.equals("GacBpMain.businessPartnerNme") || key.equals("GacBpPhone.phoneNbr")) {
				operatorMapEntry.remove();
			}
		}

		QueryDefinition queryDefinition = queryService.findQueryDefinition(queryType);

		prepareQueryName(BPNoperation, businessPartnerNme, queryDefinition);

		prepareQueryPhone(PNoperation, phoneNbr, queryDefinition);

		SQL sql = queryService.buildSQL(queryDefinition, operatorMap, valueMap, orderField, orderSort);
		getHttpSession().setAttribute("searchSQL", sql);
		getHttpSession().setAttribute("resultFields", queryDefinition.getResultFields());
		// setTransientVar("queryType", queryType);
		getHttpSession().setAttribute("queryType", queryType);

		makePager(sql);
		syncItemPos();
		return success();
	}

	public QueryService getQueryService() {
		return queryService;
	}

	public void setQueryService(QueryService queryService) {
		this.queryService = queryService;
	}
}
