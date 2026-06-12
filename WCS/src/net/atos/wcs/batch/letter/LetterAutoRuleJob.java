package net.atos.wcs.batch.letter;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.dataselector.DataSelectorRow;
import net.atos.wcs.entity.letter.CaseSumLetter;
import net.atos.wcs.entity.letter.CmLetterContent;
import net.atos.wcs.entity.sms.DbSmsletterTmp;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.export.JRXlsExporterParameter;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.entities.generated.FormatTemplate;
import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.constants.ContentConstants;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.functions.report.services.JasperFillManagerProxy;
import workbench.functions.report.services.JasperReportManager;
import workbench.utils.DateUtils;
import workbench.utils.DocTemplateEntry;
import workbench.utils.StringUtils;
import workbench.utils.Word2007Utils;

import com.atos.batch.BatchRunListener;

/**
 * 自动信函批处理
 *
 */
public class LetterAutoRuleJob extends JobTask implements GacBatchConstants{

	static Logger logger = Logger.getLogger(LetterAutoRuleJob.class);	
	public static Properties intefaceProperties;
	private static JasperReportManager jasperReportManager =null;
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void letterAutoRuleJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2203);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_LETTER_AUTO_RULE);
		this.setTaskName(GacBatchConstants.JOB_LETTER_AUTO_RULE);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_LETTER_AUTO_RULE,
				SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_LETTER_AUTO_RULE,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#run(org.quartz.JobExecutionContext)
	 */
	public void run(JobExecutionContext context) throws Exception {
		this.addMessages("开始自动信函规则跑批...");
		logger.info("开始自动信函规则跑批...");
		if(GacBatchHandler.isHoliday()){
			addMessages("今日为节假日，不执行该任务！");
 			return;
		}
		if(jasperReportManager==null){
			jasperReportManager = new JasperReportManager();
		}
		insertLetterTmp();
		sendTmpLetter();
		addMessage("自动信函规则跑批成功完成....");
		logger.info("自动信函规则跑批成功完成....");
	}
	
	
	public void insertLetterTmp() throws Exception{
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				String rowHql = "from DataSelectorRow dr where dr.obType='"+ ContentConstants.CONTENT_TYPE_LETTER +"'";
				List<DataSelectorRow> listdr = HibernateTemplateEx.getInstance().find(rowHql);
				if(listdr!=null && listdr.size()>0){
					for (int i = 0; i < listdr.size(); i++) {
						String modelId = listdr.get(i).getRowResult();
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
								dst.setTmptype(ContentConstants.CONTENT_TYPE_LETTER);
								HibernateTemplateEx.getInstance().save(dst);
							}
						}
					}
				}
				return null;
			}
		});
	}
	
	public void sendTmpLetter() throws Exception{
		//查询临时表开始发送信函
		String preLetterHql = "from DbSmsletterTmp dt where dt.tmptype = '"+ ContentConstants.CONTENT_TYPE_LETTER +"'";
		List<DbSmsletterTmp> list = HibernateTemplateEx.getInstance().find(preLetterHql);
		if(list!=null && list.size()>0){
			for (int i = 0; i < list.size(); i++) {
				String caseid = list.get(i).getCaseId();
			//	CCLetterWebAction ccletter = new CCLetterWebAction();
				boolean flag = actAutoSendLetter(caseid, list.get(i).getContentTemplateId(),null,"SYSTEM");
				String delSmsSql = "delete from BD_SMSLETTER_TMP WHERE CASE_ID = '"+ caseid +"' AND TMPTYPE='"+ ContentConstants.CONTENT_TYPE_LETTER +"'";
				JdbcTemplateEx.getInstance().execute(delSmsSql);
				if(!flag){
					logger.info("自动信函规则跑批临时表发送信函失败...caseId:"+caseid);
				}
			}
		}
	}
	

	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#rollBack(org.quartz.JobExecutionContext)
	 */
	public void rollBack(JobExecutionContext context) throws Exception {

	}
	//自动信函发送方法
	public boolean actAutoSendLetter(String caseId,String templateCde,Map<String,Object> paras,String userId)
	{
		try {
			CaseSumLetter cl = (CaseSumLetter)HibernateTemplateEx.getInstance().get(CaseSumLetter.class, caseId);
			if(cl!=null){
				String rentalsql = "SELECT RENTAL_AMT FROM REPAYMENT_PLAN where CONTRACT_ID='"+ cl.getContractId() +"' AND to_char(DUE_DTE, 'yyyy-mm') = to_char(sysdate,'yyyy-mm')";
				SQL sql = SQL.begin().sql(rentalsql).end();
				List list = JdbcTemplateEx.getInstance().find(sql);
				if(list!=null && list.size()>0){
					Map map = (Map) list.get(0);
					cl.setInstallmentamt(map.get("RENTAL_AMT")+"");
				}
				if(paras!=null){
					cl.setAddress((String)paras.get("address"));
					cl.setPostalcode((String)paras.get("postalcode"));
					if("30D_0003".equals(templateCde)){
						cl.setBorrower((String)paras.get("bpName"));
						String nsql = "SELECT GENDER_STS FROM BP_INDIVIDUAL WHERE BUSINESS_PARTNER_ID="+ paras.get("bpId") +"";
						SQL Snsql = SQL.begin().sql(nsql).end();
						List slist = JdbcTemplateEx.getInstance().find(Snsql);
						if(slist!=null && slist.size()>0){
							Map map = (Map) slist.get(0);
							cl.setGender(map.get("GENDER_STS")+"");
						}
					}
				}
				exportLetterDoc(templateCde,cl,paras,userId);
				return true;
			}
		} catch (Exception e) {
			logger.error("信函生成失败："+e.getMessage(),e);
			e.printStackTrace();
		}
		return false;
	}
	
	public static void exportLetterDoc(String templateId,CaseSumLetter cl,Map<String,Object> paras,String userId) throws Exception{
			FormatTemplate template = ((FormatTemplate)EntityManager.get(FormatTemplate.class, templateId));
			String templateFileName = template.getTemplatePath();
			String templateName = template.getTemplateName();
	    	if(templateFileName==null || templateFileName.equalsIgnoreCase(""))
	    		throw new Exception("Template File Name has not been set:"+templateId);
			//File TempFile = DocTemplateEntry.getTemplateFile(templateFileName);
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
			SimpleDateFormat sdd = new SimpleDateFormat("yyyy/MM/dd");
			SimpleDateFormat subFileName = new SimpleDateFormat("yyyyMMdd");
			Date current = DateUtils.getBusinessDate("0001");
			if(intefaceProperties==null){
				intefaceProperties =GacBatchConstants.props;
			}
			String letterPath = intefaceProperties.getProperty("LETTER_PATH");
			letterPath = letterPath + "\\" + subFileName.format(current)+"\\"+templateName;
			File pathFile = new File(letterPath);
			if(!pathFile.isDirectory() || !pathFile.exists()) 
				pathFile.mkdirs();
			
			long  random = new Random().nextLong();
			
			String fileNameFDP = cl.getContractno()+"_"+ templateId + sdf.format(current) + "_" + StringUtils.replaceNull(templateName) + "_" + random +".pdf";
			String fileNameDOC = cl.getContractno()+"_"+ templateId + sdf.format(current) + "_" + StringUtils.replaceNull(templateName) + "_" + random +".docx";
			
			Map<String, Object> param = new HashMap<String, Object>();
			String dateStr = sdd.format(current);
			if(cl.getDueday()!=null && !"".equals(cl.getDueday())){
				String dueDateStr = sdd.format(cl.getDueday());
				param.put("DueDay", dueDateStr);
			}else{
				param.put("DueDay", "");
			}
	    	param.put("postalcode", cl.getPostalcode());
			param.put("address", cl.getAddress());
			param.put("borrower", cl.getBorrower());
			param.put("stateName", cl.getStateName());
			param.put("cityName", cl.getCityName());
			if("M".equals(cl.getGender())){
				param.put("gender", "先生");
			}else{
				param.put("gender", "女士");
			}
			param.put("overduePeriod", cl.getOverduePeriod());
			param.put("ContractNumber", cl.getContractno());
			param.put("InstallmentAmt", cl.getInstallmentamt());
			param.put("date",dateStr);
			param.put("OverdueAmt", cl.getOverdueamt());
			param.put("FinancedAmount", cl.getFinancedamt()/10000.0);
			param.put("Co.borrower", cl.getCoborrower());
			param.put("guarantor", cl.getGuatantor());
			
			File destFileFDP = new File(pathFile,fileNameFDP);
			//File destFileDoc = new File(pathFile,fileNameDOC);
			
			CmLetterContent clc = new CmLetterContent();
			if(cl.getPostalcode()!=null && !"".equals(cl.getPostalcode())){
				clc.setPostalCode(cl.getPostalcode());
			}
			clc.setAddress(cl.getAddress());
			clc.setBorrowerName(cl.getBorrower());
			clc.setBorrowerTitle(cl.getGender());
			clc.setCaseId(cl.getCaseId());
			clc.setContractNo(cl.getContractno());
			clc.setCreateDate(current);
			clc.setOdDueDate(cl.getDueday());
			clc.setUserId(userId);
			if(paras!=null){
				clc.setReceiverName((String)paras.get("bpName"));
				clc.setProvince((String)paras.get("province"));
				clc.setCity((String)paras.get("city"));
			}else{
				clc.setReceiverName(cl.getBorrower());
			}
			HibernateTemplateEx.getInstance().save(clc);
			/**
			 * 2016-03-15导出修改为pdf
			 */
			exportLetterPDF(templateFileName,param,destFileFDP);
			//Word2007Utils.replaceTemplatePlaceHolders(TempFile, param, destFileDoc);
			
		}

	 /**
	  * 导出为pdf
	  * @param templateFileName
	  * @param param
	  * @param destFile
	 * @throws Exception 
	  */
	private static void exportLetterPDF(String templateFileName,Map<String, Object> param,File destFile) throws Exception {
		templateFileName = templateFileName.replace(".docx", ".jasper");
		JasperReport jasperReport;
		try {
			File TempFile = DocTemplateEntry.getTemplateFile(templateFileName);
			
			String jasperPath =TempFile.getAbsolutePath();
			
			jasperReport = jasperReportManager.getJasperReport(jasperPath);
			Map params = new HashMap();
			params.put("placeHolderMap", param);
			JasperPrint jasperPrint = JasperFillManagerProxy.fillReportJdbcTemplateEx(jasperReport,params);
			JRPdfExporter exporter = new JRPdfExporter();
			exporter.setParameter(JRExporterParameter.JASPER_PRINT, jasperPrint);
		    exporter.setParameter(JRExporterParameter.OUTPUT_FILE,destFile );
		    exporter.setParameter(JRXlsExporterParameter.IS_REMOVE_EMPTY_SPACE_BETWEEN_ROWS,Boolean.TRUE);
		    exporter.setParameter(JRXlsExporterParameter.IS_ONE_PAGE_PER_SHEET,Boolean.FALSE);
		    exporter.setParameter(JRXlsExporterParameter.IS_WHITE_PAGE_BACKGROUND,Boolean.TRUE);
		    exporter.setParameter(JRXlsExporterParameter.IS_DETECT_CELL_TYPE,Boolean.TRUE); //add by Jenny
		    exporter.exportReport();
		    jasperReportManager.closeConnection();
		} catch (Exception e) {
			logger.error("信函生成pdf失败："+e.getMessage(),e);
			throw e;
		}
	}

}

