package workbench.functions.common.web;

import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.WfDefinition;
import workbench.utils.DateUtils;

public class WfDefinitionWebAction extends DaoWebAction {
	public Object actAdd() {
		super.actAdd();
		WfDefinition wf = (WfDefinition)this.getRequest().getAttribute(RECORD_NAME);
		
	
		wf.setCreateDate(DateUtils.getSysTimestamp());
		wf.setCreateUser(this.getUserId());
		wf.setUpdateDate(wf.getCreateDate());
		wf.setUpdateUser(wf.getCreateUser());
		EntityManager.getInstance().saveOrUpdate(wf);
		return success();

	}

	public Object actUpdate() {
		super.actUpdate();
		WfDefinition wf = (WfDefinition)this.getRequest().getAttribute(RECORD_NAME);

		wf.setUpdateDate(DateUtils.getSysTimestamp());

		wf.setUpdateUser(this.getUserId());
		EntityManager.getInstance().saveOrUpdate(wf);
		return success();

	}
}
