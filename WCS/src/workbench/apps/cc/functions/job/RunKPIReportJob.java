package workbench.apps.cc.functions.job;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.cc.functions.cases.services.BackUpCaseHandler;
import workbench.functions.quartznew.JobTask;

/**
 * 绩效报表数据生成job
 * @author CN01350
 *
 */
public class RunKPIReportJob extends JobTask
{
	Logger logger = Logger.getLogger( RunKPIReportJob.class );
	public  void run(JobExecutionContext context) throws Exception{
		logger.info("RunKPIReportJob start....");
		//if(!BackUpCaseHandler.getInstance().runProc(CCaseConstants.PROC_RUN_KPIREPORT,null))
		 try {
			BackUpCaseHandler.getInstance().runProc(CCaseConstants.PROC_RUN_KPIREPORT,null);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			logger.error("RunKPIReportJob run error!",e );
			throw e;   
		}
		logger.info("RunKPIReportJob end successfully");
		
		//	{
			 
		//	    addMessage("RunKPIReportJob run error!Now start roll back.....");
		//	    this.rollBack(context);
		//	    addMessage("roll back successfully");
		//	}
	 
		
	}

	public  void rollBack(JobExecutionContext context) throws Exception {
		logger.info("roll back start!");
		           //参数个数
		Object[] paras=new Object[1];
		paras[0]=this.getBizDate();
		try{
			BackUpCaseHandler.getInstance().runProc(CCaseConstants.PROC_KPI_REPORT_DATA_CLEAR,paras);
		}catch(Exception e){
			  e.printStackTrace();
			  addMessage("roll back error!");
			  logger.error("roll back error!");
			  throw e;
		}
		logger.info("roll back successuflly!");
	}
}
