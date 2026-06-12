package net.atos.wcs.entity.litHear;

import java.util.Date;

public class LitHearDetail {
	private String litigationId;
	private Date hearDate;
	private Date nextHearDate;
	private String hearDsc;
	public String getLitigationId() {
		return litigationId;
	}
	public void setLitigationId(String litigationId) {
		this.litigationId = litigationId;
	}
	public Date getHearDate() {
		return hearDate;
	}
	public void setHearDate(Date hearDate) {
		this.hearDate = hearDate;
	}
	public Date getNextHearDate() {
		return nextHearDate;
	}
	public void setNextHearDate(Date nextHearDate) {
		this.nextHearDate = nextHearDate;
	}
	public String getHearDsc() {
		return hearDsc;
	}
	public void setHearDsc(String hearDsc) {
		this.hearDsc = hearDsc;
	}
	
	
}
