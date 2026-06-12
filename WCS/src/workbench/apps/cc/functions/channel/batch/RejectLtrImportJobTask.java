package workbench.apps.cc.functions.channel.batch;

import org.quartz.JobExecutionContext;

import workbench.functions.quartznew.JobTask;

public class RejectLtrImportJobTask extends JobTask{

	String fileName = "rejectLtr.csv";
	
	
	public void run(JobExecutionContext context) throws Exception {
		
		RejectLtrReader  reader = new RejectLtrReader(fileName);
		//读取文件-〉验证-〉退信标志
		reader.readLine();
		
		
	}

	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}
	
	


}
