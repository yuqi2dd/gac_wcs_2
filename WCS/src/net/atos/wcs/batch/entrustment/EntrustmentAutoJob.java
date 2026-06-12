package net.atos.wcs.batch.entrustment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.collectioncode.SysCollection;
import net.atos.wcs.entity.task.RuTask;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.User;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import com.atos.batch.BatchRunListener;

/**
 * 案件代管回收批处理
 * 
 */
public class EntrustmentAutoJob extends JobTask  implements GacBatchConstants {

	static Logger logger = Logger.getLogger(EntrustmentAutoJob.class);

	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void entrustmentAutoJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2204);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_ENTRUSTMENT_AUTO);
		this.setTaskName(GacBatchConstants.JOB_ENTRUSTMENT_AUTO);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_ENTRUSTMENT_AUTO,
				  SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_ENTRUSTMENT_AUTO,
				  SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	
	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * workbench.functions.quartznew.JobTask#run(org.quartz.JobExecutionContext)
	 */
	public void run(JobExecutionContext context) throws Exception {
		addMessages("开始案件代管任务跑批...");
		logger.info("开始案件代管任务跑批...");
		SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
		Date bizDate = getBizDate("0001");
		String bizStrDate = df.format(bizDate);
		
		String entSqlStr = "SELECT CE.TASK_ID from BD_CASE_ENTRUSTMENT ce LEFT JOIN TH_RU_TASK rt ON CE.TASK_ID = RT.TASK_ID where CE.VALID = 'Y' AND RT.CLOSED_TIME IS NULL AND to_char(CE.ENTRUSTMENT_END_DATE, 'yyyy-mm-dd') <= '"+ bizStrDate +"'";
		SQL entSql = SQL.begin().sql(entSqlStr).end();
		List entList = JdbcTemplateEx.getInstance().find(entSql);
		if(entList!=null && entList.size()>0){
			String hql = "from CollectionCode cc where cc.collectionCodeName='EENT'";
			List<CollectionCode> list = HibernateTemplateEx.getInstance().find(hql);
			CollectionCode cc = null;
			if(list!=null && list.size()>0){
				cc = list.get(0);
			}
			updEntrustment(entList,bizStrDate,cc);
			addMessage("更新代管记录数..."+entList.size());
		}
		
		logger.info("案件代管更新完成...接下来更新用户代管属性...");

		// 判断用用户代管属性（如代管全部结束置为N）
		String preUserhql = "from User u where u.isentrustment= 'Y'";
		List<User> list = HibernateTemplateEx.getInstance().find(preUserhql);
		if (list != null && list.size() > 0) {
			for (int i = 0; i < list.size(); i++) {
				String sqlNo = "SELECT count(*) AS entrustmentNumber FROM BD_CASE_ENTRUSTMENT bce left join th_ru_task trt on bce.task_id = trt.task_id where olduser_id='"
						+ list.get(i).getUserId() + "' AND trt.is_entrustment='Y' "
						+ "and trt.closed_time is null";
				SQL sql = SQL.begin().sql(sqlNo).end();
				List listno = JdbcTemplateEx.getInstance().find(sql);
				Map map = (Map) listno.get(0);
				int entrustmentNumber = Integer.parseInt(map.get("entrustmentNumber").toString());
				if (entrustmentNumber == 0) {
					String updUserSql = "update SM_USER set IS_ENTRUSTMENT = 'N' where USER_ID='"
							+ list.get(i).getUserId() + "'";
					JdbcTemplateEx.getInstance().execute(updUserSql);
				}
			}
		}
		addMessages("案件代管任务跑批完成...");
		logger.info("案件代管任务跑批完成...");
	}
	
	public void updEntrustment(final List entList,final String bizStrDate,final CollectionCode cc){
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				
				// 取消代管表中的代管
				String updEntSql = "UPDATE BD_CASE_ENTRUSTMENT SET VALID = 'N',ARTCANCEL_DATE = SYSDATE WHERE TASK_ID in (SELECT CE.TASK_ID from BD_CASE_ENTRUSTMENT ce LEFT JOIN TH_RU_TASK rt ON CE.TASK_ID = RT.TASK_ID where CE.VALID = 'Y' AND RT.CLOSED_TIME IS NULL AND to_char(CE.ENTRUSTMENT_END_DATE, 'yyyy-mm-dd') <= '"+ bizStrDate +"')";
				
				for (int i = 0; i < entList.size(); i++) {
					Map map = (Map) entList.get(i);
					String taskid = map.get("TASK_ID")+"";
					RuTask rtask = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskid);
					SysCollection sc = new SysCollection();
					sc.setCaseId(rtask.getCaseId());
					if(cc!=null){
						sc.setCollectionCodeComment(cc.getCollectionCodeComment());
						sc.setCollectionCodeName(cc.getCollectionCodeName());
						sc.setCollectionCodeId(cc.getCollectionCodeId());
					}
					sc.setCollectionUser("system");
					sc.setTaskId(rtask.getTaskId());
					sc.setPositionId(rtask.getPositionId());
					sc.setContractNo("");
					sc.setCommitDate(new Date());
					
					if(cc!=null){
						HibernateTemplateEx.getInstance().save(sc);
					}
					String updSql = "UPDATE TH_RU_TASK SET IS_ENTRUSTMENT = 'N' WHERE TASK_ID = '"+ taskid +"'";
					JdbcTemplateEx.getInstance().execute(updSql);
				}
				JdbcTemplateEx.getInstance().execute(updEntSql);
				return null;
			}
		});
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * workbench.functions.quartznew.JobTask#rollBack(org.quartz.JobExecutionContext
	 * )
	 */
	public void rollBack(JobExecutionContext context) throws Exception {

	}

}
