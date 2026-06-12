package workbench.apps.cc.functions.job;

import java.util.Date;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.quartz.JobExecutionContext;

import workbench.apps.cc.functions.data.ReportBatchHandler;
import workbench.core.model.ds.EnumLoader;
import workbench.functions.quartznew.JobTask;

public class ReportProcedureBatchJob1 extends JobTask {
	static final Log logger = LogFactory.getLog(ReportProcedureBatchJob1.class);
	
    private List procedures;
    private final String enumName="ReportProcList";
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
	}

	public void run(JobExecutionContext context) throws Exception {
		
		Date bizDate = this.getBizDate();
		List errorList=new LinkedList();
		//Day Procedure Invoke
		try {
			
			ReportBatchHandler.getReportBatchHandler().executeReportBatchByDayJob(bizDate,procedures,errorList);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			logger.error("ReportProcedureBatchJob1 Run Error!", e);
			throw e;
		}finally{
			//logger.error("it is running");
			this.addMess(errorList);
		}
		errorList.clear();
	}

	public List getProcedures() {
		return procedures;
	}

	public void setProcedures(List procedures) {
		this.procedures = procedures;
	}
	private void addMess(List resultList){
		if(resultList==null||resultList.isEmpty()){
		  return ;
		}
		Map dataMap=EnumLoader.getInstance().loadByName(enumName).getDataMap();
		Iterator it =resultList.iterator();
		String result="Error Report List:";
		while(it.hasNext()){
			String procName=(String)it.next();
			String errorStr=procName+"("+(String)dataMap.get(procName)+")";
			result=result+"|"+errorStr;
			logger.warn(errorStr);
		}
		addMessage(result);
	}


}
