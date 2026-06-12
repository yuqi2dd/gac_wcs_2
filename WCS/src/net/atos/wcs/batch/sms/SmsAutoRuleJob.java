package net.atos.wcs.batch.sms;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.dataselector.DataSelectorRow;
import net.atos.wcs.entity.sms.DbSmsletterTmp;
import net.atos.wcs.sms.service.CCSMSService;

import org.apache.commons.lang.time.DateUtils;
import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.constants.ContentConstants;
import workbench.entities.generated.ContentTemplate;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.StringUtils;

import com.atos.batch.BatchRunListener;

/**
 * 自动短信批处理
 *
 */
public class SmsAutoRuleJob extends JobTask implements GacBatchConstants{

	static Logger logger = Logger.getLogger(SmsAutoRuleJob.class);
	
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void smsAutoRuleJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2202);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_SMS_AUTO_RULE);
		this.setTaskName(GacBatchConstants.JOB_SMS_AUTO_RULE);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_SMS_AUTO_RULE,
				SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_SMS_AUTO_RULE,
				SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#run(org.quartz.JobExecutionContext)
	 */
	public void run(JobExecutionContext context) throws Exception {
		this.addMessage("开始自动短信规则跑批...");
		logger.info("开始自动短信规则跑批...");
		if(GacBatchHandler.isHoliday()){
 			this.addMessage("今日为节假日，不执行该任务！");
 			return;
		}
		insertSmsTmp();
		sendTmpSms();
		sendSMSForSMECollection();
		this.addMessage("自动短信规则跑批成功完成....");
		logger.info("自动短信规则跑批成功完成....");
	}

	private void sendSMSForSMECollection() {
		// TODO Auto-generated method stub
		SQL paramSql = SQL.begin().sql("select  ssp.param_value from sm_system_param ssp where ssp.param_name ='SMS_SME_Collection' ").end();
		List paramList = JdbcTemplateEx.getInstance().find(paramSql);
		String smeCollection = "";
		if(paramList!=null&&paramList.size()>0){
			Map map=(Map) paramList.get(0);
			smeCollection=map.get("param_value")==null?null:(String)map.get("param_value");
		}
		if(!StringUtils.isNullOrEmpty(smeCollection)){
			String tableName=getRemoteTableName("DWSMS.SMS_API_MT_DTL");
			SQL sql =  SQL.begin().sql("select * from (select PHONE_NUM , NOTIFY_TIME,  CONTRACT_NO ,row_number()over(partition by coll.CASE_ID, u.user_id order by coll.Create_Datetime desc) mm ")
								  .sql( " from bd_Cust_Collection coll left join  SM_USER u  on u.USER_ID=coll.collection_user  ")
					              .sql( " where coll.COLLECTION_CODE_NAME = ?  and u.phone_num is not null and to_char(coll.NOTIFY_TIME,'yyyy-MM-dd')= ?) where mm=1",smeCollection,workbench.utils.DateUtils.getBusinessDate("yyyy-MM-dd", "0001")).end();
			
			List<?> list = JdbcTemplateEx.getInstance().find(sql);
			for (Iterator<?> it = list.iterator(); it.hasNext();) {
				Map<?, ?> m = (Map<?, ?>) it.next();
				String phone_num = (String) m.get("PHONE_NUM");
				Date NOTIFY_TIME = (Date) m.get("NOTIFY_TIME");
				String CONTRACT_NO = (String) m.get("CONTRACT_NO");
				// 3.判断时间是否为当天，如果是，直接插入发送到中间库，如果不是，则不发送
				SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
				String dateString = sdf.format(NOTIFY_TIME);
				String msg = "您好，今天您有合同为"+CONTRACT_NO+",时间为"+ dateString +"的约会，请合理安排时间！！";
				String middelSql = "insert into "+tableName+"(API_MT_DTL_SEQ,SMS_SUBJECT,MOBILE_PHONE,SOURCE_CODE, SMS_CONTENT) values(dwsms.sms_api_mt_dtl_s.nextval@sms_db_link,'wcsmsg_batch_remind', '" +phone_num + "','WCS','"+msg+"')";
				JdbcTemplateEx.getInstance().execute(middelSql);
				logger.info("已发送短信成功：号码为>>>"+ phone_num +">>短信内容>>"+msg);
			}
		}
	}
		
		
	private  String getRemoteTableName(String tableName) {
		return tableName + "@" + SMS_DB_LINK;
	}

	public void insertSmsTmp() throws Exception{
		//查询规则条件把符合发送短信的案件插入到临时表
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				List<DataSelectorRow> listdr = HibernateTemplateEx.getInstance().find("from DataSelectorRow dr where dr.obType='"+ ContentConstants.CONTENT_TYPE_SMS +"'");
				if(listdr!=null && listdr.size()>0){
					for (int i = 0; i < listdr.size(); i++) {
						String modelId = listdr.get(i).getRowResult();
						String sqlSms = "from ContentTemplate ct where ct.contentTemplateId='"+modelId+"'";
						List<ContentTemplate> listct = HibernateTemplateEx.getInstance().find(sqlSms);
						String smsContent = "";
						if(listct!=null && listct.size()>0){
							smsContent = listct.get(0).getContentTemplateDocument();
						}
						String wheresql = listdr.get(i).getWhereSql();
						String hql = "from CaseSumNew where ptpStatus='N' and totalOdAmt>=200 and "+wheresql;
						List<CaseSumNew> listcs = HibernateTemplateEx.getInstance().find(hql);
						DbSmsletterTmp dst = null;
						if(listcs != null && listcs.size()>0){
							for (int j = 0; j < listcs.size(); j++) {
								dst = new DbSmsletterTmp();
								CaseSumNew cs = listcs.get(j);
								dst.setCaseId(cs.getCaseId());
								dst.setBusinessPartnerId(cs.getBusinessPartnerId());
								dst.setContentTemplateId(modelId);
								dst.setContractId(cs.getContractId());
								dst.setTmptype(ContentConstants.CONTENT_TYPE_SMS);
								dst.setContentTemplateDocument(smsContent);
								HibernateTemplateEx.getInstance().save(dst);
							}
						}
					}
				}
				return null;
			}
		});
	}
	
	
	public void sendTmpSms(){
		//查询临时表开始发送短信
		HibernateTemplateEx	hibernateEx=HibernateTemplateEx.getInstance();
		hibernateEx.runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				//String preSmshql = "SELECT cc.CASE_ID,CC.BUSINESS_PARTNER_ID,CC.CONTENT_TEMPLATE_ID,cc.CONTENT_TEMPLATE_DOCUMENT,BP.PHONE_NBR,BM.BUSINESS_PARTNER_NME from BD_SMSLETTER_TMP cc LEFT JOIN BP_PHONE bp ON cc.BUSINESS_PARTNER_ID = bp.BUSINESS_PARTNER_ID LEFT JOIN BP_MAIN bm ON cc.BUSINESS_PARTNER_ID = bm.BUSINESS_PARTNER_ID WHERE bp.PHONE_TYPE_CDE='00003' AND CC.TMPTYPE='1003'";
				//String preSmshql = "SELECT cc.CASE_ID,CC.BUSINESS_PARTNER_ID,CC.CONTENT_TEMPLATE_ID,cc.CONTENT_TEMPLATE_DOCUMENT,BI.PHONE_NBR,BI.BUSINESS_PARTNER_NAME,BI.PHONE_SEQ,(SELECT DEFAUTL_PHONE_NO FROM BD_CMS_CUSTOMER_VALIDATE where IS_SMS_DEFAULT='Y' AND CONTRACT_ID=CC.CONTRACT_ID) as WCS_PHONE_NBR FROM BD_SMSLETTER_TMP CC LEFT JOIN BD_CMS_CUSTOMER_PHONE_INFO bi ON CC.CONTRACT_ID = bi.CONTRACT_ID WHERE bi.BUSINESS_PARTNER_ROLE_CDE='00003' AND bi.PHONE_TYPE_CDE='00003' AND bi.PHONE_SEQ =(select min(phone_seq) from BD_CMS_CUSTOMER_PHONE_INFO bi WHERE bi.BUSINESS_PARTNER_ROLE_CDE='00003')";
				String preSmshql = "SELECT cc.CASE_ID,CC.BUSINESS_PARTNER_ID,CC.CONTENT_TEMPLATE_ID,cc.CONTENT_TEMPLATE_DOCUMENT,PV.PHONE_NBR,PV.BUSINESS_PARTNER_NME,(SELECT DEFAUTL_PHONE_NO FROM BD_CMS_CUSTOMER_VALIDATE where IS_SMS_DEFAULT='Y' AND CONTRACT_ID=CC.CONTRACT_ID) as WCS_PHONE_NBR FROM BD_SMSLETTER_TMP CC LEFT JOIN PHONE_VIEW pv ON CC.CASE_ID=pv.case_id WHERE cc.TMPTYPE='1003'";
				SQL sql = SQL.begin().sql(preSmshql).end();
				List list = JdbcTemplateEx.getInstance().find(sql);
				if(list!=null && list.size()>0){
					for (int i = 0; i < list.size(); i++) {
						Map map = (Map) list.get(i);
						DbSmsletterTmp dst = new DbSmsletterTmp();
						Object BUSINESS_PARTNER_ID = map.get("BUSINESS_PARTNER_ID");
						String smsContent = map.get("CONTENT_TEMPLATE_DOCUMENT")+"";
						String templateId = map.get("CONTENT_TEMPLATE_ID")+"";
						String PHONE_NBR = null;
						if(map.get("WCS_PHONE_NBR")!=null && !"".equals(map.get("WCS_PHONE_NBR"))){
							PHONE_NBR = map.get("WCS_PHONE_NBR")+"";
						}else{
							PHONE_NBR= map.get("PHONE_NBR")+"";
						}
						String bpName = map.get("BUSINESS_PARTNER_NME")+"";
						String caseid = map.get("CASE_ID").toString();
						dst.setBusinessPartnerId(Long.parseLong(BUSINESS_PARTNER_ID.toString()));
						dst.setContentTemplateDocument(smsContent);
						dst.setContentTemplateId(templateId);
						dst.setCaseId(caseid);
						CCSMSService ccs = new CCSMSService();
						boolean flag = ccs.actAutoSendSMS(dst, PHONE_NBR,bpName,"00003","Borrower",caseid);
						if(flag){
							String delSmsSql = "delete from BD_SMSLETTER_TMP WHERE CASE_ID = '"+ caseid +"' AND TMPTYPE='1003'";
							JdbcTemplateEx.getInstance().execute(delSmsSql);
						}else{
							//addMessage("自动短信规则跑批临时表发送短信失败...caseId:"+caseid);
							logger.info("自动短信规则跑批临时表发送短信失败...caseId:"+caseid);
						}
					}
				}
				return null;
			}
		});
	}
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#rollBack(org.quartz.JobExecutionContext)
	 */
	public void rollBack(JobExecutionContext context) throws Exception {

	}

}

