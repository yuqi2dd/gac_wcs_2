package net.atos.wcs.batch.remind;

import java.sql.SQLException;
import java.util.Iterator;
import java.util.List;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.remind.RemindInfo;
import net.atos.wcs.entity.remind.PositionChannel;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.rule.help.RuleExecuteHelper;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.springframework.orm.hibernate3.HibernateCallback;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.constants.WfConstants;

public class TaskRemindWorkerThread extends Thread implements CCaseConstants,
		WfConstants {

	static Logger logger = Logger.getLogger(TaskRemindWorkerThread.class);

	private volatile Throwable ex = null;

	private SQL taskSql = null;

	private SQL roleChannelSql = null;

	public void run() {
		try {
			HibernateTemplateEx.getInstance().executeWithSession(
					new HibernateCallback() {
						public Object doInHibernate(Session session)
								throws HibernateException, SQLException {
							 generateRemind();
							return null;
						}
					});
		} catch (Throwable e) {
			e.printStackTrace();
			ex = e;
			logger.fatal("reassign faild!", e);
		}
	}

	private void generateRemind() {
		List taskList = prepareTaskInfo();
		RuTask ruTask = null;
		CaseSumNew casesum = null;
		String caseStage = null;
		String remindTaskId = null;
		List roleChannelList = null;
		for (Iterator iterator = taskList.iterator(); iterator.hasNext();) {
			Object[] o = (Object[]) iterator.next();
			ruTask = (RuTask) o[0];
			casesum = (CaseSumNew) o[1];
			caseStage = (String) o[2];
			remindTaskId = handleTaskRemind(ruTask, caseStage);

			roleChannelList = getRoleChannel(remindTaskId);
			saveRemind(ruTask, casesum, roleChannelList);
		}

	}

	private String handleTaskRemind(RuTask ruTask, String stage) {
//		String taskQue = null;
//		RuleExecuteHelper ruleExecute = RuleExecuteHelper.getInstance();
//		if (stage != null && stage.equals("FIELD_COLL")) {
//			taskQue = ruleExecute.calcFiledRemindTask(ruTask);
//		} else if (stage != null && stage.equals("OUTSR_COLL")) {
//			taskQue = ruleExecute.calcOcaRemindTask(ruTask);
//			if (taskQue == null) {
//				taskQue = ruleExecute.calcOraRemindTask(ruTask);
//			}
//		} else if (stage != null && stage.equals("LITIG_COLL")) {
//			taskQue = ruleExecute.calcOlfRemindTask(ruTask);
//		}
//		return taskQue;
		return null;
	}

	/*
	 * prepareTaskInfo
	 */
	private List prepareTaskInfo() {
		taskSql = SQL.begin()
				.sql("select task,tc.caseTypeId from RuTask task inner join TaskCategory tc on task.taskCategoryId = tc.taskCategoryId and task.closedTime is null"
								+ " left join CaseSumNew ccs on ru.caseId = css.caseId").end();
		List queryList = HibernateTemplateEx.getInstance().findByHQL(this.taskSql);
		return queryList;
	}

	private List getRoleChannel(String taskque) {
		roleChannelSql = SQL.begin().sql(
				"from RoleChannel rc where rc.taskTypeName =? ").end();
		roleChannelSql.setParam(0, taskque);
		List queryList = HibernateTemplateEx.getInstance().findByHQL(
				this.roleChannelSql);
		return queryList;
	}

	private void saveRemind(final RuTask ruTask, final CaseSumNew casesum,
			final List roleChanneList) {
		HibernateTemplateEx.getInstance().runInTransaction(
				new HibernateRunnable() {
					public Object doInHibernate(Session session)
							throws HibernateException {
						RemindInfo remindInfo = new RemindInfo();
						remindInfo.setCaseId(ruTask.getCaseId());
						remindInfo.setStatus("0");
						remindInfo.setTaskId(ruTask.getTaskId());
						String content = null;
						for (Iterator iterator = roleChanneList.iterator(); iterator
								.hasNext();) {
							PositionChannel roleChannel = (PositionChannel) iterator
									.next();
							remindInfo.setRemindType(roleChannel.getChannel());
							remindInfo.setTaskCategoryId(roleChannel
									.getTaskTypeName());
							content = null;
							content = "您跟进的案件编号为" + casesum.getContractId()
									+ "客户XX 所在城市XX 的案件已逾期 X天，";
							if ("0".equals(roleChannel.getRemindType())) {
								remindInfo
										.setContent(content + "请跟进催收员提交催收报告！");
							} else if ("1".equals(roleChannel.getRemindType())) {
								remindInfo.setUserId(ruTask.getUserId());
								remindInfo.setContent(content + "请及时提交实地催收报告！");
							} else if ("2".equals(roleChannel.getRemindType())) {
								remindInfo.setContent(content + "请及时提交收车报告！");
							} else if ("3".equals(roleChannel.getRemindType())) {
								remindInfo.setContent(content + "请及时提交收款报告！");
							} else if ("4".equals(roleChannel.getRemindType())) {
								remindInfo.setContent(content + "请及时提交法院程序报告！");
							}
							HibernateTemplateEx.getInstance().save(remindInfo);
						}
						return null;
					}
				});

	}
}
