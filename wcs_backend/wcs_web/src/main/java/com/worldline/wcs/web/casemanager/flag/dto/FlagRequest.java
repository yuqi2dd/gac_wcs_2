package com.worldline.wcs.web.casemanager.flag.dto;

import java.util.List;

/**
 * 任务详情「标识维护」提交请求。
 * 字段按旧 flagmaintain.jsp 与 SetFlag 一一映射，布尔量由前端复选框传入。
 */
public class FlagRequest {

    private Boolean homeAddr1Enabled;
    private String homeAddr1Flag;
    private Boolean homeAddr2Enabled;
    private String homeAddr2Flag;
    private Boolean homeAddr3Enabled;
    private String homeAddr3Flag;

    private Boolean workAddr1Enabled;
    private String workAddr1Flag;
    private Boolean workAddr2Enabled;
    private String workAddr2Flag;
    private Boolean workAddr3Enabled;
    private String workAddr3Flag;

    private Boolean strawBuyerEnabled;
    private String strawBuyerFlag;
    private Boolean fieldEnabled;
    private String fieldFlag;
    private Boolean vehicleEnabled;
    private String vehicleFlag;
    private Boolean gpsFlag;

    private Boolean fraudEnabled;
    private List<String> fraudCodes;
    private Boolean sensitiveEnabled;
    private String clientGroupCode;

    private Boolean collectionPauseFlag;
    private Boolean ncaWriteoffFlag;
    private Boolean manualRiskFlag;
    private Boolean signJurisdictionFlag;
    private Boolean lostContactFlag;
    private Boolean odLBFlag;
    private Boolean outsourceLitigaFlag;
    private Boolean deathFlag;

    public Boolean getHomeAddr1Enabled() {
        return homeAddr1Enabled;
    }

    public void setHomeAddr1Enabled(Boolean homeAddr1Enabled) {
        this.homeAddr1Enabled = homeAddr1Enabled;
    }

    public String getHomeAddr1Flag() {
        return homeAddr1Flag;
    }

    public void setHomeAddr1Flag(String homeAddr1Flag) {
        this.homeAddr1Flag = homeAddr1Flag;
    }

    public Boolean getHomeAddr2Enabled() {
        return homeAddr2Enabled;
    }

    public void setHomeAddr2Enabled(Boolean homeAddr2Enabled) {
        this.homeAddr2Enabled = homeAddr2Enabled;
    }

    public String getHomeAddr2Flag() {
        return homeAddr2Flag;
    }

    public void setHomeAddr2Flag(String homeAddr2Flag) {
        this.homeAddr2Flag = homeAddr2Flag;
    }

    public Boolean getHomeAddr3Enabled() {
        return homeAddr3Enabled;
    }

    public void setHomeAddr3Enabled(Boolean homeAddr3Enabled) {
        this.homeAddr3Enabled = homeAddr3Enabled;
    }

    public String getHomeAddr3Flag() {
        return homeAddr3Flag;
    }

    public void setHomeAddr3Flag(String homeAddr3Flag) {
        this.homeAddr3Flag = homeAddr3Flag;
    }

    public Boolean getWorkAddr1Enabled() {
        return workAddr1Enabled;
    }

    public void setWorkAddr1Enabled(Boolean workAddr1Enabled) {
        this.workAddr1Enabled = workAddr1Enabled;
    }

    public String getWorkAddr1Flag() {
        return workAddr1Flag;
    }

    public void setWorkAddr1Flag(String workAddr1Flag) {
        this.workAddr1Flag = workAddr1Flag;
    }

    public Boolean getWorkAddr2Enabled() {
        return workAddr2Enabled;
    }

    public void setWorkAddr2Enabled(Boolean workAddr2Enabled) {
        this.workAddr2Enabled = workAddr2Enabled;
    }

    public String getWorkAddr2Flag() {
        return workAddr2Flag;
    }

    public void setWorkAddr2Flag(String workAddr2Flag) {
        this.workAddr2Flag = workAddr2Flag;
    }

    public Boolean getWorkAddr3Enabled() {
        return workAddr3Enabled;
    }

    public void setWorkAddr3Enabled(Boolean workAddr3Enabled) {
        this.workAddr3Enabled = workAddr3Enabled;
    }

