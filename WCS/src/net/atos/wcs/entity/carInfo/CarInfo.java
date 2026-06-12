package net.atos.wcs.entity.carInfo;

import java.sql.Timestamp;
import java.util.Date;

// default package

/**
 * CarInfo entity. @author MyEclipse Persistence Tools
 */

public class CarInfo implements java.io.Serializable {

	// Fields

	private String id;
	private String caseId;
	private String contractNo;
	private String vehicleNo;
	private String carColor;
	private String isStrawbuyer;
	private String isGps;
	private String vinNbr;
	private String engineNo;
	private String assetModelDsc;
	private String carYear;
	private String isReposs;
	private String repossPerson;
	private String isSell;
	private String beforeRepossStatus;
	private String carLocation;
	private String carAppearance;
	private String carStatus;
	private String carStatusInfo;
	private String carControlman;
	private String carControlmanRel;
	private String carControlmanPhone;
	private String carControlmanName;
	private String carControlmanAddr;
	private Double drivingDistance;
	private Timestamp createTime;// 数据创建时间

	// Constructors

	/** default constructor */
	public CarInfo() {
		this.createTime = new Timestamp(System.currentTimeMillis());
	}

	/** minimal constructor */
	public CarInfo(String id, String caseId, String contractNo) {
		this.createTime = new Timestamp(System.currentTimeMillis());
		
		this.id = id;
		this.caseId = caseId;
		this.contractNo = contractNo;
	}

	/** full constructor */
	public CarInfo(String id, String caseId, String contractNo, String vehicleNo, String carColor, String isStrawbuyer, String isGps, String vinNbr, String engineNo,
			String assetModelDsc, String carYear, String isReposs, String repossPerson, String isSell, String beforeRepossStatus, String carLocation, String carAppearance,
			String carStatus, String carStatusInfo, String carControlman, String carControlmanRel, String carControlmanPhone, String carControlmanName, String carControlmanAddr,
			Double drivingDistance) {
		this.createTime = new Timestamp(System.currentTimeMillis());
		
		this.id = id;
		this.caseId = caseId;
		this.contractNo = contractNo;
		this.vehicleNo = vehicleNo;
		this.carColor = carColor;
		this.isStrawbuyer = isStrawbuyer;
		this.isGps = isGps;
		this.vinNbr = vinNbr;
		this.engineNo = engineNo;
		this.assetModelDsc = assetModelDsc;
		this.carYear = carYear;
		this.isReposs = isReposs;
		this.repossPerson = repossPerson;
		this.isSell = isSell;
		this.beforeRepossStatus = beforeRepossStatus;
		this.carLocation = carLocation;
		this.carAppearance = carAppearance;
		this.carStatus = carStatus;
		this.carStatusInfo = carStatusInfo;
		this.carControlman = carControlman;
		this.carControlmanRel = carControlmanRel;
		this.carControlmanPhone = carControlmanPhone;
		this.carControlmanName = carControlmanName;
		this.carControlmanAddr = carControlmanAddr;
		this.drivingDistance = drivingDistance;
	}

	// Property accessors

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getContractNo() {
		return this.contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}

	public String getVehicleNo() {
		return this.vehicleNo;
	}

	public void setVehicleNo(String vehicleNo) {
		this.vehicleNo = vehicleNo;
	}

	public String getCarColor() {
		return this.carColor;
	}

	public void setCarColor(String carColor) {
		this.carColor = carColor;
	}

	public String getIsStrawbuyer() {
		return this.isStrawbuyer;
	}

	public void setIsStrawbuyer(String isStrawbuyer) {
		this.isStrawbuyer = isStrawbuyer;
	}

	public String getIsGps() {
		return this.isGps;
	}

	public void setIsGps(String isGps) {
		this.isGps = isGps;
	}

	public String getVinNbr() {
		return this.vinNbr;
	}

	public void setVinNbr(String vinNbr) {
		this.vinNbr = vinNbr;
	}

	public String getEngineNo() {
		return this.engineNo;
	}

	public void setEngineNo(String engineNo) {
		this.engineNo = engineNo;
	}

	public String getAssetModelDsc() {
		return this.assetModelDsc;
	}

	public void setAssetModelDsc(String assetModelDsc) {
		this.assetModelDsc = assetModelDsc;
	}

	public String getCarYear() {
		return this.carYear;
	}

	public void setCarYear(String carYear) {
		this.carYear = carYear;
	}

	public String getIsReposs() {
		return this.isReposs;
	}

	public void setIsReposs(String isReposs) {
		this.isReposs = isReposs;
	}

	public String getRepossPerson() {
		return this.repossPerson;
	}

	public void setRepossPerson(String repossPerson) {
		this.repossPerson = repossPerson;
	}

	public String getIsSell() {
		return this.isSell;
	}

	public void setIsSell(String isSell) {
		this.isSell = isSell;
	}

	public String getBeforeRepossStatus() {
		return this.beforeRepossStatus;
	}

	public void setBeforeRepossStatus(String beforeRepossStatus) {
		this.beforeRepossStatus = beforeRepossStatus;
	}

	public String getCarLocation() {
		return this.carLocation;
	}

	public void setCarLocation(String carLocation) {
		this.carLocation = carLocation;
	}

	public String getCarAppearance() {
		return this.carAppearance;
	}

	public void setCarAppearance(String carAppearance) {
		this.carAppearance = carAppearance;
	}

	public String getCarStatus() {
		return this.carStatus;
	}

	public void setCarStatus(String carStatus) {
		this.carStatus = carStatus;
	}

	public String getCarStatusInfo() {
		return this.carStatusInfo;
	}

	public void setCarStatusInfo(String carStatusInfo) {
		this.carStatusInfo = carStatusInfo;
	}

	public String getCarControlman() {
		return this.carControlman;
	}

	public void setCarControlman(String carControlman) {
		this.carControlman = carControlman;
	}

	public String getCarControlmanRel() {
		return this.carControlmanRel;
	}

	public void setCarControlmanRel(String carControlmanRel) {
		this.carControlmanRel = carControlmanRel;
	}

	public String getCarControlmanPhone() {
		return this.carControlmanPhone;
	}

	public void setCarControlmanPhone(String carControlmanPhone) {
		this.carControlmanPhone = carControlmanPhone;
	}

	public String getCarControlmanName() {
		return this.carControlmanName;
	}

	public void setCarControlmanName(String carControlmanName) {
		this.carControlmanName = carControlmanName;
	}

	public String getCarControlmanAddr() {
		return this.carControlmanAddr;
	}

	public void setCarControlmanAddr(String carControlmanAddr) {
		this.carControlmanAddr = carControlmanAddr;
	}

	public Double getDrivingDistance() {
		return this.drivingDistance;
	}

	public void setDrivingDistance(Double drivingDistance) {
		this.drivingDistance = drivingDistance;
	}

	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

}