package workbench.functions.quartz.job;

import java.util.Map;

import workbench.exceptions.global.exceptions.Exceptions;

public class JobHolder extends AbstractJob{

	public JobHolder(){}
	
	public Runnable getJobInstance(){
		Map jobDataMap = getJobDataMap();
		try{
			String jobClassName = (String)jobDataMap.get(JOB_CLASS_NAME);
			if(jobClassName == null)
				throw Exceptions.code("job.err_no_jobClass_arg").param(jobDataMap);
			Class jobClass = Class.forName(jobClassName);
			return (Runnable)jobClass.newInstance();
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public void run(){
		throw Exceptions.code("job.err_not_allowed");
	}
}
