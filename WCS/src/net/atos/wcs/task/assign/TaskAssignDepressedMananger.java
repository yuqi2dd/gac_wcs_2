package net.atos.wcs.task.assign;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.atos.batch.ApplicationInstance;

import net.atos.wcs.CommonUtils;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.csuserarea.CsUserArea;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.taskstat.AbstractTaskCountCollector;
import net.atos.wcs.taskstat.TaskDataStatManager;
import net.atos.wcs.taskstat.collector.PositionTaskCountCollector;
import net.atos.wcs.taskstat.collector.PreAssignTempCollector;
import net.atos.wcs.taskstat.collector.UserTaskCountCollector;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * 
 * @author 
 *
 */
public class TaskAssignDepressedMananger {
	
	private static Map<String, List<CandidatePositionEntry>> cachedPositionMap;
	private static Map<String, List<CandidateUserEntry>> cachedUserMap;
	
	private PreAssignTempCollector tempPositionCollector;
	private PreAssignTempCollector tempUserCollector;
	
	
	public static Map<String, List<CandidatePositionEntry>> getCachedPositionMap() {
		return cachedPositionMap;
	}
	public static void setCachedPositionMap(
			Map<String, List<CandidatePositionEntry>> cachedPositionMap) {
		TaskAssignDepressedMananger.cachedPositionMap = cachedPositionMap;
	}
	public static Map<String, List<CandidateUserEntry>> getCachedUserMap() {
		return cachedUserMap;
	}
	public static void setCachedUserMap(
			Map<String, List<CandidateUserEntry>> cachedUserMap) {
		TaskAssignDepressedMananger.cachedUserMap = cachedUserMap;
	}

	public PreAssignTempCollector getTempPositionCollector() {
		return tempPositionCollector;
	}
	public void setTempPositionCollector(
			PreAssignTempCollector tempPositionCollector) {
		this.tempPositionCollector = tempPositionCollector;
	}
	public PreAssignTempCollector getTempUserCollector() {
		return tempUserCollector;
	}
	public void setTempUserCollector(PreAssignTempCollector tempUserCollector) {
		this.tempUserCollector = tempUserCollector;
	}
	
	public synchronized static void clearCachedData(){
		if(cachedPositionMap != null){
			cachedPositionMap.clear();
			cachedPositionMap = null;
		}
		if(cachedUserMap != null){
			cachedUserMap.clear();
			cachedUserMap = null;
		}
	}
	public synchronized static void cacheData4Batch(){
		if(cachedPositionMap == null){
			cachedPositionMap = new HashMap<String, List<CandidatePositionEntry>>();
			
			SQL sql = SQL.begin().sql("select task_category_id CATID, position_id POSID, POWER from th_task_category_position").end();
			List<?> list = JdbcTemplateEx.getInstance().find(sql);
			
			Map<String,String> positionIdMap = new HashMap<String, String>();
			
			for(Iterator<?> it=list.iterator();it.hasNext();){
				Map m = (Map)it.next();
				String categoryId = (String)m.get("CATID");
				String positionId = (String)m.get("POSID");
				java.math.BigDecimal power = (java.math.BigDecimal)m.get("POWER");
				
				List<CandidatePositionEntry> om = cachedPositionMap.get(categoryId);
				if(om == null){
					om = new ArrayList<CandidatePositionEntry>();
					cachedPositionMap.put(categoryId, om);
				}
				CandidatePositionEntry ccp = new CandidatePositionEntry();
				ccp.setPositionId(positionId);
				if(power == null)
					ccp.setPower(0);
				else
					ccp.setPower(power.intValue());
				om.add(ccp);
				
				positionIdMap.put(positionId, positionId);
			}
			
			cachedUserMap = new HashMap<String, List<CandidateUserEntry>>();
			sql = SQL.begin().sql("select sp.user_id USERID, sp.position_id POSID, sp.POWER from sm_user_position sp,sm_user su where sp.user_id=su.user_id and (su.is_entrustment='N' or is_entrustment is null) ").end();
				 //and sp.position_id.in(positionIdMap.values())
			List<?> userList = JdbcTemplateEx.getInstance().find(sql);
			
			for(Iterator<?> it=userList.iterator();it.hasNext();){
				Map m = (Map)it.next();
				String userId = (String)m.get("USERID");
				String positionId = (String)m.get("POSID");
				java.math.BigDecimal power = (java.math.BigDecimal)m.get("POWER");
				
				List<CandidateUserEntry> um = cachedUserMap.get(positionId);
				if(um == null){
					um = new ArrayList<CandidateUserEntry>();
					cachedUserMap.put(positionId, um);
				}
				CandidateUserEntry cpu = new CandidateUserEntry();
				cpu.setUserId(userId);
				if(power == null)
					cpu.setPower(0);
				else
					cpu.setPower(power.intValue());
				um.add(cpu);
			}
			
		}
	}

