package net.atos.wcs.entity.caseflag;

/**
 * CaseFlag entity. @author MyEclipse Persistence Tools
 */

public class CaseFlag implements java.io.Serializable {

	// Fields

	private String seqId;
	private String caseId;
	private String homeAddr1FlagOn;
	private String homeAddr1Flag;
	private String homeAddr2FlagOn;
	private String homeAddr2Flag;
	private String homeAddr3FlagOn;
	private String homeAddr3Flag;
	private String workAddr1FlagOn;
	private String workAddr1Flag;
	private String workAddr2FlagOn;
	private String workAddr2Flag;
	private String workAddr3FlagOn;
	private String workAddr3Flag;
	private String strawBuyerOn;
	private String strawBuyer;
	private String fieldFlagOn;
	private String fieldFlag;
	private String vehicleFlagOn;
	private String vehicleFlag;
	private String gpsFlag;

	// Constructors

	/** default constructor */
	public CaseFlag() {
	}

	/** minimal constructor */
	public CaseFlag(String caseId, String homeAddr1FlagOn,
			String homeAddr2FlagOn, String homeAddr3FlagOn,
			String workAddr1FlagOn, String workAddr2FlagOn,
			String workAddr3FlagOn, String strawBuyerOn, String fieldFlagOn,
			String vehicleFlagOn, String gpsFlag) {
		this.caseId = caseId;
		this.homeAddr1FlagOn = homeAddr1FlagOn;
		this.homeAddr2FlagOn = homeAddr2FlagOn;
		this.homeAddr3FlagOn = homeAddr3FlagOn;
		this.workAddr1FlagOn = workAddr1FlagOn;
		this.workAddr2FlagOn = workAddr2FlagOn;
		this.workAddr3FlagOn = workAddr3FlagOn;
		this.strawBuyerOn = strawBuyerOn;
		this.fieldFlagOn = fieldFlagOn;
		this.vehicleFlagOn = vehicleFlagOn;
		this.gpsFlag = gpsFlag;
	}

	/** full constructor */
	public CaseFlag(String caseId, String homeAddr1FlagOn,
			String homeAddr1Flag, String homeAddr2FlagOn, String homeAddr2Flag,
			String homeAddr3FlagOn, String homeAddr3Flag,
			String workAddr1FlagOn, String workAddr1Flag,
			String workAddr2FlagOn, String workAddr2Flag,
			String workAddr3FlagOn, String workAddr3Flag, String strawBuyerOn,
			String strawBuyer, String fieldFlagOn, String fieldFlag,
			String vehicleFlagOn, String vehicleFlag, String gpsFlag) {
		this.caseId = caseId;
		this.homeAddr1FlagOn = homeAddr1FlagOn;
		this.homeAddr1Flag = homeAddr1Flag;
		this.homeAddr2FlagOn = homeAddr2FlagOn;
		this.homeAddr2Flag = homeAddr2Flag;
		this.homeAddr3FlagOn = homeAddr3FlagOn;
		this.homeAddr3Flag = homeAddr3Flag;
		this.workAddr1FlagOn = workAddr1FlagOn;
		this.workAddr1Flag = workAddr1Flag;
		this.workAddr2FlagOn = workAddr2FlagOn;
		this.workAddr2Flag = workAddr2Flag;
		this.workAddr3FlagOn = workAddr3FlagOn;
		this.workAddr3Flag = workAddr3Flag;
		this.strawBuyerOn = strawBuyerOn;
		this.strawBuyer = strawBuyer;
		this.fieldFlagOn = fieldFlagOn;
		this.fieldFlag = fieldFlag;
		this.vehicleFlagOn = vehicleFlagOn;
		this.vehicleFlag = vehicleFlag;
		this.gpsFlag = gpsFlag;
	}

	// Property accessors

	public String getSeqId() {
		return this.seqId;
	}

