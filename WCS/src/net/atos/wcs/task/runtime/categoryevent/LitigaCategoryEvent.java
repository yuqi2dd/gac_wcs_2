package net.atos.wcs.task.runtime.categoryevent;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.utils.DateUtils;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.task.runtime.ITaskCategoryEvent;
import net.atos.wcs.task.runtime.TaskCommand;

public class LitigaCategoryEvent implements ITaskCategoryEvent{

	public void invoke(TaskCommand command) {
		String caseId = command.getCaseId();
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		caseSum.setLitigaFlag("Y");
		caseSum.setLitigaFlagDate(DateUtils.getBusinessDate("0001"));
		HibernateTemplateEx.getInstance().update(caseSum);
	}

}
