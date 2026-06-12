package net.atos.wcs.task.runtime.categoryevent;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.utils.DateUtils;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.task.runtime.ITaskCategoryEvent;
import net.atos.wcs.task.runtime.TaskCommand;
import net.atos.wcs.writeoff.service.WriteoffService;

public class PreWriteOffCategoryEvent implements ITaskCategoryEvent{

	@Override
	public void invoke(TaskCommand command) {
		String caseId = command.getCaseId();
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		String writeOffFlag = caseSum.getWriteOffFlag();
		if(writeOffFlag==null || "".equals(writeOffFlag)||"N".equals(writeOffFlag)){
			caseSum.setWriteOffFlag("W");
			Writeoffs wf = new Writeoffs();
			wf.setCaseId(caseId);
			wf.setContractno(caseSum.getContractNo());
			wf.setCustomername(caseSum.getBusinessPartnerName());
			wf.setWriteOffFlag("W");
			wf.setApplyDate(DateUtils.getBusinessDate("0001"));
			wf.setContractId(caseSum.getContractId());
			WriteoffService wfservice = new WriteoffService();
			wfservice.saveWriteOff(caseSum, wf);
		}
	}

}
