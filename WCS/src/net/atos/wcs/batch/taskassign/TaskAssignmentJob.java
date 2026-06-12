package net.atos.wcs.batch.taskassign;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.CommonUtils;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.stageapply.StageApplicationRecord;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.task.assign.TaskAssignDepressedMananger;
import net.atos.wcs.taskstat.TaskDataStatManager;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.cc.functions.data.ReassignCaseStat;
import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.functions.sys.SysParamHandler;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 任务分配
 *
 */
public class TaskAssignmentJob extends JobTask implements GacBatchConstants{

	protected final Log logger = LogFactory.getLog(getClass());
	private int maxThread = 3;
	private int maxErrorNum;
	private static final String MAX_ERRORS = "RS_MAX_ERROR_NUM";
	private int remindSize = 50000;
	
	public Map<String, String> regionInfo = null;
	public AssignmentCaseQueue queue = null;
	private ArrayList<TaskAssignWorkerThread> threadList = null;
	public Map<String,TaskCategory> taskCategoryMap = null;
	public Map<String,List<StageApplicationRecord>> caseStageTransRecordMap = null;
	
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void taskAssignmentJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2121);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_REASSIGN_CASE);
		this.setTaskName(GacBatchConstants.JOB_REASSIGN_CASE);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_REASSIGN_CASE,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_REASSIGN_CASE,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	@Override
	public void run(JobExecutionContext context) throws Exception {
		Date bizDate;
		if(CommonUtils.isWebApp()){
		   bizDate = getBizDate();
		}
		else{
		   bizDate = getBizDate("0001");
	    }
		init();
		
		this.queue = new AssignmentCaseQueue(bizDate);
		
		threadList = new ArrayList<TaskAssignWorkerThread>();
		
		//统计信息
		TaskDataStatManager.getInstance().clear();
		TaskDataStatManager.getInstance().getherPartical();
		TaskAssignDepressedMananger.clearCachedData();
		TaskAssignDepressedMananger.cacheData4Batch();
		
		TaskAssignErrorCounter counter = new TaskAssignErrorCounter();
		counter.setMax(maxErrorNum);
		this.addMessage("开始案件分配主流程...");
		logger.info("===== before assignment =====");
		TaskDataStatManager.getInstance().print();
		
		//end
		for (int i = 0; i < maxThread; i++) {
			String threadName = "TaskAssignmentJob" + i;
			TaskAssignWorkerThread thread = new TaskAssignWorkerThread(threadName, queue, bizDate);
			thread.setErrorCounter(counter);
			logger.info("Initilize TaskAssignWorkerThread..... " + thread.getName());
			thread.setRcmt(this);
			thread.start();
			threadList.add(thread);
		}
		
		ReassignCaseStat caseStat = new ReassignCaseStat();
		
		int queueSize = queue.getQueueSize();
		int tempCount = 0;
		Throwable ex = null;
		//ReassignCaseWorkerThread thread  = null;
		TaskAssignWorkerThread thread  = null;
		this.addMessage("需要处理的案件数量:" + queueSize);
		while(true){
			boolean flag = true;
			for (int i = 0; i < maxThread; i++) {
				thread = (TaskAssignWorkerThread) threadList.get(i);
				flag = flag && !(thread.isAlive());
				if(ex == null)
					ex = thread.getEx();
			}
			
			if (ex != null)
				for (int i = 0; i < maxThread; i++) {
					thread = (TaskAssignWorkerThread) threadList.get(i);
					thread.setTerminateFlag(true);
				}
			
			this.addMessage("当前处理的案件数量:" + queue.getProcessed());
			
			if(flag) {
				for (int i = 0; i < maxThread; i++) {
					caseStat.add(((TaskAssignWorkerThread) threadList.get(i)).getStat());
				}
				break;
			}
			
			logger.info("[Reassign Cases] Queue:" + queueSize + " Remain:" + (queueSize - queue.getProcessed()) + " Speed:" + (queue.getProcessed() - tempCount) + "/25s");
			tempCount = queue.getProcessed();			
			
			Thread.sleep(25000L);
		}
		//TEST
		logger.info("===== after assignment =====");
		TaskDataStatManager.getInstance().print();
		this.addMessage("案件分配主流程:" + (ex == null ? "成功完成" : "异常结束"));
		
		//this.setCutMsg(false);
		if(ex != null) {
			Iterator it = threadList.iterator();
			while (it.hasNext()) {
				TaskAssignWorkerThread t = (TaskAssignWorkerThread) it.next();
				Throwable e = t.getEx();
				if (e != null) {
					addMessage("reassign failed! " + e.getMessage());
				}
				t.getErrorMap().clear();
			}
			
		}
		
		if(caseStat.getErrorCaseCount() > maxErrorNum){
			addMessage("reassign failed! Errors are more then " + maxErrorNum);
		}
		this.destroy();
		
		if(ex!=null){
			throw Exceptions.source(ex);
		}
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}

	private void init() {
		/*RegionInfoService regionInfoService = new RegionInfoService();
		this.regionInfo = regionInfoService.queryAllRegionInfo();	*/
		
		String num;
		if(CommonUtils.isWebApp()){
		   num = SysParamHandler.getInstance().getParamValue(MAX_ERRORS);
		}
		else{
		  num = GacBatchConstants.MAX_ERRORS;
		}
		
		if (num == null) {
			num = "10";
		}
		try {
			maxErrorNum = Integer.valueOf(num).intValue();
		} catch (Exception e1) {
			logger.error(MAX_ERRORS + "param not exist",e1);
			maxErrorNum = 10;
		}
		
		SQL sql = SQL.begin().sql("select o from TaskCategory o").end();
		List list = HibernateTemplateEx.getInstance().findByHQL(sql);
		taskCategoryMap = new HashMap<String, TaskCategory>();
		for(Iterator it=list.iterator();it.hasNext();){
			TaskCategory tc = (TaskCategory)it.next();
			taskCategoryMap.put(tc.getTaskCategoryId(), tc);
		}
		
		//每次派案时,初始化转阶段记录MAP记录
		caseStageTransRecordMap = new HashMap<String,List<StageApplicationRecord>>();
		SQL stageTranSql = SQL.begin().sql("select o from StageApplicationRecord o where o.status = 'Y'").end();
		List stageTransList = HibernateTemplateEx.getInstance().findByHQL(stageTranSql);
		for(Iterator stageIt = stageTransList.iterator();stageIt.hasNext();){
			StageApplicationRecord sar = (StageApplicationRecord)stageIt.next();
			List<StageApplicationRecord> stagesExistsList = caseStageTransRecordMap.get(sar.getCaseId());
			if(stagesExistsList == null){
				List<StageApplicationRecord> stagesNewList = new ArrayList<StageApplicationRecord>();
				stagesNewList.add(sar);
				caseStageTransRecordMap.put(sar.getCaseId(), stagesNewList);
			} else {
				stagesExistsList.add(sar);
			}
		}
		
		list.clear();
		HibernateTemplateEx.getInstance().clear();
	}
	private void destroy(){
		TaskAssignDepressedMananger.clearCachedData();
		
		if(regionInfo!=null) {
			regionInfo.clear();
		}
		if(queue != null){
			queue.destroy();
		}
		if(taskCategoryMap != null){
			taskCategoryMap.clear();
		}
	}

	public int getMaxErrorNum() {
		return maxErrorNum;
	}

	public void setMaxErrorNum(int maxErrorNum) {
		this.maxErrorNum = maxErrorNum;
	}

	public int getMaxThread() {
		return maxThread;
	}

	public void setMaxThread(int maxThread) {
		this.maxThread = maxThread;
	}
	
	
}
