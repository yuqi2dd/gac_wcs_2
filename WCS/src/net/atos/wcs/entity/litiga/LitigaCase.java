package net.atos.wcs.entity.litiga;

import java.util.Date;

import net.atos.wcs.agent.AbstractAgentCase;

/**
 * PmLitigaCase entity. @author MyEclipse Persistence Tools
 */

public class LitigaCase extends AbstractAgentCase implements java.io.Serializable {

	// Fields
	private Date dueDate;
	private Date placDate;
	private String status;
	private long sustainedDays;
	private String agentCode;
	private String lastAssignedAgentCode;
	private Integer assignOverdueDD;
	private String  assignPerson;

	// Constructors

	/** default constructor */
	public LitigaCase() {
	}

	// Property accessors

	public Date getDueDate() {
		return this.dueDate;
	}

	public void setDueDate(Date dueDate) {
		this.dueDate = dueDate;
	}

	public Date getPlacDate() {
		return this.placDate;
	}

	public void setPlacDate(Date placDate) {
		this.placDate = placDate;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public long getSustainedDays() {
		return this.sustainedDays;
	}

	public void setSustainedDays(long sustainedDays) {
		this.sustainedDays = sustainedDays;
	}

	public String getAgentCode() {
		return this.agentCode;
	}

	public void setAgentCode(String agentCode) {
		this.agentCode = agentCode;
	}

	public String getLastAssignedAgentCode() {
		return this.lastAssignedAgentCode;
	}

	public void setLastAssignedAgentCode(String lastAssignedAgentCode) {
		this.lastAssignedAgentCode = lastAssignedAgentCode;
	}
	
    public String getAssignPerson() {
		return assignPerson;
	}

	public void setAssignPerson(String assignPerson) {
		this.assignPerson = assignPerson;
	}
	
	public Integer getAssignOverdueDD() {
		return assignOverdueDD;
	}
	
	public void setAssignOverdueDD(Integer overdueDD) {
		this.assignOverdueDD = overdueDD;
	}

	@Override
	public int getAssignFlag() {
		// TODO Auto-generated method stub
		return 0;
	}

}