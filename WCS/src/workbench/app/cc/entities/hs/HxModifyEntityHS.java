package workbench.app.cc.entities.hs;

import java.io.Serializable;
import java.util.Date;

public class HxModifyEntityHS implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -5124757103524683229L;
	private String editNo;
	private String acctEntityId;
	private String entityName;
	private String columnName;
	private String columnOrgValue;
	private String columnNewValue;
	private String modifierId;
	private Date modifyTime;
	private String transactionType;
	private String note;
	
	public HxModifyEntityHS(){
		
	}
	
	public HxModifyEntityHS(String editNo, String acctEntityId,String entityName,String columnName, String columnOrgValue,String columnNewValue, String modifierId, Date modifyTime, String transactionType, String note) {
		super();
		// TODO Auto-generated constructor stub
		this.acctEntityId=acctEntityId;
		this.entityName = entityName;
		this.columnName = columnName;
		this.columnOrgValue = columnOrgValue;
		this.columnNewValue = columnNewValue;
		this.editNo = editNo;
		this.modifierId = modifierId;
		this.modifyTime = modifyTime;
		this.note = note;
		this.transactionType = transactionType;
	}
	/**
	 * @return Returns the columnName.
	 */
	public String getColumnName() {
		return columnName;
	}

	/**
	 * @param columnName The columnName to set.
	 */
	public void setColumnName(String columnName) {
		this.columnName = columnName;
	}

	/**
	 * @return Returns the entityName.
	 */
	public String getEntityName() {
		return entityName;
	}

	/**
	 * @param entityName The entityName to set.
	 */
	public void setEntityName(String entityName) {
		this.entityName = entityName;
	}	
	/**
	 * @return Returns the columnNewValue.
	 */
	public String getColumnNewValue() {
		return columnNewValue;
	}

	/**
	 * @param columnNewValue The columnNewValue to set.
	 */
	public void setColumnNewValue(String columnNewValue) {
		this.columnNewValue = columnNewValue;
	}

	/**
	 * @return Returns the columnOrgValue.
	 */
	public String getColumnOrgValue() {
		return columnOrgValue;
	}

	/**
	 * @param columnOrgValue The columnOrgValue to set.
	 */
	public void setColumnOrgValue(String columnOrgValue) {
		this.columnOrgValue = columnOrgValue;
	}

	/**
	 * @return Returns the editNo.
	 */
	public String getEditNo() {
		return editNo;
	}
	/**
	 * @param editNo The editNo to set.
	 */
	public void setEditNo(String editNo) {
		this.editNo = editNo;
	}
	/**
	 * @return Returns the modifierId.
	 */
	public String getModifierId() {
		return modifierId;
	}
	/**
	 * @param modifierId The modifierId to set.
	 */
	public void setModifierId(String modifierId) {
		this.modifierId = modifierId;
	}
	/**
	 * @return Returns the modifyTime.
	 */
	public Date getModifyTime() {
		return modifyTime;
	}
	/**
	 * @param modifyTime The modifyTime to set.
	 */
	public void setModifyTime(Date modifyTime) {
		this.modifyTime = modifyTime;
	}
	/**
	 * @return Returns the note.
	 */
	public String getNote() {
		return note;
	}
	/**
	 * @param note The note to set.
	 */
	public void setNote(String note) {
		this.note = note;
	}
	/**
	 * @return Returns the transactionType.
	 */
	public String getTransactionType() {
		return transactionType;
	}
	/**
	 * @param transactionType The transactionType to set.
	 */
	public void setTransactionType(String transactionType) {
		this.transactionType = transactionType;
	}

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
}
