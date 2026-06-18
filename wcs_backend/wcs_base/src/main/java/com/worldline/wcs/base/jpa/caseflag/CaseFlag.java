package com.worldline.wcs.base.jpa.caseflag;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "BD_CASE_FLAG")
public class CaseFlag {

    @Id
    @Column(name = "SEQ_ID", length = 32)
    private String seqId;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "HOME_ADDR1_FLAG_ON", nullable = false, length = 1)
    private String homeAddr1FlagOn;

    @Column(name = "HOME_ADDR1_FLAG", length = 100)
    private String homeAddr1Flag;

    @Column(name = "HOME_ADDR2_FLAG_ON", nullable = false, length = 1)
    private String homeAddr2FlagOn;

    @Column(name = "HOME_ADDR2_FLAG", length = 100)
    private String homeAddr2Flag;

    @Column(name = "HOME_ADDR3_FLAG_ON", nullable = false, length = 1)
    private String homeAddr3FlagOn;

    @Column(name = "HOME_ADDR3_FLAG", length = 100)
    private String homeAddr3Flag;

    @Column(name = "WORK_ADDR1_FLAG_ON", nullable = false, length = 1)
    private String workAddr1FlagOn;

    @Column(name = "WORK_ADDR1_FLAG", length = 100)
    private String workAddr1Flag;

    @Column(name = "WORK_ADDR2_FLAG_ON", nullable = false, length = 1)
    private String workAddr2FlagOn;

    @Column(name = "WORK_ADDR2_FLAG", length = 100)
    private String workAddr2Flag;

    @Column(name = "WORK_ADDR3_FLAG_ON", nullable = false, length = 1)
    private String workAddr3FlagOn;

    @Column(name = "WORK_ADDR3_FLAG", length = 100)
    private String workAddr3Flag;

    @Column(name = "STRAW_BUYER_ON", nullable = false, length = 1)
    private String strawBuyerOn;

    @Column(name = "STRAW_BUYER", length = 100)
    private String strawBuyer;

    @Column(name = "FIELD_FLAG_ON", nullable = false, length = 1)
    private String fieldFlagOn;

    @Column(name = "FIELD_FLAG", length = 100)
    private String fieldFlag;

    @Column(name = "VEHICLE_FLAG_ON", nullable = false, length = 1)
    private String vehicleFlagOn;

    @Column(name = "VEHICLE_FLAG", length = 100)
    private String vehicleFlag;

    @Column(name = "GPS_FLAG", nullable = false, length = 1)
    private String gpsFlag;

    public String getSeqId() {
        return seqId;
    }

    public void setSeqId(String seqId) {
        this.seqId = seqId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getHomeAddr1FlagOn() {
        return homeAddr1FlagOn;
    }

    public void setHomeAddr1FlagOn(String homeAddr1FlagOn) {
        this.homeAddr1FlagOn = homeAddr1FlagOn;
    }

    public String getHomeAddr1Flag() {
        return homeAddr1Flag;
    }

    public void setHomeAddr1Flag(String homeAddr1Flag) {
        this.homeAddr1Flag = homeAddr1Flag;
    }

    public String getHomeAddr2FlagOn() {
        return homeAddr2FlagOn;
    }

    public void setHomeAddr2FlagOn(String homeAddr2FlagOn) {
        this.homeAddr2FlagOn = homeAddr2FlagOn;
    }

    public String getHomeAddr2Flag() {
        return homeAddr2Flag;
    }

    public void setHomeAddr2Flag(String homeAddr2Flag) {
        this.homeAddr2Flag = homeAddr2Flag;
    }

    public String getHomeAddr3FlagOn() {
        return homeAddr3FlagOn;
    }

    public void setHomeAddr3FlagOn(String homeAddr3FlagOn) {
        this.homeAddr3FlagOn = homeAddr3FlagOn;
    }

    public String getHomeAddr3Flag() {
        return homeAddr3Flag;
    }

    public void setHomeAddr3Flag(String homeAddr3Flag) {
        this.homeAddr3Flag = homeAddr3Flag;
    }

    public String getWorkAddr1FlagOn() {
        return workAddr1FlagOn;
    }

    public void setWorkAddr1FlagOn(String workAddr1FlagOn) {
        this.workAddr1FlagOn = workAddr1FlagOn;
    }

    public String getWorkAddr1Flag() {
        return workAddr1Flag;
    }

    public void setWorkAddr1Flag(String workAddr1Flag) {
        this.workAddr1Flag = workAddr1Flag;
    }

    public String getWorkAddr2FlagOn() {
        return workAddr2FlagOn;
    }

    public void setWorkAddr2FlagOn(String workAddr2FlagOn) {
        this.workAddr2FlagOn = workAddr2FlagOn;
    }

    public String getWorkAddr2Flag() {
        return workAddr2Flag;
    }

    public void setWorkAddr2Flag(String workAddr2Flag) {
        this.workAddr2Flag = workAddr2Flag;
    }

    public String getWorkAddr3FlagOn() {
        return workAddr3FlagOn;
    }

    public void setWorkAddr3FlagOn(String workAddr3FlagOn) {
        this.workAddr3FlagOn = workAddr3FlagOn;
    }

    public String getWorkAddr3Flag() {
        return workAddr3Flag;
    }

    public void setWorkAddr3Flag(String workAddr3Flag) {
        this.workAddr3Flag = workAddr3Flag;
    }

    public String getStrawBuyerOn() {
        return strawBuyerOn;
    }

    public void setStrawBuyerOn(String strawBuyerOn) {
        this.strawBuyerOn = strawBuyerOn;
    }

    public String getStrawBuyer() {
        return strawBuyer;
    }

    public void setStrawBuyer(String strawBuyer) {
        this.strawBuyer = strawBuyer;
    }

    public String getFieldFlagOn() {
        return fieldFlagOn;
    }

    public void setFieldFlagOn(String fieldFlagOn) {
        this.fieldFlagOn = fieldFlagOn;
    }

    public String getFieldFlag() {
        return fieldFlag;
    }

    public void setFieldFlag(String fieldFlag) {
        this.fieldFlag = fieldFlag;
    }

    public String getVehicleFlagOn() {
        return vehicleFlagOn;
    }

    public void setVehicleFlagOn(String vehicleFlagOn) {
        this.vehicleFlagOn = vehicleFlagOn;
    }

    public String getVehicleFlag() {
        return vehicleFlag;
    }

    public void setVehicleFlag(String vehicleFlag) {
        this.vehicleFlag = vehicleFlag;
    }

    public String getGpsFlag() {
        return gpsFlag;
    }

    public void setGpsFlag(String gpsFlag) {
        this.gpsFlag = gpsFlag;
    }
}
