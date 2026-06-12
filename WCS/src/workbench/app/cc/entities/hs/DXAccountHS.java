package workbench.app.cc.entities.hs;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Date;

public class DXAccountHS implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -932887080271505838L;
	private String acctEntityId;
	private String caseId;
	private String dxId;
	private Date createTime;
	private String ifHx;
	
	/**
	 * @return Returns the acctEntityId.
	 */
	public String getAcctEntityId() {
		return acctEntityId;
	}
	/**
	 * @param acctEntityId The acctEntityId to set.
	 */
	public void setAcctEntityId(String acctEntityId) {
		this.acctEntityId = acctEntityId;
	}
	/**
	 * @return Returns the caseId.
	 */
	public String getCaseId() {
		return caseId;
	}
	/**
	 * @param caseId The caseId to set.
	 */
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	/**
	 * @return Returns the createTime.
	 */
	public Date getCreateTime() {
		return createTime;
	}
	/**
	 * @param createTime The createTime to set.
	 */
	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}
	/**
	 * @return Returns the dxId.
	 */
	public String getDxId() {
		return dxId;
	}
	/**
	 * @param dxId The dxId to set.
	 */
	public void setDxId(String dxId) {
		this.dxId = dxId;
	}
	/**
	 * @return Returns the ifHx.
	 */
	public String getIfHx() {
		return ifHx;
	}
	/**
	 * @param ifHx The ifHx to set.
	 */
	public void setIfHx(String ifHx) {
		this.ifHx = ifHx;
	}
}
