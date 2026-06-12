package com.atos.batch;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutorService;


import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;
import net.atos.wcs.batch.agent.AgentPartnerHandlerJob;
import net.atos.wcs.batch.archive.WcsDbArchiveJob;
import net.atos.wcs.batch.archive.WcsDbRestoreJob;
import net.atos.wcs.batch.archive.WcsmdDbSyncJob;
import net.atos.wcs.batch.commission.AgentCommissionJob;
import net.atos.wcs.batch.dealer.UpdateDealerDataJobTask;
import net.atos.wcs.batch.downAttachment.DownAttachmentJob;
import net.atos.wcs.batch.entrustment.EntrustmentAutoJob;
import net.atos.wcs.batch.gl.GlEveryDayTaskJob;
import net.atos.wcs.batch.importjob.ImportDataJob;
import net.atos.wcs.batch.letter.LetterAutoRuleJob;
import net.atos.wcs.batch.litigation.CmsLitigationBackAutoDayEndJob;
import net.atos.wcs.batch.litigation.CmsLitigationBackAutoJob;
import net.atos.wcs.batch.oddata.CreateCaseJob;
import net.atos.wcs.batch.oddata.PrepareCollectJob;
import net.atos.wcs.batch.oddata.ResetCaseJob;
import net.atos.wcs.batch.oddata.SummaryCaseJob;
import net.atos.wcs.batch.oddata.UpdateCaseJob;
import net.atos.wcs.batch.outAutoAssign.OutAutoAssignJob;
import net.atos.wcs.batch.outAutoAssign.OutAutoAssignMonthSnapshotJob;
import net.atos.wcs.batch.outLitFlag.OutLitFlagDivideJob;
import net.atos.wcs.batch.outsrc2close.OutsrcClosingJob;
import net.atos.wcs.batch.ptp.PtpMonitorJob;
import net.atos.wcs.batch.remind.TaskRemindJob;
import net.atos.wcs.batch.report.CollRecordReportEndJob;
import net.atos.wcs.batch.report.CollRecordReportJob;
import net.atos.wcs.batch.risk.RiskClassifyJob;
import net.atos.wcs.batch.satisfy.MoveToHistoryJob;
import net.atos.wcs.batch.satisfy.SatisfyCaseJob;
import net.atos.wcs.batch.skiptrace.SkipTraceJob;
import net.atos.wcs.batch.skiptrace.SkipTraceReassignJob;
import net.atos.wcs.batch.sms.SmsAutoRuleJob;
import net.atos.wcs.batch.taskassign.TaskAssignmentJob;
import net.atos.wcs.batch.taskquit.LitigaCaseQuitJob;
import net.atos.wcs.batch.taskquit.OutInfoRepairQuitJob;
import net.atos.wcs.batch.taskquit.OutTaskQuitJob;
import net.atos.wcs.batch.taskstatus.UpdateTaskStatusJob;
import net.atos.wcs.batch.usercheckout.UserCheckOutJob;
import net.atos.wcs.batch.validate.BatchDateSwitchJob;
import net.atos.wcs.batch.validate.BusinessDateSwitchJob;
import net.atos.wcs.batch.validate.DayEndPreCheckJob;
import net.atos.wcs.batch.validate.DayOpenPreCheckJob;
import net.atos.wcs.batch.writeoff.BeforeWriteOffAmtJob;
import net.atos.wcs.batch.writeoff.ChargeAutoJob;
import net.atos.wcs.batch.writeoff.CmsWriteoffAutoJob;
import net.atos.wcs.batch.writeoff.InterestAutoJob;
import net.atos.wcs.batch.writeoff.RepayEntryWriteOffJob;
import net.atos.wcs.batch.writeoff.WriteoffOverdueDayJob;
import net.atos.wcs.entity.log.GacDataTaskLog;
import net.atos.wcs.entity.log.GacDataTaskLogId;

import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.entities.generated.JobTaskControl;
import workbench.entities.generated.JobTaskInfo;
import workbench.entities.generated.JobTaskInfoId;
import workbench.functions.quartznew.JobTask;

public class BatchRunListener extends JobTask implements GacBatchConstants {
	private static Logger logger = Logger.getLogger(BatchRunListener.class);
	private static final int CHECKING_PERIOD = 1000 * 5;

	/**
	 * @param args
	 * @throws Exception
	 */
	public static void main(String[] args) throws Exception {
		logger.info("*******开始启动批次*******!");

		// 初始化应用上下文
		ApplicationInstance.init();
		final ApplicationContext ctx = ApplicationInstance.getApplicationContextInstance();
		final BatchRunListener runner = new BatchRunListener();

		// 创建批次监控线程
		logger.info("开始创建批次监控线程...");
		Thread monitorThread = new Thread(new Runnable() {
			public void run() {
				logger.info("开始批次监控!");
				while (true) {
					try {
						Thread.sleep(CHECKING_PERIOD);

						HibernateTemplateEx templateEx = HibernateTemplateEx.getInstance();
						CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();

						// 检查开门批次状态
						logger.debug("检查开门批次状态...");
						JobTaskControl openJobTaskControl = (JobTaskControl) templateEx.get(JobTaskControl.class, BATCH_DAY_OPEN);
						checkAndRunBatch(openJobTaskControl, runner, ctx, templateEx, wcsCutOver, true);

						// 检查关门批次状态
						logger.debug("检查关门批次状态...");
						JobTaskControl endJobTaskControl = (JobTaskControl) templateEx.get(JobTaskControl.class, BATCH_DAY_END);
						checkAndRunBatch(endJobTaskControl, runner, ctx, templateEx, wcsCutOver, false);

					} catch (Exception e) {
						logger.error("批次监控异常", e);
					}
				}
			}

			// 检查并执行批次
			private void checkAndRunBatch(JobTaskControl jobControl, BatchRunListener runner,
					ApplicationContext ctx, HibernateTemplateEx templateEx,
					CutOver wcsCutOver, boolean isOpenJob) throws Exception {

				if (shouldRunBatch(jobControl)) {
					logger.info("开始执行" + (isOpenJob ? "开门" : "关门") + "批次...");
					if (isOpenJob) {
						runner.runOpenJob(ctx, templateEx, wcsCutOver);
					} else {
						runner.runEndJob(ctx, templateEx, wcsCutOver);
					}
				}
			}

			// 判断是否应该执行批次
			private boolean shouldRunBatch(JobTaskControl jobControl) {
				boolean shouldRun = JOB_STATUS_WAITING.equals(jobControl.getStatus())
						&& jobControl.getNextScheduleTime() != null
						&& new Timestamp(System.currentTimeMillis()).after(jobControl.getNextScheduleTime());

				if(shouldRun) {
					logger.info("检测到需要执行的批次任务,状态:" + jobControl.getStatus()
							+ ",计划执行时间:" + jobControl.getNextScheduleTime());
				}
				return shouldRun;
			}
		});

		monitorThread.start();
		logger.info("批次监控线程已启动,系统初始化完成!");

	}

