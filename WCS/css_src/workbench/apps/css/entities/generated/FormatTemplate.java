package workbench.apps.css.entities.generated;

import java.util.Date;

/**
 * TmFormatTemplate entity.
 * 
 * @author MyEclipse Persistence Tools
 */

public class FormatTemplate implements java.io.Serializable {

	// Fields

	private String templateCode;
	private String templateName;
	private String templateType;
	private String templatePath;
	private String updateUserId;
	private Date updateDt;
	private String defaultTargetRoleDsc;
	private String defaultTargetRoleCde;

	// Constructors

	/** default constructor */
	public FormatTemplate() {
	}

	/** full constructor */
	public FormatTemplate(String templateName, String templateType,
			String templatePath, String updateUserId, Date updateDt) {
		this.templateName = templateName;
		this.templateType = templateType;
		this.templatePath = templatePath;
		this.updateUserId = updateUserId;
		this.updateDt = updateDt;
	}

	// Property accessors

	public String getTemplateCode() {
		return this.templateCode;
	}

	public void setTemplateCode(String templateCode) {
		this.templateCode = templateCode;
	}

	public String getTemplateName() {
		return this.templateName;
	}

	public void setTemplateName(String templateName) {
		this.templateName = templateName;
	}

	public String getTemplateType() {
		return this.templateType;
	}

	public void setTemplateType(String templateType) {
		this.templateType = templateType;
	}

	public String getTemplatePath() {
		return this.templatePath;
	}

	public void setTemplatePath(String templatePath) {
		this.templatePath = templatePath;
	}

	public String getUpdateUserId() {
		return this.updateUserId;
	}

	public void setUpdateUserId(String updateUserId) {
		this.updateUserId = updateUserId;
	}

	public Date getUpdateDt() {
		return this.updateDt;
	}

	public void setUpdateDt(Date updateDt) {
		this.updateDt = updateDt;
	}
	
	public String getDefaultTargetRoleDsc() {
		return this.defaultTargetRoleDsc;
	}

	public void setDefaultTargetRoleDsc(String defaultTargetRoleDsc) {
		this.defaultTargetRoleDsc = defaultTargetRoleDsc;
	}

	public String getDefaultTargetRoleCde() {
		return this.defaultTargetRoleCde;
	}

	public void setDefaultTargetRoleCde(String defaultTargetRoleCde) {
		this.defaultTargetRoleCde = defaultTargetRoleCde;
	}

}