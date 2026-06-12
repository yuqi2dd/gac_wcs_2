package workbench.entities.generated;

import workbench.core.model.ds.AbstractCompositePK;

public class TmplExptAuthId extends AbstractCompositePK {

	public String contentTemplateID;

	public String roleID;

	public String getContentTemplateID() {
		return contentTemplateID;
	}

	public void setContentTemplateID(String contentTemplateID) {
		this.contentTemplateID = contentTemplateID;
	}

	public String getRoleID() {
		return roleID;
	}

	public void setRoleID(String roleID) {
		this.roleID = roleID;
	}

}