    public String getWorkAddr3Flag() {
        return workAddr3Flag;
    }

    public void setWorkAddr3Flag(String workAddr3Flag) {
        this.workAddr3Flag = workAddr3Flag;
    }

    public Boolean getStrawBuyerEnabled() {
        return strawBuyerEnabled;
    }

    public void setStrawBuyerEnabled(Boolean strawBuyerEnabled) {
        this.strawBuyerEnabled = strawBuyerEnabled;
    }

    public String getStrawBuyerFlag() {
        return strawBuyerFlag;
    }

    public void setStrawBuyerFlag(String strawBuyerFlag) {
        this.strawBuyerFlag = strawBuyerFlag;
    }

    public Boolean getFieldEnabled() {
        return fieldEnabled;
    }

    public void setFieldEnabled(Boolean fieldEnabled) {
        this.fieldEnabled = fieldEnabled;
    }

    public String getFieldFlag() {
        return fieldFlag;
    }

    public void setFieldFlag(String fieldFlag) {
        this.fieldFlag = fieldFlag;
    }

    public Boolean getVehicleEnabled() {
        return vehicleEnabled;
    }

    public void setVehicleEnabled(Boolean vehicleEnabled) {
        this.vehicleEnabled = vehicleEnabled;
    }

    public String getVehicleFlag() {
        return vehicleFlag;
    }

    public void setVehicleFlag(String vehicleFlag) {
        this.vehicleFlag = vehicleFlag;
    }

    public Boolean getGpsFlag() {
        return gpsFlag;
    }

    public void setGpsFlag(Boolean gpsFlag) {
        this.gpsFlag = gpsFlag;
    }

    public Boolean getFraudEnabled() {
        return fraudEnabled;
    }

    public void setFraudEnabled(Boolean fraudEnabled) {
        this.fraudEnabled = fraudEnabled;
    }

    public List<String> getFraudCodes() {
        return fraudCodes;
    }

    public void setFraudCodes(List<String> fraudCodes) {
        this.fraudCodes = fraudCodes;
    }

    public Boolean getSensitiveEnabled() {
        return sensitiveEnabled;
    }

    public void setSensitiveEnabled(Boolean sensitiveEnabled) {
        this.sensitiveEnabled = sensitiveEnabled;
    }

    public String getClientGroupCode() {
        return clientGroupCode;
    }

    public void setClientGroupCode(String clientGroupCode) {
        this.clientGroupCode = clientGroupCode;
    }

    public Boolean getCollectionPauseFlag() {
        return collectionPauseFlag;
    }

    public void setCollectionPauseFlag(Boolean collectionPauseFlag) {
        this.collectionPauseFlag = collectionPauseFlag;
    }

    public Boolean getNcaWriteoffFlag() {
        return ncaWriteoffFlag;
    }

    public void setNcaWriteoffFlag(Boolean ncaWriteoffFlag) {
        this.ncaWriteoffFlag = ncaWriteoffFlag;
    }

    public Boolean getManualRiskFlag() {
        return manualRiskFlag;
    }

    public void setManualRiskFlag(Boolean manualRiskFlag) {
        this.manualRiskFlag = manualRiskFlag;
    }

    public Boolean getSignJurisdictionFlag() {
        return signJurisdictionFlag;
    }

    public void setSignJurisdictionFlag(Boolean signJurisdictionFlag) {
        this.signJurisdictionFlag = signJurisdictionFlag;
    }

    public Boolean getLostContactFlag() {
        return lostContactFlag;
    }

    public void setLostContactFlag(Boolean lostContactFlag) {
        this.lostContactFlag = lostContactFlag;
    }

    public Boolean getOdLBFlag() {
        return odLBFlag;
    }

    public void setOdLBFlag(Boolean odLBFlag) {
        this.odLBFlag = odLBFlag;
    }

    public Boolean getOutsourceLitigaFlag() {
        return outsourceLitigaFlag;
    }

    public void setOutsourceLitigaFlag(Boolean outsourceLitigaFlag) {
        this.outsourceLitigaFlag = outsourceLitigaFlag;
    }

    public Boolean getDeathFlag() {
        return deathFlag;
    }

    public void setDeathFlag(Boolean deathFlag) {
        this.deathFlag = deathFlag;
    }
}