	public void runOpenJob(final ApplicationContext ctx,
			HibernateTemplateEx templateEx, final CutOver wcsCutOver)
			throws Exception {

		logger.info("=== 开门批次开始执行 ===");
		logger.info(">>> 业务日期: " + wcsCutOver.getCurrDate());
		//SMSSenderUtil.sendSMSMsg("WCS开门批启动!");
		// 默认开始开门批次
		// 若参数为1则执行开门批次
		// 设置批次状态
		logger.info("设置批次状态为: " + JOB_STATUS_RUNNING);
		setBatchStatus(templateEx, JOB_STATUS_RUNNING, BATCH_DAY_OPEN);
		// 更新中间数据库批次状态
		logger.info("更新中间数据库批次状态为: " + MD_JOB_STATUS_RUNNING);
		//MiddleJobStatusUtil.createOrUpdateMDBatchStatus(BATCH_DAY_OPEN,MD_JOB_STATUS_RUNNING);
		// 1.执行开门批次检查2011
		logger.info(">>> 开始执行: 开门批次检查");
		JobTaskInfoId preOpenCheckId = new JobTaskInfoId(BATCH_DAY_OPEN,
				wcsCutOver.getCurrDate(), JOB_TASK_PRE_CHECK);
		JobTaskInfo preOpenCheckJobInfo_ex = (JobTaskInfo) templateEx.get(
				JobTaskInfo.class, preOpenCheckId);

		JobTaskInfo writeOffODJobInfo = null;
		JobTaskInfo importDataJobInfo = null;
		JobTaskInfo updateDealerDataJobTask = null;
		JobTaskInfo prepareCollJobInfo = null;
		JobTaskInfo createCaseJobInfo = null;
		JobTaskInfo resetCaseJobIdInfo = null;
		JobTaskInfo updateCaseJobTask = null;
		JobTaskInfo summaryCaseJobInfo = null;
		JobTaskInfo collRecordReportJobInfo = null;
		JobTaskInfo ptpMonitorJobInfo = null;
		JobTaskInfo cmsWriteoffAutoJobInfo = null;
		JobTaskInfo beforeWriteOffAmtJobInfo = null;
		JobTaskInfo interestAutoJobInfo = null;
		JobTaskInfo chargeAutoJobInfo = null;
		JobTaskInfo satisfyCaseJobInfo = null;
		JobTaskInfo riskClassifyJobInfo = null;
		JobTaskInfo entrustmentAutoJobInfo = null;
		JobTaskInfo taskAssignmentJobInfo = null;
		JobTaskInfo outLitFlagDivideJobInfo = null;
		JobTaskInfo updateTaskStatusJobInfo = null;
		JobTaskInfo skipTraceJobInfo = null;
		JobTaskInfo taskRemindJobInfo = null;
		JobTaskInfo smsAutoRuleJobInfo = null;
		JobTaskInfo letterAutoRuleJobInfo = null;
		JobTaskInfo glEveryDayTaskJobInfo = null;
		JobTaskInfo cmsLitigationBackAutoJobInfo = null;
		JobTaskInfo agentPartnerHandlerJobInfo = null;
		JobTaskInfo agentCommissionJobInfo = null;
		JobTaskInfo skipTraceReassignJob = null;
		JobTaskInfo batchDateSwitchJobInfo = null;
		JobTaskInfo outAutoAssignJobInfo = null;
		JobTaskInfo outAutoAssignMonthSnapshotJobInfo = null;
		JobTaskInfo wcsDbArchiveJobInfo = null;
		JobTaskInfo wcsmdSyncJobInfo = null;
		JobTaskInfo wcsDbRestoreJobInfo = null;

		// 若jobTaskInfo为空值或者状态为failed则执行此批次任务否则跳过此批次任务
		if ((preOpenCheckJobInfo_ex == null)
				|| (!JOB_STATUS_STOPPED.equals(preOpenCheckJobInfo_ex.getStatus()))) {
			logger.info(">>> 开始执行: 开门批次检查【" +JOB_TASK_PRE_CHECK+ "】");
			preOpenCheckJob(ctx, templateEx);
		}else {
			logger.info(">>> 开门批次检查【" +JOB_TASK_PRE_CHECK + "】, 不满足条件跳过该作业!!!");
		}
		// 若批次检查无异常则执行下一个批次任务

		final JobTaskInfo preOpenCheckJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
				preOpenCheckId);
		// 核销案件逾期天数作业
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 核销案件逾期天数作业【" +JOB_TASK_WRITE_OFF_OD + "】");
			JobTaskInfoId writeOffODJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_TASK_WRITE_OFF_OD);
			writeOffODJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
					writeOffODJobId);
			if (writeOffODJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(writeOffODJobInfo
							.getStatus()))) {
				writeOffODJob(ctx, templateEx);
			}else {
				logger.info(">>> 核销案件逾期天数作业【" +JOB_TASK_WRITE_OFF_OD + "】因状态为" + writeOffODJobInfo.getStatus()+ ", 跳过该作业");
			}

			writeOffODJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
					writeOffODJobId);

		}else {
			logger.info(">>> 核销案件逾期天数作业【" +JOB_TASK_WRITE_OFF_OD + "】, 不满足条件跳过该作业!!!");
		}

		// 导入数据任务作业
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 导入数据任务作业【" +JOB_IMPORT_DATA + "】");
			JobTaskInfoId importDataJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_IMPORT_DATA);
			importDataJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
					importDataJobId);
			// 若导数任务已执行完毕（未STOPPED状态）则不再执行
			if (importDataJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(importDataJobInfo
							.getStatus()))) {
				importDataJob(ctx, templateEx);
			}else {
				logger.info(">>> 导入数据任务作业【" +JOB_IMPORT_DATA + "】因状态为" + importDataJobInfo.getStatus()+ ", 跳过该作业");
			}
			// 再次读取倒数状态判断是否倒数成功
			importDataJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
					importDataJobId);

		}else {
			logger.info(">>> 导入数据任务作业【" +JOB_IMPORT_DATA + "】, 不满足条件跳过该作业!!!");
		}

		// 批量更新经销商数据作业AddByChaiLinglu20150521
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& importDataJobInfo != null
				&& TASK_STATUS_STOPPED.equals(importDataJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 批量更新经销商数据作业【" +JOB_UPDATE_DEALER + "】");
			JobTaskInfoId updateDealerDataJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_UPDATE_DEALER);
			updateDealerDataJobTask = (JobTaskInfo) templateEx.get(JobTaskInfo.class,updateDealerDataJobId);
			// 若导数任务已执行完毕（未STOPPED状态）则不再执行
			if (updateDealerDataJobTask == null
					|| (!TASK_STATUS_STOPPED.equals(updateDealerDataJobTask
							.getStatus()))) {
				updateDealerDataJobTask(ctx, templateEx);
			}else {
				logger.info(">>> 批量更新经销商数据作业【" +JOB_UPDATE_DEALER + "】因状态为" + updateDealerDataJobTask.getStatus()+ ", 跳过该作业");
			}
			// 再次读取倒数状态判断是否倒数成功
			updateDealerDataJobTask = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
					updateDealerDataJobId);
		}else {
			logger.info(">>> 批量更新经销商数据作业【" +JOB_UPDATE_DEALER + "】, 不满足条件跳过该作业!!!");
		}

		// 催收合同前置处理任务作业
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& importDataJobInfo != null
				&& TASK_STATUS_STOPPED.equals(importDataJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 批量更新经销商数据作业【" +JOB_UPDATE_DEALER + "】");

			JobTaskInfoId prepareCollJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_PREPARE_COLL);
			prepareCollJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, prepareCollJobId);
			if (prepareCollJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(prepareCollJobInfo
							.getStatus()))) {
				prepareCollectJob(ctx, templateEx);
			}else {
				logger.info(">>> 催收合同前置处理任务作业【" +JOB_PREPARE_COLL + "】因状态为" + prepareCollJobInfo.getStatus()+ ", 跳过该作业");
			}
			prepareCollJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, prepareCollJobId);

		}else {
			logger.info(">>> 催收合同前置处理任务作业【" +JOB_PREPARE_COLL + "】, 不满足条件跳过该作业!!!");
		}

		// 创建案件任务作业
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& prepareCollJobInfo != null
				&& TASK_STATUS_STOPPED.equals(prepareCollJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 创建案件任务作业【" +JOB_CREATE_CASE + "】");

			JobTaskInfoId createCaseJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_CREATE_CASE);
			createCaseJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
					createCaseJobId);
			if (createCaseJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(createCaseJobInfo
							.getStatus()))) {
				createCaseJob(ctx, templateEx);
			}else {
				logger.info(">>> 创建案件任务作业【" +JOB_CREATE_CASE + "】因状态为" + createCaseJobInfo.getStatus()+ ", 跳过该作业");
			}
			createCaseJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
					createCaseJobId);

		}else {
			logger.info(">>> 创建案件任务作业【" +JOB_CREATE_CASE + "】, 不满足条件跳过该作业!!!");
		}

		// 重复入催案件重置任务作业
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& createCaseJobInfo != null
				&& TASK_STATUS_STOPPED.equals(createCaseJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 重复入催案件重置任务作业【" +JOB_RESET_CASE + "】");

			JobTaskInfoId resetCaseJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_RESET_CASE);
			resetCaseJobIdInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, resetCaseJobId);
			if (resetCaseJobIdInfo == null
					|| (!TASK_STATUS_STOPPED.equals(resetCaseJobIdInfo
							.getStatus()))) {
				resetCaseJob(ctx, templateEx);
			}else {
				logger.info(">>> 重复入催案件重置任务作业【" +JOB_RESET_CASE + "】因状态为" + resetCaseJobIdInfo.getStatus()+ ", 跳过该作业");
			}
			resetCaseJobIdInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, resetCaseJobId);

		}else {
			logger.info(">>> 重复入催案件重置任务作业【" +JOB_RESET_CASE + "】, 不满足条件跳过该作业!!!");
		}

        // WCS数据库恢复作业
        if (preOpenCheckJobInfo != null
                && TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
                && resetCaseJobIdInfo != null
                && TASK_STATUS_STOPPED.equals(resetCaseJobIdInfo.getStatus())) {
            logger.info(">>> 开始执行: WCS数据库恢复作业【" + GacBatchConstants.JOB_WCS_DB_RESTORE + "】");

            JobTaskInfoId wcsRestoreJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
                    wcsCutOver.getCurrDate(), GacBatchConstants.JOB_WCS_DB_RESTORE);
            wcsDbRestoreJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class, wcsRestoreJobId);
            if (wcsDbRestoreJobInfo == null || (!TASK_STATUS_STOPPED.equals(wcsDbRestoreJobInfo.getStatus()))) {
                wcsDbRestoreJob(ctx, templateEx, wcsCutOver);
            } else {
                logger.info(">>> WCS数据库恢复作业【" + GacBatchConstants.JOB_WCS_DB_RESTORE + "】因状态为" + wcsDbRestoreJobInfo.getStatus() + ", 跳过该作业");
            }
            wcsDbRestoreJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class, wcsRestoreJobId);
        } else {
            logger.info(">>> WCS数据库恢复作业【" + GacBatchConstants.JOB_WCS_DB_RESTORE + "】, 不满足条件跳过该作业!!!");
        }

		// WCS中间库数据同步作业
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& wcsDbRestoreJobInfo != null
				&& TASK_STATUS_STOPPED.equals(wcsDbRestoreJobInfo.getStatus())) {
			logger.info(">>> 开始执行: WCS中间库数据同步作业【" + GacBatchConstants.JOB_WCS_MD_SYNC + "】");

			JobTaskInfoId wcsmdSyncJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), GacBatchConstants.JOB_WCS_MD_SYNC);
			wcsmdSyncJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class, wcsmdSyncJobId);
			if (wcsmdSyncJobInfo == null || (!TASK_STATUS_STOPPED.equals(wcsmdSyncJobInfo.getStatus()))) {
				wcsmdDbSyncJob(ctx, templateEx, wcsCutOver);
			} else {
				logger.info(">>> WCS中间库数据同步作业【" + GacBatchConstants.JOB_WCS_MD_SYNC + "】因状态为" + wcsmdSyncJobInfo.getStatus() + ", 跳过该作业");
			}
			wcsmdSyncJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class, wcsmdSyncJobId);

		} else {
			logger.info(">>> WCS中间库数据同步作业【" + GacBatchConstants.JOB_WCS_MD_SYNC + "】, 不满足条件跳过该作业!!!");
		}




		// 汇总案件信息
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& importDataJobInfo != null
				&& TASK_STATUS_STOPPED.equals(importDataJobInfo.getStatus())
				&& importDataJobInfo != null
				&& TASK_STATUS_STOPPED.equals(wcsmdSyncJobInfo.getStatus())
				&& importDataJobInfo != null
				&& TASK_STATUS_STOPPED.equals(wcsDbRestoreJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 汇总案件信息作业【" +JOB_SUMMARY_CASE + "】");

			JobTaskInfoId summaryCaseJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_SUMMARY_CASE);
			summaryCaseJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, summaryCaseJobId);
			if (summaryCaseJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(summaryCaseJobInfo
							.getStatus()))) {
				summaryCaseJob(ctx, templateEx);
			}else {
				logger.info(">>> 汇总案件信息作业【" +JOB_SUMMARY_CASE + "】因状态为" + summaryCaseJobInfo.getStatus()+ ", 跳过该作业");
			}
			summaryCaseJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, summaryCaseJobId);

		}else {
			logger.info(">>> 汇总案件信息作业【" +JOB_SUMMARY_CASE + "】, 不满足条件跳过该作业!!!");
		}

		// 更新案件信息AddByChaiLinglu20150521
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& createCaseJobInfo != null
				&& TASK_STATUS_STOPPED.equals(createCaseJobInfo.getStatus())
				&& resetCaseJobIdInfo !=null
				&& TASK_STATUS_STOPPED.equals(resetCaseJobIdInfo.getStatus())
				&& summaryCaseJobInfo != null
				&& TASK_STATUS_STOPPED.equals(summaryCaseJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 更新案件信息作业【" +JOB_UPDATE_CASE + "】");

			JobTaskInfoId updateCaseJobTaskId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_UPDATE_CASE);
			updateCaseJobTask = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, updateCaseJobTaskId);
			if (updateCaseJobTask == null
					|| (!TASK_STATUS_STOPPED.equals(updateCaseJobTask
							.getStatus()))) {
				updateCaseJobTask(ctx, templateEx);
			}else {
				logger.info(">>> 更新案件信息作业【" +JOB_UPDATE_CASE + "】因状态为" + updateCaseJobTask.getStatus()+ ", 跳过该作业");
			}
			updateCaseJobTask = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, updateCaseJobTaskId);

		}else {
			logger.info(">>> 更新案件信息作业【" +JOB_UPDATE_CASE + "】, 不满足条件跳过该作业!!!");
		}

		// 电催报表处理
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& summaryCaseJobInfo != null
				&& TASK_STATUS_STOPPED.equals(summaryCaseJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 电催报表处理作业【" +JOB_COLLRECORD_REPORT + "】");

			JobTaskInfoId collRecordReportJobId = new JobTaskInfoId(
					BATCH_DAY_OPEN, wcsCutOver.getCurrDate(),
					JOB_COLLRECORD_REPORT);
			collRecordReportJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, collRecordReportJobId);
			if (collRecordReportJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(collRecordReportJobInfo
							.getStatus()))) {
				// 电催报表处理
				collRecordReportJob(ctx, templateEx, wcsCutOver);
			}else {
				logger.info(">>> 电催报表处理作业【" +JOB_COLLRECORD_REPORT + "】因状态为" + collRecordReportJobInfo.getStatus()+ ", 跳过该作业");
			}
			collRecordReportJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, collRecordReportJobId);

			// 承诺还款处理
			logger.info(">>> 开始执行: 承诺还款处理作业【" +JOB_PTP_MONITOR + "】");
			JobTaskInfoId ptpMonitorJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_PTP_MONITOR);
			ptpMonitorJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
					ptpMonitorJobId);
			if (ptpMonitorJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(ptpMonitorJobInfo
							.getStatus()))) {
				// 承诺还款处理
				ptpMonitorJob(ctx, templateEx, wcsCutOver);

			}else {
				logger.info(">>> 承诺还款处理作业【" +JOB_PTP_MONITOR + "】因状态为" + ptpMonitorJobInfo.getStatus()+ ", 跳过该作业");
			}
			ptpMonitorJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
					ptpMonitorJobId);

		}else {
			logger.info(">>> 电催报表处理作业【" +JOB_COLLRECORD_REPORT + "】, 不满足条件跳过该作业!!!");
		}

		// CMS核销批处理
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& importDataJobInfo != null
				&& TASK_STATUS_STOPPED.equals(importDataJobInfo.getStatus())) {
			logger.info(">>> 开始执行: CMS核销批处理作业【" +JOB_CMS_WRITEOFF + "】");

			JobTaskInfoId cmsWriteoffAutoJobId = new JobTaskInfoId(
					BATCH_DAY_OPEN, wcsCutOver.getCurrDate(), JOB_CMS_WRITEOFF);
			cmsWriteoffAutoJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, cmsWriteoffAutoJobId);
			if (cmsWriteoffAutoJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(cmsWriteoffAutoJobInfo
							.getStatus()))) {
				// CMS核销批处理
				cmsWriteoffAutoJob(ctx, templateEx, wcsCutOver);
			}else {
				logger.info(">>> CMS核销批处理作业【" +JOB_CMS_WRITEOFF + "】因状态为" + cmsWriteoffAutoJobInfo.getStatus()+ ", 跳过该作业");
			}
			cmsWriteoffAutoJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, cmsWriteoffAutoJobId);

		}else {
			logger.info(">>> CMS核销批处理作业【" +JOB_CMS_WRITEOFF + "】, 不满足条件跳过该作业!!!");
		}

		// 核销前案件还款记录批处理
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& importDataJobInfo != null
				&& TASK_STATUS_STOPPED.equals(importDataJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 核销前案件还款记录批处理作业【" +JOB_BEFORE_WRITEOFF_AMT + "】");

			JobTaskInfoId beforeWriteOffAmtJobId = new JobTaskInfoId(BATCH_DAY_OPEN, wcsCutOver.getCurrDate(), JOB_BEFORE_WRITEOFF_AMT);

			beforeWriteOffAmtJobInfo = (JobTaskInfo) templateEx.get( JobTaskInfo.class, beforeWriteOffAmtJobId);
			if (beforeWriteOffAmtJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(beforeWriteOffAmtJobInfo.getStatus()))) {
				// CMS核销批处理
				beforeWriteOffAmtJob(ctx, templateEx, wcsCutOver);
			}else {
				logger.info(">>> 核销前案件还款记录批处理作业【" +JOB_BEFORE_WRITEOFF_AMT + "】因状态为" + beforeWriteOffAmtJobInfo.getStatus()+ ", 跳过该作业");
			}

			beforeWriteOffAmtJobInfo = (JobTaskInfo) templateEx.get( JobTaskInfo.class, beforeWriteOffAmtJobId);
		}else {
			logger.info(">>> 核销前案件还款记录批处理作业【" +JOB_BEFORE_WRITEOFF_AMT + "】, 不满足条件跳过该作业!!!");
		}


		// 利息计算批处理
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& cmsWriteoffAutoJobInfo != null
				&& TASK_STATUS_STOPPED.equals(cmsWriteoffAutoJobInfo
						.getStatus())) {
			logger.info(">>> 开始执行: 利息计算批处理作业【" +JOB_INTEREST_AUTO + "】");

			JobTaskInfoId interestAutoJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_INTEREST_AUTO);
			interestAutoJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, interestAutoJobId);
			if (interestAutoJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(interestAutoJobInfo
							.getStatus()))) {
				// 利息计算批处理
				interestAutoJob(ctx, templateEx, wcsCutOver);
			}else {
				logger.info(">>> 利息计算批处理作业【" +JOB_INTEREST_AUTO + "】因状态为" + interestAutoJobInfo.getStatus()+ ", 跳过该作业");
			}
			interestAutoJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, interestAutoJobId);

		}else {
			logger.info(">>> 利息计算批处理作业【" +JOB_INTEREST_AUTO + "】, 不满足条件跳过该作业!!!");
		}

		// GL费用事件批处理
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& interestAutoJobInfo != null
				&& TASK_STATUS_STOPPED.equals(interestAutoJobInfo.getStatus())) {
			logger.info(">>> 开始执行: GL费用事件批处理作业【" +JOB_CHARGE_AUTO + "】");

			JobTaskInfoId chargeAutoJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_CHARGE_AUTO);
			chargeAutoJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
					chargeAutoJobId);
			if (chargeAutoJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(chargeAutoJobInfo
							.getStatus()))) {
				// GL费用事件批处理
				chargeAutoJob(ctx, templateEx, wcsCutOver);
			}else {
				logger.info(">>> GL费用事件批处理作业【" +JOB_CHARGE_AUTO + "】因状态为" + chargeAutoJobInfo.getStatus()+ ", 跳过该作业");
			}
			chargeAutoJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
					chargeAutoJobId);

		}else {
			logger.info(">>> GL费用事件批处理作业【" +JOB_CHARGE_AUTO + "】, 不满足条件跳过该作业!!!");
		}

		// 满意案件处理
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& ptpMonitorJobInfo != null
				&& TASK_STATUS_STOPPED.equals(ptpMonitorJobInfo.getStatus())
				&& cmsWriteoffAutoJobInfo != null
				&& TASK_STATUS_STOPPED.equals(cmsWriteoffAutoJobInfo
						.getStatus())) {
			logger.info(">>> 开始执行: 满意案件处理作业【" +JOB_SATISFY_CASE + "】");

			JobTaskInfoId satisfyCaseJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_SATISFY_CASE);
			satisfyCaseJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, satisfyCaseJobId);
			if (satisfyCaseJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(satisfyCaseJobInfo
							.getStatus()))) {
				// 满意案件处理
				satisfyCaseJob(ctx, templateEx, wcsCutOver);

			}else {
				logger.info(">>> 满意案件处理作业【" +JOB_SATISFY_CASE + "】因状态为" + satisfyCaseJobInfo.getStatus()+ ", 跳过该作业");
			}
			satisfyCaseJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, satisfyCaseJobId);

		}else {
			logger.info(">>> 满意案件处理作业【" +JOB_SATISFY_CASE + "】, 不满足条件跳过该作业!!!");
		}

		// 风险分类作业
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& satisfyCaseJobInfo != null
				&& TASK_STATUS_STOPPED.equals(satisfyCaseJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 风险分类作业【" +JOB_RISK_CLASSIFY + "】");

			JobTaskInfoId riskClassifyJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_RISK_CLASSIFY);
			riskClassifyJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, riskClassifyJobId);
			if (riskClassifyJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(riskClassifyJobInfo
							.getStatus()))) {
				// 风险分类作业
				riskClassifyJob(ctx, templateEx, wcsCutOver);
			}else {
				logger.info(">>> 风险分类作业【" +JOB_RISK_CLASSIFY + "】因状态为" + riskClassifyJobInfo.getStatus()+ ", 跳过该作业");
			}
			riskClassifyJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, riskClassifyJobId);

		}else {
			logger.info(">>> 风险分类作业【" +JOB_RISK_CLASSIFY + "】, 不满足条件跳过该作业!!!");
		}

		// 案件代管回收批处理
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& riskClassifyJobInfo != null
				&& TASK_STATUS_STOPPED.equals(riskClassifyJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 案件代管回收批处理作业【" +JOB_ENTRUSTMENT_AUTO + "】");

			JobTaskInfoId entrustmentAutoJobId = new JobTaskInfoId(
					BATCH_DAY_OPEN, wcsCutOver.getCurrDate(),
					JOB_ENTRUSTMENT_AUTO);
			entrustmentAutoJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, entrustmentAutoJobId);
			if (entrustmentAutoJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(entrustmentAutoJobInfo
							.getStatus()))) {
				// 案件代管回收批处理
				entrustmentAutoJob(ctx, templateEx, wcsCutOver);

			}else {
				logger.info(">>> 案件代管回收批处理作业【" +JOB_ENTRUSTMENT_AUTO + "】因状态为" + entrustmentAutoJobInfo.getStatus()+ ", 跳过该作业");
			}
			entrustmentAutoJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, entrustmentAutoJobId);

		}else {
			logger.info(">>> 案件代管回收批处理作业【" +JOB_ENTRUSTMENT_AUTO + "】, 不满足条件跳过该作业!!!");
		}

		// 任务分配
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& entrustmentAutoJobInfo != null
				&& TASK_STATUS_STOPPED.equals(entrustmentAutoJobInfo
						.getStatus())) {
			logger.info(">>> 开始执行: 任务分配作业【" +JOB_REASSIGN_CASE + "】");

			JobTaskInfoId taskAssignmentJobId = new JobTaskInfoId(
					BATCH_DAY_OPEN, wcsCutOver.getCurrDate(), JOB_REASSIGN_CASE);
			taskAssignmentJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, taskAssignmentJobId);
			if (taskAssignmentJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(taskAssignmentJobInfo
							.getStatus()))) {

				taskAssignmentJob(ctx, templateEx, wcsCutOver);
			}else {
				logger.info(">>> 任务分配作业【" +JOB_REASSIGN_CASE + "】因状态为" + taskAssignmentJobInfo.getStatus()+ ", 跳过该作业");
			}
			taskAssignmentJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, taskAssignmentJobId);

		}else {
			logger.info(">>> 任务分配作业【" +JOB_REASSIGN_CASE + "】, 不满足条件跳过该作业!!!");
		}

		// 外包诉讼标识划分
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& taskAssignmentJobInfo != null
				&& TASK_STATUS_STOPPED.equals(taskAssignmentJobInfo
				.getStatus())) {
			logger.info(">>> 开始执行: 外包诉讼标识划分作业【" +JOB_OUTLITFLAG_DIVIDE + "】");

			JobTaskInfoId outLitFlagDivideJobId = new JobTaskInfoId(
					BATCH_DAY_OPEN, wcsCutOver.getCurrDate(), JOB_OUTLITFLAG_DIVIDE);
			outLitFlagDivideJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, outLitFlagDivideJobId);
			if (outLitFlagDivideJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(outLitFlagDivideJobInfo
					.getStatus()))) {

				outLitFlagDivideJob(ctx, templateEx, wcsCutOver);
			}else {
				logger.info(">>> 外包诉讼标识划分作业【" +JOB_OUTLITFLAG_DIVIDE + "】因状态为" + outLitFlagDivideJobInfo.getStatus()+ ", 跳过该作业");
			}
			outLitFlagDivideJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, outLitFlagDivideJobId);

		}else {
			logger.info(">>> 外包诉讼标识划分作业【" +JOB_OUTLITFLAG_DIVIDE + "】, 不满足条件跳过该作业!!!");
		}

		// 信息修复任务分配
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& outLitFlagDivideJobInfo != null
				&& TASK_STATUS_STOPPED.equals(outLitFlagDivideJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 信息修复任务分配作业【" +JOB_SKIPTRACE_REASSIGN + "】");

			JobTaskInfoId skipTraceReassignJobId = new JobTaskInfoId(
							BATCH_DAY_OPEN, wcsCutOver.getCurrDate(), JOB_SKIPTRACE_REASSIGN);
			skipTraceReassignJob = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, skipTraceReassignJobId);

			if (skipTraceReassignJob == null
					|| (!TASK_STATUS_STOPPED.equals(skipTraceReassignJob
							.getStatus()))) {
				skipTraceReassignJob(ctx, templateEx, wcsCutOver);
			}else {
				logger.info(">>> 信息修复任务分配作业【" +JOB_SKIPTRACE_REASSIGN + "】因状态为" + skipTraceReassignJob.getStatus()+ ", 跳过该作业");
			}
			skipTraceReassignJob = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, skipTraceReassignJobId);
		}else {
			logger.info(">>> 信息修复任务分配作业【" +JOB_SKIPTRACE_REASSIGN + "】, 不满足条件跳过该作业!!!");
		}

		// 任务状态更新
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& skipTraceReassignJob != null
				&& TASK_STATUS_STOPPED
						.equals(skipTraceReassignJob.getStatus())) {
			logger.info(">>> 开始执行: 任务状态更新作业【" +JOB_UPDATE_TASK_STATUS + "】");

			JobTaskInfoId updateTaskStatusJobId = new JobTaskInfoId(
					BATCH_DAY_OPEN, wcsCutOver.getCurrDate(),
					JOB_UPDATE_TASK_STATUS);
			updateTaskStatusJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, updateTaskStatusJobId);
			if (updateTaskStatusJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(updateTaskStatusJobInfo
							.getStatus()))) {
				// 任务状态更新
				UpdateTaskStatusJob(ctx, templateEx, wcsCutOver);

			}else {
				logger.info(">>> 任务状态更新作业【" +JOB_UPDATE_TASK_STATUS + "】因状态为" + updateTaskStatusJobInfo.getStatus()+ ", 跳过该作业");
			}
			updateTaskStatusJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, updateTaskStatusJobId);

		}else {
			logger.info(">>> 任务状态更新作业【" +JOB_UPDATE_TASK_STATUS + "】, 不满足条件跳过该作业!!!");
		}

		// 信息修复处理
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& updateTaskStatusJobInfo != null
				&& TASK_STATUS_STOPPED.equals(updateTaskStatusJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 信息修复处理作业【" +JOB_SKIPTRACE + "】");

			JobTaskInfoId skipTraceJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_SKIPTRACE);
			skipTraceJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
					skipTraceJobId);
			if (skipTraceJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(skipTraceJobInfo
							.getStatus()))) {
				// 信息修复处理
				skipTraceJob(ctx, templateEx, wcsCutOver);

			}else {
				logger.info(">>> 信息修复处理作业【" +JOB_SKIPTRACE + "】因状态为" + skipTraceJobInfo.getStatus()+ ", 跳过该作业");
			}
			skipTraceJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
					skipTraceJobId);

		}else {
			logger.info(">>> 信息修复处理作业【" +JOB_SKIPTRACE + "】, 不满足条件跳过该作业!!!");
		}

		// 提醒批处理
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& skipTraceJobInfo != null
				&& TASK_STATUS_STOPPED.equals(skipTraceJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 提醒批处理作业【" +JOB_TASK_REMIND + "】");

			JobTaskInfoId taskRemindJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_TASK_REMIND);
			taskRemindJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
					taskRemindJobId);
			if (taskRemindJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(taskRemindJobInfo
							.getStatus()))) {

				// 提醒批处理
				taskRemindJob(ctx, templateEx, wcsCutOver);
			}else {
				logger.info(">>> 提醒批处理作业【" +JOB_TASK_REMIND + "】因状态为" + taskRemindJobInfo.getStatus()+ ", 跳过该作业");
			}
			taskRemindJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
					taskRemindJobId);

		}else {
			logger.info(">>> 提醒批处理作业【" +JOB_TASK_REMIND + "】, 不满足条件跳过该作业!!!");
		}

		// 自动短信批处理
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& taskRemindJobInfo != null
				&& TASK_STATUS_STOPPED.equals(taskRemindJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 自动短信批处理作业【" +JOB_SMS_AUTO_RULE + "】");

			JobTaskInfoId smsAutoRuleJobId = new JobTaskInfoId(BATCH_DAY_OPEN,
					wcsCutOver.getCurrDate(), JOB_SMS_AUTO_RULE);
			smsAutoRuleJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, smsAutoRuleJobId);
			if (smsAutoRuleJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(smsAutoRuleJobInfo
							.getStatus()))) {
				// 自动短信批处理
				smsAutoRuleJob(ctx, templateEx, wcsCutOver);

			}else {
				logger.info(">>> 自动短信批处理作业【" +JOB_SMS_AUTO_RULE + "】因状态为" + smsAutoRuleJobInfo.getStatus()+ ", 跳过该作业");
			}
			smsAutoRuleJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, smsAutoRuleJobId);

		}else {
			logger.info(">>> 自动短信批处理作业【" +JOB_SMS_AUTO_RULE + "】, 不满足条件跳过该作业!!!");
		}

		// 自动信函批处理
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& smsAutoRuleJobInfo != null
				&& TASK_STATUS_STOPPED.equals(smsAutoRuleJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 自动信函批处理作业【" +JOB_LETTER_AUTO_RULE + "】");

			JobTaskInfoId letterAutoRuleJobId = new JobTaskInfoId(
					BATCH_DAY_OPEN, wcsCutOver.getCurrDate(),
					JOB_LETTER_AUTO_RULE);
			letterAutoRuleJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, letterAutoRuleJobId);
			if (letterAutoRuleJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(letterAutoRuleJobInfo
							.getStatus()))) {

				// 自动信函批处理
				letterAutoRuleJob(ctx, templateEx, wcsCutOver);

			}else {
				logger.info(">>> 自动信函批处理作业【" +JOB_LETTER_AUTO_RULE + "】因状态为" + letterAutoRuleJobInfo.getStatus()+ ", 跳过该作业");
			}
			letterAutoRuleJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, letterAutoRuleJobId);

		}else {
			logger.info(">>> 自动信函批处理作业【" +JOB_LETTER_AUTO_RULE + "】, 不满足条件跳过该作业!!!");
		}

		// GL文件生成批处理
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& cmsWriteoffAutoJobInfo != null
				&& TASK_STATUS_STOPPED.equals(chargeAutoJobInfo
						.getStatus())) {
			logger.info(">>> 开始执行: GL文件生成批处理作业【" +JOB_GL_EVERY_DAY_TASK + "】");

			JobTaskInfoId glEveryDayTaskJobId = new JobTaskInfoId(
					BATCH_DAY_OPEN, wcsCutOver.getCurrDate(),
					JOB_GL_EVERY_DAY_TASK);
			glEveryDayTaskJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, glEveryDayTaskJobId);
			if (glEveryDayTaskJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(glEveryDayTaskJobInfo
							.getStatus()))) {

				// GL文件生成批处理
				glEveryDayTaskJob(ctx, templateEx, wcsCutOver);
			}else {
				logger.info(">>> GL文件生成批处理作业【" +JOB_GL_EVERY_DAY_TASK + "】因状态为" + glEveryDayTaskJobInfo.getStatus()+ ", 跳过该作业");
			}
			glEveryDayTaskJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, glEveryDayTaskJobId);

		}else {
			logger.info(">>> GL文件生成批处理作业【" +JOB_GL_EVERY_DAY_TASK + "】, 不满足条件跳过该作业!!!");
		}

		// CMS诉讼标识回传开门处理作业
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& glEveryDayTaskJobInfo != null
				&& TASK_STATUS_STOPPED
						.equals(glEveryDayTaskJobInfo.getStatus())) {
			logger.info(">>> 开始执行: CMS诉讼标识回传开门处理作业【" +JOB_LB_AUTO_RULE + "】");

			JobTaskInfoId cmsLitigationBackAutoJobId = new JobTaskInfoId(
					BATCH_DAY_OPEN, wcsCutOver.getCurrDate(), JOB_LB_AUTO_RULE);
			cmsLitigationBackAutoJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, cmsLitigationBackAutoJobId);
			if (cmsLitigationBackAutoJobInfo == null
					|| (!TASK_STATUS_STOPPED
							.equals(cmsLitigationBackAutoJobInfo.getStatus()))) {

				// CMS诉讼标识回传
				cmsLitigationBackAutoJob(ctx, templateEx, wcsCutOver);

			}else {
				logger.info(">>> CMS诉讼标识回传开门处理作业【" +JOB_LB_AUTO_RULE + "】因状态为" + cmsLitigationBackAutoJobInfo.getStatus()+ ", 跳过该作业");
			}
			cmsLitigationBackAutoJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, cmsLitigationBackAutoJobId);

		}else {
			logger.info(">>> CMS诉讼标识回传开门处理作业【" +JOB_LB_AUTO_RULE + "】, 不满足条件跳过该作业!!!");
		}

		// 外包公司合作关系处理作业
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& cmsLitigationBackAutoJobInfo != null
				&& TASK_STATUS_STOPPED
				.equals(cmsLitigationBackAutoJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 外包公司合作关系处理作业【" +JOB_AGENT_PARTNER_HANDLER + "】");

			JobTaskInfoId agentPartnerHandlerJobId = new JobTaskInfoId(
					BATCH_DAY_OPEN, wcsCutOver.getCurrDate(), JOB_AGENT_PARTNER_HANDLER);
			agentPartnerHandlerJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, agentPartnerHandlerJobId);
			if (agentPartnerHandlerJobInfo == null
					|| (!TASK_STATUS_STOPPED
							.equals(agentPartnerHandlerJobInfo.getStatus()))) {

				// 外包公司合作关系处理
				agentPartnerHandlerJob(ctx, templateEx, wcsCutOver);

			}else {
				logger.info(">>> 外包公司合作关系处理作业【" +JOB_AGENT_PARTNER_HANDLER + "】因状态为" + agentPartnerHandlerJobInfo.getStatus()+ ", 跳过该作业");
			}
			agentPartnerHandlerJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, agentPartnerHandlerJobId);

		}else {
			logger.info(">>> 外包公司合作关系处理作业【" +JOB_AGENT_PARTNER_HANDLER + "】, 不满足条件跳过该作业!!!");
		}

		// 外包公司佣金计算
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& agentPartnerHandlerJobInfo != null
				&& TASK_STATUS_STOPPED
				.equals(agentPartnerHandlerJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 外包公司佣金计算作业【" +JOB_COMMISSION + "】");

			JobTaskInfoId agentCommissionJobInfoId = new JobTaskInfoId(
					BATCH_DAY_OPEN, wcsCutOver.getCurrDate(), JOB_COMMISSION);
			agentCommissionJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, agentCommissionJobInfoId);
			if (agentCommissionJobInfo == null
					|| (!TASK_STATUS_STOPPED
							.equals(agentCommissionJobInfo.getStatus()))) {

				// 外包公司佣金计算
				agentCommissionJob(ctx, templateEx, wcsCutOver);

			}else {
				logger.info(">>> 外包公司佣金计算作业【" +JOB_COMMISSION + "】因状态为" + agentCommissionJobInfo.getStatus()+ ", 跳过该作业");
			}
			agentCommissionJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, agentCommissionJobInfoId);

		}else {
			logger.info(">>> 外包公司佣金计算作业【" +JOB_COMMISSION + "】, 不满足条件跳过该作业!!!");
		}

		//外包自动派案月初快照作业
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& agentCommissionJobInfo != null
				&& TASK_STATUS_STOPPED.equals(agentCommissionJobInfo.getStatus())) {
			logger.info(">>> 开始执行: 外包自动派案月初快照作业【" + JOB_OUT_AUTO_ASSIGN_MONTH_SNAPSHOT + "】");
			JobTaskInfoId outAutoAssignMonthSnapshotJobInfoId = new JobTaskInfoId(BATCH_DAY_OPEN, wcsCutOver.getCurrDate(), JOB_OUT_AUTO_ASSIGN_MONTH_SNAPSHOT);
			outAutoAssignMonthSnapshotJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class, outAutoAssignMonthSnapshotJobInfoId);
			if (outAutoAssignMonthSnapshotJobInfo == null || (!TASK_STATUS_STOPPED.equals(outAutoAssignMonthSnapshotJobInfo.getStatus()))) {
				outAutoAssignMonthSnapshotJob(ctx, templateEx, wcsCutOver);
			} else {
				logger.info(">>> 外包自动派案月初快照作业【" + JOB_OUT_AUTO_ASSIGN_MONTH_SNAPSHOT + "】因状态为" + outAutoAssignMonthSnapshotJobInfo.getStatus() + ", 跳过该作业");
			}
			outAutoAssignMonthSnapshotJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class, outAutoAssignMonthSnapshotJobInfoId);
		} else {
			logger.info(">>> 外包自动派案月初快照作业【" + JOB_OUT_AUTO_ASSIGN_MONTH_SNAPSHOT + "】, 不满足条件跳过该作业!!!");
		}


		//WCS数据库归档作业
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())) {
			logger.info(">>> 开始执行: WCS数据库归档作业【" + JOB_WCS_DB_ARCHIVE + "】");
			JobTaskInfoId wcsDbBackupJobInfoId = new JobTaskInfoId(BATCH_DAY_OPEN, wcsCutOver.getCurrDate(), JOB_WCS_DB_ARCHIVE);
			wcsDbArchiveJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class, wcsDbBackupJobInfoId);
			if (wcsDbArchiveJobInfo == null || (!TASK_STATUS_STOPPED.equals(wcsDbArchiveJobInfo.getStatus()))) {
				wcsDbArchiveJob(ctx, templateEx, wcsCutOver);
			} else {
				logger.info(">>> WCS数据库归档作业【" + JOB_WCS_DB_ARCHIVE + "】因状态为" + wcsDbArchiveJobInfo.getStatus() + ", 跳过该作业");
			}
			wcsDbArchiveJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class, wcsDbBackupJobInfoId);
		} else {
			logger.info(">>> WCS数据库归档作业【" + JOB_WCS_DB_ARCHIVE + "】, 不满足条件跳过该作业!!!");
		}

		//创建Executor- Service，通 过它你可以 向线程池提 交任务
		ExecutorService executor = Executors.newCachedThreadPool();

		//向Executor- Service提交一个 Callable对象
		final Future<String> futureRate = executor.submit(new Callable<String>() {
			public String call() {
				// 下载影像系统材料到附件

				if (preOpenCheckJobInfo != null
						&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())) {
					HibernateTemplateEx templateExInner = HibernateTemplateEx.getInstance();
					JobTaskInfoId downAttachJobInfoId = new JobTaskInfoId(BATCH_DAY_OPEN, wcsCutOver.getCurrDate(), JOB_IMAGE_DOWN_ATTACH);

					JobTaskInfo downAttachJobInfo = (JobTaskInfo) templateExInner.get( JobTaskInfo.class, downAttachJobInfoId);

					if (downAttachJobInfo == null
							|| (!TASK_STATUS_STOPPED.equals(downAttachJobInfo.getStatus()))) {
						downAttachJobInfo(ctx, templateExInner, downAttachJobInfo);
					}else {
						logger.info(">>> 下载影像系统材料到附件作业【" +JOB_IMAGE_DOWN_ATTACH + "】因状态为" + downAttachJobInfo.getStatus()+ ", 跳过该作业");
					}
				}else {
					logger.info(">>> 下载影像系统材料到附件作业【" +JOB_IMAGE_DOWN_ATTACH + "】, 不满足条件跳过该作业!!!");
				}
				return "";
			}
		});

		final boolean canRunOutAutoAssignJob = preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())
				&& outAutoAssignMonthSnapshotJobInfo != null
				&& TASK_STATUS_STOPPED.equals(outAutoAssignMonthSnapshotJobInfo.getStatus());

		//向Executor- Service提交一个 Callable对象，异步执行外包自动派案作业
		final Future<String> futureOutAutoAssign = executor.submit(new Callable<String>() {
			public String call() throws Exception {
				// 外包自动派案作业
				if (canRunOutAutoAssignJob) {
					logger.info(">>> 开始执行: 外包自动派案作业【" + JOB_OUT_AUTO_ASSIGN + "】");
					HibernateTemplateEx templateExInner = HibernateTemplateEx.getInstance();
					JobTaskInfoId outAutoAssignJobInfoId = new JobTaskInfoId(BATCH_DAY_OPEN, wcsCutOver.getCurrDate(), JOB_OUT_AUTO_ASSIGN);
					JobTaskInfo outAutoAssignJobInfo = (JobTaskInfo) templateExInner.get(JobTaskInfo.class, outAutoAssignJobInfoId);
					if (outAutoAssignJobInfo == null || (!TASK_STATUS_STOPPED.equals(outAutoAssignJobInfo.getStatus()))) {
						outAutoAssignJob(ctx, templateExInner, wcsCutOver);
					} else {
						logger.info(">>> 外包自动派案作业【" + JOB_OUT_AUTO_ASSIGN + "】因状态为" + outAutoAssignJobInfo.getStatus() + ", 跳过该作业");
					}
				} else {
					logger.info(">>> 外包自动派案作业【" + JOB_OUT_AUTO_ASSIGN + "】, 不满足条件跳过该作业!!!");
				}
				return "";
			}
		});


		// 业务日期切换
		logger.info(">>> 开始执行: 业务日期切换作业");
		if (preOpenCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(preOpenCheckJobInfo.getStatus())) {
			JobTaskInfoId batchDateSwitchJobId = new JobTaskInfoId(
					BATCH_DAY_OPEN, wcsCutOver.getCurrDate(),
					JOB_BATCH_SWITCH_RULE);
			batchDateSwitchJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, batchDateSwitchJobId);
			if (batchDateSwitchJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(batchDateSwitchJobInfo
							.getStatus()))) {
				// 开门批切换
				batchDateSwitchJob(ctx, templateEx, wcsCutOver);
			}

		}

		// 批次任务执行完毕设置批次状态为stopped
		logger.info("设置批次状态为: " + JOB_STATUS_STOPPED);
		setBatchStatus(templateEx, JOB_STATUS_STOPPED, BATCH_DAY_OPEN);

		// 更新中间数据库批次状态
		logger.info("更新中间数据库批次状态为: " + MD_JOB_STATUS_OK);
		MiddleJobStatusUtil.createOrUpdateMDBatchStatus(BATCH_DAY_OPEN,
				MD_JOB_STATUS_OK);
		SMSSenderUtil.sendSMSMsg("开门批次跑批成功!");
		logger.info("刷新数据库缓存");
		templateEx.flush();
		logger.info("=== 开门批次执行完成 ===");
	}

	public void runEndJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		// 若参数为1则执行关门批次
		// 设置批次状态
		setBatchStatus(templateEx, JOB_STATUS_RUNNING, BATCH_DAY_END);
		// 更新中间数据库批次状态
		MiddleJobStatusUtil.createOrUpdateMDBatchStatus(BATCH_DAY_END,
				MD_JOB_STATUS_RUNNING);
		// 1.执行关门批次检查
		JobTaskInfoId dayEndPreCheckId = new JobTaskInfoId(BATCH_DAY_END,
				wcsCutOver.getCurrDate(), JOB_DAYEND_PRECHECK);
		JobTaskInfo dayEndPreCheckJobInfo = (JobTaskInfo) templateEx.get(
				JobTaskInfo.class, dayEndPreCheckId);
		JobTaskInfo userCheckOut = null;
		JobTaskInfo repayEntryWriteOffJobInfo = null;
		JobTaskInfo litigaCaseQuitJobInfo = null;
		JobTaskInfo infoOutQuitJobInfo = null;
		JobTaskInfo outTaskQuitJobInfo = null;
		JobTaskInfo outsrcClosingJobInfo = null;
		JobTaskInfo collRecordReportEndJobInfo = null;
		JobTaskInfo moveToHistoryJobInfo = null;
