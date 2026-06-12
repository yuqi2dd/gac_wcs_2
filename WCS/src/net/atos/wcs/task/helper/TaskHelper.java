package net.atos.wcs.task.helper;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.csuserarea.CsUserArea;
import net.atos.wcs.entity.parallelRecords.ParallelRecords;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.entity.transOutsocInfo.TransOutsocInfoRecord;
import net.atos.wcs.etconfig.EtChargeUtils;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.assign.AssignResult;
import net.atos.wcs.task.assign.TaskAssignDepressedMananger;
import net.atos.wcs.task.runtime.TaskEngineFactory;

import org.apache.commons.lang.StringUtils;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class TaskHelper {


	private final static Logger logger = LoggerFactory.getLogger(TaskHelper.class);
	public static void transferToSkip(String taskId, String currUserId, Date lastUpdateTime){
		
		final RuTask originalTask = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
		final TaskCategory fromTaskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, originalTask.getTaskCategoryId());
		
		String skipTraceCategoryId = TaskConstant.SKIP_TRACE_CATEGORY;
		TaskCategory  targetTaskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, skipTraceCategoryId);
		
		AssignResult assignee = TaskAssignDepressedMananger.assign(null,targetTaskCategory, false);
		
		if(assignee.getPositionId() == null){
			throw Exceptions.code("ASSIGNED_POSITION_EMPTY").param(targetTaskCategory.getTaskCategoryId());
		}
		String method = targetTaskCategory.getAssignMethod();
		if(method.equals("USER")){
			if(assignee.getUserId() == null)
				throw Exceptions.code("ASSIGNED_USER_EMPTY").param(targetTaskCategory.getTaskCategoryId()).param(assignee.getPositionId());
			
		}
		final Date dueDate = null;
		TaskEngineFactory.transferCase(originalTask, targetTaskCategory, 
				fromTaskCategory, currUserId, assignee.getPositionId(), assignee.getUserId(), 
				lastUpdateTime,dueDate);
		
	}
	
	public static void batchReassign(List<String> taskIdList,final String currentUserId, final String targetPositionId,final String targetUserId){
		//SQL sql = SQL.begin().sql("select o from RuTask o where o.taskId").in(taskIdList).end();
		//final List<?> taskList = HibernateTemplateEx.getInstance().findByHQL(sql);
		final Date dueTime = null;
		final List<RuTask> taskList = new ArrayList<RuTask>();
		for (Iterator<String> iterator = taskIdList.iterator(); iterator.hasNext();) {
			String taskId = (String) iterator.next();
			RuTask task = (RuTask) EntityManager.get(RuTask.class, taskId);
			if (task == null)
				continue;
			taskList.add(task);
		}
		
		SQL sql2 = new SQL("select o from TaskCategory o");
		List<?> categoryList = HibernateTemplateEx.getInstance().findByHQL(sql2);
		final Map<String, TaskCategory> categoryMap = new HashMap<String, TaskCategory>();
		for(Iterator<?> it=categoryList.iterator();it.hasNext();){
			TaskCategory cat = (TaskCategory)it.next();
			categoryMap.put(cat.getTaskCategoryId(), cat);
		}
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				
				for(Iterator<RuTask> it=taskList.iterator();it.hasNext();){
					RuTask task = it.next();
					TaskCategory category = categoryMap.get(task.getTaskCategoryId());
					
					TaskEngineFactory.transferCase(task, category, category, currentUserId, targetPositionId, targetUserId, task.getLastUpdateTime(),dueTime);
				}
				return null;
			} 
		});
		
	}
	
	public static void batchTransferCategory(final List<String> taskList,final String isSameCasetype,String targetCategoryId, final String currentUserId, final String targetPositionId,final String targetUserId,final Date dueTime){
//		SQL sql = SQL.begin().sql("select o from RuTask o where o.taskId ").in(taskIdList).end();
//		final List<?> taskList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		SQL sql2 = new SQL("select o from TaskCategory o");
		List<?> categoryList = HibernateTemplateEx.getInstance().findByHQL(sql2);
		final Map<String, TaskCategory> categoryMap = new HashMap<String, TaskCategory>();
		for(Iterator<?> it=categoryList.iterator();it.hasNext();){
			TaskCategory cat = (TaskCategory)it.next();
			categoryMap.put(cat.getTaskCategoryId(), cat);
		}
		final TaskCategory targetCategory = categoryMap.get(targetCategoryId);
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
					for(Iterator<?> it=taskList.iterator();it.hasNext();){
						RuTask task = (RuTask)it.next();
						TaskCategory fromCategory = categoryMap.get(task.getTaskCategoryId());

						TaskEngineFactory.transferCase(task, targetCategory, fromCategory, currentUserId, targetPositionId, targetUserId, task.getLastUpdateTime(),dueTime);
						if(isSameCasetype.equals("N"))//判断是否在转队列的同时是否转了阶段,"N"表示转阶段。
							new StageTransferHelper().addRecords(task,targetCategory.getTaskCategoryId());//转阶段的话需要记录当前任务
							//手动转核销记录状态
							try{
								CaseSumNew  caseSum = (CaseSumNew) EntityManager.get(CaseSumNew.class, task.getCaseId());
								CaseOperateHandler. updateManWriteOffFlag(caseSum,"W");
							}catch(Exception e){
								throw Exceptions.code("CASE_NULL").param("NULL");
							}
				}
				return null;
			}
		});
	}
	/*获取提前结清金额
	 * */
	public static BigDecimal getEtAmt(CaseSumNew caseSum){
		BigDecimal ETAmt = new BigDecimal(0);
		BigDecimal totalOdAmt = new BigDecimal(0);
		BigDecimal preInterest = TaskHelper.getPreInterest(caseSum);;
		BigDecimal eTCharge = TaskHelper.getEtCharge(caseSum);
		BigDecimal unduePrincipalAmt = new BigDecimal(0);
		BigDecimal unallocatedAmt = getUnallocatedAmt(caseSum);
		//totalOdAmt
		if(caseSum.getTotalOdAmt()!=null){
			totalOdAmt=caseSum.getTotalOdAmt();
		}
		if(caseSum.getUnduePrincipalAmt()!=null){
			unduePrincipalAmt=caseSum.getUnduePrincipalAmt();
		}
		ETAmt=eTCharge.add(preInterest).add(totalOdAmt).add(unduePrincipalAmt).subtract(unallocatedAmt);
		return ETAmt;
	}
	/*获取提前结清金额
	 * */
	public static BigDecimal getContractEtAmt(ContractSum caseSum){
		BigDecimal ETAmt = new BigDecimal(0);
		BigDecimal totalOdAmt = new BigDecimal(0);
		BigDecimal preInterest = TaskHelper.getContractPreInterest(caseSum);;
		BigDecimal eTCharge = TaskHelper.getContractEtCharge(caseSum);
		BigDecimal unduePrincipalAmt = new BigDecimal(0);
		BigDecimal unallocatedAmt = getContractUnallocatedAmt(caseSum);
		//totalOdAmt
		if(caseSum.getTotalOdAmt()!=null){
			totalOdAmt=caseSum.getTotalOdAmt();
		}
		if(caseSum.getUnduePrincipalAmt()!=null){
			unduePrincipalAmt=caseSum.getUnduePrincipalAmt();
		}
		ETAmt=eTCharge.add(preInterest).add(totalOdAmt).add(unduePrincipalAmt).subtract(unallocatedAmt);
		return ETAmt;
	}
	/*获取待分配金额
	 * */
	public static BigDecimal getContractUnallocatedAmt(ContractSum caseSum){
		BigDecimal unallocatedAmt = new BigDecimal(0);
		//unallocatedAmt     UCR2需求中， ET金额逻辑变更，其中重新确认了待分配金额取值
		SQL unallocatedAmtSql = SQL.begin().sql("select sum(rp.unallocated_amt) as unallocatedAmt from receivable_paid rp,cm_case_sum c where NVL(RECEIPT_STS, 'XXXXX') <> upper('C')  ")
				.sql("AND NVL(RECEIPT_TYP, 'XXXXX') NOT IN ('7') ")
				.sql("and ((RECEIPT_TYP in ('R','E') AND CONTRACT_REFERENCE_ID =c.contract_id) OR (RECEIPT_TYP NOT in ('R','E') AND  rp.CONTRACT_ID = c.contract_id ))")
				.sql("and c.contract_id=?", caseSum.getContractId())
				.end();
		Map unallocatedAmtMap = JdbcTemplateEx.getInstance().findFirst(unallocatedAmtSql);
		if (unallocatedAmtMap != null) {
			unallocatedAmt= (BigDecimal) unallocatedAmtMap.get("unallocatedAmt");
			if(unallocatedAmt!=null){
				unallocatedAmt=unallocatedAmt.setScale(2, BigDecimal.ROUND_HALF_UP);
			}else{
				 unallocatedAmt = new BigDecimal(0);
			}
		}
		return 	unallocatedAmt;	
		
	}
	/*获取待分配金额
	 * */
	public static BigDecimal getUnallocatedAmt(CaseSumNew caseSum){
		BigDecimal unallocatedAmt = new BigDecimal(0);
		//unallocatedAmt     UCR2需求中， ET金额逻辑变更，其中重新确认了待分配金额取值
		SQL unallocatedAmtSql = SQL.begin().sql("select sum(rp.unallocated_amt) as unallocatedAmt from receivable_paid rp,cm_case_sum c where NVL(RECEIPT_STS, 'XXXXX') <> upper('C')  ")
				.sql("AND NVL(RECEIPT_TYP, 'XXXXX') NOT IN ('7') ")
				.sql("and ((RECEIPT_TYP in ('R','E') AND CONTRACT_REFERENCE_ID =c.contract_id) OR (RECEIPT_TYP NOT in ('R','E') AND  rp.CONTRACT_ID = c.contract_id ))")
				.sql("and c.contract_id=?", caseSum.getContractId())
				.end();
		Map unallocatedAmtMap = JdbcTemplateEx.getInstance().findFirst(unallocatedAmtSql);
		if (unallocatedAmtMap != null) {
			unallocatedAmt= (BigDecimal) unallocatedAmtMap.get("unallocatedAmt");
			if(unallocatedAmt!=null){
				unallocatedAmt=unallocatedAmt.setScale(2, BigDecimal.ROUND_HALF_UP);
			}else{
				 unallocatedAmt = new BigDecimal(0);
			}
		}
		return 	unallocatedAmt;	
		
	}
	
	/*获取次期利息
	 * */
	public static BigDecimal getPreInterest(CaseSumNew caseSum){
		BigDecimal preInterest = new BigDecimal(0);
		String businessDate = DateUtils.getBusinessDate("dd","0001");
		if(caseSum.getCurrRentalId()!=null){
			SQL preInterestSql = SQL.begin().sql("SELECT interest_amt amt")
					.sql(" FROM rental_amortization_schedule ras")
					.sql(" WHERE ras.contract_id=?", caseSum.getContractId())
					.sql(" and ras.rental_id=?",caseSum.getCurrRentalId()).end();
			if(StringUtils.isNotBlank(caseSum.getPaymentDD()) && Integer.parseInt(businessDate)==Integer.parseInt(caseSum.getPaymentDD())){
				preInterestSql = SQL.begin().sql("SELECT interest_amt amt")
						.sql(" FROM rental_amortization_schedule ras")
						.sql(" WHERE ras.contract_id=?", caseSum.getContractId())
						.sql(" and ras.rental_id=?",caseSum.getCurrRentalId()+1).end();
			}
			Map preInterestMap = JdbcTemplateEx.getInstance().findFirst(preInterestSql);
			
			if (preInterestMap != null) {
				preInterest= (BigDecimal) preInterestMap.get("amt");
			}
		}
		return preInterest;
	}
	/*获取次期利息
	 * */
	public static BigDecimal getContractPreInterest(ContractSum SMEcaseSum){
		BigDecimal preInterest = new BigDecimal(0);
		String businessDate = DateUtils.getBusinessDate("dd","0001");
		if(SMEcaseSum.getCurrRentalId()!=null){
			SQL preInterestSql = SQL.begin().sql("SELECT interest_amt amt")
					.sql(" FROM rental_amortization_schedule ras")
					.sql(" WHERE ras.contract_id=?", SMEcaseSum.getContractId())
					.sql(" and ras.rental_id=?",SMEcaseSum.getCurrRentalId()).end();
			if(StringUtils.isNotBlank(SMEcaseSum.getPaymentDD()) && Integer.parseInt(businessDate)==Integer.parseInt(SMEcaseSum.getPaymentDD())){
				preInterestSql = SQL.begin().sql("SELECT interest_amt amt")
						.sql(" FROM rental_amortization_schedule ras")
						.sql(" WHERE ras.contract_id=?", SMEcaseSum.getContractId())
						.sql(" and ras.rental_id=?",SMEcaseSum.getCurrRentalId()+1).end();
			}
			Map preInterestMap = JdbcTemplateEx.getInstance().findFirst(preInterestSql);
			
			if (preInterestMap != null) {
				preInterest= (BigDecimal) preInterestMap.get("amt");
			}
		}
		return preInterest;
	}
	
	/*
	 * 零售合同
	 * 获取提前还款补偿金
	 * */
	public static BigDecimal getEtCharge(CaseSumNew caseSum){
		ContractSum contractSum = ContractSumHander.getInstance().getContractSumById(caseSum.getContractId()+"");
		return contractSum.getEtCharge()==null ? new BigDecimal(0) : contractSum.getEtCharge();
	}
	/*
	 * 机构贷合同
	 * 获取提前还款补偿金
	 * */
	public static BigDecimal getContractEtCharge(ContractSum SMEcaseSum){
		return SMEcaseSum.getEtCharge()==null ? new BigDecimal(0) : SMEcaseSum.getEtCharge();
	}

	/*
	 * 零售合同
	 * 获取提前还款补偿金-参考
	 * */
	public static BigDecimal getEtCharge_Refer(CaseSumNew caseSum){
		return ContractSumHander.getInstance().getContractSumById(caseSum.getContractId()+"").getEtChargeRefer();
	}
	/*
	 * 机构贷合同
	 * 获取提前还款补偿金-参考
	 * */
	public static BigDecimal getContractEtCharge_Refer(ContractSum SMEcaseSum){
		return SMEcaseSum.getEtChargeRefer();
	}

	/*
	 * 任务转入信息修复复核队列
	 * 通过队列用户关系找岗位
	 * */
	public static void outSourceCaseReasign(String taskId) {
		// 任务分配到信息修复复核岗
		RuTask task = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
		
		String userId = null;
		String positionId = null;
		SQL sql = SQL.begin().sql("select tp.position_id,sp.user_id from th_task_category_position tp ,sm_user_position sp,PM_TRANSOUT_RECORD ptr where tp.position_id = sp.position_id and tp.task_category_id = ? and ptr.case_id = ? and ptr.user_id = sp.user_id  order by ptr.CREATE_DATE desc", TaskConstant.INFO_REVI_CATEGORY,task.getCaseId()).end();
		Map l =JdbcTemplateEx.getInstance().findFirst(sql);
				//find(sql);
		if(l!=null&&!l.isEmpty()){
			positionId = l.get("position_id").toString();
			userId =  l.get("user_id").toString();
		}
		if(userId == null||positionId == null){
			//如果找到的用户或者岗位为空，则选择默认配置
			SQL sql1 = SQL.begin().sql("select tp.position_id,sp.user_id from th_task_category_position tp ,sm_user_position sp,SM_SYSTEM_PARAM sp where tp.position_id = sp.position_id and tp.task_category_id = 'INFO_REVI' and sp.user_id = sp.PARAM_VALUE  and sp.ORG_ID ='ALL' and sp.task_type_id='ALL' and sp.param_name ='INFO_REVI_USERID' " ).end();
			Map m = JdbcTemplateEx.getInstance().findFirst(sql1);
			if(m!=null&&!m.isEmpty()){
				positionId = m.get("position_id").toString();
				userId =  m.get("user_id").toString();
			}
		}
		if(userId == null||positionId == null){
			throw Exceptions.code("ASSIGNED_USER_EMPTY").param(task.getCaseId()).param( TaskConstant.INFO_REVI_CATEGORY).param(userId==null?"userId为空":"").param(positionId==null?"positionId为空":"");
		}
		TaskCategory targetTaskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class,  TaskConstant.INFO_REVI_CATEGORY);
		TaskCategory fromTaskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, task.getTaskCategoryId());

		TaskEngineFactory.transferCase(task, targetTaskCategory, fromTaskCategory, "admin", positionId, userId, task.getLastUpdateTime(),"");
		
	}
	
	/**
	 * 并行操作记录保存
	 */
	public static  void saveParallelRecords(String caseId,String oldCasetype,String newCasetype,String newCategoryId,String newPositionId,String newUserId,String parallelUser,Timestamp parallelTime,String memo){
		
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
	
	public static void saveTransOutsocInfoRecord(String caseId,String contractNo,String taskId,String taskCategoryId,String positionId,String userId){
		TransOutsocInfoRecord r = new TransOutsocInfoRecord();
		r.setCaseId(caseId);
		r.setTaskId(taskId);
		r.setTaskCategoryId(taskCategoryId);
		r.setContractNo(contractNo);
		r.setPositionId(positionId);
		r.setUserId(userId);
		r.setCreateDate(DateUtils.getBusinessDate("0001"));
		HibernateTemplateEx.getInstance().save(r);
		HibernateTemplateEx.getInstance().flush();
		 
	}

	public static void reAssignPosition(CaseSumNew csn){
		SQL sql = SQL.begin().sql("select o from RuTask o where o.taskCategoryId='PRE_OUTSOC' and o.closedTime is null and o.caseId=? order by o.createTime desc ",csn.getCaseId()).end();
		List<RuTask> taskList = HibernateTemplateEx.getInstance().findByHQL(sql);
		if(taskList != null && taskList.size()>0){
			RuTask ruTask = taskList.get(0);
			TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, "PRE_OUTSOC");
			SQL sql3 = SQL.begin().sql("select o from CsUserArea o where  o.id.type ='N' and o.id.outsourceLitigaFlag = ? and o.id.areaCode=?",csn.getOutsourceLitigaFlag(),csn.getRegionCde())
					.sql(" and o.id.taskCategory=?",taskCategory.getCaseTypeId()).end();
			List<?> cs = HibernateTemplateEx.getInstance().findByHQL(sql3);
			if(cs.size() > 0) {
				CsUserArea csUser = (CsUserArea) cs.get(0);
				if(!ruTask.getPositionId().equals(csUser.getId().getPositionId())){
					Date dueTime = null;
					TaskEngineFactory.transferCase(ruTask, taskCategory, taskCategory, "SYSTEM", csUser.getId().getPositionId(), null, ruTask.getLastUpdateTime(),dueTime);
				}
			}

		}

	}
}
