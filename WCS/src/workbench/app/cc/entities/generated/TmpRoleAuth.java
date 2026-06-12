package workbench.app.cc.entities.generated;

import workbench.entities.generated.ContentTemplate;
import workbench.entities.generated.Role;

public class TmpRoleAuth {

	private String id;

	private String roleId;
	private String contentTemplateId;

	private ContentTemplate contentTemplate;
	private Role role;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getRoleId() {
		return roleId;
	}

	public void setRoleId(String roleId) {
		this.roleId = roleId;
	}

	public String getContentTemplateId() {
		return contentTemplateId;
	}

	public void setContentTemplateId(String contentTemplateId) {
		this.contentTemplateId = contentTemplateId;
	}

	public ContentTemplate getContentTemplate() {
		return contentTemplate;
	}

	public void setContentTemplate(ContentTemplate contentTemplate) {
		this.contentTemplate = contentTemplate;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public String getContentTemplateName() {
		if (contentTemplate == null) {
			return null;
		}
		return contentTemplate.getContentTemplateName();
	}
	
	public String getRoleName() {
		if (role == null) {
			return null;
		}
		return role.getRoleName();
	}
	
	public void setRoleName(String roleName) {
		if (role == null) {
			role = new Role();
		}
		role.setRoleName(roleName);
	}

}
