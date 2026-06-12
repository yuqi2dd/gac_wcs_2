package net.atos.wcs.entity.caseflag;

import java.util.Date;

/**
 * ClientGroupCode entity. @author MyEclipse Persistence Tools
 */

public class ClientGroupCode implements java.io.Serializable {

	// Fields

	private String clientGroupId;
	private String clientGroupName;
	private String description;
	private String updateUserId;
	private Date updateDt;

	// Constructors

	/** default constructor */
	public ClientGroupCode() {
	}

	/** minimal constructor */
	public ClientGroupCode(String clientGroupName) {
		this.clientGroupName = clientGroupName;
	}

	/** full constructor */
	public ClientGroupCode(String clientGroupName, String description,
			String updateUserId, Date updateDt) {
		this.clientGroupName = clientGroupName;
		this.description = description;
		this.updateUserId = updateUserId;
		this.updateDt = updateDt;
	}

	// Property accessors

	public String getClientGroupId() {
		return this.clientGroupId;
	}

	public void setClientGroupId(String clientGroupId) {
		this.clientGroupId = clientGroupId;
	}

	public String getClientGroupName() {
		return this.clientGroupName;
	}

	public void setClientGroupName(String clientGroupName) {
		this.clientGroupName = clientGroupName;
	}

	public String getDescription() {
		return this.description;
	}

	public void setDescription(String description) {
		this.description = description;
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

}