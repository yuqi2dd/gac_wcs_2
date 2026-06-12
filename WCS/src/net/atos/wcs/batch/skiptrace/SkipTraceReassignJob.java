package net.atos.wcs.batch.skiptrace;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.task.TaskConstant;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.StringUtils;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 信息修复任务重新分配处理
 * 把信息修复分案从其他队列分案中独立出来，信息修复按逾期天数0-30、30-60、60-90、90-120、120-180、180+的区间均衡，且均衡仅针对新进案件，不算存量。保留信息修复存量队列
 *
 */
@SuppressWarnings({"unchecked","rawtypes"})
public class SkipTraceReassignJob extends JobTask implements GacBatchConstants{
	Logger logger = Logger.getLogger(SkipTraceReassignJob.class);

	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void skipTraceJobReassign(ApplicationContext ctx) throws Exception{
		this.setSeq(2085);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_SKIPTRACE_REASSIGN);
		this.setTaskName(GacBatchConstants.JOB_SKIPTRACE_REASSIGN);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_SKIPTRACE_REASSIGN,
				SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_SKIPTRACE_REASSIGN,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		this.addMessage("开始信息修复任务重新分配处理作业...");
		String skipTraceCategoryId = TaskConstant.SKIP_TRACE_CATEGORY;
		 
		//如果信息修复队列用户为NOTMATCH_U，则平均分配到信息修复所配置的岗位下的权重为0的用户
		String sqlStr = "select task from CaseSumNew cs,RuTask task where cs.caseId=task.caseId and task.taskCategoryId=? and task.userId =? and  task.closedTime is null order by cs.overdueDD ";
		SQL sql = SQL.begin().sql(sqlStr, skipTraceCategoryId,"NOTMATCH_U").end();

		List<?> taskList = HibernateTemplateEx.getInstance().findByHQL(sql);
		int s = taskList==null?0:taskList.size();
		if(s==0){
			this.addMessage("需要重新分配的任务为0，不需要分配");
			return;
		}
		List userList = this.getUserFromPoision(skipTraceCategoryId);
		if(userList.isEmpty()){
			this.addMessage("查询需要重新分配的用户为0，不需要分配");
			return;
		}
		for(int i=0;i<taskList.size();i++){
			RuTask t = (RuTask) taskList.get(i);
			int j=i%userList.size();
			Map m = (Map) userList.get(j);
			String user = (String) m.get("USERID");
			String positionId = (String) m.get("POSITIONID");
			
			t.setUserId(user);
			t.setPositionId(positionId);
			HibernateTemplateEx.getInstance().update(t);
			if(i%200==0){
				HibernateTemplateEx.getInstance().flush();
				HibernateTemplateEx.getInstance().clear();
			}
		}
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		taskList.clear();
		userList.clear();
		this.addMessage("信息修复任务重新分配作业结束...");
	}
	
	/**
	 * 获取任务队列下岗位的所有用户，并且排除不能分配的用户
	 * @param taskCategoryId
	 * @return
	 */
	private List getUserFromPoision(String taskCategoryId) {
		String notAssignUser = "";
		try{
			SQL sql = SQL.begin().sql("select PARAM_VALUE value from  sm_system_param  ssp where isvalid = 'Y' and param_name = ?" ,"SKIP_NOT_ASSIGN").end();
			
			Map m = JdbcTemplateEx.getInstance().findFirst(sql);
			
			notAssignUser = m==null?"":(m.get("value")==null?"":(String)m.get("value"));
			 
		}catch(Exception e){
			logger.error("获取配置存量队列最大逾期天数失败，使用默认值120.",e);
			notAssignUser = "";
		}
		List notAssignList = null;
		if(!StringUtils.isNullOrEmpty(notAssignUser)){
			String[]u = notAssignUser.split(",");
			notAssignList = Arrays.asList(u);
		}
		SQL sql = SQL.begin().sql("select sup.user_id USERID,sup.position_id POSITIONID from sm_user_position sup ,th_task_category_position tcp where tcp.position_id = sup.position_id and tcp.task_category_id = ? and tcp.power != 0 and sup.power = 0 and exists (select 1 from sm_user u where u.user_id = sup.user_id)  order by dbms_random.value()",taskCategoryId).end();
		List userList = new ArrayList();
		List l = JdbcTemplateEx.getInstance().find(sql);
		for (Object object : l) {
			Map a =  (Map) object;
			String userId = (String) a.get("USERID");
			if(notAssignList!=null&&notAssignList.contains(userId)){
				continue;
			}
			userList.add(a);
		}
		return userList;
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}

}
