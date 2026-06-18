package com.worldline.wcs.base.jpa.carinfo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_CAR_INFO")
public class CarInfo {

    @Id
    @Column(name = "ID", length = 42)
    private String id;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "CONTRACT_NO", nullable = false, length = 20)
    private String contractNo;

    @Column(name = "VEHICLE_NO", length = 12)
    private String vehicleNo;

    @Column(name = "CAR_COLOR", length = 12)
    private String carColor;

    @Column(name = "IS_STRAWBUYER", length = 1)
    private String isStrawbuyer;

    @Column(name = "IS_GPS", length = 1)
    private String isGps;

    @Column(name = "VIN_NBR", length = 20)
    private String vinNbr;

    @Column(name = "ENGINE_NO", length = 60)
    private String engineNo;

    @Column(name = "ASSET_MODEL_DSC", length = 500)
    private String assetModelDsc;

    @Column(name = "CAR_YEAR", length = 60)
    private String carYear;

    @Column(name = "IS_REPOSS", length = 1)
    private String isReposs;

    @Column(name = "REPOSS_PERSON", length = 60)
    private String repossPerson;

    @Column(name = "IS_SELL", length = 1)
    private String isSell;

    @Column(name = "BEFORE_REPOSS_STATUS", length = 1)
    private String beforeRepossStatus;

    @Column(name = "CAR_LOCATION", length = 180)
    private String carLocation;

    @Column(name = "CAR_APPEARANCE", length = 1)
    private String carAppearance;

    @Column(name = "CAR_STATUS", length = 1)
    private String carStatus;

    @Column(name = "CAR_STATUS_INFO", length = 180)
    private String carStatusInfo;

    @Column(name = "CAR_CONTROLMAN", length = 1)
    private String carControlman;

    @Column(name = "CAR_CONTROLMAN_REL", length = 1)
    private String carControlmanRel;

    @Column(name = "CAR_CONTROLMAN_PHONE", length = 30)
    private String carControlmanPhone;

    @Column(name = "CAR_CONTROLMAN_NAME", length = 60)
    private String carControlmanName;

    @Column(name = "CAR_CONTROLMAN_ADDR", length = 80)
    private String carControlmanAddr;

@Column(name = "DRIVING_DISTANCE")
    private Double drivingDistance;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_TIME")
    private Date createTime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getVehicleNo() {
        return vehicleNo;
    }

    public void setVehicleNo(String vehicleNo) {
        this.vehicleNo = vehicleNo;
    }

    public String getCarColor() {
        return carColor;
    }

    public void setCarColor(String carColor) {
        this.carColor = carColor;
    }

    public String getIsStrawbuyer() {
        return isStrawbuyer;
    }

    public void setIsStrawbuyer(String isStrawbuyer) {
        this.isStrawbuyer = isStrawbuyer;
    }

    public String getIsGps() {
        return isGps;
    }

    public void setIsGps(String isGps) {
        this.isGps = isGps;
    }

    public String getVinNbr() {
        return vinNbr;
    }

    public void setVinNbr(String vinNbr) {
        this.vinNbr = vinNbr;
    }

    public String getEngineNo() {
        return engineNo;
    }

    public void setEngineNo(String engineNo) {
        this.engineNo = engineNo;
    }

    public String getAssetModelDsc() {
        return assetModelDsc;
    }

    public void setAssetModelDsc(String assetModelDsc) {
        this.assetModelDsc = assetModelDsc;
    }

    public String getCarYear() {
        return carYear;
    }

    public void setCarYear(String carYear) {
        this.carYear = carYear;
    }

    public String getIsReposs() {
        return isReposs;
    }

    public void setIsReposs(String isReposs) {
        this.isReposs = isReposs;
    }

    public String getRepossPerson() {
        return repossPerson;
    }

    public void setRepossPerson(String repossPerson) {
        this.repossPerson = repossPerson;
    }

    public String getIsSell() {
        return isSell;
    }

    public void setIsSell(String isSell) {
        this.isSell = isSell;
    }

    public String getBeforeRepossStatus() {
        return beforeRepossStatus;
    }

    public void setBeforeRepossStatus(String beforeRepossStatus) {
        this.beforeRepossStatus = beforeRepossStatus;
    }

    public String getCarLocation() {
        return carLocation;
    }

    public void setCarLocation(String carLocation) {
        this.carLocation = carLocation;
    }

    public String getCarAppearance() {
        return carAppearance;
    }

    public void setCarAppearance(String carAppearance) {
        this.carAppearance = carAppearance;
    }

    public String getCarStatus() {
        return carStatus;
    }

    public void setCarStatus(String carStatus) {
        this.carStatus = carStatus;
    }

    public String getCarStatusInfo() {
        return carStatusInfo;
    }

    public void setCarStatusInfo(String carStatusInfo) {
        this.carStatusInfo = carStatusInfo;
    }

    public String getCarControlman() {
        return carControlman;
    }

    public void setCarControlman(String carControlman) {
        this.carControlman = carControlman;
    }

    public String getCarControlmanRel() {
        return carControlmanRel;
    }

    public void setCarControlmanRel(String carControlmanRel) {
        this.carControlmanRel = carControlmanRel;
    }

    public String getCarControlmanPhone() {
        return carControlmanPhone;
    }

    public void setCarControlmanPhone(String carControlmanPhone) {
        this.carControlmanPhone = carControlmanPhone;
    }

    public String getCarControlmanName() {
        return carControlmanName;
    }

    public void setCarControlmanName(String carControlmanName) {
        this.carControlmanName = carControlmanName;
    }

    public String getCarControlmanAddr() {
        return carControlmanAddr;
    }

    public void setCarControlmanAddr(String carControlmanAddr) {
        this.carControlmanAddr = carControlmanAddr;
    }

    public Double getDrivingDistance() {
        return drivingDistance;
    }

    public void setDrivingDistance(Double drivingDistance) {
        this.drivingDistance = drivingDistance;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