	/**
	 * 确认案件处理人
	 * @param casesum 需要由城市确定派案岗位时需传入该参数
	 * @param taskCategory
	 * @param userCacheFlag
	 * @return
	 */
	public static AssignResult assign(CaseSumNew casesum, TaskCategory taskCategory, boolean userCacheFlag){

		AssignResult assignee = new AssignResult();
		assignee.setCategoryId(taskCategory.getTaskCategoryId());
		
		String strategy = taskCategory.getAssignStrategy();
		IAssigneeDecider decider;
		if(CommonUtils.isWebApp()){
		   decider = (IAssigneeDecider)BeanLoader.getBean(strategy);
		}
		else{
		  decider = (IAssigneeDecider)ApplicationInstance.ctx.getBean(strategy);
		}
		
		// Decide positionId
		AbstractTaskCountCollector positionTaskCollector = TaskDataStatManager.getInstance()
			.getCollector(PositionTaskCountCollector.class);
		List<CandidatePositionEntry> candidatePositions = getCandidatePosition(casesum,taskCategory, userCacheFlag);
		String positionId = decider.decidePosition(positionTaskCollector, candidatePositions);
		
		if(positionId == null){
			//positionId = "NOTMATCH_P";
			//assignee.setPositionId(positionId);
			return assignee;
		}
		assignee.setPositionId(positionId);
		
		//Decide userId if necessary
		String method = taskCategory.getAssignMethod();
		if(method.equals("USER")){
			// 将 PositionTaskCountCollector 更改为 UserTaskCountCollector
			// modify by liyuntian @2014/7/9
			AbstractTaskCountCollector userTaskCollector = TaskDataStatManager.getInstance()
				.getCollector(UserTaskCountCollector.class);
			List<CandidateUserEntry> candidateUsers = getCandidateUser(positionId, userCacheFlag);
			String userId = decider.decideUser(userTaskCollector, candidateUsers);
			//if(userId == null)
			//	throw Exceptions.code("ASSIGNED_USER_EMPTY").param(taskCategory.getTaskCategoryId()).param(positionId);
			assignee.setUserId(userId);
		}
		
		return assignee;
	}
	
	public AssignResult preAssign(CaseSumNew caseSum, TaskCategory taskCategory, boolean userCacheFlag){

		AssignResult assignee = new AssignResult();
		assignee.setCategoryId(taskCategory.getTaskCategoryId());
		
		String strategy = taskCategory.getAssignStrategy();
		
		IAssigneeDecider decider = (IAssigneeDecider)BeanLoader.getBean(strategy);
		
		// Decide positionId
		AbstractTaskCountCollector positionTaskCollector = this.tempPositionCollector;
		List<CandidatePositionEntry> candidatePositions = getCandidatePosition(caseSum,taskCategory, userCacheFlag);
		String positionId = decider.decidePosition(positionTaskCollector, candidatePositions);
		
		if(positionId == null){
			//positionId = "NOTMATCH_P";
			//assignee.setPositionId(positionId);
			return assignee;
		}
		assignee.setPositionId(positionId);
		
		//Decide userId if necessary
		String method = taskCategory.getAssignMethod();
		if(method.equals("USER")){
			AbstractTaskCountCollector userTaskCollector = this.tempUserCollector;
			List<CandidateUserEntry> candidateUsers = getCandidateUser(positionId, userCacheFlag);
			String userId = decider.decideUser(userTaskCollector, candidateUsers);
			if(userId == null)
				throw Exceptions.code("ASSIGNED_USER_EMPTY").param(taskCategory.getTaskCategoryId()).param(positionId);
			assignee.setUserId(userId);
			//count++ 
			userTaskCollector.add(assignee.getUserId(), assignee.getCategoryId());
		}
		//count++
		positionTaskCollector.add(assignee.getPositionId(), assignee.getCategoryId());
		return assignee;
	}
	
