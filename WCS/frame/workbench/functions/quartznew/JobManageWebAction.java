package workbench.functions.quartznew;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.SchedulerException;
import org.springframework.util.Assert;

import workbench.apps.cc.functions.conversion.one.ConvReportHandler;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.JobTaskInfo;
import workbench.entities.generated.JobTaskInfoId;
import workbench.entities.generated.ModifyHistory;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class JobManageWebAction extends DaoWebAction implements
		SchedulerConstant {
	private static final long WAITING_TIME = 6000L;

	private static final long serialVersionUID = -8650564149878152471L;

	private static Logger logger = Logger.getLogger(JobManageWebAction.class);

	private IScheduler schedulerService;

	public JobManageWebAction() {
	}

	public Object actGetJobInfos() throws SchedulerException {
		List list = schedulerService.getJobInfos();
		setTransientVar("jobInfos", list);
		return success();
	}

	public Object actGetTaskInfos() throws SchedulerException, ParseException {
		String jobFullName = requestJobFullName();

		JobInfo jobInfo = schedulerService.getJobInfo(jobFullName);

		Date bizDate = null;
		String bizDateStr = request("bizDate").stripedStringValue();
		if (bizDateStr != null && bizDateStr.trim().length() != 0) {
			bizDate = DateUtils.parse(bizDateStr, "yyyy-MM-dd");
		} else {
			bizDate = SchedulerService.getBizDate(jobInfo.getJobDetail());
			//bizDate = TfsBatchHandler.queryBatchCutOver().getCurrDate();
			bizDateStr = DateUtils.format(bizDate, "yyyy-MM-dd");
		}

		List list = schedulerService.getTaskInfos(jobFullName, bizDate);
		setTransientVar("taskInfos", list);
		setTransientVar("jobInfo", jobInfo);
		setTransientVar("bizDate", bizDateStr);

		try {
			String report = ConvReportHandler.getInstance().getReportFilePath();
			setTransientVar("reportMsg", report);
		} catch (Exception e) {
			setTransientVar("reportMsg", "Error!" + e.toString());
		}

		return success();
	}

	public Object actExec() throws SchedulerException, ParseException,
			InterruptedException {

		String jobFullName = requestJobFullName();
		Debug.check(jobFullName);

		schedulerService.trigger(jobFullName);
		HibernateTemplateEx.getInstance().flush();

		Thread.sleep(6000);

		JobInfo jobInfo = schedulerService.getJobInfo(jobFullName);
		Date bizDate = SchedulerService.getBizDate(jobInfo.getJobDetail());
		//bizDate = TfsBatchHandler.queryBatchCutOver().getCurrDate();
		List list = schedulerService.getTaskInfos(jobFullName, bizDate);
		setTransientVar("taskInfos", list);
		setTransientVar("jobInfo", jobInfo);
		setTransientVar("bizDate", DateUtils.format(bizDate, "yyyy-MM-dd"));
		return success();
	}

	// public Object actExecCurrently() throws SchedulerException,
	// ParseException, InterruptedException{
	//		
	// String jobFullName = requestJobFullName();
	// Debug.check(jobFullName);
	//		
	// schedulerService.triggerCurrently(jobFullName);
	//		
	// Thread.sleep(1500L);
	//		
	// JobInfo jobInfo = schedulerService.getJobInfo(jobFullName);
	// Date bizDate = SchedulerService.getBizDate(jobInfo.getJobDetail());
	// List list = schedulerService.getTaskInfos(jobFullName, null);
	// setTransientVar("taskInfos", list);
	// setTransientVar("jobInfo", jobInfo);
	// setTransientVar("bizDate", DateUtils.format(bizDate, "yyyy-MM-dd"));
	// return success();
	// }

	public Object actRemoveAutoJob() throws SchedulerException, ParseException,
			InterruptedException {

		String jobFullName = requestJobFullName();
		Debug.check(jobFullName);

		schedulerService.removeAutoJob(jobFullName);

		Thread.sleep(WAITING_TIME);

		return actGetJobInfos();
	}

	public Object actScheduleAutoJob() throws SchedulerException,
			InterruptedException {

		String jobFullName = requestJobFullName();
		Debug.check(jobFullName);
		String dateStr = request(jobFullName).stringValue();
		SimpleDateFormat smp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date scDate = null;
		if (!schedulerService.getJobInfo(jobFullName).getJobDetail()
				.getBizDateRelated()) {
			scDate = new Date();
		} else {
			try {
				scDate = smp.parse(dateStr);
			} catch (ParseException e) {
				logger
						.error("JobManage Date Parse error dateStr:" + dateStr,
								e);
				scDate = new Date();
			}
		}
		int interval = (int) ((scDate.getTime() - System.currentTimeMillis()) / 1000 / 60);
		// try {
		// if(dateStr != null && dateStr.trim().length() > 0)interval =
		// Integer.parseInt(dateStr.trim());
		// } catch (NumberFormatException e) {
		// throw Exceptions.code("NumberFormatException");
		// }

		if (interval > 1440){
			setTransientVar("flag", "true");
			//throw Exceptions.code("NumberFormatException").param(interval);
			
		}

		/*
		 * For Auto GenerateUserKPIInfo Liu, Eric 2010-11-24
		 */
		if (!schedulerService.getJobInfo(jobFullName).getJobDetail()
				.getBizDateRelated()) {
			String dayStartTime = request(
					schedulerService.getJobInfo(jobFullName)
							.getDayStartTimeStr()).stringValue();
			String dayEndTime = request(
					schedulerService.getJobInfo(jobFullName).getDayEndTimeStr())
					.stringValue();
			String intervalTime = request(
					schedulerService.getJobInfo(jobFullName)
							.getIntervalTimeStr()).stringValue();
			
			/*
			 * For Add Minutes To Time
			 * Liu, Eric 20101126
			 */
			
			

			schedulerService.scheduleDayTimeAutoJob(jobFullName, interval,
				    dayStartTime, dayEndTime,
					Integer.valueOf(intervalTime));

			logger.error(getUserId() + " Actived " + jobFullName);

			Thread.sleep(6000L);

			return actGetJobInfos();
		}

		/*** end ***/

		schedulerService.scheduleAutoJob(jobFullName, interval);

		logger.error(getUserId() + " Actived " + jobFullName);

		Thread.sleep(6000L);

		return actGetJobInfos();
	}

	private String requestJobFullName() {
		return request("jobFullName").stripedStringValue();
	}

	public Object actInitTaskList() throws SchedulerException, ParseException {
		List jobList = new ArrayList();
		for (Iterator iterator = schedulerService.getJobInfos().iterator(); iterator
				.hasNext();) {
			JobInfo jobInfo = (JobInfo) iterator.next();
			if (jobInfo.getJobDetail().getBizDateRelated().booleanValue())
				jobList.add(jobInfo);
		}
		setTransientVar("jobList", jobList);
		JobInfo inf = (JobInfo) jobList.get(0);
		String bizDateStr = request("bizDate").stripedStringValue();
		Date bizDate = null;
		if (bizDateStr != null && bizDateStr.trim().length() != 0) {
			bizDate = DateUtils.parse(bizDateStr, "yyyy-MM-dd");
		}
		if ((inf != null) && bizDate == null) {
			bizDate = DateUtils.getBusinessDate(inf.getJobDetail().getCaseTypeId());
			//bizDate = TfsBatchHandler.queryBatchCutOver().getCurrDate();
		} else if (bizDate == null) {
			bizDate = new Date();
		}
		setTransientVar("bizDate", DateUtils.format(bizDate, "yyyy-MM-dd"));
		return success();
	}

	public Object actQueryTaskList() throws SchedulerException, ParseException {
		String jobFullName = request("jobFullName").stringValue();
		String bizDate = request("bizDate").stringValue();

		List taskList = schedulerService.getTaskInfos(jobFullName, DateUtils.parse(bizDate, DateUtils.DATE_PATTERN_S));
		setTransientVar("taskList", taskList);
		setTransientVar("jobFullName", jobFullName);
		setTransientVar("bizDate", bizDate);
		return actInitTaskList();
	}

	public Object actModifyTaskStatus() throws SchedulerException,
			ParseException {

		final String jobFullName = request("jobFullName").stringValue();
		final String bizDate = request("bizDate").stringValue();
		final String userId = getUserId();
		Assert.notNull(jobFullName);
		Assert.notNull(bizDate);

		JobInfo jobInfo = schedulerService.getJobInfo(jobFullName);
		if (jobInfo == null)
			return actInitTaskList();

		if (JOB_STATUS_RUNNING.equals(jobInfo.getStatus()))
			throw Exceptions.code("JobIsRunning");

		final List taskList = schedulerService.getTaskInfos(jobFullName,
				DateUtils.parse(bizDate, DateUtils.DATE_PATTERN_S));
		final List modifiedList = new ArrayList();
		HibernateTemplateEx.getInstance().runInTransaction(
				new HibernateRunnable() {
					public Object doInHibernate(Session session)
							throws HibernateException {
						for (Iterator iterator = taskList.iterator(); iterator
								.hasNext();) {
							JobTaskInfo jobTaskInfo = (JobTaskInfo) iterator
									.next();
							jobTaskInfo.getId().setJobFullName(jobFullName);
							String newStatus = request(
									jobTaskInfo.getId().getTaskKey())
									.stringValue();
							String origStatus = jobTaskInfo.getStatus();
							if (newStatus == null || origStatus == null)
								continue;
							if (!TASK_STATUS_FAILED.equals(newStatus)
									&& !TASK_STATUS_STOPPED.equals(newStatus))
								continue;
							if (TASK_STATUS_SKIPPED.equals(origStatus)
									&& TASK_STATUS_STOPPED.equals(newStatus)
									|| TASK_STATUS_STOPPED.equals(origStatus)
									&& TASK_STATUS_FAILED.equals(newStatus)
									|| TASK_STATUS_FAILED.equals(origStatus)
									&& TASK_STATUS_STOPPED.equals(newStatus)) {
								JobTaskInfoId id = jobTaskInfo.getId();
								jobTaskInfo = (JobTaskInfo) EntityManager.get(
										JobTaskInfo.class, id);
								jobTaskInfo.setStatus(newStatus);
								String entityId = jobTaskInfo.getId()
										.getJobFullName()
										+ "|"
										+ jobTaskInfo.getId().getTaskKey()
										+ "|"
										+ jobTaskInfo.getId().getBizDate();
								if (entityId.length() > 100)
									entityId.subSequence(0, 100);
								ModifyHistory history = new ModifyHistory();
								history.setEntityId(entityId);
								history.setEntityKey(null);
								history.setEntityType("JobTaskInfo");
								history.setFieldName("status");
								history.setNewValue(newStatus);
								history.setOldValue(origStatus);
								history.setOperation("mdfField");
								history.setUpdateDate(DateUtils
										.getSysTimestamp());
								history.setUpdaterId(userId);
								HibernateTemplateEx.getInstance().save(history);
								modifiedList.add(jobTaskInfo.getId() + " Orig:"
										+ origStatus + " New:" + newStatus
										+ " OP:" + userId);
							}
						}
						return null;
					}
				});

		for (Iterator iterator = modifiedList.iterator(); iterator.hasNext();) {
			logger.fatal("Modify task status!" + iterator.next());
		}
		modifiedList.clear();
		return actQueryTaskList();
	}

	// public Object actConvReport() throws SchedulerException, ParseException {
	//
	// String reportMsg = "";
	//		
	// try {
	// if (ConvTaskHandler.getInstance().isConvTaskLocked()) {
	// reportMsg = "温馨提示:\\n\\n批次任务执行中...";
	// } else {
	// String file = ConvReportHandler.getInstance().generateReport();
	// String pageCode = file.replaceAll("\\\\", "\\\\\\\\");
	// reportMsg = "温馨提示:\\n\\n报告生成路径" + pageCode;
	// }
	// } catch (Exception e) {
	// String errorMsg = e.getMessage() == null ? e.toString() : e.getMessage();
	// reportMsg = "错误提示:\\n\\n" + errorMsg;
	// }
	//		
	// setTransientVar("reportMsg", reportMsg);
	// return this.actGetTaskInfos();
	//		
	// }

	public IScheduler getSchedulerService() {
		return schedulerService;
	}

	public void setSchedulerService(IScheduler schedulerService) {
		this.schedulerService = schedulerService;
	}
}