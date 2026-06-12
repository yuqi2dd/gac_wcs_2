package net.atos.wcs.app.task.web;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;
import net.atos.wcs.app.common.utils.JsonPager;
import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.app.task.service.TaskMangerHandler;
import net.atos.wcs.entity.memo.CaseMemo;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.helper.TaskHelper;
import net.atos.wcs.task.runtime.TaskEngineFactory;
@SuppressWarnings({"rawtypes","unchecked"})
public class AppTaskManagerWebAction extends AppWebAction{
	
	/**
	 * App  任务列表 查询 接口
	 * 
	 * */
	public Object actQueryTaskList(){
		Map<String, Object> result = new HashMap<String, Object>();
		try{
			String userId = this.request("userId").stringValue();
			String positionId = this.request("positionId").stringValue();
			String taskCategoryId = "CFV_FIELD";
			result.put("userId", userId);
			result.put("positionId", positionId);
			String jsUserId = this.getUserId();
			if(!jsUserId.equals(userId)){
				throw new Exception("not User");
			}
			if(taskCategoryId != null && !taskCategoryId.equals("")){
				
				//order by
				String orderStr = request("orderStr").stringValue();
				result.put("orderStr", orderStr);
				
				//获取筛选条件
				StringBuilder conditionBuilder=new StringBuilder();
				//当事人
				String bpName=request("bpName").stringValue();
				if(bpName!=null&&!("".equals(bpName))){
					conditionBuilder.append(" and ccs.BUSINESS_PARTNER_NME like '").append(bpName.trim()).append("%' ");
					result.put("bpName", bpName);
				}
				//城市
				String city=request("city").stringValue();
				if(city!=null&&!("".equals(city))){
					conditionBuilder.append(" and ccs.CITY_NME like '").append(city.trim()).append("%' ");
					result.put("city", city);
				}
				//逾期天数区间
				String overdueDD1=request("overdueDD1").stringValue();
				String overdueDD2=request("overdueDD2").stringValue();
				if(!StringUtils.isNullOrEmpty(overdueDD1)||!StringUtils.isNullOrEmpty(overdueDD2)){
					if(StringUtils.isNullOrEmpty(overdueDD1))
						overdueDD1="0";
					if(StringUtils.isNullOrEmpty(overdueDD2))
						overdueDD2="999999";
					conditionBuilder.append(" and ccs.OVERDUE_DD between ").append(overdueDD1.trim()).append(" and ").append(overdueDD2.trim());
				}
				//风险等级
				String riskLevel = request("riskLevel").stringValue();
				if(riskLevel!=null&&!("".equals(riskLevel))){
					conditionBuilder.append(" and ccs.RISK_LEVEL = '").append(riskLevel.trim()).append("' ");
					result.put("riskLevel", riskLevel);
				}
				//筛选条件
				String conditionClause=conditionBuilder.toString();
				
				SQL sqlData = TaskMangerHandler.getFiledUserTaskSQL(positionId, userId, taskCategoryId,conditionClause,orderStr);
				
				JsonPager pager = pager(sqlData);
				result.put("pager", pager);
				
			}
			result.put("state", "001");
		
		}catch(Exception e){
    		result.put("state", "000");
    		result.put("msg", "查询异常："+e.getMessage());
    		logger.error("查询异常：+"+e.getMessage(),e);
    	}
    	paraseJsonDateFormatDefault(result);
		return finish();
	}
	/**
	 * 获取规划地址信息
	 * @return
	 */
	public Object actGetAddressInfo(){
		Map<String, Object> result = new HashMap<String, Object>();
		try{
			String contractId = this.request("contractId").stringValue();
			if(contractId == null || !contractId.matches("^\\d+$")) {
				throw new RuntimeException("合同编号不能为空且只能包含数字");
			}
			SQL sqlData = TaskMangerHandler.getGetAddressSQL(contractId);
			//JsonPager pager = pager(sqlData);
			List addressList =JdbcTemplateEx.getInstance().find(sqlData);
			result.put("addressList", addressList);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return finish();
	}
	
	/**
	 * 准备发起并行
	 * @return
	 */
	public Object actPreParallel(){
		Map result = new HashMap();
		try{
			String taskId = request("taskId").stringValue();
			String caseId = request("caseId").stringValue();
			
			RuTask task = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
			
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
			String caseTypes= caseTypesBuff.toString();
			String caseTypeIds=caseTypeIdsBuff.toString();

			result.put("state", "001");
			Map rresult = new HashMap();
			rresult.put("caseTypes", caseTypes);
			rresult.put("caseTypeIds", caseTypeIds);
			rresult.put("taskAssignee", task.getUserId());
			rresult.put("type", "presaved");
			result.put("data", rresult);
		}catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "系统异常："+e.getMessage());
			logger.error("系统异常：+"+e.getMessage(),e);	
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
//	/**
//	 *获取案件当前所在的所有阶段
//	 */
//	private static String getCaseTypes(String caseId){
//		
//		String caseTypesSql="select tct.case_type_id,tct.case_type_name_cn,trt.task_category_name from th_case_type tct,th_ru_task  trt,th_task_category ttc " +
//				"where tct.case_type_id=ttc.case_type_id and trt.task_category_id=ttc.task_category_id and trt.closed_time is null and trt.case_id='"+caseId+"'";
//		List<?> caseTypesList = JdbcTemplateEx.getInstance().find(SQL.begin().sql(caseTypesSql).end());
//		StringBuffer caseTypesBuff = new StringBuffer();
//		StringBuffer caseTypeIdsBuff = new StringBuffer();
//		for(int i=0;i<caseTypesList.size();i++){
//			Map casetypesMap=(Map) caseTypesList.get(i);
//			String casetypeid=(String) casetypesMap.get("case_type_id");
//			String caseTypeNameCn=(String) casetypesMap.get("case_type_name_cn");
//			String taskCategoryName=(String) casetypesMap.get("task_category_name");
//			caseTypesBuff.append(caseTypeNameCn+"/"+taskCategoryName+"；");
//			caseTypeIdsBuff.append(casetypeid+";");
//		}
//		String caseTypes=caseTypesBuff.toString();
//		return caseTypes;
//	}

	/**
	 * 刷新并行数据
	 * @return
	 */
	public Object actRefreshParallelData(){
		Map result = new HashMap();
		
		
		String type = "CAT";
		String parallelStage = request("stage").stringValue();
		
		try{
			List sb = new ArrayList();
			if(type.equals("CAT")){
				
				if(parallelStage.equals(TaskConstant.CASE_TYPE_PHONE)){
					String caseTypeId = TaskConstant.CASE_TYPE_PHONE;
					SQL sql = SQL.begin().sql("select o from TaskCategory o where o.caseTypeId=?",caseTypeId).end();
					List<?> catList = HibernateTemplateEx.getInstance().findByHQL(sql);
					for(Iterator<?> it=catList.iterator();it.hasNext();){
						TaskCategory t = (TaskCategory)it.next();
						Map m = new HashMap();
						m.put("name", t.getTaskCategoryNameCn());
						m.put("value",t.getTaskCategoryId());
						sb.add(m);
						//sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
					}
				}else if(parallelStage.equals(TaskConstant.CASE_TYPE_FIELD)){
					String catId = TaskConstant.CFV_FIELD_CATEGORY;
					TaskCategory t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					//sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
					Map m = new HashMap();
					m.put("name", t.getTaskCategoryNameCn());
					m.put("value",t.getTaskCategoryId());
					sb.add(m);
					catId = TaskConstant.CFV_CONTROLLER_CATEGORY;
					t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					m = new HashMap();
					m.put("name", t.getTaskCategoryNameCn());
					m.put("value",t.getTaskCategoryId());
					sb.add(m);
					//sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
				}else if(parallelStage.equals(TaskConstant.CASE_TYPE_LITIG)){
					String catId = TaskConstant.PRE_LITIGAT_CATEGORY;
					TaskCategory t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					Map m = new HashMap();
					m.put("name", t.getTaskCategoryNameCn());
					m.put("value",t.getTaskCategoryId());
					sb.add(m);
					//sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
				}else if(parallelStage.equals(TaskConstant.CASE_TYPE_OUTSRC)){
					String catId = TaskConstant.PRE_OUTSOURCE_CATEGORY;
					TaskCategory t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					Map m = new HashMap();
					m.put("name", t.getTaskCategoryNameCn());
					m.put("value",t.getTaskCategoryId());
					sb.add(m);
					//sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
				}else if(parallelStage.equals(TaskConstant.CASE_TYPE_REPAIR)){
					String catId = TaskConstant.SKIP_TRACE_CATEGORY;
					TaskCategory t = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, catId);
					Map m = new HashMap();
					m.put("name", t.getTaskCategoryNameCn());
					m.put("value",t.getTaskCategoryId());
					sb.add(m);
					//sb.append(","+t.getTaskCategoryId()+":"+t.getAssignMethod()+":"+t.getTaskCategoryNameCn());
				}
			}
			result.put("state", "001");
			result.put("data", sb);
			
		}catch (Exception e) {
			result.put("state", "001");
			result.put("msg", "刷新并行信息异常："+e.getMessage());
			logger.error("刷新并行信息异常：+"+e.getMessage(),e);	
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	/**
	 * 转信息修复
	 * @return
	 */
	public Object actTransferToSkip() throws Exception{
		Map result = new HashMap();
		try{
			final String taskId = request("taskId").stringValue();
			//String lastUpdateTimeStr = request("lastUpdateTime").stringValue();
			
			final Date lastUpdateTime = DateUtils.getBusinessDate("0001") ;
			final String currUserId = this.getUserId();
			
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
	
				public Object doInHibernate(Session session)
						throws HibernateException {
					TaskHelper.transferToSkip(taskId, currUserId, lastUpdateTime);
					
					return null;
				}
				
			});
			
			result.put("state", "001");
			result.put("result", "SUCCESS");
		}catch (Exception e) {
			result.put("state", "000");
			result.put("result", "FAILD");
			result.put("msg", "转信息修复异常："+e.getMessage());
			logger.error("转信息修复异常：+"+e.getMessage(),e);	
		}
//		this.setTransientVar("redirect", "/base/task/tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList");
//		this.setTransientVar("result", "getNextTask");
//		this.setTransientVar("taskCategoryId", request("taskCategoryId").stringValue());
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	public Object actParallelTask(){
		Map result = new HashMap();
		try{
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
					TaskHelper.saveParallelRecords(caseId,currStage,parallel,taskCategoryId,positionId,toUserId,currentUserId,crtime,memo);
					HibernateTemplateEx.getInstance().save(caseMemo);
					return null;
				}
			});
		 //this.setTransientVar("type", "saved");
			result.put("state", STATUS_SUCC);
		}catch(Exception e){
			logger.error("保存失败："+e.getMessage(), e);
			result.put("state", STATUS_FAILED);
			result.put("msg", "保存失败");
		}
		paraseJsonDateFormatDefault(result);
		return finish();
	}
	
	public Object actQueryUser(){
		Map result = new HashMap();
		try{
				String positionId=request("positionId").stringValue();
				SQL sql = SQL.begin().sql("select o from User o,UserPosition u where o.userId=u.id.userId and u.id.positionId=?",positionId).end();
				List<?> list = HibernateTemplateEx.getInstance().findByHQL(sql);
				List sb = new ArrayList();
				//sb.append("--");
				for(Iterator<?> it=list.iterator();it.hasNext();){
					User u = (User)it.next();
					//sb.append(","+u.getUserId()+"");
					Map m = new HashMap();
					m.put("name", u.getUserNameI18N());
					m.put("value",u.getUserId());
					sb.add(m);
				}
				result.put("state", "001");
				result.put("data", sb);
			}catch (Exception e) {
				result.put("state", "001");
				result.put("msg", "查询用户信息异常："+e.getMessage());
				logger.error("查询用户信息异常：+"+e.getMessage(),e);	
			}
			paraseJsonDateFormatDefault(result);
			return finish();
	}
	
	public Object actQueryPosition(){
		Map result = new HashMap();
		try{
				String positionId=request("targetCategoryId").stringValue();
				SQL sql = SQL.begin().sql("select o from Position o,TaskCategoryPosition tp where o.positionId=tp.id.positionId and tp.id.taskCategoryId=?",positionId).end();
				List<?> list = HibernateTemplateEx.getInstance().findByHQL(sql);
				List sb = new ArrayList();
				//sb.append(":--");
				for(Iterator<?> it=list.iterator();it.hasNext();){
					Position p = (Position)it.next();
					//sb.append(","+p.getPositionId()+":" + p.getPositionNameI18N()+"");
					Map m = new HashMap();
					m.put("name", p.getPositionNameI18N());
					m.put("value",p.getPositionId());
					sb.add(m);
				}
				result.put("state", "001");
				result.put("data", sb);
			}catch (Exception e) {
				result.put("state", "001");
				result.put("msg", "查询岗位信息异常："+e.getMessage());
				logger.error("查询岗位信息异常：+"+e.getMessage(),e);	
			}
			paraseJsonDateFormatDefault(result);
			return finish();
		}
	
}
