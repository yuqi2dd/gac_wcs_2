package net.atos.wcs.entity.cases;

/**
 * TmpSatisfyCase entity. @author MyEclipse Persistence Tools
 */

public class TmpSatisfyCase implements java.io.Serializable {

	// Fields

	private String caseId;

	// Constructors

	/** default constructor */
	public TmpSatisfyCase() {
	}

	/** full constructor */
	public TmpSatisfyCase(String caseId) {
		this.caseId = caseId;
	}

	// Property accessors

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

}