//		JobTaskInfo agentCommissionStatJobInfo = null;
		JobTaskInfo cmsLitigationBackAutoDayEndJobInfo = null;
		JobTaskInfo businessDateSwitchJobInfo = null;


		// 若jobTaskInfo为空值或者状态为failed则执行此批次任务否则跳过此批次任务
		if ((dayEndPreCheckJobInfo == null)
				|| (!JOB_STATUS_STOPPED.equals(dayEndPreCheckJobInfo
						.getStatus()))) {
			// 日终批次(关门批次)前置检查任务作业
			dayEndPreCheckJob(ctx, templateEx, wcsCutOver);
		}
		dayEndPreCheckJobInfo = (JobTaskInfo) templateEx.get(JobTaskInfo.class,
				dayEndPreCheckId);
		// app统一签出
		if (dayEndPreCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(dayEndPreCheckJobInfo.getStatus())) {
			JobTaskInfoId userCheckOutJobId = new JobTaskInfoId(
					BATCH_DAY_END, wcsCutOver.getCurrDate(),
					JOB_USER_CHECKOUT);
			userCheckOut = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, userCheckOutJobId);
			if (userCheckOut == null
					|| (!TASK_STATUS_STOPPED.equals(userCheckOut
							.getStatus()))) {
				// app统一签出
				userChekoutJob(ctx, templateEx, wcsCutOver);
			}
			userCheckOut = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, userCheckOutJobId);

		}
		// 核销还款入账批处理
		if (dayEndPreCheckJobInfo != null
				&& TASK_STATUS_STOPPED.equals(dayEndPreCheckJobInfo.getStatus())) {
			JobTaskInfoId repayEntryWriteOffJobId = new JobTaskInfoId(
					BATCH_DAY_END, wcsCutOver.getCurrDate(),
					JOB_REPAY_ENTRY_WRITEOFF);
			repayEntryWriteOffJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, repayEntryWriteOffJobId);
			if (repayEntryWriteOffJobInfo == null
					|| (!TASK_STATUS_STOPPED.equals(repayEntryWriteOffJobInfo
							.getStatus()))) {
				// 核销还款入账批处理
				repayEntryWriteOffJob(ctx, templateEx, wcsCutOver);
			}
			repayEntryWriteOffJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, repayEntryWriteOffJobId);

		}

		if (dayEndPreCheckJobInfo != null
				&& (TASK_STATUS_STOPPED.equals(dayEndPreCheckJobInfo
						.getStatus()))
				&&repayEntryWriteOffJobInfo != null
				&& (TASK_STATUS_STOPPED.equals(repayEntryWriteOffJobInfo
								.getStatus()))) {
			// 外包自动退案
			JobTaskInfoId outTaskQuitJobId = new JobTaskInfoId(BATCH_DAY_END,
					wcsCutOver.getCurrDate(), JOB_OUTCASE_QUIT);
			outTaskQuitJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, outTaskQuitJobId);
			if ((outTaskQuitJobInfo == null)
					|| (!JOB_STATUS_STOPPED.equals(outTaskQuitJobInfo
							.getStatus()))) {
				outTaskQuitJob(ctx, templateEx, wcsCutOver);
			}
			outTaskQuitJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, outTaskQuitJobId);

			// 符合条件的外包案件转外包关闭队列; 外包退案任务执行完后才能执行此任务
			if (outTaskQuitJobInfo != null
					&& (TASK_STATUS_STOPPED.equals(outTaskQuitJobInfo
							.getStatus()))) {
				JobTaskInfoId outsrcClosingJobId = new JobTaskInfoId(BATCH_DAY_END,
						wcsCutOver.getCurrDate(), JOB_OUTCASE_CLOSING);
				outsrcClosingJobInfo = (JobTaskInfo) templateEx.get(
						JobTaskInfo.class, outsrcClosingJobId);

				if(outsrcClosingJobInfo==null
						|| !StringUtils.equals(JOB_STATUS_STOPPED, outsrcClosingJobInfo.getStatus())){
					outsrcClosingJob(ctx, templateEx, wcsCutOver);
				}
			}

			// 诉讼案件自动退案
			JobTaskInfoId litigaCaseQuitJobId = new JobTaskInfoId(
					BATCH_DAY_END, wcsCutOver.getCurrDate(),
					JOB_LITIGA_CASE_QUIT);
			litigaCaseQuitJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, litigaCaseQuitJobId);
			if ((litigaCaseQuitJobInfo == null)
					|| (!JOB_STATUS_STOPPED.equals(litigaCaseQuitJobInfo
							.getStatus()))) {
				litigaCaseQuitJob(ctx, templateEx, wcsCutOver);
			}
			litigaCaseQuitJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, litigaCaseQuitJobId);

			//外包信息修复自动退案
			JobTaskInfoId infoOutQuitJobId = new JobTaskInfoId(
					BATCH_DAY_END, wcsCutOver.getCurrDate(),
					JOB_OUT_INFO_QUIT);
			infoOutQuitJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, infoOutQuitJobId);
			if ((infoOutQuitJobInfo == null)
					|| (!JOB_STATUS_STOPPED.equals(infoOutQuitJobInfo
							.getStatus()))) {
				infoRepairCaseQuit(ctx, templateEx, wcsCutOver);
			}
			infoOutQuitJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, infoOutQuitJobId);

			// 电催报表处理
			JobTaskInfoId collRecordReportEndJobId = new JobTaskInfoId(
					BATCH_DAY_END, wcsCutOver.getCurrDate(),
					JOB_COLLRECORD_REPORT_JOBEND);
			collRecordReportEndJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, collRecordReportEndJobId);
			if ((collRecordReportEndJobInfo == null)
					|| (!JOB_STATUS_STOPPED.equals(collRecordReportEndJobInfo
							.getStatus()))) {
				collRecordReportEndJob(ctx, templateEx, wcsCutOver);

			}
			collRecordReportEndJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, collRecordReportEndJobId);

			// 转移满意案件
			JobTaskInfoId moveToHistoryJobId = new JobTaskInfoId(BATCH_DAY_END,
					wcsCutOver.getCurrDate(), JOB_MOVETO_HISTORY);
			moveToHistoryJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, moveToHistoryJobId);
			if ((moveToHistoryJobInfo == null)
					|| (!JOB_STATUS_STOPPED.equals(moveToHistoryJobInfo
							.getStatus()))) {

				moveToHistoryJob(ctx, templateEx, wcsCutOver);

			}
			moveToHistoryJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, moveToHistoryJobId);

			// 佣金结算任务
