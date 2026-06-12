package net.atos.wcs.batch.oddata;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.atos.wcs.CommonUtils;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;
import net.atos.wcs.entity.cases.CaseSumNew;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.entities.generated.JobTaskInfo;
import workbench.entities.generated.MyCase;
import workbench.entities.generated.Project;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;

import com.atos.batch.BatchRunListener;

public class CreateCaseJob extends JobTask implements CCaseConstants,GacBatchConstants {

	private final String query = "SELECT TCC.CONTRACT_ID, TCC.BUSINESS_PARTNER_ID,TCC.UNION_CERTIFICATE,TCC.REASON_CODE, TCC.SPECIAL_CODE,TCC.SME_FLAG FROM GAC_COLLECT_CONTRACT TCC LEFT JOIN CM_CASE_SUM TCS ON  TCS.UNION_CERTIFICATE = TCC.UNION_CERTIFICATE  WHERE  TCC.SME_FLAG='Y' and TCS.CASE_ID IS NULL union SELECT TCC.CONTRACT_ID, TCC.BUSINESS_PARTNER_ID,TCC.UNION_CERTIFICATE,TCC.REASON_CODE, TCC.SPECIAL_CODE,TCC.SME_FLAG FROM GAC_COLLECT_CONTRACT TCC LEFT JOIN CM_CASE_SUM TCS ON  TCS.CONTRACT_ID = TCC.CONTRACT_ID   WHERE  TCC.SME_FLAG='N' and TCS.CASE_ID IS NULL";

	private final String rollback = "DELETE FROM CM_CASE WHERE CASE_ID IN ( SELECT CC.CASE_ID FROM CM_CASE CC LEFT JOIN CM_CASE_SUM CS ON CS.CASE_ID = CC.CASE_ID WHERE CS.CASE_ID IS NULL )";

