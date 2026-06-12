package net.atos.wcs.task.web;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.memo.CaseMemo;
import net.atos.wcs.entity.parallelRecords.ParallelRecords;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import net.atos.wcs.task.helper.SMEParallelCollHandler;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class SMEParallelCollApproveWebAction extends DaoWebAction{
	public Object actPreParallelCollApprove(){
		String procInstId = request("procInstId").stringValue();
		WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procInstId);
		
		String caseId = procInst.getCaseId();
		//根据caseid和procInstId查询并行催收记录
		SQL hql = SQL.begin().sql("from ParallelRecords where caseId=?",caseId)
				.sql(" and procInstId=?",procInstId).end();
		ParallelRecords parallelRecord = (ParallelRecords)HibernateTemplateEx.getInstance().findOneByHql(hql);
		List<?> traceList = ProcessRuntimeService.getInstance().getTraceListByProcInstId(procInstId);
		
		this.setTransientVar("procInst", procInst);
		this.setTransientVar("parallelRecord", parallelRecord);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("traceList", traceList);
		
		String catId = parallelRecord.getNewCategoryId();
		String positionId = parallelRecord.getNewPositionId();
		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
		Position position = (Position)HibernateTemplateEx.getInstance().get(Position.class, positionId);
		this.setTransientVar("selCategoryName", taskCategory.getTaskCategoryNameCn());
		this.setTransientVar("selPositionName", position.getPositionNameI18N());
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
		
		String caseTypes=caseTypesBuff.toString();
		this.setTransientVar("caseTypes", caseTypes);
		
		/*String caseTypeIds=caseTypeIdsBuff.toString();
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
		}*/
		return finish();
	}
	
	/*
	 * SME准备批量进行
	 */
	public Object actPreBatchParallelCollApprove(){
		String procInstId = request("procInstId").stringValue();
		WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procInstId);
		
		//根据type和procInstId查询并行催收记录
		String type = "0";
		SQL hql = SQL.begin().sql("from ParallelRecords where type=?",type)
					.sql(" and procInstId=?",procInstId).end();
		
		List<?> prList = (List<?>)HibernateTemplateEx.getInstance().findByHQL(hql);
		List<?> traceList = ProcessRuntimeService.getInstance().getTraceListByProcInstId(procInstId);
		List<String> contractNoList = new ArrayList<String>();
		for (int i = 0; i < prList.size(); i++) {
			ParallelRecords parallelRecord = (ParallelRecords) prList.get(i);
			CaseSumNew caseSumNew = (CaseSumNew) HibernateTemplateEx.getInstance().get(CaseSumNew.class, parallelRecord.getCaseId());
			contractNoList.add(caseSumNew.getContractNo());
		}
		this.setTransientVar("procInst", procInst);
		this.setTransientVar("prList", prList);
		this.setTransientVar("traceList", traceList);
		this.setTransientVar("contractNoList", contractNoList);
		ParallelRecords parallelRecord = (ParallelRecords) prList.get(0);
		this.setTransientVar("parallelRecord", parallelRecord);
		String catId = parallelRecord.getNewCategoryId();
		String positionId = parallelRecord.getNewPositionId();
		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
		Position position = (Position)HibernateTemplateEx.getInstance().get(Position.class, positionId);
		this.setTransientVar("selCategoryName", taskCategory.getTaskCategoryNameCn());
		this.setTransientVar("selPositionName", position.getPositionNameI18N());
		//当前案件的所有任务所处阶段\所处任务队列
		
		String caseTypesSql="select tct.case_type_id,tct.case_type_name_cn,trt.task_category_name from th_case_type tct,th_ru_task  trt,th_task_category ttc " +
				"where tct.case_type_id=ttc.case_type_id and trt.task_category_id=ttc.task_category_id and trt.closed_time is null ";
		List<?> caseTypesList = JdbcTemplateEx.getInstance().find(SQL.begin().sql(caseTypesSql).end());
		Map casetypesMap=(Map) caseTypesList.get(0);
		StringBuffer caseTypesBuff = new StringBuffer();
		String caseTypeNameCn=(String) casetypesMap.get("case_type_name_cn");
		String taskCategoryName=(String) casetypesMap.get("task_category_name");
		caseTypesBuff.append(caseTypeNameCn+"/"+taskCategoryName+"；");
		
		
		String caseTypes=caseTypesBuff.toString();
		this.setTransientVar("caseTypes", caseTypes);
		
		
		return finish();
	}
	
	/*
	 * 执行SME批量并行任务
	 */
	public Object actBatchApprove() throws Exception{
		final String procInstId = request("procInstId").stringValue();
		String currUserId = this.getUserId();
		final String positionId = this.getPositionId();
		
		String comments = request("ApprovalMemo").stringValue();
		
		SQL sql = SQL.begin().sql("select case_id from parallel_records where proc_inst_id=? and type=?", procInstId, "0").end();
		final List<?> list = JdbcTemplateEx.getInstance().find(sql);		

		if (list.size() > 0) {
			
			final String taskCategoryId = request("selCategory").stringValue();
			//final String positionId = request("selPosition").stringValue();
			String userId = request("selUser").stringValue();
			final String parallel = request("parallel").stringValue();
			final String currentUserId = this.getUserId();
			final String memo = this.request("comment").stringValue();
			final String currStage = this.request("currStage").stringValue();
			final String parallelUser = this.request("parallelUser").stringValue();
			final TaskCategory taskCategory = (TaskCategory) HibernateTemplateEx
					.getInstance().get(TaskCategory.class, taskCategoryId);
			if (taskCategory.getAssignMethod().equals("GROUP")) {
				userId = null;
			}
			
			// 已有相关任务导致并行任务无法生成的案件

			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {

						public Object doInHibernate(Session session)
								throws HibernateException {


							for (int i = 0; i < list.size(); i++) {
								
								 Map<?, ?> map = (Map<?, ?>) list.get(i);
								 String caseId = (String) map.get("case_id");

									//当前案件的所有任务所处阶段\所处任务队列
									// 创建需要并行的任务
									try{
										boolean isSuccess = SMEParallelCollHandler.getInstance().doSMEBatchApprove(caseId, procInstId, currentUserId, positionId, memo);
										CaseMemo caseMemo = new CaseMemo();
										caseMemo.setCaseId(caseId);
										
										Date crdate = DateUtils
												.getBusinessDate("0001");
										caseMemo.setCreateTime(crdate);
										caseMemo.setMemoContent(memo);
										caseMemo.setUserId(currentUserId);

										if (isSuccess == true) {
											HibernateTemplateEx.getInstance().save(
													caseMemo);
											SQL sql2 =SQL.begin().sql("update Parallel_Records set type='1' where proc_inst_id=? and case_id=?",procInstId, caseId).end();
											JdbcTemplateEx.getInstance().update(sql2);
											
										} else {
											HibernateTemplateEx.getInstance().save(
													caseMemo);
											SQL sql2 =SQL.begin().sql("update Parallel_Records set type='2' where proc_inst_id=? and case_id=?",procInstId, caseId).end();
											JdbcTemplateEx.getInstance().update(sql2);
										}
										
									}catch (Exception e) {
										throw Exceptions.code(e.getMessage().trim());
									}
									
								}
							
							return null;
						}
						
					});
		}
		
		this.setTransientVar("redirect","/base/SMETaskQuery/SMEBatchParallelCollApprove.jsp?objectName=SMEParallelCollApprove&objectEvent=Refresh&procInstId="+procInstId);
		return finish();
	}
	
	public Object actApprove() throws Exception{
		String procInstId = request("procInstId").stringValue();
		String currUserId = this.getUserId();
		String positionId = this.getPositionId();

		String comments = request("ApprovalMemo").stringValue();
		try{
			SMEParallelCollHandler.getInstance().doApprove(procInstId,currUserId,positionId,comments);
		}catch (Exception e) {
			throw Exceptions.code(e.getMessage().trim());
		}
		
		this.setTransientVar("redirect","/base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query");
		return finish();
	}
	
	public Object actSMEPreApprove() {
		this.setTransientVar("type", "presaved");
		return finish();
	}
	
	public Object actReject(){
		final String procInstId = request("procInstId").stringValue();
		final String currUser = this.getUserId();
		final String comments = request("ApprovalMemo").stringValue();
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				ProcessRuntimeService.getInstance().reject(procInstId, currUser, comments);
				return null;
			}
		});
		this.setTransientVar("redirect","/base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query");
		return finish();
	}
	
	public Object actSMEReject(){
		final String procInstId = request("procInstId").stringValue();
		final String currUser = this.getUserId();
		final String comments = request("ApprovalMemo").stringValue();
		final String positionId = this.getPositionId();
		
		SQL sql = SQL.begin().sql("select case_id from parallel_records where proc_inst_id=? and type=?", procInstId, "0").end();
		final List<?> list = JdbcTemplateEx.getInstance().find(sql);		

		
		boolean isReject = (Boolean) HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				ProcessRuntimeService.getInstance().reject(procInstId, currUser, comments);
				return true;
			}
		});
		
		for (int i = 0; i < list.size(); i++) {
			
			 Map<?, ?> map = (Map<?, ?>) list.get(i);
			 String caseId = (String) map.get("case_id");
			 SQL sql2 =SQL.begin().sql("update Parallel_Records set type='3' where proc_inst_id=? and case_id=?",procInstId, caseId).end();
				JdbcTemplateEx.getInstance().update(sql2);
		}
		this.setTransientVar("redirect","/base/SMETaskQuery/SMEBatchParallelCollApprove.jsp?objectName=SMEParallelCollApprove&objectEvent=Refresh&procInstId="+procInstId);
		return finish();
	}
	
	public Object actRefresh() {
		
		String procInstId = request("procInstId").stringValue();
		WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procInstId);
		SQL hql = SQL.begin().sql("from ParallelRecords where ")
					.sql(" procInstId=?",procInstId).end();
		
		//根据type和procInstId查询并行催收记录
		
		List<?> prList = (List<?>)HibernateTemplateEx.getInstance().findByHQL(hql);
		List<?> traceList = ProcessRuntimeService.getInstance().getTraceListByProcInstId(procInstId);
		List<String> contractNoList = new ArrayList<String>();
		for (int i = 0; i < prList.size(); i++) {
			ParallelRecords parallelRecord = (ParallelRecords) prList.get(i);
			CaseSumNew caseSumNew = (CaseSumNew) HibernateTemplateEx.getInstance().get(CaseSumNew.class, parallelRecord.getCaseId());
			contractNoList.add(caseSumNew.getContractNo());
		}
		this.setTransientVar("procInst", procInst);
		this.setTransientVar("prList", prList);
		this.setTransientVar("traceList", traceList);
		this.setTransientVar("contractNoList", contractNoList);
		ParallelRecords parallelRecord = (ParallelRecords) prList.get(0);
		this.setTransientVar("parallelRecord", parallelRecord);
		String catId = parallelRecord.getNewCategoryId();
		String positionId = parallelRecord.getNewPositionId();
		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
		Position position = (Position)HibernateTemplateEx.getInstance().get(Position.class, positionId);
		this.setTransientVar("selCategoryName", taskCategory.getTaskCategoryNameCn());
		this.setTransientVar("selPositionName", position.getPositionNameI18N());
		//当前案件的所有任务所处阶段\所处任务队列
		
		String caseTypesSql="select tct.case_type_id,tct.case_type_name_cn,trt.task_category_name from th_case_type tct,th_ru_task  trt,th_task_category ttc " +
				"where tct.case_type_id=ttc.case_type_id and trt.task_category_id=ttc.task_category_id and trt.closed_time is null ";
		List<?> caseTypesList = JdbcTemplateEx.getInstance().find(SQL.begin().sql(caseTypesSql).end());
		Map casetypesMap=(Map) caseTypesList.get(0);
		StringBuffer caseTypesBuff = new StringBuffer();
		String caseTypeNameCn=(String) casetypesMap.get("case_type_name_cn");
		String taskCategoryName=(String) casetypesMap.get("task_category_name");
		caseTypesBuff.append(caseTypeNameCn+"/"+taskCategoryName+"；");
		
		String caseTypes=caseTypesBuff.toString();
		this.setTransientVar("caseTypes", caseTypes);
		
		return finish();
	}
	
	/**
	 * 并行操作记录保存
	 */
	private  void updateParallelRecords(String caseId,String procInstId,String oldCasetype,String newCasetype,String newCategoryId,String newPositionId,String newUserId,String parallelUser,Timestamp parallelTime,String memo, String type){
		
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
		HibernateTemplateEx.getInstance().update(pr);
		HibernateTemplateEx.getInstance().flush();
	}
	
}