//			if (outTaskQuitJobInfo != null
//					&& (TASK_STATUS_STOPPED.equals(outTaskQuitJobInfo
//							.getStatus()))) {
//
//				JobTaskInfoId agentCommissionStatJobId = new JobTaskInfoId(
//						BATCH_DAY_END, wcsCutOver.getCurrDate(),
//						JOB_COMMISSION_STAT);
//				agentCommissionStatJobInfo = (JobTaskInfo) templateEx.get(
//						JobTaskInfo.class, agentCommissionStatJobId);
//				if ((agentCommissionStatJobInfo == null)
//						|| (!JOB_STATUS_STOPPED
//								.equals(agentCommissionStatJobInfo.getStatus()))) {
//
//					// 佣金结算任务(关门批)
//					agentCommissionStatJob(ctx, templateEx, wcsCutOver);
//				}
//				agentCommissionStatJobInfo = (JobTaskInfo) templateEx.get(
//						JobTaskInfo.class, agentCommissionStatJobId);
//
//			}
			// CMS诉讼标识回传（关门）处理作业
			JobTaskInfoId cmsLitigationBackAutoDayEndJobId = new JobTaskInfoId(
					BATCH_DAY_END, wcsCutOver.getCurrDate(),
					JOB_CMS_LITIGATION_BACK_AUTO_DAYEND);
			cmsLitigationBackAutoDayEndJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, cmsLitigationBackAutoDayEndJobId);
			if ((cmsLitigationBackAutoDayEndJobInfo == null)
					|| (!JOB_STATUS_STOPPED
							.equals(cmsLitigationBackAutoDayEndJobInfo
									.getStatus()))) {
				// CMS诉讼标识回传（关门）处理作业
				cmsLitigationBackAutoDayEndJob(ctx, templateEx, wcsCutOver);

			}
			cmsLitigationBackAutoDayEndJobInfo = (JobTaskInfo) templateEx.get(
					JobTaskInfo.class, cmsLitigationBackAutoDayEndJobId);

			// 业务日期切换任务作业
			if (outTaskQuitJobInfo != null
					&& (TASK_STATUS_STOPPED.equals(outTaskQuitJobInfo
							.getStatus()))) {
				JobTaskInfoId businessDateSwitchJobId = new JobTaskInfoId(
						BATCH_DAY_END, wcsCutOver.getCurrDate(),
						JOB_BUSINESS_DATE_SWITCH);
				businessDateSwitchJobInfo = (JobTaskInfo) templateEx.get(
						JobTaskInfo.class, businessDateSwitchJobId);
				if ((businessDateSwitchJobInfo == null)
						|| (!JOB_STATUS_STOPPED
								.equals(businessDateSwitchJobInfo.getStatus()))) {

					// 业务日期切换任务作业(关门批)
					businessDateSwitchJob(ctx, templateEx, wcsCutOver);
				}

			}

		}

		// 执行完毕后设置批次状态
		// 批次任务执行完毕设置批次状态为stopped
		setBatchStatus(templateEx, JOB_STATUS_STOPPED, BATCH_DAY_END);
		// 更新中间数据库批次状态
		MiddleJobStatusUtil.createOrUpdateMDBatchStatus(BATCH_DAY_END,
				MD_JOB_STATUS_OK);
		SMSSenderUtil.sendSMSMsg("关门批次跑批成功!");
		templateEx.flush();
	}

	/**
	 * app用户签出
	 * @param ctx
	 * @param templateEx
	 * @param wcsCutOver
	 * @throws Exception
	 */
	private void userChekoutJob(ApplicationContext ctx, HibernateTemplateEx templateEx, CutOver wcsCutOver)
		throws Exception {
		try {
			UserCheckOutJob userCheckOut = new UserCheckOutJob();
			userCheckOut.checkOutJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行app用户签出作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e,
					GacBatchConstants.JOB_REPAY_ENTRY_WRITEOFF, wcsCutOver,
					ctx, templateEx, GacBatchConstants.BATCH_DAY_END,
					SMSMessage);
		}
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	public static void setBatchStatus(HibernateTemplateEx templateEx,
			String status, String batchType) {
		JobTaskControl jobTaskControl = (JobTaskControl) templateEx.get(
				JobTaskControl.class, batchType);
		jobTaskControl.setStatus(status);
		templateEx.saveOrUpdate(jobTaskControl);
		templateEx.flush();

	}

	// 执行开门批次检查
	public static void preOpenCheckJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx) throws Exception {
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		try {
			DayOpenPreCheckJob preCheckJob = new DayOpenPreCheckJob();
			preCheckJob.preCheckJob(ctx);

		} catch (Exception e) {
			String SmsMessage = "执行开门批次检查任务出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_TASK_PRE_CHECK,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SmsMessage);
		}
	}

	// 执行核销案件处理任务
	public static void writeOffODJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx) throws Exception {
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		try {
			WriteoffOverdueDayJob wfODJob = new WriteoffOverdueDayJob();
			wfODJob.writeoffOverdueDay(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次核销案件处理任务出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_TASK_WRITE_OFF_OD,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	public static void importDataJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx) throws Exception {
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		try {
			ImportDataJob importDataJob = new ImportDataJob();
			importDataJob.importData(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次导数任务出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_IMPORT_DATA,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 批量更新经销商数据
	 * @param ctx
	 * @param templateEx
	 * @throws Exception
	 */
	public static void updateDealerDataJobTask(ApplicationContext ctx,
			HibernateTemplateEx templateEx) throws Exception {
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		try {
			UpdateDealerDataJobTask updateDealerDataJobTask = new UpdateDealerDataJobTask();
			updateDealerDataJobTask.updateData(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次批量更新经销商数据出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_UPDATE_DEALER,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	public static void prepareCollectJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx) throws Exception {
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		try {
			PrepareCollectJob prepareCollectJob = new PrepareCollectJob();
			prepareCollectJob.prepareCollect(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次入催案件预处理任务出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_PREPARE_COLL,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	public static void createCaseJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx) throws Exception {
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		try {
			CreateCaseJob createCaseJob = new CreateCaseJob();
			createCaseJob.createCase(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次案件创建任务出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_CREATE_CASE,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	public static void summaryCaseJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx) throws Exception {
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		try {
			SummaryCaseJob summaryCaseJob = new SummaryCaseJob();
			summaryCaseJob.summaryCase(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次汇总案件信息任务作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_SUMMARY_CASE,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 更新任务状态
	 *
	 * @param batchType
	 *            批次类型, 如 BATCH_DAY_OPEN
	 * @param jobTask
	 *            要更新的任务,如 JOB_SUMMARY_CASE
	 * @param status
	 *            要设置的任务状态,如 TASK_STATUS_FAILED
	 */
	public static JobTaskInfo updateJobTaskStatus(String batchType,
			String jobTask, String status, String flag) {
		HibernateTemplateEx templateEx = HibernateTemplateEx.getInstance();

		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();

		JobTaskInfoId jobTaskInfoId = new JobTaskInfoId(batchType, wcsCutOver
				.getCurrDate(), jobTask);
		JobTaskInfo jobTaskInfo = (JobTaskInfo) templateEx.get(
				JobTaskInfo.class, jobTaskInfoId);
		if (jobTaskInfo == null) {
			jobTaskInfo = new JobTaskInfo();
		}
		if ("1".equals(flag)) {
			jobTaskInfo.setStartTime(new Date());
		} else {
			jobTaskInfo.setStopTime(new Date());
		}
		jobTaskInfo.setId(jobTaskInfoId);
		jobTaskInfo.setStatus(status);
		templateEx.saveOrUpdate(jobTaskInfo);

		return jobTaskInfo;
	}

	/**
	 * 任务执行遇到异常的时候执行
	 *
	 * @param e
	 *            遇到的异常
	 * @param jobTtask
	 *            执行的任务,如 JOB_SUMMARY_CASE
	 * @param wcsCutOver
	 *            业务日期信息
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param batchType
	 *            批次类型， 如 BATCH_DAY_OPEN
	 * @param smsMsg
	 *            要发送给异常处理人员的短信内容
	 * @throws Exception
	 */
	public static void actWhenJobTaskException(Exception e, String jobTtask,
			CutOver wcsCutOver, ApplicationContext ctx,
			HibernateTemplateEx templateEx, String batchType, String smsMsg)
			throws Exception {
		e.printStackTrace();
		logger.info(e.toString(),e);
		// 捕捉到异常，执行批次任务失败将批次任务状态更新为Failed并将批次状态更新为Stopped
		JobTaskInfoId jobTaskInfoId = new JobTaskInfoId(batchType, wcsCutOver
				.getCurrDate(), jobTtask);
		JobTaskInfo jobTaskInfo = (JobTaskInfo) templateEx.get(
				JobTaskInfo.class, jobTaskInfoId);
		if (jobTaskInfo != null) {
			jobTaskInfo.setId(jobTaskInfoId);
			jobTaskInfo.setStopTime(new Date());
			jobTaskInfo.setStatus(TASK_STATUS_FAILED);
			templateEx.saveOrUpdate(jobTaskInfo);
			templateEx.flush();
		}
		setBatchStatus(templateEx, JOB_STATUS_STOPPED, batchType);
		MiddleJobStatusUtil.createOrUpdateMDBatchStatus(batchType,
				MD_JOB_STATUS_ERROR);
		SMSSenderUtil.sendSMSMsg(smsMsg);

		throw e;
	}

	/**
	 * 电催报表处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void collRecordReportJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			CollRecordReportJob collRecordReportJob = new CollRecordReportJob();
			collRecordReportJob.collRecordReport(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次电催报表处理任务作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_COLLRECORD_REPORT,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 承诺还款处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void ptpMonitorJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			PtpMonitorJob ptpMonitorJob = new PtpMonitorJob();
			ptpMonitorJob.ptpMonitor(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次承诺还款处理任务作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_PTP_MONITOR,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * CMS核销批处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void cmsWriteoffAutoJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			CmsWriteoffAutoJob cmsWriteoffAutoJob = new CmsWriteoffAutoJob();
			cmsWriteoffAutoJob.cmsWriteoffAuto(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次CMS核销批处理任务作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_CMS_WRITEOFF,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 核销前案件还款记录批处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void beforeWriteOffAmtJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			BeforeWriteOffAmtJob beforeWriteOffAmtJob = new BeforeWriteOffAmtJob();
			beforeWriteOffAmtJob.beforeWriteOffAmtJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次核销前案件还款记录批处理任务作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_BEFORE_WRITEOFF_AMT,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}


	/**
	 * 核销还款入账批处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void repayEntryWriteOffJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			RepayEntryWriteOffJob repayEntryWriteOffJob = new RepayEntryWriteOffJob();
			repayEntryWriteOffJob.repayEntryWriteOffJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次核销还款入账批处理任务作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e,
					GacBatchConstants.JOB_REPAY_ENTRY_WRITEOFF, wcsCutOver,
					ctx, templateEx, GacBatchConstants.BATCH_DAY_END,
					SMSMessage);
		}
	}
	/**
	 * 利息计算批处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void interestAutoJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			InterestAutoJob interestAutoJob = new InterestAutoJob();
			interestAutoJob.interestAutoJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次利息计算批处理任务作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_INTEREST_AUTO,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * GL费用事件批处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void chargeAutoJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			ChargeAutoJob chargeAutoJob = new ChargeAutoJob();
			chargeAutoJob.chargeAutoJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次GL费用事件批处理任务作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_CHARGE_AUTO,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}


	/**
	 * 满意案件处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void satisfyCaseJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			SatisfyCaseJob satisfyCaseJob = new SatisfyCaseJob();
			satisfyCaseJob.satisfyCaseJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次满意案件处理任务作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_SATISFY_CASE,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 风险分类作业
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void riskClassifyJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			RiskClassifyJob riskClassifyJob = new RiskClassifyJob();
			riskClassifyJob.riskClassifyJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次风险分类作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_RISK_CLASSIFY,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 案件代管回收批处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void entrustmentAutoJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			EntrustmentAutoJob entrustmentAutoJob = new EntrustmentAutoJob();
			entrustmentAutoJob.entrustmentAutoJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次案件代管回收批处理出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_ENTRUSTMENT_AUTO,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 任务分配
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void taskAssignmentJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			TaskAssignmentJob taskAssignmentJob = new TaskAssignmentJob();
			taskAssignmentJob.taskAssignmentJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次任务分配处理出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_REASSIGN_CASE,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 外包诉讼标识划分
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void outLitFlagDivideJob(ApplicationContext ctx,
										 HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			OutLitFlagDivideJob outLitFlagDivideJob = new OutLitFlagDivideJob();
			outLitFlagDivideJob.outLitFlagDivideJob(ctx);

		} catch (Exception e) {
			e.printStackTrace();
			logger.info("--outLitFlagDivideJob=" + e.getMessage());
			String SMSMessage = "执行开门批次外包诉讼标识划分出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_OUTLITFLAG_DIVIDE,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 任务状态更新
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void UpdateTaskStatusJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			UpdateTaskStatusJob updateTaskStatusJob = new UpdateTaskStatusJob();
			updateTaskStatusJob.updateTaskStatusJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次任务状态更新出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e,
					GacBatchConstants.JOB_UPDATE_TASK_STATUS, wcsCutOver, ctx,
					templateEx, GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 信息修复处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void skipTraceJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			SkipTraceJob skipTraceJob = new SkipTraceJob();
			skipTraceJob.skipTraceJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次信息修复处理出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_SKIPTRACE,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 提醒批处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void taskRemindJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			TaskRemindJob taskRemindJob = new TaskRemindJob();
			taskRemindJob.taskRemindJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次提醒批处理出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_TASK_REMIND,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 自动短信批处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void smsAutoRuleJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			SmsAutoRuleJob smsAutoRuleJob = new SmsAutoRuleJob();
			smsAutoRuleJob.smsAutoRuleJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次自动短信批处理出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_SMS_AUTO_RULE,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 自动信函批处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void letterAutoRuleJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			LetterAutoRuleJob letterAutoRuleJob = new LetterAutoRuleJob();
			letterAutoRuleJob.letterAutoRuleJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次自动信函批处理出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_LETTER_AUTO_RULE,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * GL文件生成批处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void glEveryDayTaskJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			GlEveryDayTaskJob glEveryDayTaskJob = new GlEveryDayTaskJob();
			glEveryDayTaskJob.glEveryDayTaskJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次GL文件生成批处理出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_GL_EVERY_DAY_TASK,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 诉讼标识回传处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void cmsLitigationBackAutoJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			CmsLitigationBackAutoJob cmsLBAutoJob = new CmsLitigationBackAutoJob();
			cmsLBAutoJob.litBackAuto(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次CMS诉讼标识回传开门处理作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_LB_AUTO_RULE,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}
	/**
	 * 外包公司合作关系处理
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void agentPartnerHandlerJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
					throws Exception {
		try {
			AgentPartnerHandlerJob agentPartnerHandlerJob = new AgentPartnerHandlerJob();
			agentPartnerHandlerJob.agentPartnerHandlerJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次外包公司合作关系处理作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_AGENT_PARTNER_HANDLER,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 开门批切换
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void batchDateSwitchJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			BatchDateSwitchJob batchDateSwitchJob = new BatchDateSwitchJob();
			batchDateSwitchJob.batchSwitchJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次业务日期切换作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_BATCH_SWITCH_RULE,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	public static void resetCaseJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx) throws Exception {
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		try {
			ResetCaseJob resetCaseJob = new ResetCaseJob();
			resetCaseJob.resetCase(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次重复入催案件重置任务作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_RESET_CASE,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 更新案件信息
	 * @param ctx
	 * @param templateEx
	 * @throws Exception
	 */
	public static void updateCaseJobTask(ApplicationContext ctx,
			HibernateTemplateEx templateEx) throws Exception {
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		try {
			UpdateCaseJob updateCaseJobTask = new UpdateCaseJob();
			updateCaseJobTask.updateData(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次更新案件信息任务作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_UPDATE_CASE,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	int getMinutesTime(String timeString) {
		return getMinutesTime(getHour(timeString), getMinute(timeString));
	}

	int getCurrentMinuteTime() {
		Timestamp currentTimestamp = new Timestamp(System.currentTimeMillis());
		return getMinutesTime(currentTimestamp.getHours(), currentTimestamp
				.getMinutes());
	}

	int getMinutesTime(Integer hour, Integer minute) {
		return hour * 60 + minute;
	}

	int getHour(String timeString) {
		return Integer.parseInt(timeString.substring(0, 2));
	}

	int getMinute(String timeString) {
		return Integer.parseInt(timeString.substring(3));
	}

	// 关门批次相关任务
	/**
	 * 日终批次(关门批次)前置检查任务作业
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void dayEndPreCheckJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			DayEndPreCheckJob dayEndPreCheckJob = new DayEndPreCheckJob();
			dayEndPreCheckJob.dayEndPreCheckJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行关门批次前置检查任务作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_DAYEND_PRECHECK,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_END, SMSMessage);
		}
	}

	/**
	 * 外包自动退案
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void outTaskQuitJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			OutTaskQuitJob outTaskQuitJob = new OutTaskQuitJob();
			outTaskQuitJob.outTaskQuitJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行关门批次外包自动退案作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_OUTCASE_QUIT,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_END, SMSMessage);
		}
	}

	/**
	 * 符合条件的外包案件转外包关闭队列
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void outsrcClosingJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			OutsrcClosingJob outsrcClosingJob = new OutsrcClosingJob();
			outsrcClosingJob.outsrcClosingJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行关门批次外包案件转外包关闭队列作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_OUTCASE_CLOSING,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_END, SMSMessage);
		}
	}

	/**
	 * 诉讼案件自动退案
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void litigaCaseQuitJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			LitigaCaseQuitJob litigaCaseQuitJob = new LitigaCaseQuitJob();
			litigaCaseQuitJob.litigaCaseQuitJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行关门批次诉讼案件自动退案作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_LITIGA_CASE_QUIT,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_END, SMSMessage);
		}
	}

	/**
	 * 外包信息修复自动退案
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void infoRepairCaseQuit(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			OutInfoRepairQuitJob outInfoRepairQuitJob = new OutInfoRepairQuitJob();
			outInfoRepairQuitJob.outTaskQuitJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行关门批次外包信息修复案件自动退案作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_OUT_INFO_QUIT,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_END, SMSMessage);
		}
	}

	/**
	 * 电催报表处理(关门批)
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void collRecordReportEndJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			CollRecordReportEndJob collRecordReportEndJob = new CollRecordReportEndJob();
			collRecordReportEndJob.collRecordReportEndJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行关门批次电催报表处理出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e,
					GacBatchConstants.JOB_COLLRECORD_REPORT_JOBEND, wcsCutOver,
					ctx, templateEx, GacBatchConstants.BATCH_DAY_END,
					SMSMessage);
		}
	}

	/**
	 * 转移满意案件(关门批)
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void moveToHistoryJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			MoveToHistoryJob moveToHistoryJob = new MoveToHistoryJob();
			moveToHistoryJob.moveToHistoryJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行关门批次转移满意案件出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_MOVETO_HISTORY,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_END, SMSMessage);
		}
	}

	/**
	 * 佣金结算任务(关门批)
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception

	public static void agentCommissionStatJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			AgentCommissionStatJob agentCommissionStatJob = new AgentCommissionStatJob();
			agentCommissionStatJob.agentCommissionStatJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行关门批次佣金结算任务出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_COMMISSION_STAT,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_END, SMSMessage);
		}
	}
    */
	/**
	 * 佣金结算任务
	 * @param ctx
	 * @param templateEx
	 * @param wcsCutOver
	 * @throws Exception
	 */
	public static void agentCommissionJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			AgentCommissionJob agentCommissionStatJob = new AgentCommissionJob();
			agentCommissionStatJob.agentCommissionStatJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次佣金结算任务出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_COMMISSION_STAT,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_END, SMSMessage);
		}
	}

	/**
	 * 外包自动派案作业
	 * @param ctx
	 * @param templateEx
	 * @param wcsCutOver
	 * @throws Exception
	 */
	public static void outAutoAssignJob(ApplicationContext ctx, HibernateTemplateEx templateEx, CutOver wcsCutOver) throws Exception {
		try {
			OutAutoAssignJob outAutoAssignJob = new OutAutoAssignJob();
			outAutoAssignJob.outAutoAssignJob(ctx);
		} catch (Exception e) {
			String SMSMessage = "执行开门批次外包自动派案作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_OUT_AUTO_ASSIGN, wcsCutOver, ctx, templateEx, GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 外包自动派案月初快照作业
	 * @param ctx
	 * @param templateEx
	 * @param wcsCutOver
	 * @throws Exception
	 */
	public static void outAutoAssignMonthSnapshotJob(ApplicationContext ctx, HibernateTemplateEx templateEx, CutOver wcsCutOver) throws Exception {
		try {
			OutAutoAssignMonthSnapshotJob outAutoAssignMonthSnapshotJob = new OutAutoAssignMonthSnapshotJob();
			outAutoAssignMonthSnapshotJob.outAutoAssignMonthSnapshotJob(ctx);
		} catch (Exception e) {
			String SMSMessage = "执行开门批次外包自动派案月初快照作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_OUT_AUTO_ASSIGN_MONTH_SNAPSHOT, wcsCutOver, ctx, templateEx, GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}


	/**
	 * WCS数据库归档作业
	 * @param ctx
	 * @param templateEx
	 * @param wcsCutOver
	 * @throws Exception
	 */
	public static void wcsDbArchiveJob(ApplicationContext ctx, HibernateTemplateEx templateEx, CutOver wcsCutOver) throws Exception {
		try {
			new WcsDbArchiveJob().wcsArchiveJob(ctx);
		} catch (Exception e) {
			String SMSMessage = "执行开门批次WCS数据库归档作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_WCS_DB_ARCHIVE, wcsCutOver, ctx, templateEx, GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * WCS中间库数据同步作业
	 * @param ctx
	 * @param templateEx
	 * @param wcsCutOver
	 * @throws Exception
	 */
	public static void wcsmdDbSyncJob(ApplicationContext ctx, HibernateTemplateEx templateEx, CutOver wcsCutOver) throws Exception {
		try {
			new WcsmdDbSyncJob().wcsmdDbSyncJob(ctx);
		} catch (Exception e) {
			String SMSMessage = "执行开门批次WCS中间库数据同步作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_WCS_MD_SYNC, wcsCutOver, ctx, templateEx, GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * WCS数据库恢复作业
	 * @param ctx
	 * @param templateEx
	 * @param wcsCutOver
	 * @throws Exception
	 */
	public static void wcsDbRestoreJob(ApplicationContext ctx, HibernateTemplateEx templateEx, CutOver wcsCutOver) throws Exception {
		try {
			new WcsDbRestoreJob().wcsRestoreJob(ctx);
		} catch (Exception e) {
			String SMSMessage = "执行开门批次WCS数据库恢复作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_WCS_DB_RESTORE, wcsCutOver, ctx, templateEx, GacBatchConstants.BATCH_DAY_OPEN, SMSMessage);
		}
	}

	/**
	 * 影像资料下载任务
	 * @param ctx
	 * @param templateEx
	 * @throws Exception
	 */
	public static void downAttachJobInfo(ApplicationContext ctx,
			HibernateTemplateEx templateEx, JobTaskInfo jobTaskInfo){
		try {
			DownAttachmentJob downAttachmentJob = new DownAttachmentJob();
			downAttachmentJob.downAttachmentJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行开门批次下载附件任务出现异常导致批次中断，请盘查原因!";
//			actWhenJobTaskException(e, GacBatchConstants.JOB_COMMISSION_STAT,
//					wcsCutOver, ctx, templateEx,
//					GacBatchConstants.BATCH_DAY_END, SMSMessage);

			logger.info(e.toString(),e);
			// 捕捉到异常，执行批次任务失败将批次任务状态更新为Failed并将批次状态更新为Stopped
			if (jobTaskInfo != null) {
//				jobTaskInfo.setId(jobTaskInfoId);
				jobTaskInfo.setStopTime(new Date());
				jobTaskInfo.setStatus(TASK_STATUS_FAILED);
				templateEx.saveOrUpdate(jobTaskInfo);
				templateEx.flush();
			}
			SMSSenderUtil.sendSMSMsg(SMSMessage);
		}
	}
	/**
	 * 信息修复分案任务
	 * @param ctx
	 * @param templateEx
	 * @param wcsCutOver
	 * @throws Exception
	 */
	public static void skipTraceReassignJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver) throws Exception {
		try {
			SkipTraceReassignJob skipTraceReassignJob = new SkipTraceReassignJob();
			skipTraceReassignJob.skipTraceJobReassign(ctx);
		} catch (Exception e) {
			String SMSMessage = "执行开门批次信息修复任务分配出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e, GacBatchConstants.JOB_COMMISSION_STAT,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_END, SMSMessage);
		}
	}
	/**
	 * CMS诉讼标识回传（关门）处理作业
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void cmsLitigationBackAutoDayEndJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			CmsLitigationBackAutoDayEndJob cmsLitigationBackAutoDayEndJob = new CmsLitigationBackAutoDayEndJob();
			cmsLitigationBackAutoDayEndJob.cmsLitigationBackAutoDayEndJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行关门批次CMS诉讼标识回传（关门）处理作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e,
					GacBatchConstants.JOB_CMS_LITIGATION_BACK_AUTO_DAYEND,
					wcsCutOver, ctx, templateEx,
					GacBatchConstants.BATCH_DAY_END, SMSMessage);
		}
	}

	/**
	 * 业务日期切换任务作业(关门批)
	 *
	 * @param ctx
	 *            ApplicationContext
	 * @param templateEx
	 *            HibernateTemplateEx
	 * @param wcsCutOver
	 *            业务日期
	 * @throws Exception
	 */
	public static void businessDateSwitchJob(ApplicationContext ctx,
			HibernateTemplateEx templateEx, CutOver wcsCutOver)
			throws Exception {
		try {
			BusinessDateSwitchJob businessDateSwitchJob = new BusinessDateSwitchJob();
			businessDateSwitchJob.businessDateSwitchJob(ctx);

		} catch (Exception e) {
			String SMSMessage = "执行关门批次业务日期切换任务作业出现异常导致批次中断，请盘查原因!";
			actWhenJobTaskException(e,
					GacBatchConstants.JOB_BUSINESS_DATE_SWITCH, wcsCutOver,
					ctx, templateEx, GacBatchConstants.BATCH_DAY_END,
					SMSMessage);
		}
	}

	public static void updateGacDataTaskLog(HibernateTemplateEx templateEx,
			String taskName, Date bizDate, Calendar startTime,
			Calendar stopTime, String comment) {
		logger.info(taskName + ", updateGacDataTaskLog begin...");
		GacDataTaskLogId gacDataTaskLogId = new GacDataTaskLogId();
		gacDataTaskLogId.setTaskName(taskName);
		gacDataTaskLogId.setTaskDate(bizDate);

		GacDataTaskLog gacDataTaskLog = new GacDataTaskLog();
		gacDataTaskLog.setId(gacDataTaskLogId);

		gacDataTaskLog.setStartTime(new Timestamp(startTime.getTimeInMillis()));
		gacDataTaskLog.setStopTime(new Timestamp(stopTime.getTimeInMillis()));
		gacDataTaskLog.setComments(comment);
		templateEx.saveOrUpdate(gacDataTaskLog);
		logger.info(taskName + ", updateGacDataTaskLog end...");
	}
}
