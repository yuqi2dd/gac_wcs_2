package net.atos.wcs.entity.entrustment;

import java.sql.Timestamp;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.task.RuTask;

/**
 * DbCaseEntrustment entity. @author MyEclipse Persistence Tools
 */

public class CaseEntrustment implements java.io.Serializable {

	// Fields

	private String entrustmentId;
	private CaseSumNew caseSumNew;
	private RuTask ruTask;
	private String olduserId;
	private String newuserId;
	private Timestamp entrustmentDate;
	private Timestamp entrustmentEndDate;
	private Timestamp artcancelDate;
	private String userId;
	private String valid;		//Y已激活代管N代管取消
	private String remark;
	private String positionId;

	// Constructors

	/** default constructor */
	public CaseEntrustment() {
	}

	/** minimal constructor */
	public CaseEntrustment(String entrustmentId, CaseSumNew caseSum,
			RuTask ruTask) {
		this.entrustmentId = entrustmentId;
		this.caseSumNew = caseSumNew;
		this.ruTask = ruTask;
	}

	/** full constructor */
	public CaseEntrustment(String entrustmentId, CaseSumNew caseSumNew,
			RuTask ruTask, String olduserId, String newuserId,
			Timestamp entrustmentDate, Timestamp entrustmentEndDate, String userId,
			String valid, String remark) {
		this.entrustmentId = entrustmentId;
		this.caseSumNew = caseSumNew;
		this.ruTask = ruTask;
		this.olduserId = olduserId;
		this.newuserId = newuserId;
		this.entrustmentDate = entrustmentDate;
		this.entrustmentEndDate = entrustmentEndDate;
		this.userId = userId;
		this.valid = valid;
		this.remark = remark;
	}

	// Property accessors

	public String getEntrustmentId() {
		return this.entrustmentId;
	}

	public void setEntrustmentId(String entrustmentId) {
		this.entrustmentId = entrustmentId;
	}

	public CaseSumNew getCaseSumNew() {
		return caseSumNew;
	}

	public void setCaseSumNew(CaseSumNew caseSumNew) {
		this.caseSumNew = caseSumNew;
	}

	public RuTask getRuTask() {
		return ruTask;
	}

	public void setRuTask(RuTask ruTask) {
		this.ruTask = ruTask;
	}

	public String getOlduserId() {
		return this.olduserId;
	}

	public void setOlduserId(String olduserId) {
		this.olduserId = olduserId;
	}

	public String getNewuserId() {
		return this.newuserId;
	}

	public void setNewuserId(String newuserId) {
		this.newuserId = newuserId;
	}

	public Timestamp getEntrustmentDate() {
		return entrustmentDate;
	}

	public void setEntrustmentDate(Timestamp entrustmentDate) {
		this.entrustmentDate = entrustmentDate;
	}

	public Timestamp getEntrustmentEndDate() {
		return entrustmentEndDate;
	}

	public void setEntrustmentEndDate(Timestamp entrustmentEndDate) {
		this.entrustmentEndDate = entrustmentEndDate;
	}

	public String getUserId() {
		return this.userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getValid() {
		return this.valid;
	}

	public void setValid(String valid) {
		this.valid = valid;
	}

	public String getRemark() {
		return this.remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public Timestamp getArtcancelDate() {
		return artcancelDate;
	}

	public void setArtcancelDate(Timestamp artcancelDate) {
		this.artcancelDate = artcancelDate;
	}
	
	public String getPositionId() {
        return this.positionId;
    }
    
    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }
}