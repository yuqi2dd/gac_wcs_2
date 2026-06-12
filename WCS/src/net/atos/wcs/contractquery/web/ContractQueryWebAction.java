package net.atos.wcs.contractquery.web;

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

public class ContractQueryWebAction extends QueryWebAction {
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

	// 合同查询中的查询当事人字段
	private void prepareQueryName(String operation, String valueMap, QueryDefinition queryDefinition) {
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
	private void prepareQueryPhone(String operation, String valueMap, QueryDefinition queryDefinition) {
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
		Object contractIdFilter = getHttpSession().getAttribute("contractIdFilter");
		if(contractIdFilter==null || !contractId.equals(contractIdFilter.toString())){
			return success();
		}

		SQL sqlRelatedContract = SQL.begin()
				.sql("select   ct.contract_id,ct.external_contract_nbr ,ct.proposal_nbr,bp.business_partner_nme,bp.business_partner_nbr, bc.role_dsc, case  when  sm.display_flag ='Y' then  sm.case_id   else '' end as case_id from CONTRACT ct  left join cm_case_sum sm on sm.contract_id = ct.contract_id left join CONTRACT_BP cb on ct.contract_id = cb.contract_id  left join bp_main bp on bp.business_partner_id =cb.business_partner_id LEFT JOIN BP_ROLE_CODE bc ON cb.ROLE_CDE = bc.ROLE_CDE ")
				.sql(" where cb.ROLE_CDE in ('00003', '00004', '00005') and ct.external_contract_nbr is not null  and  ct.contract_id != ?", contractId)
				.sql("  and cb.BUSINESS_PARTNER_ID in (select cb.BUSINESS_PARTNER_ID  from CONTRACT ct  left join CONTRACT_BP cb on ct.contract_id = cb.contract_id where cb.ROLE_CDE in ('00003', '00004', '00005') ")
				.sql(" and ct.contract_id = ? " ,contractId).sql(" )").end();
		List<?> relatedContracts = JdbcTemplateEx.getInstance().find(sqlRelatedContract);
		SQL queryuscc = SQL.begin().sql("select cc.licenseplate,cc.uscc from contract_configuration cc where cc.contract_id=?",contractId).end();
		Map usccMap = JdbcTemplateEx.getInstance().findFirst(queryuscc);
		String affiliatedFlag="";
		String uscc="";
		if(usccMap!=null){
			if(usccMap.get("licenseplate")!=null){
				affiliatedFlag=usccMap.get("licenseplate").toString();
			}
			if(usccMap.get("uscc")!=null){
				uscc=usccMap.get("uscc").toString();
			}
		}
		if(affiliatedFlag.equals("C")){
			SQL queryUsccContract = SQL.begin().sql("select ct.contract_id,ct.external_contract_nbr,ct.proposal_nbr,bp.business_partner_nme,bp.business_partner_nbr,bc.role_dsc,")
					.sql(" case when sm.display_flag = 'Y' then sm.case_id else '' end as case_id")
					.sql(" from CONTRACT ct left join cm_case_sum sm on sm.contract_id = ct.contract_id left join CONTRACT_BP cb on ct.contract_id = cb.contract_id")
					.sql(" left join bp_main bp on bp.business_partner_id = cb.business_partner_id left join BP_ROLE_CODE bc on cb.ROLE_CDE = bc.ROLE_CDE ")
					.sql(" inner join contract_configuration conf on conf.contract_id=ct.contract_id where cb.ROLE_CDE ='00003' and ct.external_contract_nbr is not null ")
					.sql(" and conf.uscc=? and ct.contract_id<>?",uscc,contractId)
					.end();
			List<?> usccList = JdbcTemplateEx.getInstance().find(queryUsccContract);
			if (!usccList.isEmpty())
				this.setTransientVar("usccList", usccList);
		}
		if (!relatedContracts.isEmpty())
			this.setTransientVar("relatedContracts", relatedContracts);
//		SQL sql = SQL.begin().sql("select cs.contract_id from cm_case_sum cs where cs.display_flag='Y'").end();
//		List<Map<String,Object>> find = JdbcTemplateEx.getInstance().find(sql);
//		Map<String, Object> map=null;
//		String cid=null;
//		for(int i=0;i<find.size();i++){
//			map = find.get(i);
//			cid = map.get("contract_id").toString();
//			SQL a = SQL.begin()
//					.sql("select   ct.contract_id,ct.external_contract_nbr ,ct.proposal_nbr,bp.business_partner_nme,bp.business_partner_nbr, bc.role_dsc, case  when  sm.display_flag ='Y' then  sm.case_id   else '' end as case_id from CONTRACT ct  left join cm_case_sum sm on sm.contract_id = ct.contract_id left join CONTRACT_BP cb on ct.contract_id = cb.contract_id  left join bp_main bp on bp.business_partner_id =cb.business_partner_id LEFT JOIN BP_ROLE_CODE bc ON cb.ROLE_CDE = bc.ROLE_CDE ")
//					.sql(" where cb.ROLE_CDE in ('00003', '00004', '00005') and ct.external_contract_nbr is not null  and  ct.contract_id != ?", cid)
//					.sql("  and cb.BUSINESS_PARTNER_ID in (select cb.BUSINESS_PARTNER_ID  from CONTRACT ct  left join CONTRACT_BP cb on ct.contract_id = cb.contract_id where cb.ROLE_CDE in ('00003', '00004', '00005') ")
//					.sql(" and ct.contract_id = ? " ,cid).sql(" )").end();
//			JdbcTemplateEx.getInstance().find(a);
//			if(JdbcTemplateEx.getInstance().find(a).size()>0){
//				System.out.println("===="+cid);
//			}
//		}
//		System.out.println("-----");

		return success();
	}
	public Object actDoQuery() {
		this.validateAuth("0000000820","合同查询");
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

		SQL extOrderby = SQL.begin().sql(", rownum asc").end();
		sql = sql.extend(extOrderby);

		// System.out.println("---------------sql:" + sql);

		makePager_SQL(sql);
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