	private static List<CandidatePositionEntry> getCandidatePosition(CaseSumNew caseSum, TaskCategory category, boolean userCacheFlag){
		if( category.getTaskCategoryId().equals(TaskConstant.CFV_FIELD_CATEGORY)
				||category.getTaskCategoryId().equals(TaskConstant.CFV_CONTROLLER_CATEGORY)
				||category.getTaskCategoryId().equals(TaskConstant.CFV_F_M2_CATEGORY)
		){
//				||category.getTaskCategoryId().equals(TaskConstant.SME_FIELD_CATEGORY)
			
			SqlBuilder sb = SQL.begin().sql("select position_id POSID, POWER from ct_field_city where city_cde=?",caseSum.getCityCde());
			if(category.getTaskCategoryId().equals(TaskConstant.CFV_FIELD_CATEGORY)
					||category.getTaskCategoryId().equals(TaskConstant.CFV_F_M2_CATEGORY))
				sb.sql(" and IS_CONTROLLER=?","N");
			else
				sb.sql(" and IS_CONTROLLER=?","Y");
				
			SQL sql = sb.end();
			
			List<?> list = JdbcTemplateEx.getInstance().find(sql);
			
			List<CandidatePositionEntry> positionEntryList = new ArrayList<CandidatePositionEntry>();
			
			for(Iterator<?> it=list.iterator();it.hasNext();){
				Map m = (Map)it.next();
				String positionId = (String)m.get("POSID");
				java.math.BigDecimal power = (java.math.BigDecimal)m.get("POWER");
				
				CandidatePositionEntry ccp = new CandidatePositionEntry();
				ccp.setPositionId(positionId);
				if(power == null)
					ccp.setPower(0);
				else
					ccp.setPower(power.intValue());
				
				positionEntryList.add(ccp);
			}
			return positionEntryList;
		}else if(StringUtils.equals(category.getTaskCategoryId(), TaskConstant.OUTSRC_CLS_CATEGORY)){// 外包关闭队列
			List<CandidatePositionEntry> positionEntryList = new ArrayList<CandidatePositionEntry>();
			SQL sql = SQL.begin().sql("select o from CsUserArea o where o.id.type ='N' and o.id.areaCode=?",caseSum.getRegionCde())
				.sql(" and o.id.taskCategory=?",category.getCaseTypeId()).end();
			List<?> cs = HibernateTemplateEx.getInstance().findByHQL(sql);
			if(cs.size() > 0){
				CsUserArea csUser = (CsUserArea)cs.get(0);
				CandidatePositionEntry ccp = new CandidatePositionEntry();
				ccp.setPositionId(csUser.getId().getPositionId());
				ccp.setPower(1);
				
				positionEntryList.add(ccp);
			}
			return positionEntryList;
		}else if(category.getCaseTypeId().equals(TaskConstant.CASE_TYPE_OUTSRC)
				&& !category.getTaskCategoryId().equals(TaskConstant.PRE_OUTSOURCE_CATEGORY)&& !category.getTaskCategoryId().equals(TaskConstant.OUT_PRE_SME_CATEGORY)){
			SQL sql = SQL.begin().sql("select position_id POSID, power_one ONE,power_two TWO,power_thr THR,power_four FOUR,power_five FIVE,power_six SIX,power_seven SEVEN,power_eight EIGHT from ct_outsource_city where city_cde=?",caseSum.getCityCde()).end();
			
			List<?> list = JdbcTemplateEx.getInstance().find(sql);
			
			List<CandidatePositionEntry> positionEntryList = new ArrayList<CandidatePositionEntry>();
			
			for(Iterator<?> it=list.iterator();it.hasNext();){
				Map m = (Map)it.next();
				String positionId = (String)m.get("POSID");
				java.math.BigDecimal power = null;
				if(category.getHand().equals("1"))
					power = (java.math.BigDecimal)m.get("ONE");
				else if(category.getHand().equals("2"))
					power = (java.math.BigDecimal)m.get("TWO");
				else if(category.getHand().equals("3"))
					power = (java.math.BigDecimal)m.get("THR");
				else if(category.getHand().equals("4"))
					power = (java.math.BigDecimal)m.get("FOUR");
				else if(category.getHand().equals("5"))
					power = (java.math.BigDecimal)m.get("FIVE");
				else if(category.getHand().equals("6"))
					power = (java.math.BigDecimal)m.get("SIX");
				else if(category.getHand().equals("7"))
					power = (java.math.BigDecimal)m.get("SEVEN");
				else if(category.getHand().equals("8"))
					power = (java.math.BigDecimal)m.get("EIGHT");
				
				CandidatePositionEntry ccp = new CandidatePositionEntry();
				ccp.setPositionId(positionId);
				if(power == null)
					ccp.setPower(0);
				else
					ccp.setPower(power.intValue());
				
				positionEntryList.add(ccp);
			}
			return positionEntryList;
		}else if(category.getTaskCategoryId().equals(TaskConstant.OUT_PRE_SME_CATEGORY)
			||category.getTaskCategoryId().equals(TaskConstant.OUTSME_CLS_CATEGORY)
			||category.getTaskCategoryId().equals(TaskConstant.LIT_SMECLO_CATEGORY)
			||category.getTaskCategoryId().equals(TaskConstant.SME_REPOSS_CATEGORY)
		//	||category.getTaskCategoryId().equals(TaskConstant.CAR_PROCESS_CATEGORY_HI)
			||category.getTaskCategoryId().equals(TaskConstant.SKIP_SME_CATEGORY)
			||category.getTaskCategoryId().equals(TaskConstant.PRE_SME_INF_CATEGORY)
			){
			
			List<CandidatePositionEntry> positionEntryList = new ArrayList<CandidatePositionEntry>();
			SQL sql = SQL.begin().sql("select o from CsUserArea o where  o.id.type ='Y' and o.id.areaCode=?",caseSum.getRegionCde())
				.sql(" and o.id.taskCategory=?",category.getCaseTypeId()).end();
			
			if(category.getTaskCategoryId().equals(TaskConstant.PRE_SME_INF_CATEGORY)){//外包信息修复队列
				sql = SQL.begin().sql("select o from CsUserArea o where  o.id.type ='Y' and  o.id.areaCode=?",caseSum.getRegionCde())
						.sql(" and o.id.taskCategory=?","INF_REPAIR_OUT").end();
			}
			List<?> cs = HibernateTemplateEx.getInstance().findByHQL(sql);
			if(cs.size() > 0){
				CsUserArea csUser = (CsUserArea)cs.get(0);
				CandidatePositionEntry ccp = new CandidatePositionEntry();
				ccp.setPositionId(csUser.getId().getPositionId());
				ccp.setPower(1);
				
				positionEntryList.add(ccp);
			}
			return positionEntryList;
		}else if(category.getTaskCategoryId().equals(TaskConstant.PRE_OUTSOURCE_CATEGORY)
				||category.getTaskCategoryId().equals(TaskConstant.PRE_LITIGAT_CATEGORY)
				||category.getTaskCategoryId().equals(TaskConstant.LITIGA_CLOSE_CATEGORY)
				||category.getTaskCategoryId().equals(TaskConstant.CAR_PROCESS_CATEGORY_LO)
				||category.getTaskCategoryId().equals(TaskConstant.CAR_PROCESS_CATEGORY_HI)
				||category.getTaskCategoryId().equals(TaskConstant.INF_REPAIR_PRE_OUT_CATEGORY)){
				
				List<CandidatePositionEntry> positionEntryList = new ArrayList<CandidatePositionEntry>();
				SQL sql = SQL.begin().sql("select o from CsUserArea o where  o.id.type ='N' and o.id.areaCode=?",caseSum.getRegionCde())
					.sql(" and o.id.taskCategory=?",category.getCaseTypeId()).end();
				
				if(category.getTaskCategoryId().equals(TaskConstant.INF_REPAIR_PRE_OUT_CATEGORY)){//外包信息修复队列
					sql = SQL.begin().sql("select o from CsUserArea o where  o.id.type ='N' and  o.id.areaCode=?",caseSum.getRegionCde())
							.sql(" and o.id.taskCategory=?","INF_REPAIR_OUT").end();
				}
				if(category.getTaskCategoryId().equals(TaskConstant.PRE_OUTSOURCE_CATEGORY)){//待外包队列
					sql = SQL.begin().sql("select o from CsUserArea o where  o.id.type ='N' and o.id.areaCode=? and o.id.outsourceLitigaFlag = ?",caseSum.getRegionCde(),caseSum.getOutsourceLitigaFlag())
							.sql(" and o.id.taskCategory=?",category.getCaseTypeId()).end();
				}
				List<?> cs = HibernateTemplateEx.getInstance().findByHQL(sql);
				if(cs.size() > 0){
					CsUserArea csUser = (CsUserArea)cs.get(0);
					CandidatePositionEntry ccp = new CandidatePositionEntry();
					ccp.setPositionId(csUser.getId().getPositionId());
					ccp.setPower(1);
					
					positionEntryList.add(ccp);
				}
				return positionEntryList;
		}else if(userCacheFlag){
			return cachedPositionMap.get(category.getTaskCategoryId());
		}else{
			SQL sql = SQL.begin().sql("select position_id POSID, POWER from th_task_category_position where task_category_id=?", category.getTaskCategoryId()).end();
			List<?> list = JdbcTemplateEx.getInstance().find(sql);
			
			List<CandidatePositionEntry> positionEntryList = new ArrayList<CandidatePositionEntry>();
			
			for(Iterator<?> it=list.iterator();it.hasNext();){
				Map m = (Map)it.next();
				String positionId = (String)m.get("POSID");
				java.math.BigDecimal power = (java.math.BigDecimal)m.get("POWER");
				
				CandidatePositionEntry ccp = new CandidatePositionEntry();
				ccp.setPositionId(positionId);
				if(power == null)
					ccp.setPower(0);
				else
					ccp.setPower(power.intValue());
				
				positionEntryList.add(ccp);
			}
			return positionEntryList;
		}
	}
	
	private static List<CandidateUserEntry> getCandidateUser(String positionId, boolean userCacheFlag){
		if(userCacheFlag){
			return cachedUserMap.get(positionId);
		}else{
			SQL sql = SQL.begin().sql("select user_id USERID, POWER from sm_user_position where position_id=?", positionId).end();
			List<?> list = JdbcTemplateEx.getInstance().find(sql);
			
			List<CandidateUserEntry> userEntryList = new ArrayList<CandidateUserEntry>();
			
			for(Iterator<?> it=list.iterator();it.hasNext();){
				Map m = (Map)it.next();
				String userId = (String)m.get("USERID");
				java.math.BigDecimal power = (java.math.BigDecimal)m.get("POWER");
				
				CandidateUserEntry ccp = new CandidateUserEntry();
				ccp.setUserId(userId);
				if(power == null)
					ccp.setPower(0);
				else
					ccp.setPower(power.intValue());
				
				userEntryList.add(ccp);
			}
			return userEntryList;
		}
	}
}
