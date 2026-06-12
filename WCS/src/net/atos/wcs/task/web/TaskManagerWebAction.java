package net.atos.wcs.task.web;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;

import net.atos.wcs.collectioncode.handler.CollectionHandler;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.memo.CaseMemo;
import net.atos.wcs.entity.operate.CaseOperate;
import net.atos.wcs.entity.parallelRecords.ParallelRecords;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.entity.tabPage.TabPage;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCaseType;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.entrustment.web.TaskEntrustmentWebAction;
import net.atos.wcs.litiga.helper.LitigaDetailHelper;
import net.atos.wcs.operateTab.OperateLinkHandler;
import net.atos.wcs.operateTab.TabPageLinkHandler;
import net.atos.wcs.proc.ProcConstraint;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.assign.AssignResult;
import net.atos.wcs.task.assign.TaskAssignDepressedMananger;
import net.atos.wcs.task.helper.StageTransferHelper;
import net.atos.wcs.task.helper.TaskHelper;
import net.atos.wcs.task.helper.TaskQueryHandler;
import net.atos.wcs.task.runtime.TaskEngineFactory;

import org.apache.commons.lang.StringUtils;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.i18n.WebContextLocaleUtils;
import workbench.core.model.ds.EnumLoader;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.user.services.PositionHandler;
import workbench.functions.user.web.TreeEntry;
import workbench.utils.DateUtils;

public class TaskManagerWebAction extends DaoWebAction{
	//静态变量MAP,用来存储每次查询后,任务列表任务id
	public static Map  taskListMap=new HashMap();
	public Object actQueryTaskList(){
		String userId = this.getUserId();
		List result = TaskQueryHandler.getTaskStat(this.getPositionId(), this.getUserId());
		List rownumTaskList=null;
		String taskCategoryId = this.request("taskCategoryId").stringValue();
		String type = this.request("type").stringValue();
		if(taskCategoryId == null || taskCategoryId.equals("")||type==null||type.equals("")){
			if(result !=null && result.size() > 0){
				Map m = (Map)result.get(0);
				taskCategoryId = (String)m.get("task_category_id");
				type = (String)m.get("type");
			}
		}
		
		String outsflag = "Y";  //是否展示外包标识
		//没有任务队列的时候， 诉讼专员和诉讼外包公司岗位的人员也不需要显示“外包标识”列
		if(taskCategoryId == null || taskCategoryId.equals("")){
			boolean isosuser =TaskQueryHandler.ISOSuser(this.getPositionId());
			if(isosuser)
			    outsflag = "N";
		}
		
		//判断是否为 外包专员、车辆专员或者诉讼专员岗位或者信息修复专员，外包信息修复专员
		boolean iscsuser=TaskQueryHandler.ISCSuser(this.getPositionId());
		this.setTransientVar("iscsuser", iscsuser);
		
		//判断是否是信息修复阶段，控制显示“信息修复标识”
		boolean isInfoRepair =TaskQueryHandler.IsInfoRepairCaseType(taskCategoryId);
		this.setTransientVar("isInfoRepair", isInfoRepair);
		String paralFlag = TaskQueryHandler.IsViewParallelFlag(this.getPositionId());
		this.setTransientVar("paralFlag", paralFlag);
		if(taskCategoryId != null && !taskCategoryId.equals("")){
			TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
			this.setTransientVar("taskCategory", taskCategory);
			
			//外包阶段的任务不需要显示“外包标识列”
			if(taskCategory.getCaseTypeId().equals("OUTSR_COLL")){
				outsflag = "N";
			}

			//order by
			String empty = "";
			String orderStr = empty;
			String firstOrder = request("firstOrderField").stringValue();
			String firstSort = request("firstSort").stringValue();
			
			String na = "NA";
			if(firstOrder != null && !firstOrder.equals(empty)){
				orderStr = firstOrder + " " + firstSort;
			}else{
				firstOrder = na; firstSort = na;
			}
			
			this.setTransientVar("firstOrder", firstOrder);
			this.setTransientVar("firstSort", firstSort);
			
			String secondOrder = request("secondOrderField").stringValue();
			String secondSort = request("secondSort").stringValue();
			
			if(secondOrder !=null && !secondOrder.equals(empty)){
				if(orderStr.equals(empty))
					orderStr = secondOrder + " " + secondSort;
				else
					orderStr += "," +secondOrder + " " + secondSort;
			}else{
				secondOrder = na; secondSort= na;
			}
			this.setTransientVar("secondOrder", secondOrder);
			this.setTransientVar("secondSort", secondSort);
			
			//获取筛选条件
			String conditionClause=getConditionClause();
			
			SQL sqlData = null;
			SQL rowNumTaskIdSQL = null;//查询出任务列表以及排列出的序号的SQL，用于之后的任务跳转
			boolean isCFVPosition = false;
			if(type.equals("USER")){
				if("CFV_FIELD".equals(taskCategoryId)){
					sqlData = TaskQueryHandler.getFiledUserTaskSQL(this.getPositionId(), this.getUserId(), taskCategoryId,conditionClause,orderStr,1);
					isCFVPosition = true;
					rowNumTaskIdSQL = TaskQueryHandler.getFiledUserTaskSQL(this.getPositionId(), this.getUserId(), taskCategoryId,conditionClause,orderStr,2);
				}else{
					sqlData = TaskQueryHandler.getUserTaskSQL(this.getPositionId(), this.getUserId(), taskCategoryId,conditionClause,orderStr,1);
					rowNumTaskIdSQL = TaskQueryHandler.getFiledUserTaskSQL(this.getPositionId(), this.getUserId(), taskCategoryId,conditionClause,orderStr,2);
				}
				
			}
			else{
				if(iscsuser){
					sqlData = TaskQueryHandler.getGroupTaskSQL(this.getPositionId(),this.getUserId(), taskCategoryId,conditionClause,orderStr,1);
					rowNumTaskIdSQL = TaskQueryHandler.getGroupTaskSQL(this.getPositionId(), this.getUserId(), taskCategoryId,conditionClause,orderStr,2);
				}
				if(!iscsuser){
					sqlData = TaskQueryHandler.getGroupTaskSQL(this.getPositionId(), taskCategoryId,conditionClause,orderStr,1);
					rowNumTaskIdSQL = TaskQueryHandler.getGroupTaskSQL(this.getPositionId(),  taskCategoryId,conditionClause,orderStr,2);
				}
			}
			if ("SME_CFV_FI".equals(taskCategoryId)) {
				isCFVPosition = true;
			}
			this.setTransientVar("isCFVPosition", isCFVPosition);
			this.makePagerNew_SQL(sqlData);
			
			//将查询来的任务列表按序号排列起来
			rownumTaskList=JdbcTemplateEx.getInstance().find(rowNumTaskIdSQL);
			if(taskListMap.containsKey(userId)){//如果缓存里有当前用户的记录，则删除该用户的任务列表存储记录
				taskListMap.remove(userId);
			}
			taskListMap.put(userId,rownumTaskList);
		}
		
		this.loadDsMeta();
		
		this.setTransientVar("taskCategoryId", taskCategoryId);
		this.setTransientVar("categoryCount", result);
		this.setTransientVar("type", type);
		getHttpSession().setAttribute("categoryCount", result);
		getHttpSession().setAttribute("lawStepMap", LitigaDetailHelper.getLawStepMap());
		getHttpSession().setAttribute("outsflag", outsflag);
		this.getQueryInfo();
		return finish();
	}
	
