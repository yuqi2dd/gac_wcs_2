package net.atos.wcs.taskquery.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.task.helper.TaskQueryHandler;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.functions.query.QueryDefinition;
import workbench.functions.query.service.QueryService;
import workbench.functions.query.web.QueryWebAction;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.CSVWriter;
import workbench.utils.ResourceBundleUtil;
import workbench.utils.StringUtils;

public class TaskQueryWebAction extends QueryWebAction {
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

	protected void prepareQuery(Map<String, String> operatorMap, Map<String, String> valueMap, QueryDefinition queryDefinition) {
		String condition = queryDefinition.getConditionExpression();
		StringBuffer conditionBuffer = new StringBuffer();

		if("TeleTask".equals(queryDefinition.getQueryName()) && this.isOutsPosition()){
			QueryDefinition outPositionDefinition = queryService.findQueryDefinition("TeleTaskForOutPosition");
			queryDefinition.setResultFields(outPositionDefinition.getResultFields());
			queryDefinition.setFromSQL(outPositionDefinition.getFromSQL());
			queryDefinition.setResultSQL(outPositionDefinition.getResultSQL());
		}

		/*
		 * String taskCategoryId = valueMap.get("RuTask.taskCategoryId");
		 * TaskCategory taskCategory =
		 * (TaskCategory)HibernateTemplateEx.getInstance
		 * ().get(TaskCategory.class, taskCategoryId);
		 * if(taskCategory.getAssignMethod().equals("USER")){
		 * conditionBuffer.append
		 * (" and RuTask.positionId='"+this.getPositionId()
		 * +"' and RuTask.userId='"+this.getUserId()+"'"); }else{
		 * conditionBuffer
		 * .append(" and RuTask.positionId='"+this.getPositionId()+"'"); }
		 */
		conditionBuffer.append(" and (( RuTask.positionId='" + this.getPositionId() + "' and RuTask.userId='" + this.getUserId() + "')");

		boolean iscsuser = TaskQueryHandler.ISCSuser(this.getPositionId());
		if (iscsuser) {
			if("TeleTask".equals(queryDefinition.getQueryName())){//催收任务查询,采用SQL的查询方式
				conditionBuffer.append(" or (  objRuTask.user_Id is null  and (objRuTask.follow_up_ps='").append(this.getUserId());
				
				conditionBuffer.append("' or ( objRuTask.follow_up_ps is null and objcasesumnew.region_Cde = objccarea.area_Code and objccarea.user_Id='").append(this.getUserId())
				.append("' and objccarea.position_Id='").append(this.getPositionId()).append("'");
				conditionBuffer.append(" and objcasesumnew.overdue_DD > = objccarea.od_days_start and objcasesumnew.overdue_DD < = objccarea.od_days_end ");
				conditionBuffer.append(" and (objccarea.OUTSOURCE_LITIGA_FLAG ='A' OR objccarea.OUTSOURCE_LITIGA_FLAG = objcasesumnew.OUTSOURCE_LITIGA_FLAG) ");
				conditionBuffer.append(")))");
		
				conditionBuffer.append(" and (ttcag.case_Type_Id = 'LITIG_COLL' or ttcag.case_Type_Id = 'OUTSR_COLL' or ttcag.case_Type_Id = 'REPOSS_COL')) ");

				//修改from Sql
				StringBuffer fromSqlSB = new StringBuffer(queryDefinition.getFromSQL());
				fromSqlSB.append(" join th_task_category ttcag on ttcag.task_category_id = objRuTask.Task_Category_Id ");
				fromSqlSB.append(" join CT_CSUSER_AREA objccarea on ttcag.case_type_id = objccarea.task_category");
				queryDefinition.setFromSQL(fromSqlSB.toString());
				
			}else if("ExportQuery".equals(queryDefinition.getQueryName())){//案件信息导出查询
				conditionBuffer.append(" or (  RuTask.userId is null and (objrutask.followUpPs = '").append(this.getUserId());

				conditionBuffer.append("' or (objrutask.followUpPs is null and CaseSumNew.regionCde = CsUserArea.id.areaCode and CsUserArea.id.userId='").append(this.getUserId())
						.append("' and CsUserArea.id.positionId='").append(this.getPositionId()).append("'");
				conditionBuffer.append(" and CaseSumNew.overdueDD>=CsUserArea.id.odDaysStart and CaseSumNew.overdueDD<=CsUserArea.id.odDaysEnd ");
				conditionBuffer.append(" and ( CsUserArea.id.outsourceLitigaFlag ='A' OR CsUserArea.id.outsourceLitigaFlag = CaseSumNew.outsourceLitigaFlag) ");
				conditionBuffer.append(")))");

				conditionBuffer
						.append(" and TaskCaseType.caseTypeId=TaskCategory.caseTypeId and TaskCaseType.caseTypeId=CsUserArea.id.taskCategory and TaskCategory.taskCategoryId=RuTask.taskCategoryId ");
				conditionBuffer.append("  and ( TaskCaseType.caseTypeId='LITIG_COLL' or  TaskCaseType.caseTypeId='OUTSR_COLL' or  TaskCaseType.caseTypeId='REPOSS_COL'))");

				queryDefinition.getFromEntities().add("CsUserArea");
				queryDefinition.getFromEntities().add("TaskCaseType");
				queryDefinition.getFromEntities().add("TaskCategory");
				queryDefinition.getFromEntities().add("RuTask");
			} else {//HQL查询方式
				conditionBuffer.append(" or (  RuTask.userId is null and (objrutask.followUpPs='").append(this.getUserId());

				conditionBuffer.append("' or (objrutask.followUpPs is null and CaseSumNew.regionCde = CsUserArea.id.areaCode and CsUserArea.id.userId='").append(this.getUserId())
						.append("' and CsUserArea.id.positionId='").append(this.getPositionId()).append("'");
				conditionBuffer.append(" and CaseSumNew.overdueDD>=CsUserArea.id.odDaysStart and CaseSumNew.overdueDD<=CsUserArea.id.odDaysEnd ");
				conditionBuffer.append(" and ( CsUserArea.id.outsourceLitigaFlag ='A' OR CsUserArea.id.outsourceLitigaFlag = CaseSumNew.outsourceLitigaFlag) ");
				conditionBuffer.append(")))");

				conditionBuffer
						.append(" and TaskCaseType.caseTypeId=TaskCategory.caseTypeId and TaskCaseType.caseTypeId=CsUserArea.id.taskCategory and TaskCategory.taskCategoryId=RuTask.taskCategoryId ");
				conditionBuffer.append("  and ( TaskCaseType.caseTypeId='LITIG_COLL' or  TaskCaseType.caseTypeId='OUTSR_COLL' or TaskCaseType.caseTypeId='REPOSS_COL'))");

				queryDefinition.getFromEntities().add("CsUserArea");
				queryDefinition.getFromEntities().add("TaskCaseType");
				queryDefinition.getFromEntities().add("TaskCategory");
			}
		} else {
			conditionBuffer.append(" or ( RuTask.positionId='" + this.getPositionId() + "' and RuTask.userId is null))");
		}

		if("TeleTask".equals(queryDefinition.getQueryName())){//催收任务查询,采用SQL的查询方式
			String tmpStr = conditionBuffer.toString();
			tmpStr = tmpStr.replaceAll(".positionId", ".position_Id");
			tmpStr = tmpStr.replaceAll(".userId", ".user_Id");
			
			queryDefinition.setConditionExpression(condition + tmpStr);
		}else{
			queryDefinition.setConditionExpression(condition + conditionBuffer.toString());
		}
	}

