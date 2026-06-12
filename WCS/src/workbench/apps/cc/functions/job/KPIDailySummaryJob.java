package workbench.apps.cc.functions.job;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.cc.functions.cases.services.BackUpCaseHandler;
import workbench.apps.cc.functions.system.CCSysParamHandler;
import workbench.functions.message.MessageManager;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;

/**
 * 绩效报表数据生成job
 * @author CN01350
 *
 */
public class KPIDailySummaryJob extends JobTask
{
	Logger logger = Logger.getLogger( KPIDailySummaryJob.class );
	public  void run(JobExecutionContext context) throws Exception{
		logger.info("KPIDailySummaryJob start....");
		//modified by  linhai
		
		//if(!BackUpCaseHandler.getInstance().runProc(CCaseConstants.PROC_KPI_DAILY_SUMMARY,null))
		
		 try {
			BackUpCaseHandler.getInstance().runProc(CCaseConstants.PROC_KPI_DAILY_SUMMARY,null);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		    logger.error("KPIDailySummaryJob run error!", e);
		    throw e;
		  //  addMessage("KPIDailySummaryJob run error!Now start roll back.....");
		  //  addMessage("roll back successfully");
		}
		//	{
			   // this.rollBack(context);
			   
		//	}
		 
			logger.info("KPIDailySummaryJob end successfully");
	}

	public  void rollBack(JobExecutionContext context) throws Exception{
		//System.out.println("roll back start!");
		logger.info("roll back start!");
		           //参数个数
		Object[] paras=new Object[1];
		paras[0]=this.getBizDate();
		try{
			BackUpCaseHandler.getInstance().runProc(CCaseConstants.PROC_KPI_DAILY_SUMMARY_CLEAR,paras);
		}catch(Exception e){
			  e.printStackTrace();
			  addMessage("roll back error!");
			  logger.error("roll back error!");
			  throw e;
		}
		logger.info("roll back successuflly!");
	}
}
