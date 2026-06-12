package net.atos.wcs.mandatoryColl.web;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.functions.query.QueryDefinition;
import workbench.functions.query.service.QueryService;
import workbench.functions.query.web.QueryWebAction;

public class ContractQueryMCWebAction extends QueryWebAction {
	private QueryService queryService;

	
	public Object actToContractQuery(){
		
		return success();
	}
	
	public Object actView() {
		String queryType = request("queryType").stripedStringValue();
		QueryDefinition queryDefinition = queryService
				.findQueryDefinition(queryType);
		setTransientVar("queryDefinition", queryDefinition);
		queryDefinition.getQueryFields();
		setTransientVar("queryType", queryType);
		setTransientVar("asceDesList",
				EnumLoader.getInstance().loadByName("List", "asceDesce")
						.getData());
		return success();
	}
	//合同查询中的查询当事人字段
	protected void prepareQueryName(String operation,String valueMap, QueryDefinition queryDefinition) {
		String condition = queryDefinition.getConditionExpression();
		StringBuffer conditionBuffer = new StringBuffer();
		if (valueMap != null && valueMap.length() > 0) {
			List<String> contractIdList=HibernateTemplateEx.getInstance().find("select gcb.id.contractId from GacContractBp gcb,GacBpMain gb where" +
					" gcb.id.businessPartnerId=gb.businessPartnerId and gb.businessPartnerNme "+operation+"?", valueMap);
			
			if(contractIdList.size()>0){
				String contractIdListString="(";
				for(int i=0;i<contractIdList.size();i++){ 
					
					String a=contractIdList.get(i);
					
					if(i==(contractIdList.size()-1)){
						contractIdListString=contractIdListString+a+")";
					}
					else {
					contractIdListString=contractIdListString+a+",";
					}
				
				}
				conditionBuffer.append(" and GacContract.contract_Id in"+contractIdListString );
			}
			else{
				conditionBuffer.append(" and GacContract.contract_Id in (-0000000000000000)" );
			}
			
		}
		queryDefinition.setConditionExpression(condition+ conditionBuffer.toString());
	}
	//合同查询中的查询电话字段
	protected void prepareQueryPhone(String operation,String valueMap, QueryDefinition queryDefinition) {
		String condition = queryDefinition.getConditionExpression();
		StringBuffer conditionBuffer2 = new StringBuffer();
		if (valueMap != null && valueMap.length() > 0) {
			List<String> contractIdList=HibernateTemplateEx.getInstance().find("select gcb.id.contractId from GacContractBp gcb,GacBpPhone gbp where" +
					" gcb.id.businessPartnerId=gbp.id.bpMain.businessPartnerId and gbp.phoneNbr "+operation+"?", valueMap);
			
			if(contractIdList.size()>0){
				String contractIdListString="(";
				for(int i=0;i<contractIdList.size();i++){ 
					
					String a=contractIdList.get(i);
					
					if(i==(contractIdList.size()-1)){
						contractIdListString=contractIdListString+a+")";
					}
					else {
					contractIdListString=contractIdListString+a+",";
					}
				
				}
				conditionBuffer2.append(" and GacContract.contract_Id in"+contractIdListString );
			}
			else{
				conditionBuffer2.append(" and GacContract.contract_Id in (-0000000000000000)" );
			}
		}
		queryDefinition.setConditionExpression(condition
				+ conditionBuffer2.toString());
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
//		String businessPartnerNme=valueMap.get("GacBpMain.businessPartnerNme");
//		String BPNoperation=operatorMap.get("GacBpMain.businessPartnerNme");
//		String phoneNbr=valueMap.get("GacBpPhone.phoneNbr");
//		String PNoperation=operatorMap.get("GacBpPhone.phoneNbr");
		
//		Iterator<Map.Entry<String, String>> valueMapEntry = valueMap.entrySet().iterator();
//		Iterator<Map.Entry<String, String>> operatorMapEntry = operatorMap.entrySet().iterator();
//		while (valueMapEntry.hasNext()) {
//			Map.Entry<String, String> entry = valueMapEntry.next();
//			String key = entry.getKey();
//			if (key.equals("GacBpMain.businessPartnerNme")||key.equals("GacBpPhone.phoneNbr")) {
//				valueMapEntry.remove();
//			}
//		}
//		while (operatorMapEntry.hasNext()) {
//			Map.Entry<String, String> entry = operatorMapEntry.next();
//			String key = entry.getKey();
//			if (key.equals("GacBpMain.businessPartnerNme")||key.equals("GacBpPhone.phoneNbr")) {
//				operatorMapEntry.remove();
//			}
//		}
		
		QueryDefinition queryDefinition = queryService.findQueryDefinition(queryType);
		
		SQL sql = queryService.buildCustomizedSQL(queryDefinition, operatorMap, valueMap,orderField, orderSort);
		getHttpSession().setAttribute("searchSQL", sql);
		getHttpSession().setAttribute("resultFields",
				queryDefinition.getResultFields());
		// setTransientVar("queryType", queryType);
		getHttpSession().setAttribute("queryType", queryType);
		List meta1 = EnumLoader.getInstance().loadByName("mandatoryStage").getData();
		setTransientVar("mandatoryStage", meta1);

		makePagerNew_SQL(sql);
		syncItemPos();
		return success();
	}
	
	private void setCommonVar(){
		List meta1 = EnumLoader.getInstance().loadByName("mandatoryStage").getData();
		setTransientVar("mandatoryStage", meta1);
	}
	
	public Object actPageMoveFirst() {
		setCommonVar();
		return super.actPageMoveFirst();
	}

	public Object actPageMoveLast() {
		setCommonVar();
		return super.actPageMoveLast();
	}

	public Object actPageMoveNext() {
		setCommonVar();
		return super.actPageMoveNext();
	}

	public Object actPageMovePrev() {		
		setCommonVar();
		return super.actPageMovePrev();
	}
	public Object actPageMoveTo() {		
		setCommonVar();
		return super.actPageMoveTo();
	}
	
	public QueryService getQueryService() {
		return queryService;
	}

	public void setQueryService(QueryService queryService) {
		this.queryService = queryService;
	}
}
