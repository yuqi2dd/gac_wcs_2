package net.atos.wcs.batch.outLitFlag;

import java.util.*;

import net.atos.wcs.task.helper.TaskHelper;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import com.atos.batch.BatchRunListener;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.caseflag.web.FlagMaintainWebAction;
import net.atos.wcs.entity.cases.CaseSumNew;
import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;

/**
 * 
 * 外包诉讼标识划分任务
 *
 *将“当天处于待外包队列或者外包出去的几手队列，逾期天数>=180且<=300合同”统计其“外包派案标识”的分布，根据比例对部分合同的“诉讼外包标识”的值进行重置（重置时同步对任务岗位进行重置，和手工打标一样效果）
 * 只处理上个月核销的合同
 */
public class OutLitFlagDivideJob extends JobTask implements CCaseConstants,GacBatchConstants {
	/**
	 * 非web应用调用此函数开始任务
	 * 
	 * @param ctx
	 * @throws Exception
	 */
	public void outLitFlagDivideJob(ApplicationContext ctx) throws Exception {
		this.setSeq(2030);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_OUTLITFLAG_DIVIDE);
		this.setTaskName(GacBatchConstants.JOB_OUTLITFLAG_DIVIDE);

		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_OUTLITFLAG_DIVIDE,
				SchedulerConstant.JOB_STATUS_RUNNING, "1");
		run(null);

		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_OUTLITFLAG_DIVIDE,
				SchedulerConstant.JOB_STATUS_STOPPED, "2");
	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		this.addMessage("划分外包诉讼标识-开始");
		//是否月初
		Date currDt = DateUtils.getBusinessDate("0001");
		Calendar cal=Calendar.getInstance();
		cal.setTime(currDt);
		int day = cal.get(Calendar.DAY_OF_MONTH);
		if(day != 2){
			addMessages("非月初不需要进行180至360天合同的外包诉讼标识划分");
			return;
		}

		// 系统参数中配置的外包诉讼标识打标比例
		SQL outLitRateSql = SQL.begin()
				.sql("SELECT PARAM_VALUE FROM SM_SYSTEM_PARAM WHERE PARAM_NAME ='OUT_LIT_FLAG_PCT' AND ISVALID ='Y'")
				.end();
		Map rateMap = JdbcTemplateEx.getInstance().findFirst(outLitRateSql);
		float outLitRate = Float.parseFloat(rateMap.get("PARAM_VALUE").toString());

		int hasFlagNum = 0;// 当前打标数量
		int noFlagNum = 0;// 当前没打标数量
		int needFlagNum = 0;// 配置应打标数量
		int dealNum = 0;// 此次任务需要处理的数量
		String sourceFlag = "";// 被改标识
		String targeFlag = "";// 目标标识

		SQL sql = SQL.begin()
				.sql("SELECT c.OUTSOURCE_LITIGA_FLAG ,COUNT(*) as NUM FROM CM_CASE_SUM c, TH_RU_TASK t, BD_WRITEOFFS b")
				.sql(" WHERE c.CASE_ID = t.CASE_ID")
				.sql("  AND c.CASE_ID = b.CASE_ID ")
				.sql(" AND t.CLOSED_TIME IS NULL")
				.sql(" AND t.TASK_CATEGORY_ID IN ('PRE_OUTSOC','OUTSOC_ONE','OUTSOC_TWO','OUTSOC_THR','OUTSOC_FOR','OUTSOC_FIV')")
				.sql(" AND c.WRITE_OFF_FLAG ='Y'")
				.sql(" AND c.OVERDUE_DD >=180")
				.sql(" AND c.OVERDUE_DD <=300")
				.sql(" AND c.SME_FLAG ='N'")
				.sql(" AND c.OUTSOURCE_LITIGA_TYPE = ?",OUT_LIT_TYPE_SYSTEM)
				.sql("  AND b.CMSWRITEOFFDATE >= TRUNC(ADD_MONTHS(SYSDATE, -1), 'MM')")
				//.sql(" AND t.POSITION_ID IN ('GAC1020102','GAC1040102')")
				.sql(" GROUP BY c.OUTSOURCE_LITIGA_FLAG ")
				.end();
		List<Map> currentNums = JdbcTemplateEx.getInstance().find(sql);
		for (Map numMap : currentNums) {
			if ("Y".equals(numMap.get("OUTSOURCE_LITIGA_FLAG"))) {
				hasFlagNum = Integer.parseInt(numMap.get("NUM") + "");
			} else if ("N".equals(numMap.get("OUTSOURCE_LITIGA_FLAG"))) {
				noFlagNum = Integer.parseInt(numMap.get("NUM") + "");
			}
		}
		needFlagNum = (int) Math.ceil((hasFlagNum + noFlagNum) * outLitRate);

		// 确定要划分的数量和方向
		if (needFlagNum > hasFlagNum) {// 需要对部分合同进行打标
			dealNum = needFlagNum - hasFlagNum;
			sourceFlag = "N";
			targeFlag = "Y";
		} else if (needFlagNum < hasFlagNum) {// 需要对部分合同取消打标
			dealNum = hasFlagNum - needFlagNum;
			sourceFlag = "Y";
			targeFlag = "N";
		}

		if (!"".equals(sourceFlag)) {
			List<String> changeFlagCaseList = new ArrayList<String>();// 只需更改标识的合同
			List<Map<String, String>> transferCaseList = new ArrayList<Map<String, String>>();// 需要同时更改标识和重新派案的合同
			// 查询需要处理的合同
			SQL sql2 = SQL.begin()
					.sql("SELECT c.CASE_ID, t.TASK_CATEGORY_ID, c.REGION_CDE FROM CM_CASE_SUM c, TH_RU_TASK t, BD_WRITEOFFS b")
					.sql(" WHERE c.CASE_ID = t.CASE_ID")
					.sql("  AND c.CASE_ID = b.CASE_ID ")
					.sql(" AND t.CLOSED_TIME IS NULL")
					.sql(" AND t.TASK_CATEGORY_ID IN ('PRE_OUTSOC','OUTSOC_ONE','OUTSOC_TWO','OUTSOC_THR','OUTSOC_FOR','OUTSOC_FIV')")
					.sql(" AND c.WRITE_OFF_FLAG ='Y'")
					.sql(" AND c.OVERDUE_DD >= 180")
					.sql(" AND c.OVERDUE_DD <= 300")
					.sql(" AND c.SME_FLAG ='N'")
					.sql(" AND c.OUTSOURCE_LITIGA_TYPE = ?",OUT_LIT_TYPE_SYSTEM)
					.sql("  AND b.CMSWRITEOFFDATE >= TRUNC(ADD_MONTHS(SYSDATE, -1), 'MM')")
//					.sql(" AND t.POSITION_ID IN ('GAC1020102','GAC1040102')")
					.sql(" AND c.OUTSOURCE_LITIGA_FLAG = ?", sourceFlag)
					.sql(" AND ROWNUM <= ?", dealNum)
					.end();
			List<Map<String, String>> totalCaseList = JdbcTemplateEx.getInstance().find(sql2);
			for (Map<String, String> tempCase : totalCaseList) {
				if ("PRE_OUTSOC".equals(tempCase.get("TASK_CATEGORY_ID"))) {
					transferCaseList.add(tempCase);
				} else {
					changeFlagCaseList.add(tempCase.get("CASE_ID"));
				}
			}

			this.addMessage("当前打标数量=" + hasFlagNum + "，当前没打标数量=" + noFlagNum + "，配置应打标数量=" + needFlagNum);
			this.addMessage("此次任务需要将 " + dealNum + "个合同从" + sourceFlag + "改为" + targeFlag + "，其中需要重置岗位的有"
					+ transferCaseList.size() + "个");
			// 处理changeFlagCaseList
			if (changeFlagCaseList.size() > 0) {
				SQL sql3 = SQL.begin().sql("UPDATE CM_CASE_SUM SET OUTSOURCE_LITIGA_FLAG = ?", targeFlag)
						.sql(" WHERE CASE_ID ").in(changeFlagCaseList).end();
				JdbcTemplateEx.getInstance().update(sql3);
			}

			// 处理transferCaseList
			for (Map<String, String> tempCase : transferCaseList) {
				final String flag = targeFlag;
				final String caseId = tempCase.get("CASE_ID");
				final CaseSumNew csn = new CaseSumNew();
				csn.setCaseId(caseId);
				csn.setOutsourceLitigaFlag(targeFlag);
				csn.setRegionCde(tempCase.get("REGION_CDE"));
				HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
					public Object doInHibernate(Session session) throws HibernateException {
						SQL sql4 = SQL.begin().sql("UPDATE CM_CASE_SUM SET OUTSOURCE_LITIGA_FLAG = ?", flag)
								.sql(" WHERE CASE_ID = ?", caseId).end();
						JdbcTemplateEx.getInstance().update(sql4);

						TaskHelper.reAssignPosition(csn);

						return null;
					}
				});
			}
		}

		this.addMessage("划分外包诉讼标识-完毕");

	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}
}
