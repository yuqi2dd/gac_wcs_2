package net.atos.wcs.batch.gl;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Properties;

import net.atos.wcs.CommonUtils;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.gl.GlBody;
import net.atos.wcs.entity.gl.GlHead;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import com.atos.batch.ApplicationInstance;
import com.atos.batch.BatchRunListener;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;
import workbench.utils.PropertiesFileUtil;

/**
 * GL会计事件每天跑批/ GL文件生成批处理
 */
public class GlEveryDayTaskJob extends JobTask implements GacBatchConstants{

	static Logger logger = Logger.getLogger(GlEveryDayTaskJob.class);
	
	public final String SEPERATOR="|";
	
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void glEveryDayTaskJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2209);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_GL_EVERY_DAY_TASK);
		this.setTaskName(GacBatchConstants.JOB_GL_EVERY_DAY_TASK);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_GL_EVERY_DAY_TASK,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_GL_EVERY_DAY_TASK,
				SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#run(org.quartz.JobExecutionContext)
	 */
	public void run(JobExecutionContext context) throws Exception {
		addMessages("开始GL会计事件每天跑批1...");
		logger.info("开始GL会计事件每天跑批1...");
		Date bizDate = getBizDate("0001");
			
		String beforeDate = DateUtils.format(getPreBizDate("0001"), "yyyy-MM-dd");
		String fileDate = DateUtils.format(getPreBizDate("0001"), "yyyyMMdd");
		
		Properties intefaceProperties = new Properties();
		intefaceProperties = PropertiesFileUtil.loadProperties("Interface.properties", 5);
		String filePath = intefaceProperties.getProperty("GL_PATH");
		
		String fileFullName=filePath+"\\90_"+fileDate+".dat";
		String fileOkName=filePath+"\\90_"+fileDate+".ok";
		
		String headHql = "from GlHead gh where to_char(gh.transactionDate, 'yyyy-mm-dd') ='"+ beforeDate +"' and gh.fileExportDate is null";
		List<GlHead> headList = HibernateTemplateEx.getInstance().find(headHql);
		String bodyHql = "from GlBody gb where to_char(gb.transactionDate, 'yyyy-mm-dd') ='"+ beforeDate +"' ORDER BY CONTRACT_NUMBER,ID";
		List<GlBody> bodyList = HibernateTemplateEx.getInstance().find(bodyHql);
		if(headList!=null && headList.size()>0 && bodyList!=null && bodyList.size()>0){
			GlHead gh = headList.get(0);
			String headContent = getHeadContent(gh);
			String bodyContent = getBodyContent(bodyList);
			File fileGL=new File(fileFullName);
			saveGlFile(fileGL,headContent+bodyContent);
			File fileOk=new File(fileOkName);
			saveGlFile(fileOk,"");
			gh.setFileExportDate(bizDate);
			HibernateTemplateEx.getInstance().update(gh);
		}
		addMessages("GL会计事件每天跑批完成...头文件："+headList.size()+"体文件:"+bodyList.size());
		logger.info("GL会计事件每天跑批完成...头文件："+headList.size()+"体文件:"+bodyList.size());
	}
	
	public void saveGlFile(File file,String content)throws Exception{
		FileWriter fw = null;
		BufferedWriter bw = null;
		if(!file.getParentFile().exists()){
			file.getParentFile().mkdirs();
		}
		if(!file.exists()){		//文件不存在
			file.createNewFile();
			fw = new FileWriter(file.getAbsoluteFile());
		    bw = new BufferedWriter(fw);
		    bw.write(content);
		    bw.close();
		    fw.close();
		}
		if(file.exists()){
			file.delete();
			file.createNewFile();
			fw = new FileWriter(file.getAbsoluteFile());
		    bw = new BufferedWriter(fw);
		    bw.write(content);
		    bw.close();
		    fw.close();
		}
		/*bw.close();
	    fw.close();*/
	}
	
	public String getHeadContent(GlHead gh){
		String headContent = "";
		Calendar calendar = Calendar.getInstance();
		Date date = calendar.getTime();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		String tranDate = sdf.format(gh.getTransactionDate());
		String currentTime = DateUtils.format(date, "HHmmss");
		
		headContent = "01"+SEPERATOR;
		headContent += "90"+SEPERATOR;
		headContent += tranDate+SEPERATOR;
		headContent += sdf.format(date)+SEPERATOR;
		headContent += currentTime + SEPERATOR;
		headContent += gh.getTotalLinesCount()+"\n";
		
		return headContent;
	}
	
	public String getBodyContent(List<GlBody> bodyList){
		String bodyContent = "";
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		for (int i = 0; i < bodyList.size(); i++) {
			GlBody gb = bodyList.get(i);
			String tranDate = sdf.format(gb.getTransactionDate());
			String startDate = sdf.format(gb.getContractStartDate());
			bodyContent +="02"+SEPERATOR;
			bodyContent += tranDate+SEPERATOR;
			bodyContent += gb.getId() + SEPERATOR;
			bodyContent += gb.getContractNumber()+ SEPERATOR;
			bodyContent += startDate+SEPERATOR;
			bodyContent += gb.getCompanyCode()+SEPERATOR;
			bodyContent += checkValid(gb.getDealerCode())+SEPERATOR;
			bodyContent += checkValid(gb.getFinancialProductCode())+SEPERATOR;
			bodyContent += checkValid(gb.getAutoCategoryLevelCode())+SEPERATOR;
			bodyContent += checkValid(gb.getDuration())+SEPERATOR;
			bodyContent += checkValid(gb.getBrandCode())+SEPERATOR;
			bodyContent += gb.getMainEventType()+SEPERATOR;
			bodyContent += gb.getSubEventType()+SEPERATOR;
			bodyContent += gb.getAmountcode()+SEPERATOR;
			bodyContent += gb.getAccountingCurrency()+SEPERATOR;
			bodyContent += gb.getAccountingAmount()+SEPERATOR;
			bodyContent += checkValid(gb.getBankAccountNumber())+SEPERATOR;
			bodyContent += checkValid(gb.getPaymentMode())+SEPERATOR;
			bodyContent += checkValid(gb.getContractStatus())+SEPERATOR;
			bodyContent += checkValid(gb.getLoanClassification())+SEPERATOR;
			bodyContent += checkValid(gb.getOppositeBankAccountNumber())+"\n";
		}
		return bodyContent;
	}
	
	private String checkValid(Object  object)
	{
		String strObj="NL";
		if(object!=null && !"".equals(object)){
			strObj = object.toString();
		}
		return strObj;
	}
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#rollBack(org.quartz.JobExecutionContext)
	 */
	public void rollBack(JobExecutionContext context) throws Exception {

	}

}

