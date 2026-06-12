package net.atos.wcs.task.runtime.batchtrans;

import java.sql.Timestamp;
import java.util.Calendar;

import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.runtime.ITaskRule;
import net.atos.wcs.task.runtime.TaskCommand;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.utils.DateUtils;

public class BatchTransCloseTaskRule implements ITaskRule{

	public void execute(TaskCommand command) {
		RuTask ruTask = command.getOriginalTask();
		ruTask.setLastUpdateTime(DateUtils.getBusinessTimestamp("0001"));
		ruTask.setClosedTime(ruTask.getLastUpdateTime());
		ruTask.setStatus(TaskConstant.TASK_STATUS_CLOSED);
		ruTask.setHandler(command.getOperateUserId());
		ruTask.setStatus(TaskConstant.TASK_STATUS_CLOSED);
		
		HibernateTemplateEx.getInstance().update(ruTask);
	}

}