	private Project project = null;
	static Logger logger = Logger.getLogger(CreateCaseJob.class);
	
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		JdbcTemplateEx.getInstance().update(rollback);
	}

	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void createCase(ApplicationContext ctx) throws Exception{
		this.setSeq(2051);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_CREATE_CASE);
		this.setTaskName(GacBatchConstants.JOB_CREATE_CASE);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_CREATE_CASE,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_CREATE_CASE,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
		
	}
	
	
	@Override
	public void run(JobExecutionContext context) throws Exception {
		Calendar calStart = Calendar.getInstance();
		
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		Date bizDate = wcsCutOver.getCurrDate();
		
		HibernateTemplateEx templateEx = HibernateTemplateEx.getInstance();
		JdbcTemplateEx jdbcTemplate = JdbcTemplateEx.getInstance();
		
		JobTaskInfo jobTaskInfo = BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_CREATE_CASE,
						 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(
				JOB_CREATE_CASE, bizDate);

		if (runFlag) {
			this.addMessage("当日任务已处理,忽略跳过!");
			return;
		}
		
		if(GacBatchHandler.isHoliday()){
 			this.addMessage("今日为节假日，不执行该任务！");
			jobTaskInfo.setStopTime(new Date());
			jobTaskInfo.setStatus(JOB_STATUS_STOPPED);
			templateEx.saveOrUpdate(jobTaskInfo);
 			return;
		}

		this.project = (Project) templateEx.get(Project.class, PROJECT_COLLECTION_CASE);

		List list = jdbcTemplate.queryForList(query);
		this.addMessage("需要创建案件总数: " + list.size());

		List saveList = new ArrayList();
		int remain = list.size(), reminder = list.size();
		Set existsBusinessParnerId = new HashSet();
		for (Iterator iter = list.iterator(); iter.hasNext();) {

			Map values = (Map) iter.next();

			//SME合同客户只创建一个案件
			String smeFlag = values.get("SME_FLAG").toString();
			if("Y".equals(smeFlag)){
				if(existsBusinessParnerId.contains(values.get("UNION_CERTIFICATE"))){
					continue;
				}
				existsBusinessParnerId.add(values.get("UNION_CERTIFICATE"));
			}
			MyCase myCase = this.createMyCase();
			CaseSumNew caseSum = this.createCaseSum(myCase, values);

			saveList.add(new Object[] {myCase, caseSum});

			if (saveList.size() > 200) {
				this.batchSubmit(saveList);
				logger.info("剩余需创建案件数:" + remain);
				saveList.clear();
			}

			remain -= 1;

			if (remain % 2000 == 0 && reminder != remain) {
				this.addMessage("剩余需创建案件数: " + remain);
				reminder = remain;
			}
		}

		this.batchSubmit(saveList);
		saveList.clear();
		existsBusinessParnerId.clear();
		//更新批次任务状态
		jobTaskInfo.setStopTime(new Date());
		jobTaskInfo.setStatus(JOB_STATUS_STOPPED);
		templateEx.saveOrUpdate(jobTaskInfo);

		Calendar calEnd = Calendar.getInstance();

		BatchRunListener.updateGacDataTaskLog(templateEx, JOB_CREATE_CASE, bizDate, calStart, calEnd, JOB_CREATE_CASE);
	}

	private MyCase createMyCase() {
		MyCase myCase = new MyCase();
		myCase.setCaseTypeId(CASE_TYPE_COLLECTION_CASE);
		myCase.setCreateDate(DateUtils.getBusinessTimestamp(CASE_TYPE_COLLECTION_CASE));
		myCase.setStatusId(STATUS_ID_CASE_OPEN);
		myCase.setUpdateFlag(CASE_UPDATE_FLAG_NEW);
		myCase.setProject(this.project);
		myCase.setWfid(new Integer(0));
		myCase.setTaskCount(0);
		myCase.setLastAssignDate(null);
		return myCase;
	}

	private CaseSumNew createCaseSum(MyCase myCase, Map values) {
		CaseSumNew caseSum = new CaseSumNew();
		caseSum.setCaseId(myCase.getCaseId());
		caseSum.setMyCase(myCase);
		caseSum.setCreateDate(DateUtils.getBusinessDateWithoutTime(CASE_TYPE_COLLECTION_CASE));
		caseSum.setContractId(values.get("CONTRACT_ID")==null?null:Long.valueOf(values.get("CONTRACT_ID").toString()));
		caseSum.setBusinessPartnerId(values.get("BUSINESS_PARTNER_ID")==null?null:Long.valueOf(values.get("BUSINESS_PARTNER_ID").toString()));
		caseSum.setUnionCertificate(values.get("UNION_CERTIFICATE")==null?null: values.get("UNION_CERTIFICATE").toString());
		caseSum.setReasonCode((String) values.get("REASON_CODE"));
		caseSum.setSpecialCode((String) values.get("SPECIAL_CODE"));
		caseSum.setSmeFlag((String) values.get("SME_FLAG"));
		//如果是强制入催核销设置状态
		if(((String) values.get("REASON_CODE")).equals("00")  && ((String)values.get("SPECIAL_CODE")).equals("WO")){
			caseSum.setManWriteoffColl("W");
		}
		Date bizDate;
		if(CommonUtils.isWebApp()){
		   bizDate = getBizDate();
		}
		else{
		   bizDate = getBizDate("0001");
	    }
		caseSum.setUpdateDate(bizDate);
		caseSum.setInputDate(DateUtils.getBusinessDateWithoutTime(CASE_TYPE_COLLECTION_CASE));
		caseSum.setOutputDate(null);
		caseSum.setUpdateFlag("A");
		caseSum.setDisplayFlag("Y");
		caseSum.setCollectSeq(1);
		caseSum.setWriteOffFlag("N");
		caseSum.setOutsourceLitigaFlag("N");
		caseSum.setOutsourceLitigaType(OUT_LIT_TYPE_SYSTEM);
		return caseSum;
	}

	protected void addMessage(String message) {
		super.addMessage(message);
	}

	private void batchSubmit(final List<Object[]> saveList) {
		HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				for (Iterator iter = saveList.iterator(); iter.hasNext();) {
					Object[] objects = (Object[]) iter.next();
					for (int i = 0; i < objects.length; i++) {
						HibernateTemplateEx.getInstance().save(objects[i]);
					}
				}
				HibernateTemplateEx.getInstance().flush();
				HibernateTemplateEx.getInstance().clear();
				return null;
			}
		};
		HibernateTemplateEx.getInstance().runInTransaction(callback);
	}

}
