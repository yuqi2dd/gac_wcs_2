package net.atos.wcs.entity.contractBp;

import java.util.Date;

import net.atos.wcs.entity.cms.GacBpMain;
import net.atos.wcs.entity.cms.GacContract;

/**
 * TfsContractBp entity.
 * 
 * @author MyEclipse Persistence Tools
 */

public class GacContractBp implements java.io.Serializable {

	// Fields

	private ContractBpId id;
	private String correspondenceInd;
	private Date executionDte;
	private String insertedBy;
	private String sourceCode;
	private Date etlDate;
	private GacBpMain bpMain;
	private GacContract contract;
	

	// Constructors

	/** default constructor */
	public GacContractBp() {
	}

	/** minimal constructor */
	public GacContractBp(ContractBpId id) {
		this.id = id;
	}


	// Property accessors

	public Date getEtlDate() {
		return etlDate;
	}

	public ContractBpId getId() {
		return this.id;
	}

	public void setId(ContractBpId id) {
		this.id = id;
	}

	public Date getExecutionDte() {
		return this.executionDte;
	}

	public void setExecutionDte(Date executionDte) {
		this.executionDte = executionDte;
	}

	public String getInsertedBy() {
		return this.insertedBy;
	}

	public void setInsertedBy(String insertedBy) {
		this.insertedBy = insertedBy;
	}
	public String getCorrespondenceInd() {
		return correspondenceInd;
	}

	public void setCorrespondenceInd(String correspondenceInd) {
		this.correspondenceInd = correspondenceInd;
	}

	public void setEtlDate(Date etlDate) {
		this.etlDate = etlDate;
	}
	
	public String getSourceCode() {
		return sourceCode;
	}

	public void setSourceCode(String sourceCode) {
		this.sourceCode = sourceCode;
	}
	public GacBpMain getBpMain() {
		return bpMain;
	}

	public void setBpMain(GacBpMain bpMain) {
		this.bpMain = bpMain;
	}

	
	public GacContract getContract() {
		return contract;
	}

	public void setContract(GacContract contract) {
		this.contract = contract;
	}

	

}