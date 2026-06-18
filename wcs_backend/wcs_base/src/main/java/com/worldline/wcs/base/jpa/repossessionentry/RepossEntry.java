package com.worldline.wcs.base.jpa.repossessionentry;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_REPOSS_ENTRY")
public class RepossEntry {

    @Id
    @Column(name = "id")
    private String id;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "CONTRACT_NO")
    private String contractNo;

    @Column(name = "VEHICLE_REG_NBR", length = 50)
    private String vehicleRegNbr;

    @Column(name = "COLLECTION_PART", length = 50)
    private String collectionPart;

    @Column(name = "CAR_SOURCE", length = 20)
    private String carSource;

    @Column(name = "PARKING_LOCATION", length = 100)
    private String parkingLocation;

    @Column(name = "CAR_BRAND", length = 50)
    private String carBrand;

    @Column(name = "QUANTITY_KEY")
    private Integer quantityKey;

    @Column(name = "CAR_STYLE", length = 50)
    private String carStyle;

    @Column(name = "KEY_MANAGER", length = 50)
    private String keyManager;

    @Column(name = "COLOR", length = 50)
    private String color;

    @Column(name = "KEY_MANAGER_PHONE", length = 20)
    private String keyManagerPhone;

    @Column(name = "KELIOMETER")
    private Long keliometer;

    @Column(name = "LINK_MAN", length = 20)
    private String linkMan;

    @Column(name = "VIN_NBR", length = 20)
    private String vinNbr;

    @Column(name = "CAR_SUBMITTER_NME", length = 20)
    private String carSubmitterNme;

    @Column(name = "CAR_SUBMITTER_PHONE", length = 20)
    private String carSubmitterPhone;

    @Column(name = "LICENCE_TYPE", length = 20)
    private String licenceType;

    @Column(name = "HANDOVER_WISH", length = 1)
    private String handoverWish;

@Column(name = "PARKING_FEE")
    private Double parkingFee;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REPOSS_DATE")
    private Date repossDate;

    @Column(name = "MEMO")
    private String memo;

    @Column(name = "IS_SEAL", length = 1)
    private String isSeal;

    @Column(name = "SEAL_MEMO")
    private String sealMemo;

    @Column(name = "IS_BUYBACK", length = 1)
    private String isBuyback;

    @Column(name = "OPERATOR", length = 20)
    private String operator;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ENTRY_DATE")
    private Date entryDate;

    @Column(name = "REPOSS_STATUS", length = 20)
    private String repossStatus;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "SIGN_DATE")
    private Date signDate;

    @Column(name = "REPOSS_PERSON", length = 100)
    private String repossPerson;

