package com.worldline.wcs.base.jpa.repossessionput;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_VEHICLE_PUT")
public class RepossPut {

    @Id
    @Column(name = "id", length = 32)
    private String id;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "CONTRACT_NO")
    private String contractNo;

    @Column(name = "TAKER_NAME", length = 50)
    private String takerName;

    @Column(name = "TAKER_ID", length = 20)
    private String takerId;

    @Column(name = "TAKER_PHONE", length = 20)
    private String takerPhone;

    @Column(name = "APPROVER", length = 20)
    private String approver;

    @Column(name = "STOP_STATION", length = 100)
    private String stopStation;

    @Column(name = "VEHICLE_KEY_QUANTITY")
    private Integer vehicleKeyQuantity;

    @Column(name = "KEY_STATION", length = 100)
    private String keyStation;

    @Column(name = "VEHICLE_COLOR", length = 20)
    private String vehicleColor;

    @Column(name = "KILOMETER")
    private Long kilometer;

    @Column(name = "VEHICLE_SITUATION")
    private String vehicleSituation;

    @Column(name = "put_Name")
    private String putName;

    @Temporal(TemporalType.DATE)
    @Column(name = "put_Date")
    private Date putDate;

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

    public String getTakerName() {
        return takerName;
    }

    public void setTakerName(String takerName) {
        this.takerName = takerName;
    }

    public String getTakerId() {
        return takerId;
    }

    public void setTakerId(String takerId) {
        this.takerId = takerId;
    }

    public String getTakerPhone() {
        return takerPhone;
    }

    public void setTakerPhone(String takerPhone) {
        this.takerPhone = takerPhone;
    }

    public String getApprover() {
        return approver;
    }

    public void setApprover(String approver) {
        this.approver = approver;
    }

    public String getStopStation() {
        return stopStation;
    }

    public void setStopStation(String stopStation) {
        this.stopStation = stopStation;
    }

    public Integer getVehicleKeyQuantity() {
        return vehicleKeyQuantity;
    }

    public void setVehicleKeyQuantity(Integer vehicleKeyQuantity) {
        this.vehicleKeyQuantity = vehicleKeyQuantity;
    }

    public String getKeyStation() {
        return keyStation;
    }

    public void setKeyStation(String keyStation) {
        this.keyStation = keyStation;
    }

    public String getVehicleColor() {
        return vehicleColor;
    }

    public void setVehicleColor(String vehicleColor) {
        this.vehicleColor = vehicleColor;
    }

    public Long getKilometer() {
        return kilometer;
    }

    public void setKilometer(Long kilometer) {
        this.kilometer = kilometer;
    }

    public String getVehicleSituation() {
        return vehicleSituation;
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
}