	private String getConditionClause(){
		StringBuilder conditionBuilder=new StringBuilder();
		//当事人
		String bpName=request("bpName").stringValue();
		if(bpName!=null&&!("".equals(bpName))){
			conditionBuilder.append(" and cc.BUSINESS_PARTNER_NME like '%").append(bpName.trim()).append("%' ");
			this.setTransientVar("bpName", bpName);
		}
		//合同号
		String contractNo=request("contractNo").stringValue();
		if(contractNo!=null&&!("".equals(contractNo))){
			conditionBuilder.append(" and cc.contract_no like '%").append(contractNo.trim()).append("%' ");
			this.setTransientVar("contractNo", contractNo);
		}
		//派单日期
		String createTime=request("createTime").stringValue();
		if(createTime!=null&&!("".equals(createTime))){
			conditionBuilder.append(" and to_char(task.create_time,'yyyy-MM-dd') = '").append(createTime.trim()).append("' ");
			this.setTransientVar("createTime", createTime);
		}
		//省份
		String province=request("province").stringValue();
		if(province!=null&&!("".equals(province))){
			conditionBuilder.append(" and cc.STATE_NME like '%").append(province.trim()).append("%' ");
			this.setTransientVar("province", province);
		}
		//城市
		String city=request("city").stringValue();
		if(city!=null&&!("".equals(city))){
			conditionBuilder.append(" and cc.CITY_NME like '%").append(city.trim()).append("%' ");
			this.setTransientVar("city", city);
		}
		//最近行动代码
		String actionCode=request("actionCode").stringValue();
		if(actionCode!=null&&!("".equals(actionCode))){
			conditionBuilder.append(" and cc.LAST_COLLECTION_CODE like '%").append(actionCode.trim()).append("%' ");
			this.setTransientVar("actionCode", actionCode);
		}
		//收车状态
		String repossStatus=request("repossStatus").stringValue();
		if(repossStatus!=null&&!("".equals(repossStatus))){
			conditionBuilder.append(" and cc.REPOSS_STATUS = '").append(repossStatus.trim()).append("' ");
			this.setTransientVar("repossStatus", repossStatus);
		}
		//核销状态
		String writeoffStatus=request("writeoffStatus").stringValue();
		if(writeoffStatus!=null&&!("".equals(writeoffStatus))){
			conditionBuilder.append(" and cc.WRITE_OFF_FLAG = '").append(writeoffStatus.trim()).append("' ");
			this.setTransientVar("writeoffStatus", writeoffStatus);
		}
		//逾期天数区间
		String overdueDD1=request("overdueDD1").stringValue();
		String overdueDD2=request("overdueDD2").stringValue();
		if(overdueDD1==null||overdueDD1.trim().equals(""))
			overdueDD1="0";
		if(overdueDD2==null||overdueDD2.trim().equals(""))
			overdueDD2="999999";
		conditionBuilder.append(" and cc.OVERDUE_DD between ").append(overdueDD1.trim()).append(" and ").append(overdueDD2.trim());
		this.setTransientVar("overdueDD1", overdueDD1);
		this.setTransientVar("overdueDD2", overdueDD2);
		//逾期金额区间
		String outstandingAmt1=request("outstandingAmt1").stringValue();
		String outstandingAmt2=request("outstandingAmt2").stringValue();
		if(outstandingAmt1==null||outstandingAmt1.equals(""))
			outstandingAmt1="0";
		if(outstandingAmt2==null||outstandingAmt2.equals(""))
			outstandingAmt2="9999999";
		conditionBuilder.append(" and cc.TOTAL_OD_AMT between ").append(outstandingAmt1.trim()).append(" and ").append(outstandingAmt2.trim());
		this.setTransientVar("outstandingAmt1", outstandingAmt1);
		this.setTransientVar("outstandingAmt2", outstandingAmt2);
		//催收评分区间
		String scoreCard1=request("scoreCard1").stringValue();
		String scoreCard2=request("scoreCard2").stringValue();
		if(scoreCard1==null||scoreCard1.equals(""))
			scoreCard1="0";
		if(scoreCard2==null||scoreCard2.equals(""))
			scoreCard2="1000";
		if(scoreCard1.equals("0")){
			conditionBuilder.append(" and (cc.score_card is null or cc.score_card between ").append(scoreCard1.trim()).append(" and ").append(scoreCard2.trim() + " )");
		}else{
			conditionBuilder.append(" and cc.score_card between ").append(scoreCard1.trim()).append(" and ").append(scoreCard2.trim());
		}
		this.setTransientVar("scoreCard1", scoreCard1);
		this.setTransientVar("scoreCard2", scoreCard2);
		//用户ID
		String userId=request("userId").stringValue();
		if(userId!=null&&!("".equals(userId))){
			conditionBuilder.append(" and task.user_Id = '%").append(userId.trim()).append("%' ");
			this.setTransientVar("userId", userId);
		}
		//ABS标识
		String absFlag=request("absFlag").stringValue();
		if(absFlag!=null&&!("".equals(absFlag))){
			conditionBuilder.append(" and cc.ABS_FLAG like '%").append(absFlag.trim()).append("%' ");
			this.setTransientVar("absFlag", absFlag);
		}
		
		//诉讼阶段
		String lawstep=request("lawstep").stringValue();
		if(lawstep!=null&&!("".equals(lawstep.trim()))){
			conditionBuilder.append(" and litiga.law_step = '").append(lawstep.trim()).append("' ");
			this.setTransientVar("lawstep", lawstep);
		}

		// M2风险等级
		String m2RiskLevel = request("m2RiskLevel").stringValue();
		if (StringUtils.isNotBlank(m2RiskLevel)) {
			if ("Y".equals(m2RiskLevel)) {
				conditionBuilder.append(" and (cc.M2_RISK_LEVEL IS NOT NULL OR TRIM(cc.M2_RISK_LEVEL) != '')");
			} else if ("N".equals(m2RiskLevel)) {
				conditionBuilder.append(" and (cc.M2_RISK_LEVEL IS NULL OR TRIM(cc.M2_RISK_LEVEL) = '')");
			}
			this.setTransientVar("m2RiskLevel", m2RiskLevel);
		}

		//联合贷标识
		String jlFlag=request("jlFlag").stringValue();
		if(jlFlag!=null&&!("".equals(jlFlag))){
			conditionBuilder.append(" and cc.JL_FLAG = '").append(jlFlag.trim()).append("' ");
			this.setTransientVar("jlFlag", jlFlag);
		}
		return conditionBuilder.toString();
	}
	
