package net.atos.wcs.entity.litiga;

import java.util.Date;


public class BDLitigaRecord implements java.io.Serializable
{

	// Fields
	private String Id;
	private String caseId;
	private String contractId;
	private Date createDate;
	private String userId;
	private String litFlag;
	
	public String getLitFlag() {
		return litFlag;
	}

	public void setLitFlag(String litFlag) {
		this.litFlag = litFlag;
	}

	public BDLitigaRecord() {
	}
	
	public String getCaseId()
	{
		return caseId;
	}

	public void setCaseId(String caseId)
	{
		this.caseId = caseId;
	}

	public String getId() {
		return Id;
	}

	public void setId(String id) {
		Id = id;
	}

	public String getContractId() {
		return contractId;
	}

	public void setContractId(String contractId) {
		this.contractId = contractId;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	
	
}