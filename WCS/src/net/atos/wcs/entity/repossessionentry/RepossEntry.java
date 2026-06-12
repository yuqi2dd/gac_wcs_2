package net.atos.wcs.entity.repossessionentry;

import java.util.Date;


/**
 * RepossEntry entity. @author MyEclipse Persistence Tools
 */

public class RepossEntry  implements java.io.Serializable {


    // Fields    
	 private String id;
     private String caseId;
     private String contractNo; // 合同号
     private String vehicleRegNbr;
     private String collectionPart;
     private String carSource;
     private String parkingLocation;
     private String carBrand;
     private Integer quantityKey;
     private String carStyle;
     private String keyManager;
     private String color;
     private String keyManagerPhone;
     private Long keliometer;
     private String linkMan;
     private String vinNbr;
     private String carSubmitterNme;
     private String carSubmitterPhone;
     private String licenceType;
     private String handoverWish;
     private Double parkingFee;
     private Date repossDate;
     private String memo;
     private String isSeal;
     private String sealMemo;
     private String isBuyback;
     private String operator;
     private Date entryDate;
     private String repossStatus;
     private Date signDate;
     private String repossPerson;
     private Double carPrice;
     private Integer repossDays;
     private String carSituation;
     private String custRemainGoods;
     private String sealPartInfo;
     private Date updateDate;
     private String carEngineNbr;//发动机号
     private String parkingCity;//停放城市
     private String parkingStationPro;//停放地点性质
     private String parkingStationInfo;//停放地点信息


    // Constructors

    /** default constructor */
    public RepossEntry() {
    }

	/** minimal constructor */
    public RepossEntry(String caseId) {
        this.caseId = caseId;
    }
    
    /** full constructor */
    public RepossEntry(String caseId, String vehicleRegNbr, String carSource, String parkingLocation, String carBrand, Integer quantityKey, String carStyle, String keyManager, String color, String keyManagerPhone, Long keliometer, String linkMan, String vinNbr, String carSubmitterNme, String carSubmitterPhone, String licenceType, String handoverWish, Double parkingFee, Date repossDate, String memo, String isSeal, String sealMemo, String operator, Date entryDate, String repossStatus) {
        this.caseId = caseId;
        this.vehicleRegNbr = vehicleRegNbr;
        this.carSource = carSource;
        this.parkingLocation = parkingLocation;
        this.carBrand = carBrand;
        this.quantityKey = quantityKey;
        this.carStyle = carStyle;
        this.keyManager = keyManager;
        this.color = color;
        this.keyManagerPhone = keyManagerPhone;
        this.keliometer = keliometer;
        this.linkMan = linkMan;
        this.vinNbr = vinNbr;
        this.carSubmitterNme = carSubmitterNme;
        this.carSubmitterPhone = carSubmitterPhone;
        this.licenceType = licenceType;
        this.handoverWish = handoverWish;
        this.parkingFee = parkingFee;
        this.repossDate = repossDate;
        this.memo = memo;
        this.isSeal = isSeal;
        this.sealMemo = sealMemo;
        this.operator = operator;
        this.entryDate = entryDate;
        this.repossStatus = repossStatus;
    }

   
    // Property accessors
    public String getId() {
		return id;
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
		return contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}
	
    public String getVehicleRegNbr() {
        return this.vehicleRegNbr;
    }
    
    public void setVehicleRegNbr(String vehicleRegNbr) {
        this.vehicleRegNbr = vehicleRegNbr;
    }

    public String getCarSource() {
        return this.carSource;
    }
    
    public void setCarSource(String carSource) {
        this.carSource = carSource;
    }

    public String getParkingLocation() {
        return this.parkingLocation;
    }
    
    public void setParkingLocation(String parkingLocation) {
        this.parkingLocation = parkingLocation;
    }

    public String getCarBrand() {
        return this.carBrand;
    }
    
    public void setCarBrand(String carBrand) {
        this.carBrand = carBrand;
    }

    public Integer getQuantityKey() {
        return this.quantityKey;
    }
    
    public void setQuantityKey(Integer quantityKey) {
        this.quantityKey = quantityKey;
    }

    public String getCarStyle() {
        return this.carStyle;
    }
    
    public void setCarStyle(String carStyle) {
        this.carStyle = carStyle;
    }

    public String getKeyManager() {
        return this.keyManager;
    }
    
    public void setKeyManager(String keyManager) {
        this.keyManager = keyManager;
    }

    public String getColor() {
        return this.color;
    }
    
    public void setColor(String color) {
        this.color = color;
    }

    public String getKeyManagerPhone() {
        return this.keyManagerPhone;
    }
    
    public void setKeyManagerPhone(String keyManagerPhone) {
        this.keyManagerPhone = keyManagerPhone;
    }

    public Long getKeliometer() {
        return this.keliometer;
    }
    
    public void setKeliometer(Long keliometer) {
        this.keliometer = keliometer;
    }

    public String getLinkMan() {
        return this.linkMan;
    }
    
    public void setLinkMan(String linkMan) {
        this.linkMan = linkMan;
    }

    public String getVinNbr() {
        return this.vinNbr;
    }
    
    public void setVinNbr(String vinNbr) {
        this.vinNbr = vinNbr;
    }

    public String getCarSubmitterNme() {
        return this.carSubmitterNme;
    }
    
    public void setCarSubmitterNme(String carSubmitterNme) {
        this.carSubmitterNme = carSubmitterNme;
    }

    public String getCarSubmitterPhone() {
        return this.carSubmitterPhone;
    }
    
    public void setCarSubmitterPhone(String carSubmitterPhone) {
        this.carSubmitterPhone = carSubmitterPhone;
    }

    public String getLicenceType() {
        return this.licenceType;
    }
    
    public void setLicenceType(String licenceType) {
        this.licenceType = licenceType;
    }

    public String getHandoverWish() {
        return this.handoverWish;
    }
    
    public void setHandoverWish(String handoverWish) {
        this.handoverWish = handoverWish;
    }

    public Double getParkingFee() {
        return this.parkingFee;
    }
    
    public void setParkingFee(Double parkingFee) {
        this.parkingFee = parkingFee;
    }

    public Date getRepossDate() {
        return this.repossDate;
    }
    
    public void setRepossDate(Date repossDate) {
        this.repossDate = repossDate;
    }

    public String getMemo() {
        return this.memo;
    }
    
    public void setMemo(String memo) {
        this.memo = memo;
    }

    public String getIsSeal() {
        return this.isSeal;
    }
    
    public void setIsSeal(String isSeal) {
        this.isSeal = isSeal;
    }

    public String getSealMemo() {
        return this.sealMemo;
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
        return this.operator;
    }
    
    public void setOperator(String operator) {
        this.operator = operator;
    }

    public Date getEntryDate() {
        return this.entryDate;
    }
    
    public void setEntryDate(Date entryDate) {
        this.entryDate = entryDate;
    }

    public String getRepossStatus() {
        return this.repossStatus;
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

	public String getCollectionPart() {
		return collectionPart;
	}

	public void setCollectionPart(String collectionPart) {
		this.collectionPart = collectionPart;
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


}