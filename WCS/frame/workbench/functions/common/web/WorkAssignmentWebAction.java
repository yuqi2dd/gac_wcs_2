package workbench.functions.common.web;

import java.util.Arrays;
import java.util.List;

import workbench.core.services.BeanLoader;
import workbench.core.web.DaoWebAction;
import workbench.functions.user.services.UserAvailabilityHandler;

public class WorkAssignmentWebAction extends DaoWebAction{
	public Object actReassignTask(){
		doAssign();
		refreshPager();
		return finish();
	}
	
	private void doAssign(){
		//List userList = new ArrayList();
		//String userId = request.getParameter("userId");
		String userId = getUserId();
		String[] workerList = getRequest().getParameterValues("userId");
		if(workerList == null)
			return;
		List userList = Arrays.asList(workerList);
		
		if(userList.isEmpty())
			return;
		/*TaskTypeService tts = (TaskTypeService) BeanLoader.getBean(TaskTypeService.class);
		//@FIXME should we change user availability here ???
		UserAvailabilityHandler.getInstance().changeUserAvailability(userList,false);
		tts.reassignUsersTasks(userId, true, true, userList);*/
	}	
}