	private boolean isOutsPosition(){
		boolean result = false;

		SQL sql = SQL.begin().sql("select count(*) from AgentInfomation where positionId = ?",this.getPositionId()).end();
		int count = HibernateTemplateEx.getInstance().findInt(sql, 0);
		if(count >0 ){
			result = true;
		}

		return result;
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

		// System.out.println(queryDefinition.getResultFields());

		getHttpSession().setAttribute("resultFields", queryDefinition.getResultFields());
		getHttpSession().setAttribute("queryType", queryType);

		SQL extOrderby = SQL.begin().sql("").end();
		sql = sql.extend(extOrderby);

		//System.out.println("---------------sql:" + sql);

		makePagerNew_SQL(sql);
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
			map.remove("TASK_ID");//移除任务ID
			out.writeln(StringUtils.MapToStringArr(map));
			// out.writeln(obj);
		}
		out.close();
	}
	
	public Object actDoHqlQuery() {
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
		int valueSize = 0;
		for (Iterator iterator = valueMap.values().iterator(); iterator.hasNext();) {
			String value = (String) iterator.next();
			if (value != null && value.length() >= 1) {
				valueSize++;
			}
		}
		prepareQuery(operatorMap, valueMap, queryDefinition);
		SQL sql = queryService.buildSQL(queryDefinition, operatorMap, valueMap, orderField, orderSort);
		getHttpSession().setAttribute("searchSQL", sql);
		getHttpSession().setAttribute("resultFields", queryDefinition.getResultFields());
		// setTransientVar("queryType", queryType);
		getHttpSession().setAttribute("queryType", queryType);

		/* SQL extOrderby=SQL.begin().sql(",rownum asc").end(); */
		SQL extOrderby = SQL.begin().sql(" rownum asc").end();
//		sql = sql.extend(extOrderby);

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