	public Object actPageMoveNext() {
		this.getInfo();
		return super.actPageMoveNext();
	}
	public Object actPageMovePrev(){
		this.getInfo();
		return super.actPageMovePrev();
	}
	public Object actPageMoveTo(){
		this.getInfo();
		return super.actPageMoveTo();
	}
	private void getInfo(){
		String taskCategoryId = this.request("taskCategoryId").stringValue();
		if("CFV_FIELD".equals(taskCategoryId) || "SME_CFV_FI".equals(taskCategoryId)){
			this.setTransientVar("isCFVPosition", "true");
		}
		
		if(taskCategoryId != null && !taskCategoryId.equals("")){
			TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
			this.setTransientVar("taskCategory", taskCategory);
		}
		
		String firstOrder = request("firstOrderField").stringValue();
		String firstSort = request("firstSort").stringValue();
		
		String na = "NA";
		String empty = "";
		if(firstOrder != null && !firstOrder.equals(empty)){
		}else{
			firstOrder = na; firstSort = na;
		}
		
		this.setTransientVar("firstOrder", firstOrder);
		this.setTransientVar("firstSort", firstSort);
		
		String secondOrder = request("secondOrderField").stringValue();
		String secondSort = request("secondSort").stringValue();
		
		if(secondOrder !=null && !secondOrder.equals(empty)){
		}else{
			secondOrder = na; secondSort= na;
		}
		this.setTransientVar("secondOrder", secondOrder);
		this.setTransientVar("secondSort", secondSort);
		
	}
	/** add by YuQi 2014/5/29 
	 * 催收任务查询结果后可进行任务处理，发起的任务处理
	 * @return
	 */
	public Object actTaskSearch(){
		String taskId = request("taskId").stringValue();
		RuTask rutask = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
		String caseId=rutask.getCaseId();
		String taskCategoryId=rutask.getTaskCategoryId();
		CaseSumNew casesumnew=(CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		Long contractId=casesumnew.getContractId();
		String contractNo=casesumnew.getContractNo();
		
		this.setTransientVar("task",rutask);
		
		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
		this.setTransientVar("taskCategory", taskCategory);
		Object result = this.getHttpSession().getAttribute("categoryCount");
		this.setTransientVar("categoryCount",result);

		//action code
		String enumName = WebContextLocaleUtils.postFixLocale("collectionCode");
		List collectionCodes = EnumLoader.getInstance().loadByName("List",enumName).getData();
		this.setTransientVar("collectionCodes", collectionCodes);
		
		List linkMan = EnumLoader.getInstance().loadByName("List", "DefaultContactPerson").getData();
		List linkMethod = EnumLoader.getInstance().loadByName("List", "DefaultContactType").getData();
		setTransientVar("linkMan",linkMan);
		setTransientVar("linkMethod",linkMethod);
		
		/*List<CaseOperate> operateList = CaseOperateHandler.getOperateListByCaseType(taskCategory.getCaseTypeId());
		this.setTransientVar("operateList", operateList);*/
		String sme_flag = casesumnew.getSmeFlag();
		List<CaseOperate> operateList = null;
		if (sme_flag.equals("N")) {
			//功能按钮
			operateList =OperateLinkHandler.getOperateList(taskCategory.getCaseTypeId(),taskCategory.getTaskCategoryId(),this.getPositionId(), "0");
		} else {
			//功能按钮
			operateList =OperateLinkHandler.getOperateList(taskCategory.getCaseTypeId(),taskCategory.getTaskCategoryId(),this.getPositionId(), "1");
		}
		//功能按钮
		this.setTransientVar("operateList", operateList);
		
		this.setTransientVar("taskId",taskId);
		this.setTransientVar("caseId",caseId);
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("contractId", contractId);
		this.getTask(caseId, taskId,contractNo,Long.toString(contractId),null);
		return finish();
	}
	public Object actQueryTask(){
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		int rownum = request("rownum").intValue();
		
		String portfolioType = request("portfolioType").stringValue();
		if(org.apache.commons.lang.StringUtils.isBlank(portfolioType)){
			portfolioType = "0";
		}
		
		this.getTask(caseId, taskId, request("contractNo").stringValue(), request("contractId").stringValue(),portfolioType);
		//队列属性,传递给下一个任务按钮功能作标识
		if(request("taskQueue") != null){
		String taskQueue = request("taskQueue").stringValue();
		this.setTransientVar("taskQueue", taskQueue);
		}
		
		setTransientVar("portfolioType", portfolioType);
		this.setTransientVar("rownum", rownum);
		
		return finish();
	}
	public Object actPreTransfer(){
		String taskCategoryId = request("taskCategoryId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		this.setTransientVar("taskId",taskId);
		this.setTransientVar("caseId",caseId);
		
		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
		
		SQL sql = SQL.begin().sql("select o from TaskCategory o where o.caseTypeId=?", taskCategory.getCaseTypeId()).end();
		List categoryList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		this.setTransientVar("categoryList", categoryList);
		
		return finish();
	}
	public Object actTransfer() throws Exception{
		String taskId = request("taskId").stringValue();
		
		final RuTask originalTask = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
		final String currUserId = this.getUserId();
		final String targetPositionId = request("selPosition").stringValue();
		final String targetUserId = request("selUser").stringValue();
		final String targetTaskCategoryId = request("taskCategory").stringValue();;
		final TaskCategory fromTaskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, originalTask.getTaskCategoryId());
		final TaskCategory  targetTaskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, targetTaskCategoryId);
		final Date dueTime = null;
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){

			public Object doInHibernate(Session session)
					throws HibernateException {
				String targetUser = targetUserId;
				if(targetTaskCategory.getAssignMethod().equals("GROUP"))
					targetUser = null;
				TaskEngineFactory.transferCase(originalTask, targetTaskCategory, 
						fromTaskCategory, currUserId, targetPositionId, targetUser, 
						originalTask.getLastUpdateTime(),dueTime);
				
				return null;
			}
			
		});
		this.setTransientVar("taskCategoryId", targetTaskCategoryId);
		this.setTransientVar("taskId", "");
		this.setTransientVar("result", "getNextTask");
		return finish();
	}
	/**
	 * 获取下一任务
	 * @return
	 */
	public Object actGetNextTask(){
		String taskCategoryId = request("taskCategoryId").stringValue();
		String taskId = request("taskId").stringValue();
		String taskQueue = request("taskQueue").stringValue();
		int rownum = request("rownum").intValue();//初始任务序号
		if(rownum<=0){
			rownum=1;
		}
		if(taskQueue == null)
			taskQueue = "";
		String nextTaskId="";
		RuTask rutask=null;
		//根据不同功能的任务队列获得下一个任务.
		List rownumTasklist=null;
		if(taskQueue.equals("entrustment")){
			rownumTasklist=(List) TaskEntrustmentWebAction.entrustmentListMap.get(this.getUserId());
			
		}else {
			rownumTasklist=(List) taskListMap.get(this.getUserId());
		}
		if(rownumTasklist==null||rownumTasklist.isEmpty()){
			this.setTransientVar("ajaxString", "NONE");
			return finish();
		}
		if(rownum>rownumTasklist.size()){
			rownum=1;
		}
		logger.info("rownum:"+rownum+",rowsize"+ rownumTasklist.size());
		for(int i=rownum;1==1;){
			if(i>=rownumTasklist.size()||i<=0)//如果当前任务为最后一个任务，则调回任务列表最前端
				i=1;
			else//否则处理下一个任务
				i++;
			if(rownum>rownumTasklist.size()){
				rownum=1;
			}
			if(rownumTasklist==null||rownumTasklist.isEmpty()||i==rownum){//如果处理的下一个任务正好是初始任务，则跳该任务队列处理
				this.setTransientVar("ajaxString", "NONE");
				break;
			}
			Map rownumTaskMap=(Map) rownumTasklist.get(i-1);
			if(rownumTaskMap!=null&&rownumTaskMap.containsKey("TASKID")){
				nextTaskId=(String) rownumTaskMap.get("TASKID");
			}else if(rownumTaskMap!=null){
				nextTaskId=(String) rownumTaskMap.get("TASK_ID");
			}
			if(!workbench.utils.StringUtils.isNullOrEmpty(nextTaskId)){
				rutask = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, nextTaskId);
				logger.info("nextTaskId:"+nextTaskId);
				if(rutask.getStatus().equals(TaskConstant.TASK_STATUS_NEW)||rutask.getStatus().equals(TaskConstant.TASK_STATUS_UNHANDLED)){
					rownum=i;
					String caseId = rutask.getCaseId();
					CaseSumNew casesum=(CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
					String contractNo =casesum.getContractNo();
					Long contractId =casesum.getContractId() ;
					logger.info("rownum2:"+rownum);
					this.setTransientVar("ajaxString", nextTaskId+","+caseId+","+contractNo+","+contractId+","+taskCategoryId+","+rownum);
					break;
				}
			}else{
				throw new Exceptions().code("nextTaskIdIsNull");
			}
		}
		return finish();
	}
	
	/*
	 *	获取处理任务 
	 */
	private void getTask(String caseId, String taskId, String contractNo, String contractId,String portfolioType){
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
		//String enumName = WebContextLocaleUtils.postFixLocale("collectionCode");
		String enumName = "collectionCode";
		List collectionCodes = EnumLoader.getInstance().loadByName("List",enumName).getData();
		this.setTransientVar("collectionCodes", CollectionHandler.getInstance().filterCollectionCodes(collectionCodes,taskCategory.getCaseTypeId()));
		
		List linkMan = EnumLoader.getInstance().loadByName("List", "DefaultContactPerson").getData();
		List linkMethod = EnumLoader.getInstance().loadByName("List", "DefaultContactType").getData();
		setTransientVar("linkMan",linkMan);
		setTransientVar("linkMethod",linkMethod);
		SQL sql = SQL.begin().sql("select sme_flag from cm_case_sum where case_id=?", caseId).end();
		Map<?, ?> map = JdbcTemplateEx.getInstance().findFirst(sql);
		String sme_flag = (String) map.get("sme_flag");
		//tab页
		List<TabPage> tabPageList = null;
		List<CaseOperate> operateList = null;
		if ("N".equals(sme_flag)) {
			tabPageList = TabPageLinkHandler.getTabPageList(taskCategory.getCaseTypeId(),taskCategory.getTaskCategoryId(),this.getPositionId(), "0");
			//功能按钮
			operateList =OperateLinkHandler.getOperateList(taskCategory.getCaseTypeId(),taskCategory.getTaskCategoryId(),this.getPositionId(), "0");
		} else {
			tabPageList = TabPageLinkHandler.getTabPageList(taskCategory.getCaseTypeId(),taskCategory.getTaskCategoryId(),this.getPositionId(), "1");
			//功能按钮
			operateList =OperateLinkHandler.getOperateList(taskCategory.getCaseTypeId(),taskCategory.getTaskCategoryId(),this.getPositionId(), "1");
		}
		
		this.setTransientVar("tabPageList", tabPageList);
		
		this.setTransientVar("operateList", operateList);
		
		
		/*List<CaseOperate> operateList = CaseOperateHandler.getOperateListByCaseType(taskCategory.getCaseTypeId());
		
		if(!StringUtils.equals(TaskConstant.OUTSRC_CLS_CATEGORY, task.getTaskCategoryId())){// 不是外包关闭队列的任务不能有关闭按钮
			CaseOperate clsOut = CaseOperateHandler.getOperate("CLSOUT");
			if(operateList!=null)
			operateList.remove(clsOut);
		}
		if(	taskCategory.getTaskCategoryId().equals(TaskConstant.LITIGA_CLOSE_CATEGORY)||
				taskCategory.getTaskCategoryId().equals(TaskConstant.PRE_OUTSOURCE_CATEGORY)||
				taskCategory.getTaskCategoryId().equals(TaskConstant.OUT_INF_REPAIR_CATEGORY)||
				taskCategory.getTaskCategoryId().equals(TaskConstant.INF_REPAIR_PRE_OUT_CATEGORY)
				){
			
			if(taskCategory.getTaskCategoryId().equals(TaskConstant.LITIGA_CLOSE_CATEGORY)){//如果是诉讼关闭队列不能有诉讼关闭申请按钮
				List<CaseOperate> operateListCls = new LinkedList<CaseOperate>();
				CaseOperate opeCloseLiti = CaseOperateHandler.getOperate("CLSLITIGA");
				
				for(Iterator<CaseOperate> it=operateList.iterator();it.hasNext();){
					CaseOperate ope = it.next();
					if(ope.equals(opeCloseLiti))
						continue;
					operateListCls.add(ope);
					
				}
				this.setTransientVar("operateList", operateListCls);
			} 
			if(taskCategory.getTaskCategoryId().equals(TaskConstant.PRE_OUTSOURCE_CATEGORY)){
				List<CaseOperate> operateListPreOut =new LinkedList<CaseOperate>();
				operateListPreOut.addAll(operateList);
				CaseOperate opeExportLiti = CaseOperateHandler.getOperate("EXPLITIGA");
				operateListPreOut.add(opeExportLiti);
				CaseOperate opeSkip3 = CaseOperateHandler.getOperate("FLAG");
				operateListPreOut.add(opeSkip3);
				this.setTransientVar("operateList", operateListPreOut);
			}
			if(taskCategory.getTaskCategoryId().equals(TaskConstant.INF_REPAIR_PRE_OUT_CATEGORY)){
				List<CaseOperate> operateListSkip = new LinkedList<CaseOperate>();
				operateListSkip.addAll(operateList);
				CaseOperate opeSkip = CaseOperateHandler.getOperate("OUTREPAIR");
				operateListSkip.remove(opeSkip);
				this.setTransientVar("operateList", operateListSkip);
			}
			if(taskCategory.getTaskCategoryId().equals(TaskConstant.OUT_INF_REPAIR_CATEGORY)){
				List<CaseOperate> operateListSkip = new LinkedList<CaseOperate>();
				operateListSkip.addAll(operateList);
				CaseOperate opeSkip = CaseOperateHandler.getOperate("OUTREPAIR");
				operateListSkip.remove(opeSkip);
				CaseOperate opeSkip1 = CaseOperateHandler.getOperate("SMS");
				operateListSkip.remove(opeSkip1);
				CaseOperate opeSkip2 = CaseOperateHandler.getOperate("ATTACH");
				operateListSkip.remove(opeSkip2);
				CaseOperate opeSkip3 = CaseOperateHandler.getOperate("FLAG");
				operateListSkip.remove(opeSkip3);
				CaseOperate opeSkip4 = CaseOperateHandler.getOperate("STRAW");
				operateListSkip.remove(opeSkip4);
				CaseOperate opeSkip5 = CaseOperateHandler.getOperate("CUST_INFO");
				operateListSkip.remove(opeSkip5);
				this.setTransientVar("operateList", operateListSkip);
			}
		}
		else{
			this.setTransientVar("operateList", operateList);
		}
		
		if(portfolioType!=null&&!"".equals(portfolioType)&&!"0".equals(portfolioType)){
			CaseOperate opeFlag = CaseOperateHandler.getOperate("FLAG");
			List<CaseOperate> operateListPortfolio =new LinkedList<CaseOperate>();
			operateListPortfolio.addAll(operateList);
			if(!operateListPortfolio.contains(opeFlag)){
				operateListPortfolio.add(opeFlag);
				this.setTransientVar("operateList", operateListPortfolio);
			}
		}*/
		this.setTransientVar("taskId",taskId);
		this.setTransientVar("caseId",caseId);
		
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("contractId", contractId);
		
		String manualTaskFlag = task.getCreateType();
		if(task.getCreateType() != null && task.getCreateType().equals("M")){
			if(taskCategory.getCaseTypeId().equals(TaskConstant.CASE_TYPE_LITIG)){
				if(!taskCategory.getTaskCategoryId().equals(TaskConstant.PRE_LITIGAT_CATEGORY)&&!taskCategory.getTaskCategoryId().equals(TaskConstant.LITIGA_CLOSE_CATEGORY)){//诉讼阶段的任务，其中待诉讼、诉讼关闭队列的任务可以人工关闭，但是已经外包出去的诉讼任务不能关闭
					manualTaskFlag = "S";
				}
			}else if(taskCategory.getCaseTypeId().equals(TaskConstant.CASE_TYPE_OUTSRC)){
				if(!taskCategory.getTaskCategoryId().equals(TaskConstant.PRE_OUTSOURCE_CATEGORY)&&!taskCategory.getTaskCategoryId().equals(TaskConstant.OUTSRC_CLS_CATEGORY)){//外包阶段的任务，其中待外包、外包关闭队列的任务可以人工关闭，但是已经外包出去的外包任务不能关闭
					manualTaskFlag = "S";
				}
			}
		}
		this.setTransientVar("manualTaskFlag", manualTaskFlag);
		
 		Date bdate = new java.util.Date(); //让oracle中date型的数据精确到秒，同时修改xml文件映射为timestamp
 		bdate =DateUtils.getBusinessDate("0001");
		
		this.setTransientVar("businessDate", DateUtils.getBusinessDate(DateUtils.DATE_PATTERN_S, "0001"));
		this.setTransientVar("bdate", bdate);
	}
	public Object actCategoryPosition(){
		String taskCategoryId = request("taskCategoryId").stringValue();
		String type = request("type").stringValue();
		
		SQL sql = SQL.begin().sql("select p from Position p,TaskCategoryPosition o where p.positionId=o.id.positionId and o.id.taskCategoryId=?",taskCategoryId).end();
		List positionList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		boolean buildUser = false;
		if(type.equals("USER"))
			buildUser = true;
		String treeString = TreeEntry.buildTreeString(TreeEntry.convertPositionUserTree(positionList,buildUser),TreeEntry.SELECT_USER_SINGLE);
		
		this.setTransientVar("ajaxString", treeString);
		return finish();
	}
	/**
	 * 转信息修复
	 * @return
	 */
	public Object actTransferToSkip() throws Exception{
		final String taskId = request("taskId").stringValue();
		String lastUpdateTimeStr = request("lastUpdateTime").stringValue();
		
		final Date lastUpdateTime = DateUtils.parse(lastUpdateTimeStr, DateUtils.DEFAULT_PATTERN_S);
		final String currUserId = this.getUserId();
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){

			public Object doInHibernate(Session session)
					throws HibernateException {
				TaskHelper.transferToSkip(taskId, currUserId, lastUpdateTime);
				
				return null;
			}
			
		});
		this.setTransientVar("redirect", "/base/task/tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList");
		this.setTransientVar("result", "getNextTask");
		this.setTransientVar("taskCategoryId", request("taskCategoryId").stringValue());
		return finish();
	}
	
	public Object actPreParallel(){
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractNo", contractNo);
		
		RuTask task = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, task.getTaskCategoryId());
		TaskCaseType caseType = (TaskCaseType)HibernateTemplateEx.getInstance().get(TaskCaseType.class, taskCategory.getCaseTypeId());
		
		//当前案件的所有任务所处阶段\所处任务队列
		String caseTypesSql="select tct.case_type_id,tct.case_type_name_cn,trt.task_category_name from th_case_type tct,th_ru_task  trt,th_task_category ttc " +
				"where tct.case_type_id=ttc.case_type_id and trt.task_category_id=ttc.task_category_id and trt.closed_time is null and trt.case_id='"+caseId+"'";
		List<?> caseTypesList = JdbcTemplateEx.getInstance().find(SQL.begin().sql(caseTypesSql).end());
		StringBuffer caseTypesBuff = new StringBuffer();
		StringBuffer caseTypeIdsBuff = new StringBuffer();
		for(int i=0;i<caseTypesList.size();i++){
			Map casetypesMap=(Map) caseTypesList.get(i);
			String casetypeid=(String) casetypesMap.get("case_type_id");
			String caseTypeNameCn=(String) casetypesMap.get("case_type_name_cn");
			String taskCategoryName=(String) casetypesMap.get("task_category_name");
			caseTypesBuff.append(caseTypeNameCn+"/"+taskCategoryName+"；");
			caseTypeIdsBuff.append(casetypeid+";");
		}
		String caseTypes=getCaseTypes(caseId);
		String caseTypeIds=caseTypeIdsBuff.toString();
		if(caseTypeIds.contains("PHONE_COLL")){
			this.setTransientVar("phonecoll", "Y");
		}
		if(caseTypeIds.contains("FIELD_COLL")){
			this.setTransientVar("fieldcoll", "Y");
		}
		if(caseTypeIds.contains("OUTSR_COLL")){
			this.setTransientVar("outsrcoll", "Y");
		}
		if(caseTypeIds.contains("LITIG_COLL")){
			this.setTransientVar("litigcoll", "Y");
		}
		if(caseTypeIds.contains("INF_REPAIR")){
			this.setTransientVar("repaircoll", "Y");
		}
		Position position = (Position)HibernateTemplateEx.getInstance().get(Position.class, this.getPositionId());
		Position parentPosition = position.getParentPosition();
		if(parentPosition != null){
			List userList = PositionHandler.getInstance().findUsersByPosition(parentPosition.getPositionId());
			this.setTransientVar("userList", userList);
			this.setTransientVar("parentPositionId", parentPosition.getPositionId());
		}
		
		this.setTransientVar("caseTypes", caseTypes);
		this.setTransientVar("caseTypeIds", caseTypeIds);
		this.setTransientVar("taskCategory",taskCategory);
		this.setTransientVar("taskAssignee", task.getUserId());
		this.setTransientVar("type", "presaved");
		
		return finish();
	}
	
	public Object actRefreshParallelData(){
		String type = request("type").stringValue();
		String parallelStage = request("stage").stringValue();
		// 获取案件的smeFlag
		String caseId = request("caseId").stringValue();
		String smeFlag = new String();
		SQL smeSql = null;
		if (caseId.equals("undefined")) {
			
		} else {
			smeSql = SQL.begin().sql("select sme_flag from cm_case_sum where case_id=?",caseId).end();
			smeFlag = (String) JdbcTemplateEx.getInstance().findFirst(smeSql).get("sme_flag");
		}
		if (smeFlag.equals("Y")) {
			smeFlag = "Y";
		} else {
			smeFlag = "N";
		}
		StringBuffer sb = new StringBuffer();
		String catId = null;
		TaskCategory t = null;
		if(type.equals("CAT")){
			sb.append("::--");
			if(parallelStage.equals(TaskConstant.CASE_TYPE_PHONE)){ // 电催阶段
				if (smeFlag.equals("Y")) {
					catId = TaskConstant.TASK_SME_PHONE_CATEGORY;
					t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
				} else {
					String caseTypeId = TaskConstant.CASE_TYPE_PHONE;
					SQL sql = SQL.begin().sql("select o from TaskCategory o where o.caseTypeId=?",caseTypeId).end();
					List<?> catList = HibernateTemplateEx.getInstance().findByHQL(sql);
					for(Iterator<?> it=catList.iterator();it.hasNext();){
						t = (TaskCategory)it.next();
						sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
					}
				}
				
			}else if(parallelStage.equals(TaskConstant.CASE_TYPE_FIELD)){ // 实地阶段
				
				if (smeFlag.equals("Y")) { // SME案件，只能展示SME队列
					catId = TaskConstant.CFV_SME_FIELD_CATEGORY;
					t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
				} else {
					catId = TaskConstant.CFV_FIELD_CATEGORY;
					t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
					catId = TaskConstant.CFV_CONTROLLER_CATEGORY;
					t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
				}
			}else if(parallelStage.equals(TaskConstant.CASE_TYPE_LITIG)){// 诉讼阶段
				catId = TaskConstant.PRE_LITIGAT_CATEGORY;
				t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
				sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
			}else if(parallelStage.equals(TaskConstant.CASE_TYPE_OUTSRC)){ // 外包阶段
				if (smeFlag.equals("Y")) { // SME案件，只能展示SME队列
					// TODO 从数据
					catId = TaskConstant.OUT_PRE_SME_CATEGORY;
					t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
				} else {
					catId = TaskConstant.PRE_OUTSOURCE_CATEGORY;
					t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
				}
				
				
			}else if(parallelStage.equals(TaskConstant.CASE_TYPE_REPAIR)){
				if (smeFlag.equals("Y")) { // SME案件，只能展示SME队列
					catId = TaskConstant.SKIP_SME_CATEGORY;
					t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
				} else {
					catId = TaskConstant.SKIP_TRACE_CATEGORY;
					t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
				}
				
				
			}
		}
		
		this.setTransientVar("ajaxString", sb.toString());
		return finish();
	}
	
	public Object actParallelTask(){
		final String taskCategoryId = request("selCategory").stringValue();
		final String parallel = request("parallel").stringValue();
		final String positionId = request("selPosition").stringValue();
		String userId = request("selUser").stringValue();
		final String caseId = request("caseId").stringValue();
		final String currentUserId = this.getUserId();
		final String memo = this.request("comment").stringValue();
		final String currStage = this.request("currStage").stringValue();
		
		final TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
		if(taskCategory.getAssignMethod().equals("GROUP")){
			userId = null;
		}
		final String toUserId = userId;
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				TaskEngineFactory.createNewCaseTask(caseId, currentUserId, taskCategory, positionId, toUserId);
				
				CaseMemo caseMemo = new CaseMemo();
				caseMemo.setCaseId(caseId);
				
				Date crdate =DateUtils.getBusinessDate("0001");
				caseMemo.setCreateTime(crdate);
				caseMemo.setMemoContent(memo);
				caseMemo.setUserId(currentUserId);
				
				
				//保存并行记录
				Timestamp crtime=DateUtils.getBusinessTimestamp("0001");
				saveParallelRecords(caseId,currStage,parallel,taskCategoryId,positionId,toUserId,currentUserId,crtime,memo);
				HibernateTemplateEx.getInstance().save(caseMemo);
				return null;
				//目前并行不能发送到核销，如果能够并行核销需要添加更新手动并行的逻辑
				//updateManWriteOffFlag();
			}
		});
		this.setTransientVar("type", "saved");
		return finish();
	}
	public Object actSMEParallelTask(){
		final String taskCategoryId = request("selCategory").stringValue();
		final String parallel = request("parallel").stringValue();
		final String positionId = request("selPosition").stringValue();
		String userId = request("selUser").stringValue();
		final String caseId = request("caseId").stringValue();
		final String contractNo = request("contractNo").stringValue();
		final String currentUserId = this.getUserId();
		final String memo = this.request("comment").stringValue();
		final String currStage = this.request("currStage").stringValue();
		
		final String toUserId = userId;
		SQL sql=SQL.begin().sql("select wpi.status from wf_proc_inst wpi where wpi.status = '0' and  wpi.case_id=? ",caseId)
				.sql(" and wpi.proc_def_key = ?" ,ProcConstraint.PARALLEL_COLL).end();
		Map<String,Object> map=JdbcTemplateEx.getInstance().findFirst(sql);
		
		if(map!=null&&!map.isEmpty()){
			this.setTransientVar("type", "hasApplied");
		}else{
			final CaseSumNew caseSum=(CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
			final String title = "关于["+caseSum.getBpMain().getBusinessPartnerNme()+"]并行催收的申请";
			final String approverPositionId = request("parentPositionId").stringValue();
			final String approver = request("approver").stringValue();
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
				
				public Object doInHibernate(Session session) throws HibernateException {
					
					WfProcInst wfProcInst = ProcessRuntimeService.getInstance()
					.startProcess(ProcConstraint.PARALLEL_COLL, caseSum, currentUserId, title, currentUserId+"发起并行催收申请",approver,approverPositionId,memo);
					String procInstId = wfProcInst.getProcInstId();
					CaseMemo caseMemo = new CaseMemo();
					caseMemo.setCaseId(caseId);
					
					Date crdate =DateUtils.getBusinessDate("0001");
					caseMemo.setCreateTime(crdate);
					caseMemo.setMemoContent(memo);
					caseMemo.setUserId(currentUserId);
					
					//保存并行记录
					Timestamp crtime=DateUtils.getBusinessTimestamp("0001");
					saveParallelRecords(caseId,procInstId,currStage,parallel,taskCategoryId,positionId,toUserId,currentUserId,crtime,memo);
					HibernateTemplateEx.getInstance().save(caseMemo);
					return null;
				}
			});
			this.setTransientVar("type", "saved");
		}
		return finish();
	}
	
	public Object actCloseManualTask(){
		final String taskId = request("taskId").stringValue(); 
		final String currentUserId = this.getUserId();
		final String positionId = this.getPositionId();
		final String currCategory = request("taskCategoryId").stringValue();
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				RuTask task = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
				CaseSumNew caseSumNew = (CaseSumNew) HibernateTemplateEx.getInstance().get(CaseSumNew.class, task.getCaseId());
				boolean isOutInfoRepairCompany = TaskQueryHandler.isOutInfoRepairCompany(positionId);
				if (isOutInfoRepairCompany && "N".equals(caseSumNew.getSmeFlag())) {
					TaskHelper.outSourceCaseReasign(taskId);
				} else {
					TaskEngineFactory.closeTask(task, currentUserId);
				}
				return null;
			}
		});
		
		this.setTransientVar("redirect", "/base/task/tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList");
		this.setTransientVar("taskCategoryId", request("taskCategoryId").stringValue());
		return finish();
	}
	
	private void getQueryInfo(){
		List taskListQueryCondition = EnumLoader.getInstance().loadByName("List","taskListCondition").getData();
		this.setTransientVar("taskListQueryCondition", taskListQueryCondition);
	}
	
	private String makeConditionSql(String queryField,String queryOperator,String queryValue,String queryValue2){
		StringBuilder conditionBuilder = new StringBuilder();
		conditionBuilder.append(" and ").append(queryField).append(" ").append(queryOperator).append(" ");
		if(queryOperator.equals("like")){
			conditionBuilder.append("'%").append(queryValue).append("%'");
		}else if(queryOperator.equals("between")){
			conditionBuilder.append("'").append(queryValue).append("' and '").append(queryValue2).append("'");
		}else {
			conditionBuilder.append("'").append(queryValue).append("'");
		}
		
		return conditionBuilder.toString();
	}
	
	/**
	 * 关闭外包关闭队列的某个任务
	 * @return
	 */
	public Object actCloseClosingTask(){
		String taskId = this.request("taskId").stringValue();
		
		if(org.apache.commons.lang.StringUtils.isNotBlank(taskId)){
			HibernateTemplateEx hibernateTemplateEx = HibernateTemplateEx.getInstance();
			RuTask task = (RuTask)hibernateTemplateEx.get(RuTask.class, taskId);
			if(StringUtils.equals(task.getTaskCategoryId(), TaskConstant.OUTSRC_CLS_CATEGORY)
					||(StringUtils.equals(task.getTaskCategoryId(), TaskConstant.SKIP_TRACE_CATEGORY))
					||(StringUtils.equals(task.getTaskCategoryId(), TaskConstant.INF_REPAIR_PRE_OUT_CATEGORY))
					||StringUtils.equals(task.getTaskCategoryId(), TaskConstant.INFO_STOCK_CATEGORY)
				){// 只有该类别的任务才可以被关闭
				//信息修复关闭时本次逾期内不再进入信息修复
				if((StringUtils.equals(task.getTaskCategoryId(), TaskConstant.SKIP_TRACE_CATEGORY))
					||(StringUtils.equals(task.getTaskCategoryId(), TaskConstant.INF_REPAIR_PRE_OUT_CATEGORY))
					||StringUtils.equals(task.getTaskCategoryId(), TaskConstant.INFO_STOCK_CATEGORY)
				   ){
					StageTransferHelper.getInstance().addRecords(task, task.getTaskCategoryId(),"X");
				}
				Date curDate = DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID);
				task.setClosedTime(new Timestamp(curDate.getTime()));
				task.setCloseBy(this.getUserId());
				
				hibernateTemplateEx.update(task);
				hibernateTemplateEx.flush();
			}
		}
		
		return actQueryTaskList();
	}
	
	/**
	 * 准备执行批量并行
	 * @return
	 */
	public Object actPreBatchParallel(){
		String taskIds = request("taskIds").stringValue();   // 用"_"隔开的task_id
		String caseId = request("caseId").stringValue();
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("taskIds", taskIds);
		Position position = (Position)HibernateTemplateEx.getInstance().get(Position.class, this.getPositionId());
		Position parentPosition = position.getParentPosition();
		if(parentPosition != null){
			List userList = PositionHandler.getInstance().findUsersByPosition(parentPosition.getPositionId());
			this.setTransientVar("userList", userList);
		}
		
		this.setTransientVar("type", "presaved");
		
		return finish();
	}
	
	/**
	 * 执行批量并行
	 * 
	 * @return
	 */
	public Object actBatchParallel() {
		final String taskIds = request("taskIds").stringValue(); // 用"_"隔开的task_id

		if (StringUtils.isNotBlank(taskIds)) {
			final String taskCategoryId = request("selCategory").stringValue();
			final String positionId = request("selPosition").stringValue();
			String userId = request("selUser").stringValue();
			final String parallel = request("parallel").stringValue();
			final String currentUserId = this.getUserId();
			final String memo = this.request("comment").stringValue();
			final String currStage = this.request("currStage").stringValue();
			final TaskCategory taskCategory = (TaskCategory) HibernateTemplateEx
					.getInstance().get(TaskCategory.class, taskCategoryId);
			if (taskCategory.getAssignMethod().equals("GROUP")) {
				userId = null;
			}
			final String toUserId = userId;

			// 已有相关任务导致并行任务无法生成的案件
			final List failedList = new LinkedList();

			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {

						public Object doInHibernate(Session session)
								throws HibernateException {

							StringTokenizer st = new StringTokenizer(taskIds,
									"_");

							while (st.hasMoreTokens()) {
								String taskId = st.nextToken();
								RuTask theTask = (RuTask) HibernateTemplateEx
										.getInstance()
										.get(RuTask.class, taskId);

								// 查询当前阶段是否已有任务存在
								SQL sql = SQL.begin().sql("select c.*,rt.task_category_name from cm_Case_Sum c,th_Ru_Task rt " +
										"where c.case_Id=rt.case_Id and c.case_Id=? " +
										"and rt.task_Category_Id in (select task_category_id from th_task_category t where t.case_type_id=? ) " +
										"and rt.closed_Time is null",theTask.getCaseId(),taskCategory.getCaseTypeId()).end();
								List categoryList = JdbcTemplateEx.getInstance().find(sql);
								if (categoryList.size() > 0) {
									failedList.add(categoryList.get(0));
								} else {
									String caseId = theTask.getCaseId();
									//当前案件的所有任务所处阶段\所处任务队列
									String caseTypes=getCaseTypes(caseId);
									
									TaskEngineFactory.createNewCaseTask(caseId,
											currentUserId, taskCategory,
											positionId, toUserId);

									CaseMemo caseMemo = new CaseMemo();
									caseMemo.setCaseId(caseId);

									Date crdate = DateUtils
											.getBusinessDate("0001");
									caseMemo.setCreateTime(crdate);
									caseMemo.setMemoContent(memo);
									caseMemo.setUserId(currentUserId);

									HibernateTemplateEx.getInstance().save(
											caseMemo);
									//保存并行记录
									Timestamp crtime=DateUtils.getBusinessTimestamp("0001");
									saveParallelRecords(caseId,caseTypes,parallel,taskCategoryId,positionId,toUserId,currentUserId,crtime,memo);
								}
							}
							return null;
						}
					});

			this.setTransientVar("failedList", failedList);
		}

		this.setTransientVar("type", "hidden");
		return finish();
	}
	
	public Object actSMERefreshParallelData(){
		String type = request("type").stringValue();
		String parallelStage = request("stage").stringValue();
		
		StringBuffer sb = new StringBuffer();
		String catId = null;
		TaskCategory t = null;
		if(type.equals("CAT")){
			sb.append("::--");
			if(parallelStage.equals(TaskConstant.CASE_TYPE_PHONE)){ // 电催阶段
				
					String caseTypeId = TaskConstant.CASE_TYPE_PHONE;
					SQL sql = SQL.begin().sql("select o from TaskCategory o where o.caseTypeId=?",caseTypeId).end();
					List<?> catList = HibernateTemplateEx.getInstance().findByHQL(sql);
					for(Iterator<?> it=catList.iterator();it.hasNext();){
						t = (TaskCategory)it.next();
						sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
					}
				
				
			}else if(parallelStage.equals(TaskConstant.CASE_TYPE_FIELD)){ // 实地阶段
				
				 // SME案件，只能展示SME队列
					catId = TaskConstant.CFV_SME_FIELD_CATEGORY;
					t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
				
			}else if(parallelStage.equals(TaskConstant.CASE_TYPE_LITIG)){// 诉讼阶段
				catId = TaskConstant.PRE_LITIGAT_CATEGORY;
				t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
				sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
			}else if(parallelStage.equals(TaskConstant.CASE_TYPE_OUTSRC)){ // 外包阶段
				 // SME案件，只能展示SME队列
					// TODO 从数据
					catId = TaskConstant.OUT_PRE_SME_CATEGORY;
					t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
				
			}else if(parallelStage.equals(TaskConstant.CASE_TYPE_REPAIR)){
				 // SME案件，只能展示SME队列
					catId = TaskConstant.PRE_SME_INF_CATEGORY;
					t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
			}
		}
		
		this.setTransientVar("ajaxString", sb.toString());
		return finish();
	}
	
	/**
	 * SME准备执行批量并行
	 * @return
	 */
	public Object actSMEPreBatchParallel(){
		String taskIds = request("taskIds").stringValue();   // 用"_"隔开的task_id
		this.setTransientVar("taskIds", taskIds);
		Position position = (Position)HibernateTemplateEx.getInstance().get(Position.class, this.getPositionId());
		SQL sql = SQL.begin().sql("select parent_position_id from sm_position where position_id =?",this.getPositionId()).end();
		Map<?, ?> map = JdbcTemplateEx.getInstance().findFirst(sql);
		String parentId = (String) map.get("parent_position_id");
		Position parentPosition = position.getParentPosition();
		this.setTransientVar("parentPositionId", parentId);
		if(parentPosition != null){
			List userList = PositionHandler.getInstance().findUsersByPosition(parentId);
			this.setTransientVar("userList", userList);
		}
		
		this.setTransientVar("type", "presaved");
		
		return finish();
	}
	
	/**
	 * SME执行批量并行申请
	 * 
	 * @return
	 */
	public Object actSMEBatchParallel() {
		final String taskIds = request("taskIds").stringValue(); // 用"_"隔开的task_id
		final String username = getUserName();
		if (StringUtils.isNotBlank(taskIds)) {
			final String taskCategoryId = request("selCategory").stringValue();
			final String positionId = request("selPosition").stringValue();
			String userId = request("selUser").stringValue();
			final String parallel = request("parallel").stringValue();
			final String currentUserId = this.getUserId();
			final String memo = this.request("comment").stringValue();
			final String currStage = this.request("currStage").stringValue();
			final TaskCategory taskCategory = (TaskCategory) HibernateTemplateEx
					.getInstance().get(TaskCategory.class, taskCategoryId);
			if (taskCategory.getAssignMethod().equals("GROUP")) {
				userId = null;
			}
			final String toUserId = userId;
			Position position = (Position)HibernateTemplateEx.getInstance().get(Position.class, this.getPositionId());
			SQL sql = SQL.begin().sql("select parent_position_id from sm_position where position_id =?",this.getPositionId()).end();
			Map<?, ?> map = JdbcTemplateEx.getInstance().findFirst(sql);
			final String approverPositionId = (String) map.get("parent_position_id");
			//final String approverPositionId = request("parentPositionId").stringValue();
			final String approver = request("approver").stringValue();
			// 已有相关任务导致并行任务无法生成的案件
			final List failedList = new LinkedList();
			
			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {
						List<CaseMemo> caseMemoList = new ArrayList<CaseMemo>();
						List<CaseSumNew> caseList = new ArrayList<CaseSumNew>();
						List<RuTask> taskList = new ArrayList<RuTask>();
						public Object doInHibernate(Session session)
								throws HibernateException {

							StringTokenizer st = new StringTokenizer(taskIds,
									"_");

							while (st.hasMoreTokens()) {
								String taskId = st.nextToken();
								RuTask ruTask = (RuTask) HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
								final CaseSumNew caseSum=(CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, ruTask.getCaseId());
								
								caseList.add(caseSum);
								// 查询当前阶段是否已有任务存在和是否已存在审批任务
								
								/*SQL sql = SQL.begin().sql("select c.*,tt.task_category_name_cn from cm_Case_Sum c,th_task_category tt,Parallel_Records pr " +
										"where c.case_Id=pr.case_Id and pr.case_Id=? and tt.task_category_id=?" +
										" and pr.type=?"
										,ruTask.getCaseId(),ruTask.getTaskCategoryId(),ProcConstraint.SME_BATCT_APPLY).end();*/
								SQL existSql = SQL.begin().sql("select c.*,rt.task_category_name from cm_Case_Sum c,th_Ru_Task rt " +
										"where c.case_Id=rt.case_Id and c.case_Id=? " +
										"and rt.task_Category_Id in (select task_category_id from th_task_category t where t.case_type_id=? ) " +
										"and rt.closed_Time is null",ruTask.getCaseId(),taskCategory.getCaseTypeId()).end();
								
								//List categoryList = JdbcTemplateEx.getInstance().find(sql);
								List existList = JdbcTemplateEx.getInstance().find(existSql);
								if (existList.size() > 0) {
									failedList.add(existList.get(0));
									
								} else {
									String caseId = ruTask.getCaseId();
									//当前案件的所有任务所处阶段\所处任务队列
									// 创建需要并行的任务	
									// 保存记录
									CaseMemo caseMemo = new CaseMemo();
									caseMemo.setCaseId(caseId);
									Date crdate = DateUtils
											.getBusinessDate("0001");
									caseMemo.setCreateTime(crdate);
									caseMemo.setMemoContent(memo);
									caseMemo.setUserId(currentUserId);
									caseMemoList.add(caseMemo);
									taskList.add(ruTask);
								}
							}
							if (caseMemoList.size() > 0 && failedList.size() <= 0) {
								RuTask firstTask = taskList.get(0);
								final String title = "关于["+username+"]发起从["+firstTask.getTaskCategoryName()+"]到["+parallel+"]SME批量并行催收的申请";
								WfProcInst wfProcInst = ProcessRuntimeService.getInstance()
										.startProcess(ProcConstraint.PARAL_BAT_COLL, currentUserId, title, currentUserId+"发起并行催收申请",approver,approverPositionId,memo, caseList.get(0));
								for (CaseMemo caseMemo : caseMemoList) {
									HibernateTemplateEx.getInstance().save(
											caseMemo);
									
									Timestamp crtime=DateUtils.getBusinessTimestamp("0001");
									saveParallelRecords(caseMemo.getCaseId(), wfProcInst.getProcInstId(), currStage, parallel, taskCategoryId, positionId, toUserId, currentUserId, crtime, memo, "0");
									
								}
							}
							return null;
						}
					});

			this.setTransientVar("failedList", failedList);
		}

		this.setTransientVar("type", "hidden");
		return finish();
	}
	
	/**
	 * 并行操作记录保存
	 */
	private  void saveParallelRecords(String caseId,String procInstId,String oldCasetype,String newCasetype,String newCategoryId,String newPositionId,String newUserId,String parallelUser,Timestamp parallelTime,String memo, String type){
		
		ParallelRecords pr=new ParallelRecords();
		pr.setCaseId(caseId);
		pr.setProcInstId(procInstId);
		pr.setNewCasetype(newCasetype);
		pr.setNewPositionId(newPositionId);
		pr.setNewUserId(newUserId);
		pr.setOldCasetype(oldCasetype);
		pr.setParallelUser(parallelUser);
		pr.setParallelTime(parallelTime);
		pr.setNewCategoryId(newCategoryId);
		pr.setType(type);
		pr.setMemo(memo);
		HibernateTemplateEx.getInstance().save(pr);
		HibernateTemplateEx.getInstance().flush();
	}
	
	/**
	 * 并行操作记录保存
	 */
	private  void saveParallelRecords(String caseId,String oldCasetype,String newCasetype,String newCategoryId,String newPositionId,String newUserId,String parallelUser,Timestamp parallelTime,String memo){
		
		ParallelRecords pr=new ParallelRecords();
		pr.setCaseId(caseId);
		pr.setNewCasetype(newCasetype);
		pr.setNewPositionId(newPositionId);
		pr.setNewUserId(newUserId);
		pr.setOldCasetype(oldCasetype);
		pr.setParallelUser(parallelUser);
		pr.setParallelTime(parallelTime);
		pr.setNewCategoryId(newCategoryId);
		pr.setMemo(memo);
		HibernateTemplateEx.getInstance().save(pr);
		HibernateTemplateEx.getInstance().flush();
	}
	/**
	 * 并行操作记录保存
	 */
	private  void saveParallelRecords(String caseId,String procInstId,String oldCasetype,String newCasetype,String newCategoryId,String newPositionId,String newUserId,String parallelUser,Timestamp parallelTime,String memo){
		
		ParallelRecords pr=new ParallelRecords();
		pr.setCaseId(caseId);
		pr.setProcInstId(procInstId);
		pr.setNewCasetype(newCasetype);
		pr.setNewPositionId(newPositionId);
		pr.setNewUserId(newUserId);
		pr.setOldCasetype(oldCasetype);
		pr.setParallelUser(parallelUser);
		pr.setParallelTime(parallelTime);
		pr.setNewCategoryId(newCategoryId);
		pr.setMemo(memo);
		HibernateTemplateEx.getInstance().save(pr);
		HibernateTemplateEx.getInstance().flush();
	}
	/**
	 *获取案件当前所在的所有阶段
	 */
	private static String getCaseTypes(String caseId){
		
		String caseTypesSql="select tct.case_type_id,tct.case_type_name_cn,trt.task_category_name from th_case_type tct,th_ru_task  trt,th_task_category ttc " +
				"where tct.case_type_id=ttc.case_type_id and trt.task_category_id=ttc.task_category_id and trt.closed_time is null and trt.case_id='"+caseId+"'";
		List<?> caseTypesList = JdbcTemplateEx.getInstance().find(SQL.begin().sql(caseTypesSql).end());
		StringBuffer caseTypesBuff = new StringBuffer();
		StringBuffer caseTypeIdsBuff = new StringBuffer();
		for(int i=0;i<caseTypesList.size();i++){
			Map casetypesMap=(Map) caseTypesList.get(i);
			String casetypeid=(String) casetypesMap.get("case_type_id");
			String caseTypeNameCn=(String) casetypesMap.get("case_type_name_cn");
			String taskCategoryName=(String) casetypesMap.get("task_category_name");
			caseTypesBuff.append(caseTypeNameCn+"/"+taskCategoryName+"；");
			caseTypeIdsBuff.append(casetypeid+";");
		}
		String caseTypes=caseTypesBuff.toString();
		return caseTypes;
	}
	/**
	 *查询并行操作记录
	 */	
	public Object actParallelRecords(){
		String contractNo= request("contractNo").stringValue(); 
		StringBuffer sql = new StringBuffer();
		sql.append("select pr.*,c.contract_No from Parallel_Records pr,cm_Case_Sum c where pr.case_Id=c.case_Id ");
		if(contractNo!=null&&contractNo!="")
			sql.append("and c.contract_no='"+contractNo.trim()+"'");
		List parallelList =JdbcTemplateEx.getInstance().find(SQL.begin().sql(sql.toString()).end());
		this.makePagerNew_SQL(SQL.begin().sql(sql.toString()).end());
		this.setTransientVar("parallelList", parallelList);
		this.setTransientVar("contractNo", contractNo);
		return finish();
	}
	
	/**
	 * 转外包信息修复
	 */
	public Object actTransOutsocInfo(){
		final String taskId = this.request("taskId").stringValue();
		final String taskCategoryId = this.request("taskTypeId").stringValue();//原队列
		final String caseId = this.request("caseId").stringValue();
		
		final String userId = this.getUserId();
		final String positionId = this.getPositionId();
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			@Override
			public Object doInHibernate(Session session) throws HibernateException {
				TaskCategory fromTaskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);//队列
				CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
				TaskCategory targetTaskCategory  = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, TaskConstant.INF_REPAIR_PRE_OUT_CATEGORY);//目标队列
				RuTask task =(RuTask)HibernateTemplateEx.getInstance().get(RuTask.class,taskId );
				AssignResult assignee = TaskAssignDepressedMananger.assign(caseSum, targetTaskCategory, false);
				
				TaskEngineFactory.transferCase(task, targetTaskCategory, fromTaskCategory, userId, assignee.getPositionId(),assignee.getUserId(), task.getLastUpdateTime(),"");
				TaskHelper.saveTransOutsocInfoRecord(caseId, caseSum.getContractNo(), taskId, taskCategoryId, positionId,userId);
				
				return null;
			}
		});
		
		return actQueryTaskList();
	}
	
}