	public void setSeqId(String seqId) {
		this.seqId = seqId;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getHomeAddr1FlagOn() {
		return this.homeAddr1FlagOn;
	}

	public void setHomeAddr1FlagOn(String homeAddr1FlagOn) {
		this.homeAddr1FlagOn = homeAddr1FlagOn;
	}

	public String getHomeAddr1Flag() {
		return this.homeAddr1Flag;
	}

	public void setHomeAddr1Flag(String homeAddr1Flag) {
		this.homeAddr1Flag = homeAddr1Flag;
	}

	public String getHomeAddr2FlagOn() {
		return this.homeAddr2FlagOn;
	}

	public void setHomeAddr2FlagOn(String homeAddr2FlagOn) {
		this.homeAddr2FlagOn = homeAddr2FlagOn;
	}

	public String getHomeAddr2Flag() {
		return this.homeAddr2Flag;
	}

	public void setHomeAddr2Flag(String homeAddr2Flag) {
		this.homeAddr2Flag = homeAddr2Flag;
	}

	public String getHomeAddr3FlagOn() {
		return this.homeAddr3FlagOn;
	}

	public void setHomeAddr3FlagOn(String homeAddr3FlagOn) {
		this.homeAddr3FlagOn = homeAddr3FlagOn;
	}

	public String getHomeAddr3Flag() {
		return this.homeAddr3Flag;
	}

	public void setHomeAddr3Flag(String homeAddr3Flag) {
		this.homeAddr3Flag = homeAddr3Flag;
	}

	public String getWorkAddr1FlagOn() {
		return this.workAddr1FlagOn;
	}

	public void setWorkAddr1FlagOn(String workAddr1FlagOn) {
		this.workAddr1FlagOn = workAddr1FlagOn;
	}

	public String getWorkAddr1Flag() {
		return this.workAddr1Flag;
	}

	public void setWorkAddr1Flag(String workAddr1Flag) {
		this.workAddr1Flag = workAddr1Flag;
	}

	public String getWorkAddr2FlagOn() {
		return this.workAddr2FlagOn;
	}

	public void setWorkAddr2FlagOn(String workAddr2FlagOn) {
		this.workAddr2FlagOn = workAddr2FlagOn;
	}

	public String getWorkAddr2Flag() {
		return this.workAddr2Flag;
	}

	public void setWorkAddr2Flag(String workAddr2Flag) {
		this.workAddr2Flag = workAddr2Flag;
	}

	public String getWorkAddr3FlagOn() {
		return this.workAddr3FlagOn;
	}

	public void setWorkAddr3FlagOn(String workAddr3FlagOn) {
		this.workAddr3FlagOn = workAddr3FlagOn;
	}

	public String getWorkAddr3Flag() {
		return this.workAddr3Flag;
	}

	public void setWorkAddr3Flag(String workAddr3Flag) {
		this.workAddr3Flag = workAddr3Flag;
	}

	public String getStrawBuyerOn() {
		return this.strawBuyerOn;
	}

	public void setStrawBuyerOn(String strawBuyerOn) {
		this.strawBuyerOn = strawBuyerOn;
	}

	public String getStrawBuyer() {
		return this.strawBuyer;
	}

	public void setStrawBuyer(String strawBuyer) {
		this.strawBuyer = strawBuyer;
	}

	public String getFieldFlagOn() {
		return this.fieldFlagOn;
	}

	public void setFieldFlagOn(String fieldFlagOn) {
		this.fieldFlagOn = fieldFlagOn;
	}

	public String getFieldFlag() {
		return this.fieldFlag;
	}

	public void setFieldFlag(String fieldFlag) {
		this.fieldFlag = fieldFlag;
	}

	public String getVehicleFlagOn() {
		return this.vehicleFlagOn;
	}

	public void setVehicleFlagOn(String vehicleFlagOn) {
		this.vehicleFlagOn = vehicleFlagOn;
	}

	public String getVehicleFlag() {
		return this.vehicleFlag;
	}

	public void setVehicleFlag(String vehicleFlag) {
		this.vehicleFlag = vehicleFlag;
	}

	public String getGpsFlag() {
		return this.gpsFlag;
	}

	public void setGpsFlag(String gpsFlag) {
		this.gpsFlag = gpsFlag;
	}

}