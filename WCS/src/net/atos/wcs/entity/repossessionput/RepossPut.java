package net.atos.wcs.entity.repossessionput;

import java.sql.Date;

/**
 * RepossPut entity. @author MyEclipse Persistence Tools
 */

public class RepossPut implements java.io.Serializable {

	// Fields
	private String id;
	private String contractNo;
	private String caseId;
	private String takerName;
	private String takerId;
	private String takerPhone;
	private String approver;
	private String stopStation;
	private Integer vehicleKeyQuantity;
	private String keyStation;
	private String vehicleColor;
	private Long kilometer;
	private String vehicleSituation;
	private String putName;//放车人
	private Date putDate;//放车日期

	// Constructors

	/** default constructor */
	public RepossPut() {
	}

	/** minimal constructor */
	public RepossPut(String caseId) {
		this.caseId = caseId;
	}

	/** full constructor */
	public RepossPut(String caseId, String takerName, String takerId,
			String takerPhone, String approver, String stopStation,
			Integer vehicleKeyQuantity, String keyStation, String vehicleColor,
			Long kilometer, String vehicleSituation) {
		this.caseId = caseId;
		this.takerName = takerName;
		this.takerId = takerId;
		this.takerPhone = takerPhone;
		this.approver = approver;
		this.stopStation = stopStation;
		this.vehicleKeyQuantity = vehicleKeyQuantity;
		this.keyStation = keyStation;
		this.vehicleColor = vehicleColor;
		this.kilometer = kilometer;
		this.vehicleSituation = vehicleSituation;
	}

	// Property accessors

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getTakerName() {
		return this.takerName;
	}

	public void setTakerName(String takerName) {
		this.takerName = takerName;
	}

	public String getTakerId() {
		return this.takerId;
	}

	public void setTakerId(String takerId) {
		this.takerId = takerId;
	}

	public String getTakerPhone() {
		return this.takerPhone;
	}

	public void setTakerPhone(String takerPhone) {
		this.takerPhone = takerPhone;
	}

	public String getApprover() {
		return this.approver;
	}

	public void setApprover(String approver) {
		this.approver = approver;
	}

	public String getStopStation() {
		return this.stopStation;
	}

	public void setStopStation(String stopStation) {
		this.stopStation = stopStation;
	}

	public Integer getVehicleKeyQuantity() {
		return this.vehicleKeyQuantity;
	}

	public void setVehicleKeyQuantity(Integer vehicleKeyQuantity) {
		this.vehicleKeyQuantity = vehicleKeyQuantity;
	}

	public String getKeyStation() {
		return this.keyStation;
	}

	public void setKeyStation(String keyStation) {
		this.keyStation = keyStation;
	}

	public String getVehicleColor() {
		return this.vehicleColor;
	}

	public void setVehicleColor(String vehicleColor) {
		this.vehicleColor = vehicleColor;
	}

	public Long getKilometer() {
		return this.kilometer;
	}

	public void setKilometer(Long kilometer) {
		this.kilometer = kilometer;
	}

	public String getVehicleSituation() {
		return this.vehicleSituation;
	}

	public void setVehicleSituation(String vehicleSituation) {
		this.vehicleSituation = vehicleSituation;
	}
	public String getPutName() {
		return putName;
	}

	public void setPutName(String putName) {
		this.putName = putName;
	}

	public Date getPutDate() {
		return putDate;
	}

	public void setPutDate(Date putDate) {
		this.putDate = putDate;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getContractNo() {
		return contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}

}