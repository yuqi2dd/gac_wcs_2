package workbench.app.cc.entities.hx;

import java.io.Serializable;
import java.sql.Timestamp;

public class DHxRule implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 5048362460449962321L;
	private Integer id;
	private String idDx;
	private Timestamp dateDelinqBegin;
	private Timestamp dateLastPymt;
	private Integer timesAgent;
	private String isValid;
	/**
	 * @return Returns the dateDelinqBegin.
	 */
	public Timestamp getDateDelinqBegin() {
		return dateDelinqBegin;
	}
	/**
	 * @param dateDelinqBegin The dateDelinqBegin to set.
	 */
	public void setDateDelinqBegin(Timestamp dateDelinqBegin) {
		this.dateDelinqBegin = dateDelinqBegin;
	}
	/**
	 * @return Returns the dateLastPymt.
	 */
	public Timestamp getDateLastPymt() {
		return dateLastPymt;
	}
	/**
	 * @param dateLastPymt The dateLastPymt to set.
	 */
	public void setDateLastPymt(Timestamp dateLastPymt) {
		this.dateLastPymt = dateLastPymt;
	}
	/**
	 * @return Returns the id.
	 */
	public Integer getId() {
		return id;
	}
	/**
	 * @param id The id to set.
	 */
	public void setId(Integer id) {
		this.id = id;
	}
	/**
	 * @return Returns the idDx.
	 */
	public String getIdDx() {
		return idDx;
	}
	/**
	 * @param idDx The idDx to set.
	 */
	public void setIdDx(String idDx) {
		this.idDx = idDx;
	}
	/**
	 * @return Returns the isValid.
	 */
	public String getIsValid() {
		return isValid;
	}
	/**
	 * @param isValid The isValid to set.
	 */
	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}
	/**
	 * @return Returns the timesAgent.
	 */
	public Integer getTimesAgent() {
		return timesAgent;
	}
	/**
	 * @param timesAgent The timesAgent to set.
	 */
	public void setTimesAgent(Integer timesAgent) {
		this.timesAgent = timesAgent;
	}
}
