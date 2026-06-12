/*
 * Created on Mar 13, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.quartznew;

import org.quartz.JobExecutionContext;

/**
 * @author Ivan Yang
 * 
 */
public class EmptyJobTask extends JobTask{

	public void run(JobExecutionContext context) throws Exception{
		addMessage("Not Implemented!");
	}

	public void rollBack(JobExecutionContext context) throws Exception{
		
	}

}
