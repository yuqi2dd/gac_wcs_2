package com.worldline.wcs.web.casemanager.straw.dto;

/**
 * 代购信息保存请求。
 */
public class StrawRequest {

    private String hasStrawbuyer;
    private String strawbuyerName;
    private String strawbuyerIdNumber;
    private String strawbuyerContactPhone;
    private String strawbuyerResidentialAddress;
    private String strawbuyerWorkAddress;
    private String strawbuyerUnitAddress;

    public String getHasStrawbuyer() {
        return hasStrawbuyer;
    }

    public void setHasStrawbuyer(String hasStrawbuyer) {
        this.hasStrawbuyer = hasStrawbuyer;
    }

    public String getStrawbuyerName() {
        return strawbuyerName;
    }

    public void setStrawbuyerName(String strawbuyerName) {
        this.strawbuyerName = strawbuyerName;
    }

    public String getStrawbuyerIdNumber() {
        return strawbuyerIdNumber;
    }

    public void setStrawbuyerIdNumber(String strawbuyerIdNumber) {
        this.strawbuyerIdNumber = strawbuyerIdNumber;
    }

    public String getStrawbuyerContactPhone() {
        return strawbuyerContactPhone;
    }

    public void setStrawbuyerContactPhone(String strawbuyerContactPhone) {
        this.strawbuyerContactPhone = strawbuyerContactPhone;
    }

    public String getStrawbuyerResidentialAddress() {
        return strawbuyerResidentialAddress;
    }

    public void setStrawbuyerResidentialAddress(String strawbuyerResidentialAddress) {
        this.strawbuyerResidentialAddress = strawbuyerResidentialAddress;
    }

    public String getStrawbuyerWorkAddress() {
        return strawbuyerWorkAddress;
    }

    public void setStrawbuyerWorkAddress(String strawbuyerWorkAddress) {
        this.strawbuyerWorkAddress = strawbuyerWorkAddress;
    }

    public String getStrawbuyerUnitAddress() {
        return strawbuyerUnitAddress;
    }

    public void setStrawbuyerUnitAddress(String strawbuyerUnitAddress) {
        this.strawbuyerUnitAddress = strawbuyerUnitAddress;
    }
}