@Column(name = "CAR_PRICE")
    private Double carPrice;

    @Column(name = "REPOSS_DAYS")
    private Integer repossDays;

    @Column(name = "CAR_SITUATION", length = 2000)
    private String carSituation;

    @Column(name = "CUST_REMAIN_GOODS", length = 2000)
    private String custRemainGoods;

    @Column(name = "SEAL_PART_INFO", length = 2000)
    private String sealPartInfo;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_DATE")
    private Date updateDate;

    @Column(name = "CAR_ENGINE_NBR", length = 255)
    private String carEngineNbr;

    @Column(name = "PARKING_CITY", length = 255)
    private String parkingCity;

    @Column(name = "PARKING_STATION_PRO", length = 255)
    private String parkingStationPro;

    @Column(name = "parking_Station_Info", length = 1000)
    private String parkingStationInfo;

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

    public String getVehicleRegNbr() {
        return vehicleRegNbr;
    }

    public void setVehicleRegNbr(String vehicleRegNbr) {
        this.vehicleRegNbr = vehicleRegNbr;
    }

    public String getCollectionPart() {
        return collectionPart;
    }

    public void setCollectionPart(String collectionPart) {
        this.collectionPart = collectionPart;
    }

    public String getCarSource() {
        return carSource;
    }

    public void setCarSource(String carSource) {
        this.carSource = carSource;
    }

    public String getParkingLocation() {
        return parkingLocation;
    }

    public void setParkingLocation(String parkingLocation) {
        this.parkingLocation = parkingLocation;
    }

    public String getCarBrand() {
        return carBrand;
    }

    public void setCarBrand(String carBrand) {
        this.carBrand = carBrand;
    }

    public Integer getQuantityKey() {
        return quantityKey;
    }

    public void setQuantityKey(Integer quantityKey) {
        this.quantityKey = quantityKey;
    }

    public String getCarStyle() {
        return carStyle;
    }

    public void setCarStyle(String carStyle) {
        this.carStyle = carStyle;
    }

    public String getKeyManager() {
        return keyManager;
    }

    public void setKeyManager(String keyManager) {
        this.keyManager = keyManager;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getKeyManagerPhone() {
        return keyManagerPhone;
    }

    public void setKeyManagerPhone(String keyManagerPhone) {
        this.keyManagerPhone = keyManagerPhone;
    }

    public Long getKeliometer() {
        return keliometer;
    }

    public void setKeliometer(Long keliometer) {
        this.keliometer = keliometer;
    }

    public String getLinkMan() {
        return linkMan;
    }

    public void setLinkMan(String linkMan) {
        this.linkMan = linkMan;
    }

    public String getVinNbr() {
        return vinNbr;
    }

    public void setVinNbr(String vinNbr) {
        this.vinNbr = vinNbr;
    }

    public String getCarSubmitterNme() {
        return carSubmitterNme;
    }

    public void setCarSubmitterNme(String carSubmitterNme) {
        this.carSubmitterNme = carSubmitterNme;
    }

    public String getCarSubmitterPhone() {
        return carSubmitterPhone;
    }

    public void setCarSubmitterPhone(String carSubmitterPhone) {
        this.carSubmitterPhone = carSubmitterPhone;
    }

    public String getLicenceType() {
        return licenceType;
    }

    public void setLicenceType(String licenceType) {
        this.licenceType = licenceType;
    }

    public String getHandoverWish() {
        return handoverWish;
    }

    public void setHandoverWish(String handoverWish) {
        this.handoverWish = handoverWish;
    }

    public Double getParkingFee() {
        return parkingFee;
    }

    public void setParkingFee(Double parkingFee) {
        this.parkingFee = parkingFee;
    }

    public Date getRepossDate() {
        return repossDate;
    }

    public void setRepossDate(Date repossDate) {
        this.repossDate = repossDate;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public String getIsSeal() {
        return isSeal;
    }

    public void setIsSeal(String isSeal) {
        this.isSeal = isSeal;
    }

    public String getSealMemo() {
        return sealMemo;
    }

    public void setSealMemo(String sealMemo) {
        this.sealMemo = sealMemo;
    }

    public String getIsBuyback() {
        return isBuyback;
    }

    public void setIsBuyback(String isBuyback) {
        this.isBuyback = isBuyback;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public Date getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(Date entryDate) {
        this.entryDate = entryDate;
    }

    public String getRepossStatus() {
        return repossStatus;
    }

    public void setRepossStatus(String repossStatus) {
        this.repossStatus = repossStatus;
    }

    public Date getSignDate() {
        return signDate;
    }

    public void setSignDate(Date signDate) {
        this.signDate = signDate;
    }

    public String getRepossPerson() {
        return repossPerson;
    }

    public void setRepossPerson(String repossPerson) {
        this.repossPerson = repossPerson;
    }

    public Double getCarPrice() {
        return carPrice;
    }

    public void setCarPrice(Double carPrice) {
        this.carPrice = carPrice;
    }

    public Integer getRepossDays() {
        return repossDays;
    }

    public void setRepossDays(Integer repossDays) {
        this.repossDays = repossDays;
    }

    public String getCarSituation() {
        return carSituation;
    }

    public void setCarSituation(String carSituation) {
        this.carSituation = carSituation;
    }

    public String getCustRemainGoods() {
        return custRemainGoods;
    }

    public void setCustRemainGoods(String custRemainGoods) {
        this.custRemainGoods = custRemainGoods;
    }

    public String getSealPartInfo() {
        return sealPartInfo;
    }

    public void setSealPartInfo(String sealPartInfo) {
        this.sealPartInfo = sealPartInfo;
    }

    public Date getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(Date updateDate) {
        this.updateDate = updateDate;
    }

    public String getCarEngineNbr() {
        return carEngineNbr;
    }

    public void setCarEngineNbr(String carEngineNbr) {
        this.carEngineNbr = carEngineNbr;
    }

    public String getParkingCity() {
        return parkingCity;
    }

    public void setParkingCity(String parkingCity) {
        this.parkingCity = parkingCity;
    }

    public String getParkingStationPro() {
        return parkingStationPro;
    }

    public void setParkingStationPro(String parkingStationPro) {
        this.parkingStationPro = parkingStationPro;
    }

    public String getParkingStationInfo() {
        return parkingStationInfo;
    }

    public void setParkingStationInfo(String parkingStationInfo) {
        this.parkingStationInfo = parkingStationInfo;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

}
