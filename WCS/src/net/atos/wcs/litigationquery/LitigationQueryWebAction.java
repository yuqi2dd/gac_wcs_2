package net.atos.wcs.litigationquery;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.task.TaskCategory;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.ext.hibernate.SqlPageViewer;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.functions.query.QueryDefinition;
import workbench.functions.query.service.QueryService;
import workbench.functions.query.web.QueryWebAction;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.CSVWriter;
import workbench.utils.ResourceBundleUtil;
import workbench.utils.StringUtils;

public class LitigationQueryWebAction extends QueryWebAction{
//	protected void prepareQuery(Map<String, String> operatorMap, Map<String, String> valueMap, QueryDefinition queryDefinition) {
//		List<String> entities = queryDefinition.getFromEntities();
//		String entity="CaseSumNew left join LitigaCourt  on objcasesumnew.caseId=objlitigacourt.caseId ";
//		entities.add(entity);
//		queryDefinition.setFromEntities(entities);
//	}
	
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
	String litigaquerySql=",CM_CASE_SUM casesumnew3_ left join  PM_LITIGA_COURT litigacour4_ on casesumnew3_.CASE_ID=litigacour4_.CASE_ID ";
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
				if("CaseSumNew.overdueDD".equals(value) || "CaseSumNew.totalOdAmt".equals(value) || "CaseSumNew.cityNme".equals(value)){
					orderField=value;
				}else{
					orderField="CaseSumNew.overdueDD";
				}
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
		prepareQuery(operatorMap, valueMap, queryDefinition);
		
		//获取SQL语句的where 条件
		 String sqlwhere=queryService.buildWhereSQL(queryDefinition, operatorMap,valueMap,orderField,orderSort);
		 //获取SQL语句的select 条件
		 String sqlselect ="SELECT distinct casesumnew3_.CASE_ID,casesumnew3_.BUSINESS_PARTNER_NME," +
		 		"casesumnew3_.OVERDUE_DD,casesumnew3_.TOTAL_OD_AMT, cityregion0_.REGION_NAME," +
		 		"casesumnew3_.CITY_NME, casesumnew3_.CONTRACT_NO," +
		 		"casesumnew3_.WRITE_OFF_FLAG, casesumnew3_.REPOSS_STATUS," +
		 		"litigacour4_.COURT_TYPE,litigacour4_.COURT_NAME,litigadeta2_.LAW_STEP ";
		//获取SQL语句的from 条件
//		 if(sqlwhere.indexOf())
		 String sqlfromadd=queryService.buildFromSQL(queryDefinition, operatorMap,valueMap,orderField,orderSort);
		 String sqlfrom="from PM_LITIGA_DETAIL litigadeta2_ left join " +
		 		"PM_LITIGA_COURT litigacour4_ on litigacour4_.CASE_ID=litigadeta2_.CASE_ID left join "+
		 		" CM_CASE_SUM casesumnew3_ on casesumnew3_.CASE_ID=litigadeta2_.CASE_ID left join "+
		 		"  CT_REGION cityregion0_ on cityregion0_.REGION_CODE=casesumnew3_.REGION_CDE  " +
		 		"left join PM_LITIGA_CASE lc on litigadeta2_.CASE_ID=lc.CASE_ID  " +
		 		"left join TH_RU_TASK on litigacour4_.CASE_ID=TH_RU_TASK.CASE_ID  " +
		 		"left join BD_AGENT_INFOMATION on TH_RU_TASK.position_Id=BD_AGENT_INFOMATION.position_Id " +
		 		"left join BP_MAIN on BP_MAIN.BUSINESS_PARTNER_ID= casesumnew3_.BUSINESS_PARTNER_ID " +
		 		"left join CONTRACT contract5_ on contract5_.CONTRACT_ID=casesumnew3_.CONTRACT_ID "+ sqlfromadd;
		 
		 //排序
		 if(orderField.equals("CaseSumNew.overdueDD"))
			 orderField="casesumnew3_.OVERDUE_DD";
		 else if(orderField.equals("CaseSumNew.totalOdAmt"))
			 orderField="casesumnew3_.total_od_amt";
		 else if(orderField.equals("CaseSumNew.cityNme"))
			 orderField="casesumnew3_.city_nme";
		 String sqlOrder=" order by "+orderField+orderSort;
		 SQL sql = SQL.begin().sql(sqlselect).sql(sqlfrom).sql(sqlwhere)
				 .sql(" and (litigacour4_.enter_time=(select max(plc.enter_time) from PM_LITIGA_COURT plc WHERE plc.case_id=casesumnew3_.case_id) or litigacour4_.enter_time is null) ")
				 .sql(sqlOrder).end();
		 this.makePager_SQLData(sql);
		 //makePagerByMySQL(sql);
		// this.makePagerBySQL(sql);
		 
		 List<String> resultFields=queryDefinition.getResultFields();
		 	getHttpSession().setAttribute("searchSQL",sql);
			getHttpSession().setAttribute("resultFields",queryDefinition.getResultFields());
			getHttpSession().setAttribute("queryType", queryType);
			
		 return success();
	}
	public QueryService getQueryService() {
		return queryService;
	}
	public void setQueryService(QueryService queryService) {
		this.queryService = queryService;
	}
	/**
	 * 复写翻页获取页数查询，如果在select中的字段中有?,则会截取
	 */
	protected void makePagerByMySQL(SQL cond)
	{
		SQL getCountSql = SQL.begin().sql("select count(1) from (").sql(cond)
				.sql(")").end();
		IPageViewer viewer = new SqlPageViewer(this.getEntityDao()
				.getSessionFactory(), getCountSql, cond);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
	}

	/**
	 * 复写翻页获取页数查询，如果在select中的字段中有?,则会截取
	 */
	protected void makePager_SQLData(SQL cond)
	{
		SQL getCountSql = SQL.begin().sql("select count(1) from (").sql(cond)
				.sql(")").end();
		IPageViewer viewer = new SqlPageViewer(this.getEntityDao()
				.getSessionFactory(), getCountSql, cond);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
	}
	
}


