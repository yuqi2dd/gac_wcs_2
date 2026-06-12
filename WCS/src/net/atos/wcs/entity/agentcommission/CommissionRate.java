package net.atos.wcs.entity.agentcommission;

import java.util.Date;


public class CommissionRate  implements java.io.Serializable {


    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	// Fields    
     private String id;
     private String placType;
     private Double commissionRate;
     private Integer overdueMin;
     private Integer overdueMax;
     private Integer repossMin;
     private Integer repossMax;
     private Date updateDt;
     private Date insertDt;
	private String agentId;

    // Constructors
    /** default constructor */
    public CommissionRate() {
    }
	public CommissionRate(String id, String placType, Double commissionRate,
			Integer overdueMin, Integer overdueMax, Integer repossMin,
			Integer repossMax, Date insertDt,Date updateDt) {
		this.id = id;
		this.placType = placType;
		this.commissionRate = commissionRate;
		this.overdueMin = overdueMin;
		this.overdueMax = overdueMax;
		this.repossMin = repossMin;
		this.repossMax = repossMax;
		this.insertDt=insertDt;
		this.updateDt= updateDt;
	}

	public Date getUpdateDt() {
		return updateDt;
	}
	public void setUpdateDt(Date updateDt) {
		this.updateDt = updateDt;
	}
	public Date getInsertDt() {
		return insertDt;
	}
	public void setInsertDt(Date insertDt) {
		this.insertDt = insertDt;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}

	public String getPlacType() {
		return placType;
	}
	public void setPlacType(String placType) {
		this.placType = placType;
	}
	public Double getCommissionRate() {
		return commissionRate;
	}
	public void setCommissionRate(Double commissionRate) {
		this.commissionRate = commissionRate;
	}
	public Integer getOverdueMin() {
		return overdueMin;
	}
	public void setOverdueMin(Integer overdueMin) {
		this.overdueMin = overdueMin;
	}
	public Integer getOverdueMax() {
		return overdueMax;
	}
	public void setOverdueMax(Integer overdueMax) {
		this.overdueMax = overdueMax;
	}
	public Integer getRepossMin() {
		return repossMin;
	}
	public void setRepossMin(Integer repossMin) {
		this.repossMin = repossMin;
	}
	public Integer getRepossMax() {
		return repossMax;
	}
	public void setRepossMax(Integer repossMax) {
		this.repossMax = repossMax;
	}

	public String getAgentId() {
		return agentId;
	}

	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}
	// Property accessors


}