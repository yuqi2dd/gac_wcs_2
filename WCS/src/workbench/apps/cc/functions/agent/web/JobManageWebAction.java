package workbench.apps.cc.functions.agent.web;

import java.util.List;

import org.quartz.SchedulerException;

import workbench.core.web.DaoWebAction;
import workbench.functions.quartznew.SchedulerService;

public class JobManageWebAction extends DaoWebAction{
	private static final long serialVersionUID = -8650564149878152471L;
	
	public JobManageWebAction(){}
	
	public Object actGet() throws SchedulerException{
		List list = SchedulerService.getInstance().getJobInfos();
		setTransientVar("jobInfos", list);
		return success();
	}

	
}