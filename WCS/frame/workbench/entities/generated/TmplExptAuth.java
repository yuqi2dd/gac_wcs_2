package workbench.entities.generated;

import java.io.Serializable;

public class TmplExptAuth implements Serializable{


	private static final long serialVersionUID = -1330295564135267922L;

	TmplExptAuthId  id ;
	
	private  ContentTemplate contentTemplate;
	private  Role role;
	private String export;
	
	
	public ContentTemplate getContentTemplate() {
		return contentTemplate;
	}
	public void setContentTemplate(ContentTemplate contentTemplate) {
		this.contentTemplate = contentTemplate;
		if(id == null)
			id = new TmplExptAuthId();
		id.setContentTemplateID(contentTemplate.getContentTemplateId());
	}
	public String getExport() {
		return export;
	}
	public void setExport(String export) {
		this.export = export;
	}
	public Role getRole() {
		return role;
	}
	public void setRole(Role role) {
		this.role = role;
		if(id == null)
			id = new TmplExptAuthId();
		id.setRoleID(role.getRoleId());
	}
	
	
	public TmplExptAuthId getId() {
		return id;
	}
	
	
	public void setId(TmplExptAuthId tmplExptAuthId) {
		this.id = tmplExptAuthId;
	}
	
	
	public String getTemplateName()
	{
		if(contentTemplate == null)
			return null;
		return contentTemplate.getContentTemplateName();
	}
	
	public String getRoleName()
	{
		if(role == null)
			return null;
		return role.getRoleName();
	}


	public String getContentTemplateID() {
		return id.getContentTemplateID();
	}

	public void setContentTemplateID(String contentTemplateID) {
		if(id==null){
			id=new TmplExptAuthId();
		}
		this.id.setContentTemplateID(contentTemplateID);
	}

	public String getRoleID() {
		return id.getRoleID();
		
	}

	public void setRoleID(String roleID) {
		if(id==null){
			id=new TmplExptAuthId();
		}
		this.id.setRoleID(roleID);
	}
	
}
