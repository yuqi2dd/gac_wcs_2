/*
 * Created on Mar 14, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.quartznew;

import java.util.List;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.JobTaskInfo;
import workbench.entities.generated.JobTaskLog;

/**
 * @author Ivan Yang
 *
 */
public class TaskInfoStore {

	private static TaskInfoStore store = null;
	
	public static TaskInfoStore getInstance(){
		if(store == null) store = new TaskInfoStore();
		return store;
	}
	
	public void syncronizeTaskInfoWithDB(List jobList){
		
	}

	public void save(JobTaskLog logInfo){
		HibernateTemplateEx.getInstance().save(logInfo);
		HibernateTemplateEx.getInstance().flush();
	}

	public void save(JobTaskInfo taskInfo){
		EntityManager.getInstance().saveOrUpdate(taskInfo);
	}
	
}

