package net.atos.wcs.agent.cs.web;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import net.atos.wcs.agent.cs.helper.CSAgentCaseHelper;
import net.atos.wcs.collectioncode.handler.CollectionHandler;
import net.atos.wcs.entity.agent.AgentInfomation;
import net.atos.wcs.entity.operate.CaseOperate;
import net.atos.wcs.entity.tabPage.TabPage;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.operateTab.OperateLinkHandler;
import net.atos.wcs.operateTab.TabPageLinkHandler;
import net.atos.wcs.task.helper.CaseOperateHandler;
import net.atos.wcs.task.helper.TaskQueryHandler;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.i18n.WebContextLocaleUtils;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class AgentCaseManagerWebAction extends DaoWebAction{

	public Object actSmeQuery(){
		String bpName=request("bpName").stringValue();
		String contractNo=request("contractNo").stringValue();
		String createTime=request("createTime").stringValue();
		String province=request("province").stringValue();
		String city=request("city").stringValue();
		String actionCode=request("actionCode").stringValue();
		String repossStatus=request("repossStatus").stringValue();
		String writeoffStatus=request("writeoffStatus").stringValue();
		String taskCategoryId=request("taskCategoryId").stringValue();
		String agentId=request("agentId").stringValue();
		String absFlag=request("absFlag").stringValue();
		String overdueDD1=request("overdueDD1").stringValue();
		String overdueDD2=request("overdueDD2").stringValue();
		String outstandingAmt1=request("outstandingAmt1").stringValue();
		String outstandingAmt2=request("outstandingAmt2").stringValue();
		String firstOrder = request("firstOrderField").stringValue();
		String firstSort = request("firstSort").stringValue();
		String secondOrder = request("secondOrderField").stringValue();
		String secondSort = request("secondSort").stringValue();
		
		if(overdueDD1==null||overdueDD1.equals(""))
			overdueDD1="0";
		if(overdueDD2==null||overdueDD2.equals(""))
			overdueDD2="999999";
		if(outstandingAmt1==null||outstandingAmt1.equals(""))
			outstandingAmt1="0";
		if(outstandingAmt2==null||outstandingAmt2.equals(""))
			outstandingAmt2="9999999";
		
		this.setTransientVar("bpName", bpName);
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("createTime", createTime);
		this.setTransientVar("province", province);
		this.setTransientVar("city", city);
		this.setTransientVar("actionCode", actionCode);
		this.setTransientVar("repossStatus", repossStatus);
		this.setTransientVar("writeoffStatus", writeoffStatus);
		this.setTransientVar("taskCategoryId", taskCategoryId);
		this.setTransientVar("agentId", agentId);
		this.setTransientVar("absFlag", absFlag);
		this.setTransientVar("overdueDD1", overdueDD1);
		this.setTransientVar("overdueDD2", overdueDD2);
		this.setTransientVar("outstandingAmt1", outstandingAmt1);
		this.setTransientVar("outstandingAmt2", outstandingAmt2);
		this.setTransientVar("firstOrder", firstOrder);
		this.setTransientVar("firstSort", firstSort);
		this.setTransientVar("secondOrder", secondOrder);
		this.setTransientVar("secondSort", secondSort);
		
		Map<String,String> queryFields=new HashMap<String,String>();
		queryFields.put("bp.BUSINESS_PARTNER_NME",bpName);
		queryFields.put("contract.EXTERNAL_CONTRACT_NBR",contractNo);
		queryFields.put("to_char(task.create_time,'yyyy-MM-dd')",createTime);
		queryFields.put("cc.STATE_NME",province);
		queryFields.put("cc.CITY_NME",city);
		queryFields.put("cc.LAST_COLLECTION_CODE",actionCode);
		queryFields.put("cc.REPOSS_STATUS",repossStatus);
		queryFields.put("cc.WRITE_OFF_FLAG",writeoffStatus);
		queryFields.put("task.task_category_id",taskCategoryId);
		queryFields.put("agent.agent_id",agentId);
		queryFields.put("cc.abs_Flag",absFlag);
		
		String conditionClause = CSAgentCaseHelper.getConditionClause(queryFields,overdueDD1,overdueDD2,outstandingAmt1,outstandingAmt2);
		String orderClause = CSAgentCaseHelper.getOrderClause(firstOrder, firstSort, secondOrder, secondSort);
		SQL sqlData = CSAgentCaseHelper.getCaseListSQL(this.getPositionId(),this.getUserId(),conditionClause,orderClause,true);
		
		List agentList = EnumLoader.getInstance().loadByName("List", "agentList").getData();
		this.setTransientVar("agentList", agentList);
		
		SQL sqlCat=SQL.begin()
				.sql("SELECT ttc.task_category_id id ,ttc.task_category_name_cn name FROM th_task_category ttc WHERE ttc.task_category_id <>'PRE_OUTSOC' and ttc.case_type_id ='OUTSR_COLL'")
				.end();
		List catList=JdbcTemplateEx.getInstance().find(sqlCat);
		this.setTransientVar("catList", catList);
		
		//判断是否为 外包专员、车辆专员或者诉讼专员岗位
		boolean iscsuser=TaskQueryHandler.ISCSuser(this.getPositionId());
		this.setTransientVar("iscsuser", iscsuser);
		
		this.makePagerNew_SQL(sqlData);
		return finish();
	}
	public Object actQuery(){
		String bpName=request("bpName").stringValue();
		String contractNo=request("contractNo").stringValue();
		String createTime=request("createTime").stringValue();
		String province=request("province").stringValue();
		String city=request("city").stringValue();
		String actionCode=request("actionCode").stringValue();
		String repossStatus=request("repossStatus").stringValue();
		String writeoffStatus=request("writeoffStatus").stringValue();
		String taskCategoryId=request("taskCategoryId").stringValue();
		String agentId=request("agentId").stringValue();
		String absFlag=request("absFlag").stringValue();
		String overdueDD1=request("overdueDD1").stringValue();
		String overdueDD2=request("overdueDD2").stringValue();
		String outstandingAmt1=request("outstandingAmt1").stringValue();
		String outstandingAmt2=request("outstandingAmt2").stringValue();
		String firstOrder = request("firstOrderField").stringValue();
		String firstSort = request("firstSort").stringValue();
		String secondOrder = request("secondOrderField").stringValue();
		String secondSort = request("secondSort").stringValue();
		
		if(overdueDD1==null||overdueDD1.equals(""))
			overdueDD1="0";
		if(overdueDD2==null||overdueDD2.equals(""))
			overdueDD2="999999";
		if(outstandingAmt1==null||outstandingAmt1.equals(""))
			outstandingAmt1="0";
		if(outstandingAmt2==null||outstandingAmt2.equals(""))
			outstandingAmt2="9999999";
		
		this.setTransientVar("bpName", bpName);
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("createTime", createTime);
		this.setTransientVar("province", province);
		this.setTransientVar("city", city);
		this.setTransientVar("actionCode", actionCode);
		this.setTransientVar("repossStatus", repossStatus);
		this.setTransientVar("writeoffStatus", writeoffStatus);
		this.setTransientVar("taskCategoryId", taskCategoryId);
		this.setTransientVar("agentId", agentId);
		this.setTransientVar("absFlag", absFlag);
		this.setTransientVar("overdueDD1", overdueDD1);
		this.setTransientVar("overdueDD2", overdueDD2);
		this.setTransientVar("outstandingAmt1", outstandingAmt1);
		this.setTransientVar("outstandingAmt2", outstandingAmt2);
		this.setTransientVar("firstOrder", firstOrder);
		this.setTransientVar("firstSort", firstSort);
		this.setTransientVar("secondOrder", secondOrder);
		this.setTransientVar("secondSort", secondSort);
		
		Map<String,String> queryFields=new HashMap<String,String>();
		queryFields.put("bp.BUSINESS_PARTNER_NME",bpName);
		queryFields.put("contract.EXTERNAL_CONTRACT_NBR",contractNo);
		queryFields.put("to_char(task.create_time,'yyyy-MM-dd')",createTime);
		queryFields.put("cc.STATE_NME",province);
		queryFields.put("cc.CITY_NME",city);
		queryFields.put("cc.LAST_COLLECTION_CODE",actionCode);
		queryFields.put("cc.REPOSS_STATUS",repossStatus);
		queryFields.put("cc.WRITE_OFF_FLAG",writeoffStatus);
		queryFields.put("task.task_category_id",taskCategoryId);
		queryFields.put("agent.agent_id",agentId);
		queryFields.put("cc.abs_Flag",absFlag);
		
		String conditionClause = CSAgentCaseHelper.getConditionClause(queryFields,overdueDD1,overdueDD2,outstandingAmt1,outstandingAmt2);
		String orderClause = CSAgentCaseHelper.getOrderClause(firstOrder, firstSort, secondOrder, secondSort);
		SQL sqlData = CSAgentCaseHelper.getCaseListSQL(this.getPositionId(),this.getUserId(),conditionClause,orderClause,false);
		
		List agentList = EnumLoader.getInstance().loadByName("List", "agentList").getData();
		this.setTransientVar("agentList", agentList);
		
		SQL sqlCat=SQL.begin()
				.sql("SELECT ttc.task_category_id id ,ttc.task_category_name_cn name FROM th_task_category ttc WHERE ttc.task_category_id <>'PRE_OUTSOC' and ttc.case_type_id ='OUTSR_COLL'")
				.end();
		List catList=JdbcTemplateEx.getInstance().find(sqlCat);
		this.setTransientVar("catList", catList);
		
		//判断是否为 外包专员、车辆专员或者诉讼专员岗位
		boolean iscsuser=TaskQueryHandler.ISCSuser(this.getPositionId());
		this.setTransientVar("iscsuser", iscsuser);
		
		this.makePagerNew_SQL(sqlData);
		return finish();
	}
	

	
	public Object actQueryCase(){
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		String contractId = request("contractId").stringValue();

		RuTask task = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
		if(task.getClosedTime() != null){
			throw Exceptions.code("TASK_CLOSED_ERROR").param(caseId).param(taskId);
		}
		this.setTransientVar("task",task);
		
		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, task.getTaskCategoryId());
		this.setTransientVar("taskCategory", taskCategory);
		Object result = this.getHttpSession().getAttribute("categoryCount");
		this.setTransientVar("categoryCount",result);
		
		//action code
		String enumName = WebContextLocaleUtils.postFixLocale("collectionCode");
		List collectionCodes = EnumLoader.getInstance().loadByName("List",enumName).getData();
		this.setTransientVar("collectionCodes",  CollectionHandler.getInstance().filterCollectionCodes(collectionCodes,taskCategory.getCaseTypeId()));
		
		List linkMan = EnumLoader.getInstance().loadByName("List", "DefaultContactPerson").getData();
		List linkMethod = EnumLoader.getInstance().loadByName("List", "DefaultContactType").getData();
		setTransientVar("linkMan",linkMan);
		setTransientVar("linkMethod",linkMethod);
		SQL sql = SQL.begin().sql("select sme_flag from cm_case_sum where case_id=?", caseId).end();
		Map<?, ?> map = JdbcTemplateEx.getInstance().findFirst(sql);
		String sme_flag = (String) map.get("sme_flag");
		//tab页
		if (sme_flag.equals("Y")) {
		//tab页
			List<TabPage> tabPageList = TabPageLinkHandler.getTabPageList(taskCategory.getCaseTypeId(),taskCategory.getTaskCategoryId(),this.getPositionId(),"1");
			this.setTransientVar("tabPageList", tabPageList);
		
			//功能按钮
			List<CaseOperate> operateList =OperateLinkHandler.getOperateList(taskCategory.getCaseTypeId(),taskCategory.getTaskCategoryId(),this.getPositionId(),"1");
			this.setTransientVar("operateList", operateList);
		
		}else{
			List<TabPage> tabPageList = TabPageLinkHandler.getTabPageList(taskCategory.getCaseTypeId(),taskCategory.getTaskCategoryId(),this.getPositionId(),"0");
			this.setTransientVar("tabPageList", tabPageList);
		
			//功能按钮
			List<CaseOperate> operateList =OperateLinkHandler.getOperateList(taskCategory.getCaseTypeId(),taskCategory.getTaskCategoryId(),this.getPositionId(),"0");
			this.setTransientVar("operateList", operateList);
		}
		/*List<CaseOperate> operateList = new LinkedList<CaseOperate>();
		// 外包专员需要上传附件等功能
		CaseOperate opeAttach = CaseOperateHandler.getOperate("ATTACH");
		operateList.add(opeAttach);
		
		CaseOperate opeCustInfo = CaseOperateHandler.getOperate("CUST_INFO");
		operateList.add(opeCustInfo);
		
		CaseOperate opeFlag = CaseOperateHandler.getOperate("FLAG");
		operateList.add(opeFlag);
		
		CaseOperate opeRepos = CaseOperateHandler.getOperate("REPOSS");
		operateList.add(opeRepos);
		
		CaseOperate opeSms = CaseOperateHandler.getOperate("SMS");
		operateList.add(opeSms);
		
		CaseOperate opeStraw = CaseOperateHandler.getOperate("STRAW");
		operateList.add(opeStraw);
		CaseOperate opeMemo = CaseOperateHandler.getOperate("MEMO");
		operateList.add(opeMemo);
		//备注编辑框放在催收历史tab页中， 去掉原有的备注按钮
//		CaseOperate opeMemo = CaseOperateHandler.getOperate("MEMO");
//		operateList.add(opeMemo);
		
		CaseOperate opeExpLitiga = CaseOperateHandler.getOperate("EXPLITIGA");
		operateList.add(opeExpLitiga);
		
		CaseOperate opeAssist = CaseOperateHandler.getOperate("ASSIST");
		operateList.add(opeAssist);
		// 诉讼关闭按钮
		CaseOperate closeCaseLitiga = CaseOperateHandler.getOperate("CLSLITIGA");
		operateList.add(closeCaseLitiga);
		this.setTransientVar("operateList", operateList);*/
		
		this.setTransientVar("taskId",taskId);
		this.setTransientVar("caseId",caseId);
		
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("contractId", contractId);
		this.setTransientVar("bdate", DateUtils.getBusinessDate("0001"));
		
		return finish();
	}
	
	public Object actValidateAgentId(){
		String agentId = request("agentId").stringValue();
		
		String sql="from AgentInfomation where agentId=?";
		List<AgentInfomation> agentInfomations=HibernateTemplateEx.getInstance().find(sql, agentId);
		
		if(agentInfomations!=null&&agentInfomations.size()>0){
			String json = "[{result:'failure'}]";
			this.setTransientVar("ajaxString", json);
		}else{
			String json = "[{result:'success'}]";
			this.setTransientVar("ajaxString", json);
		}
		
		
		return finish();
	}
	
	private void setCommonVar(){
		List agentList = EnumLoader.getInstance().loadByName("List", "agentList").getData();
		this.setTransientVar("agentList", agentList);
		
		SQL sqlCat=SQL.begin()
				.sql("SELECT ttc.task_category_id id ,ttc.task_category_name_cn name FROM th_task_category ttc WHERE ttc.task_category_id <>'PRE_OUTSOC' and ttc.case_type_id ='OUTSR_COLL'")
				.end();
		List catList=JdbcTemplateEx.getInstance().find(sqlCat);
		this.setTransientVar("catList", catList);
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
}
