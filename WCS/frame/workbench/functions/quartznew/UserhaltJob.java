package workbench.functions.quartznew;

import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.quartz.JobExecutionContext;

import workbench.entities.generated.User;
import workbench.functions.common.web.LoginWebAction;
import workbench.functions.user.services.UserHandler;
import workbench.utils.DateUtils;

public class UserhaltJob extends JobTask {

	public void run(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		 Log logger = LogFactory.getLog(getClass());
		try {
			List userList = UserHandler.getInstance().findAll(User.class);
			for (Iterator iter = userList.iterator(); iter.hasNext();) {
				User user = (User) iter.next();
				int time;
				time = (user.getLstLoginTime()==null ? LoginWebAction.dateDiff(DateUtils.getSysDate(), (Date)(user.getCreateTime())) : LoginWebAction.dateDiff(DateUtils.getSysDate(), new Date(user.getLstLoginTime().getTime())));
				if (time>180){
					user.setHaltCode("Y");
					user.setHaltDate(DateUtils.getSysDate());
					user.setHaltReason("20");
				}
			}
		} catch (Exception e) {
			// TODO: handle exception
			logger.error("Handling user halt",e);
		}
	}

	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

}
