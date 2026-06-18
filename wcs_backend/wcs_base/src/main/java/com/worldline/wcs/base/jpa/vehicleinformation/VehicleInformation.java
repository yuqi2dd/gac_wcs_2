package com.worldline.wcs.base.jpa.vehicleinformation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "VEHICLE_INFORMATION")
public class VehicleInformation {

    @Id
    @Column(name = "ASSET_ID", precision = 22, scale = 0)
    private BigDecimal assetId;

    @Column(name = "ASSET_MAKE_CDE", length = 5)
    private String assetMakeCde;

    @Column(name = "ASSET_MODEL_CDE", length = 5)
    private String assetModelCde;

    @Column(name = "VEHICLE_TYPE_CDE", length = 5)
    private String vehicleTypeCde;

    @Column(name = "PLATE_TYPE_CDE", length = 5)
    private String plateTypeCde;

    @Column(name = "VEHICLE_BODY_DSC", length = 50)
    private String vehicleBodyDsc;

    @Column(name = "TRANSMISSION_TYPE_CDE", length = 5)
    private String transmissionTypeCde;

    @Column(name = "CHASSIS_NBR", length = 100)
    private String chassisNbr;

    @Column(name = "ASSET_CONDITION_CDE", length = 5)
    private String assetConditionCde;

    @Column(name = "COLOR_CDE", length = 5)
    private String colorCde;

    @Column(name = "ASSET_STATUS_CDE", length = 5)
    private String assetStatusCde;

    @Column(name = "SAP_ASSET_CDE", length = 10)
    private String sapAssetCde;

    @Column(name = "TOTAL_CYLINDER_MSR", length = 10)
    private String totalCylinderMsr;

    @Column(name = "COFC_ASSET_CDE", length = 10)
    private String cofcAssetCde;

    @Column(name = "VIN_NBR", length = 50)
    private String vinNbr;

    @Column(name = "ENGINE_DSC", length = 50)
    private String engineDsc;

    @Column(name = "ENGINE_NBR", length = 50)
    private String engineNbr;

    @Column(name = "TR_CHASSIS_NBR", length = 20)
    private String trChassisNbr;

    @Column(name = "VEHICLE_FAMILY_TYP", length = 50)
    private String vehicleFamilyTyp;

    @Column(name = "VEHICLE_INTERIOR_DSC", length = 50)
    private String vehicleInteriorDsc;

    @Column(name = "UNLAIDEN_WEIGHT_MSR", length = 20)
    private String unlaidenWeightMsr;

    @Column(name = "UNLAIDEN_MAXWEIGHT_MSR", length = 20)
    private String unlaidenMaxweightMsr;

    @Column(name = "MANUFACTURE_YY", length = 4)
    private String manufactureYy;

    @Column(name = "MODEL_VARIANT_TYP", length = 50)
    private String modelVariantTyp;

    @Column(name = "NVIC_CDE", length = 20)
    private String nvicCde;

    @Column(name = "ENGINE_CAPACITY_MSR", length = 20)
    private String engineCapacityMsr;

    @Column(name = "PASSENGER_CAPACITY_MSR", length = 10)
    private String passengerCapacityMsr;

    @Column(name = "PROPELLANT_TYP", length = 20)
    private String propellantTyp;

    @Column(name = "VEHICLE_ORIGIN_NME", length = 50)
    private String vehicleOriginNme;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "COMPLIANCE_DTE")
    private Date complianceDte;

    @Column(name = "RELEASE_MM", length = 4)
    private String releaseMm;

    @Column(name = "RELEASE_YY", length = 4)
    private String releaseYy;

    @Column(name = "SERIAL_NBR", length = 50)
    private String serialNbr;

    @Column(name = "VEHICLE_SERIES_DSC", length = 50)
    private String vehicleSeriesDsc;

    @Column(name = "ENGINE_SIZE_MSR", length = 50)
    private String engineSizeMsr;

    @Column(name = "VEHICLE_STYLE_TYP", length = 50)
    private String vehicleStyleTyp;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REGISTRATION_DTE")
    private Date registrationDte;

    @Column(name = "WHEEL_WIDTH_MSR", length = 20)
    private String wheelWidthMsr;

    @Column(name = "VEHICLE_REGISTRATION_NBR", length = 50)
    private String vehicleRegistrationNbr;

    @Column(name = "FINANCED_COMPANYOWNED_IND", length = 1)
    private String financedCompanyownedInd;

    @Column(name = "OMV_AMT", precision = 22, scale = 0)
    private BigDecimal omvAmt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "BUILT_DTE")
    private Date builtDte;

    @Column(name = "ODOMETER_READING_NBR", precision = 22, scale = 0)
    private BigDecimal odometerReadingNbr;

    @Column(name = "RETAIL_PRICE_AMT", precision = 22, scale = 0)
    private BigDecimal retailPriceAmt;

    @Column(name = "WHOLESALE_PRICE_AMT", precision = 22, scale = 0)
    private BigDecimal wholesalePriceAmt;

    @Column(name = "TRADELOW_PRICE_AMT", precision = 22, scale = 0)
    private BigDecimal tradelowPriceAmt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "EXECUTION_DTE")
    private Date executionDte;

    @Column(name = "INSERTED_BY", length = 20)
    private String insertedBy;

    @Column(name = "AGE_IN_MM", precision = 22, scale = 0)
    private BigDecimal ageInMm;

    @Column(name = "UPLIFT_AMT", precision = 22, scale = 0)
    private BigDecimal upliftAmt;

    @Column(name = "DEDUCTIBLE_MM", precision = 22, scale = 0)
    private BigDecimal deductibleMm;

    @Column(name = "MINIMUM_LIFE_MM", precision = 22, scale = 0)
    private BigDecimal minimumLifeMm;

    @Column(name = "HPA_NBR", length = 20)
    private String hpaNbr;

    @Column(name = "LSR_PCT", precision = 22, scale = 0)
    private BigDecimal lsrPct;

    @Column(name = "DEMO_IND", length = 1)
    private String demoInd;

    @Column(name = "KM_ALLOWED_MSR", precision = 22, scale = 0)
    private BigDecimal kmAllowedMsr;

    @Column(name = "KM_CHARGE_AMT", precision = 22, scale = 0)
    private BigDecimal kmChargeAmt;

    @Column(name = "LUXURY_CAR_IND", length = 1)
    private String luxuryCarInd;

    @Column(name = "GUARANTEE_BUYBACK_IND", length = 1)
    private String guaranteeBuybackInd;

    @Column(name = "GG_REFERENCE_NBR", length = 20)
    private String ggReferenceNbr;

    @Column(name = "VEHICLE_TYPE", length = 1)
    private String vehicleType;

    @Column(name = "SOLD_IND", length = 1)
    private String soldInd;

    @Column(name = "VEHICLE_BACKUP_IND", length = 1)
    private String vehicleBackupInd;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REVS_INTEREST_EXPIRY_DTE")
    private Date revsInterestExpiryDte;

    @Column(name = "REVS_STATUS", length = 1)
    private String revsStatus;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REVS_STATUS_DTE")
    private Date revsStatusDte;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REVS_REGISTRATION_DTE")
    private Date revsRegistrationDte;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REVS_CANCELLATION_DTE")
    private Date revsCancellationDte;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REVS_VARIATION_DTE")
    private Date revsVariationDte;

    @Column(name = "NOTIONAL_RV_AMT", precision = 22, scale = 0)
    private BigDecimal notionalRvAmt;

    @Column(name = "INTERNALACCT_PROFTLOSS_AMT", precision = 22, scale = 0)
    private BigDecimal internalacctProftlossAmt;

    @Column(name = "TAXAUTHORITY_PROFTLOSS_AMT", precision = 22, scale = 0)
    private BigDecimal taxauthorityProftlossAmt;

    @Column(name = "SALE_STS", length = 1)
    private String saleSts;

    @Column(name = "EXTENSION_STS", length = 1)
    private String extensionSts;

    @Column(name = "REMARKETING_STS", length = 1)
    private String remarketingSts;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ODOMETER_READING_DTE")
    private Date odometerReadingDte;

    @Column(name = "TANK_CAPACITY_MSR", length = 20)
    private String tankCapacityMsr;

    @Column(name = "ADDITIONAL_TANK_IND", length = 1)
    private String additionalTankInd;

    @Column(name = "ADDITIONAL_TANKCAPACITY_MSR", length = 20)
    private String additionalTankcapacityMsr;

    @Column(name = "ADDITIONAL_TANK_TYP", length = 20)
    private String additionalTankTyp;

    @Column(name = "ODOMETER_ENDREADING_NBR", precision = 22, scale = 0)
    private BigDecimal odometerEndreadingNbr;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ODOMETER_ENDREADING_DTE")
    private Date odometerEndreadingDte;

    @Column(name = "VEHICLE_SUBTYP_CDE", length = 5)
    private String vehicleSubtypCde;

    @Column(name = "REVS_BODY_CDE", length = 5)
    private String revsBodyCde;

    @Column(name = "STATE_CDE", length = 5)
    private String stateCde;

    @Column(name = "BUYBACK_BP_ID", precision = 22, scale = 0)
    private BigDecimal buybackBpId;

    @Column(name = "BUYBACK_ROLE_CDE", length = 5)
    private String buybackRoleCde;

    @Column(name = "BUYBACK_AMT", precision = 22, scale = 0)
    private BigDecimal buybackAmt;

    @Column(name = "MINIMUM_BUYBACK_MM", precision = 22, scale = 0)
    private BigDecimal minimumBuybackMm;

    @Column(name = "ASSET_RECEIVED_IND", length = 1)
    private String assetReceivedInd;

    @Column(name = "MAI_COMMENTS")
    private String maiComments;

    @Column(name = "RECEIPT_ID", precision = 22, scale = 0)
    private BigDecimal receiptId;

    @Column(name = "VEHICLE_SALE_AMT", precision = 22, scale = 0)
    private BigDecimal vehicleSaleAmt;

    @Column(name = "ASSET_STOCKREGISTER_AMT", precision = 22, scale = 0)
    private BigDecimal assetStockregisterAmt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ASSET_RETURN_DTE")
    private Date assetReturnDte;

    @Column(name = "REGISTRATION_CATEGORY_TYP", length = 1)
    private String registrationCategoryTyp;

    @Column(name = "LIST_PRICE_AMT", precision = 22, scale = 0)
    private BigDecimal listPriceAmt;

    @Column(name = "LADEN_MAXWEIGHT_MSR", length = 20)
    private String ladenMaxweightMsr;

    @Column(name = "REGISTRATION_USAGE_CDE", length = 5)
    private String registrationUsageCde;

    @Column(name = "INSURANCE_USAGE_CDE", length = 5)
    private String insuranceUsageCde;

    @Column(name = "ASSET_BRAND_CDE", length = 5)
    private String assetBrandCde;

    @Column(name = "SOURCE_CODE", length = 20)
    private String sourceCode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ETL_DATE")
    private Date etlDate;

    public BigDecimal getAssetId() {
        return assetId;
    }

    public void setAssetId(BigDecimal assetId) {
        this.assetId = assetId;
    }

    public String getAssetMakeCde() {
        return assetMakeCde;
    }

    public void setAssetMakeCde(String assetMakeCde) {
        this.assetMakeCde = assetMakeCde;
    }

    public String getAssetModelCde() {
        return assetModelCde;
    }

    public void setAssetModelCde(String assetModelCde) {
        this.assetModelCde = assetModelCde;
    }

    public String getVehicleTypeCde() {
        return vehicleTypeCde;
    }

    public void setVehicleTypeCde(String vehicleTypeCde) {
        this.vehicleTypeCde = vehicleTypeCde;
    }

    public String getPlateTypeCde() {
        return plateTypeCde;
    }

    public void setPlateTypeCde(String plateTypeCde) {
        this.plateTypeCde = plateTypeCde;
    }

    public String getVehicleBodyDsc() {
        return vehicleBodyDsc;
    }

    public void setVehicleBodyDsc(String vehicleBodyDsc) {
        this.vehicleBodyDsc = vehicleBodyDsc;
    }

    public String getTransmissionTypeCde() {
        return transmissionTypeCde;
    }

    public void setTransmissionTypeCde(String transmissionTypeCde) {
        this.transmissionTypeCde = transmissionTypeCde;
    }

    public String getChassisNbr() {
        return chassisNbr;
    }

    public void setChassisNbr(String chassisNbr) {
        this.chassisNbr = chassisNbr;
    }

    public String getAssetConditionCde() {
        return assetConditionCde;
    }

    public void setAssetConditionCde(String assetConditionCde) {
        this.assetConditionCde = assetConditionCde;
    }

    public String getColorCde() {
        return colorCde;
    }

    public void setColorCde(String colorCde) {
        this.colorCde = colorCde;
    }

    public String getAssetStatusCde() {
        return assetStatusCde;
    }

    public void setAssetStatusCde(String assetStatusCde) {
        this.assetStatusCde = assetStatusCde;
    }

    public String getSapAssetCde() {
        return sapAssetCde;
    }

    public void setSapAssetCde(String sapAssetCde) {
        this.sapAssetCde = sapAssetCde;
    }

    public String getTotalCylinderMsr() {
        return totalCylinderMsr;
    }

    public void setTotalCylinderMsr(String totalCylinderMsr) {
        this.totalCylinderMsr = totalCylinderMsr;
    }

    public String getCofcAssetCde() {
        return cofcAssetCde;
    }

    public void setCofcAssetCde(String cofcAssetCde) {
        this.cofcAssetCde = cofcAssetCde;
    }

    public String getVinNbr() {
        return vinNbr;
    }

    public void setVinNbr(String vinNbr) {
        this.vinNbr = vinNbr;
    }

    public String getEngineDsc() {
        return engineDsc;
    }

    public void setEngineDsc(String engineDsc) {
        this.engineDsc = engineDsc;
    }

    public String getEngineNbr() {
        return engineNbr;
    }

    public void setEngineNbr(String engineNbr) {
        this.engineNbr = engineNbr;
    }

    public String getTrChassisNbr() {
        return trChassisNbr;
    }

    public void setTrChassisNbr(String trChassisNbr) {
        this.trChassisNbr = trChassisNbr;
    }

    public String getVehicleFamilyTyp() {
        return vehicleFamilyTyp;
    }

    public void setVehicleFamilyTyp(String vehicleFamilyTyp) {
        this.vehicleFamilyTyp = vehicleFamilyTyp;
    }

    public String getVehicleInteriorDsc() {
        return vehicleInteriorDsc;
    }

    public void setVehicleInteriorDsc(String vehicleInteriorDsc) {
        this.vehicleInteriorDsc = vehicleInteriorDsc;
    }

    public String getUnlaidenWeightMsr() {
        return unlaidenWeightMsr;
    }

    public void setUnlaidenWeightMsr(String unlaidenWeightMsr) {
        this.unlaidenWeightMsr = unlaidenWeightMsr;
    }

    public String getUnlaidenMaxweightMsr() {
        return unlaidenMaxweightMsr;
    }

    public void setUnlaidenMaxweightMsr(String unlaidenMaxweightMsr) {
        this.unlaidenMaxweightMsr = unlaidenMaxweightMsr;
    }

    public String getManufactureYy() {
        return manufactureYy;
    }

    public void setManufactureYy(String manufactureYy) {
        this.manufactureYy = manufactureYy;
    }

    public String getModelVariantTyp() {
        return modelVariantTyp;
    }

    public void setModelVariantTyp(String modelVariantTyp) {
        this.modelVariantTyp = modelVariantTyp;
    }

    public String getNvicCde() {
        return nvicCde;
    }

    public void setNvicCde(String nvicCde) {
        this.nvicCde = nvicCde;
    }

    public String getEngineCapacityMsr() {
        return engineCapacityMsr;
    }

    public void setEngineCapacityMsr(String engineCapacityMsr) {
        this.engineCapacityMsr = engineCapacityMsr;
    }

    public String getPassengerCapacityMsr() {
        return passengerCapacityMsr;
    }

    public void setPassengerCapacityMsr(String passengerCapacityMsr) {
        this.passengerCapacityMsr = passengerCapacityMsr;
    }

    public String getPropellantTyp() {
        return propellantTyp;
    }

    public void setPropellantTyp(String propellantTyp) {
        this.propellantTyp = propellantTyp;
    }

    public String getVehicleOriginNme() {
        return vehicleOriginNme;
    }

    public void setVehicleOriginNme(String vehicleOriginNme) {
        this.vehicleOriginNme = vehicleOriginNme;
    }

    public Date getComplianceDte() {
        return complianceDte;
    }

    public void setComplianceDte(Date complianceDte) {
        this.complianceDte = complianceDte;
    }

    public String getReleaseMm() {
        return releaseMm;
    }

    public void setReleaseMm(String releaseMm) {
        this.releaseMm = releaseMm;
    }

    public String getReleaseYy() {
        return releaseYy;
    }

    public void setReleaseYy(String releaseYy) {
        this.releaseYy = releaseYy;
    }

    public String getSerialNbr() {
        return serialNbr;
    }

    public void setSerialNbr(String serialNbr) {
        this.serialNbr = serialNbr;
    }

    public String getVehicleSeriesDsc() {
        return vehicleSeriesDsc;
    }

    public void setVehicleSeriesDsc(String vehicleSeriesDsc) {
        this.vehicleSeriesDsc = vehicleSeriesDsc;
    }

    public String getEngineSizeMsr() {
        return engineSizeMsr;
    }

    public void setEngineSizeMsr(String engineSizeMsr) {
        this.engineSizeMsr = engineSizeMsr;
    }

    public String getVehicleStyleTyp() {
        return vehicleStyleTyp;
    }

    public void setVehicleStyleTyp(String vehicleStyleTyp) {
        this.vehicleStyleTyp = vehicleStyleTyp;
    }

    public Date getRegistrationDte() {
        return registrationDte;
    }

    public void setRegistrationDte(Date registrationDte) {
        this.registrationDte = registrationDte;
    }

    public String getWheelWidthMsr() {
        return wheelWidthMsr;
    }

    public void setWheelWidthMsr(String wheelWidthMsr) {
        this.wheelWidthMsr = wheelWidthMsr;
    }

    public String getVehicleRegistrationNbr() {
        return vehicleRegistrationNbr;
    }

    public void setVehicleRegistrationNbr(String vehicleRegistrationNbr) {
        this.vehicleRegistrationNbr = vehicleRegistrationNbr;
    }

    public String getFinancedCompanyownedInd() {
        return financedCompanyownedInd;
    }

    public void setFinancedCompanyownedInd(String financedCompanyownedInd) {
        this.financedCompanyownedInd = financedCompanyownedInd;
    }

    public BigDecimal getOmvAmt() {
        return omvAmt;
    }

    public void setOmvAmt(BigDecimal omvAmt) {
        this.omvAmt = omvAmt;
    }

    public Date getBuiltDte() {
        return builtDte;
    }

    public void setBuiltDte(Date builtDte) {
        this.builtDte = builtDte;
    }

    public BigDecimal getOdometerReadingNbr() {
        return odometerReadingNbr;
    }

    public void setOdometerReadingNbr(BigDecimal odometerReadingNbr) {
        this.odometerReadingNbr = odometerReadingNbr;
    }

    public BigDecimal getRetailPriceAmt() {
        return retailPriceAmt;
    }

    public void setRetailPriceAmt(BigDecimal retailPriceAmt) {
        this.retailPriceAmt = retailPriceAmt;
    }

    public BigDecimal getWholesalePriceAmt() {
        return wholesalePriceAmt;
    }

    public void setWholesalePriceAmt(BigDecimal wholesalePriceAmt) {
        this.wholesalePriceAmt = wholesalePriceAmt;
    }

    public BigDecimal getTradelowPriceAmt() {
        return tradelowPriceAmt;
    }

    public void setTradelowPriceAmt(BigDecimal tradelowPriceAmt) {
        this.tradelowPriceAmt = tradelowPriceAmt;
    }

    public Date getExecutionDte() {
        return executionDte;
    }

    public void setExecutionDte(Date executionDte) {
        this.executionDte = executionDte;
    }

    public String getInsertedBy() {
        return insertedBy;
    }

    public void setInsertedBy(String insertedBy) {
        this.insertedBy = insertedBy;
    }

    public BigDecimal getAgeInMm() {
        return ageInMm;
    }

    public void setAgeInMm(BigDecimal ageInMm) {
        this.ageInMm = ageInMm;
    }

    public BigDecimal getUpliftAmt() {
        return upliftAmt;
    }

    public void setUpliftAmt(BigDecimal upliftAmt) {
        this.upliftAmt = upliftAmt;
    }

    public BigDecimal getDeductibleMm() {
        return deductibleMm;
    }

    public void setDeductibleMm(BigDecimal deductibleMm) {
        this.deductibleMm = deductibleMm;
    }

    public BigDecimal getMinimumLifeMm() {
        return minimumLifeMm;
    }

    public void setMinimumLifeMm(BigDecimal minimumLifeMm) {
        this.minimumLifeMm = minimumLifeMm;
    }

    public String getHpaNbr() {
        return hpaNbr;
    }

    public void setHpaNbr(String hpaNbr) {
        this.hpaNbr = hpaNbr;
    }

    public BigDecimal getLsrPct() {
        return lsrPct;
    }

    public void setLsrPct(BigDecimal lsrPct) {
        this.lsrPct = lsrPct;
    }

    public String getDemoInd() {
        return demoInd;
    }

    public void setDemoInd(String demoInd) {
        this.demoInd = demoInd;
    }

    public BigDecimal getKmAllowedMsr() {
        return kmAllowedMsr;
    }

    public void setKmAllowedMsr(BigDecimal kmAllowedMsr) {
        this.kmAllowedMsr = kmAllowedMsr;
    }

    public BigDecimal getKmChargeAmt() {
        return kmChargeAmt;
    }

    public void setKmChargeAmt(BigDecimal kmChargeAmt) {
        this.kmChargeAmt = kmChargeAmt;
    }

    public String getLuxuryCarInd() {
        return luxuryCarInd;
    }

    public void setLuxuryCarInd(String luxuryCarInd) {
        this.luxuryCarInd = luxuryCarInd;
    }

    public String getGuaranteeBuybackInd() {
        return guaranteeBuybackInd;
    }

    public void setGuaranteeBuybackInd(String guaranteeBuybackInd) {
        this.guaranteeBuybackInd = guaranteeBuybackInd;
    }

    public String getGgReferenceNbr() {
        return ggReferenceNbr;
    }

    public void setGgReferenceNbr(String ggReferenceNbr) {
        this.ggReferenceNbr = ggReferenceNbr;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getSoldInd() {
        return soldInd;
    }

    public void setSoldInd(String soldInd) {
        this.soldInd = soldInd;
    }

    public String getVehicleBackupInd() {
        return vehicleBackupInd;
    }

    public void setVehicleBackupInd(String vehicleBackupInd) {
        this.vehicleBackupInd = vehicleBackupInd;
    }

    public Date getRevsInterestExpiryDte() {
        return revsInterestExpiryDte;
    }

    public void setRevsInterestExpiryDte(Date revsInterestExpiryDte) {
        this.revsInterestExpiryDte = revsInterestExpiryDte;
    }

    public String getRevsStatus() {
        return revsStatus;
    }

    public void setRevsStatus(String revsStatus) {
        this.revsStatus = revsStatus;
    }

    public Date getRevsStatusDte() {
        return revsStatusDte;
    }

    public void setRevsStatusDte(Date revsStatusDte) {
        this.revsStatusDte = revsStatusDte;
    }

    public Date getRevsRegistrationDte() {
        return revsRegistrationDte;
    }

    public void setRevsRegistrationDte(Date revsRegistrationDte) {
        this.revsRegistrationDte = revsRegistrationDte;
    }

    public Date getRevsCancellationDte() {
        return revsCancellationDte;
    }

    public void setRevsCancellationDte(Date revsCancellationDte) {
        this.revsCancellationDte = revsCancellationDte;
    }

    public Date getRevsVariationDte() {
        return revsVariationDte;
    }

    public void setRevsVariationDte(Date revsVariationDte) {
        this.revsVariationDte = revsVariationDte;
    }

    public BigDecimal getNotionalRvAmt() {
        return notionalRvAmt;
    }

    public void setNotionalRvAmt(BigDecimal notionalRvAmt) {
        this.notionalRvAmt = notionalRvAmt;
    }

    public BigDecimal getInternalacctProftlossAmt() {
        return internalacctProftlossAmt;
    }

    public void setInternalacctProftlossAmt(BigDecimal internalacctProftlossAmt) {
        this.internalacctProftlossAmt = internalacctProftlossAmt;
    }

    public BigDecimal getTaxauthorityProftlossAmt() {
        return taxauthorityProftlossAmt;
    }

    public void setTaxauthorityProftlossAmt(BigDecimal taxauthorityProftlossAmt) {
        this.taxauthorityProftlossAmt = taxauthorityProftlossAmt;
    }

    public String getSaleSts() {
        return saleSts;
    }

    public void setSaleSts(String saleSts) {
        this.saleSts = saleSts;
    }

    public String getExtensionSts() {
        return extensionSts;
    }

    public void setExtensionSts(String extensionSts) {
        this.extensionSts = extensionSts;
    }

    public String getRemarketingSts() {
        return remarketingSts;
    }

    public void setRemarketingSts(String remarketingSts) {
        this.remarketingSts = remarketingSts;
    }

    public Date getOdometerReadingDte() {
        return odometerReadingDte;
    }

    public void setOdometerReadingDte(Date odometerReadingDte) {
        this.odometerReadingDte = odometerReadingDte;
    }

    public String getTankCapacityMsr() {
        return tankCapacityMsr;
    }

    public void setTankCapacityMsr(String tankCapacityMsr) {
        this.tankCapacityMsr = tankCapacityMsr;
    }

    public String getAdditionalTankInd() {
        return additionalTankInd;
    }

    public void setAdditionalTankInd(String additionalTankInd) {
        this.additionalTankInd = additionalTankInd;
    }

    public String getAdditionalTankcapacityMsr() {
        return additionalTankcapacityMsr;
    }

    public void setAdditionalTankcapacityMsr(String additionalTankcapacityMsr) {
        this.additionalTankcapacityMsr = additionalTankcapacityMsr;
    }

    public String getAdditionalTankTyp() {
        return additionalTankTyp;
    }

    public void setAdditionalTankTyp(String additionalTankTyp) {
        this.additionalTankTyp = additionalTankTyp;
    }

    public BigDecimal getOdometerEndreadingNbr() {
        return odometerEndreadingNbr;
    }

    public void setOdometerEndreadingNbr(BigDecimal odometerEndreadingNbr) {
        this.odometerEndreadingNbr = odometerEndreadingNbr;
    }

    public Date getOdometerEndreadingDte() {
        return odometerEndreadingDte;
    }

    public void setOdometerEndreadingDte(Date odometerEndreadingDte) {
        this.odometerEndreadingDte = odometerEndreadingDte;
    }

    public String getVehicleSubtypCde() {
        return vehicleSubtypCde;
    }

    public void setVehicleSubtypCde(String vehicleSubtypCde) {
        this.vehicleSubtypCde = vehicleSubtypCde;
    }

    public String getRevsBodyCde() {
        return revsBodyCde;
    }

    public void setRevsBodyCde(String revsBodyCde) {
        this.revsBodyCde = revsBodyCde;
    }

    public String getStateCde() {
        return stateCde;
    }

    public void setStateCde(String stateCde) {
        this.stateCde = stateCde;
    }

    public BigDecimal getBuybackBpId() {
        return buybackBpId;
    }

    public void setBuybackBpId(BigDecimal buybackBpId) {
        this.buybackBpId = buybackBpId;
    }

    public String getBuybackRoleCde() {
        return buybackRoleCde;
    }

    public void setBuybackRoleCde(String buybackRoleCde) {
        this.buybackRoleCde = buybackRoleCde;
    }

    public BigDecimal getBuybackAmt() {
        return buybackAmt;
    }

    public void setBuybackAmt(BigDecimal buybackAmt) {
        this.buybackAmt = buybackAmt;
    }

    public BigDecimal getMinimumBuybackMm() {
        return minimumBuybackMm;
    }

    public void setMinimumBuybackMm(BigDecimal minimumBuybackMm) {
        this.minimumBuybackMm = minimumBuybackMm;
    }

    public String getAssetReceivedInd() {
        return assetReceivedInd;
    }

    public void setAssetReceivedInd(String assetReceivedInd) {
        this.assetReceivedInd = assetReceivedInd;
    }

    public String getMaiComments() {
        return maiComments;
    }

    public void setMaiComments(String maiComments) {
        this.maiComments = maiComments;
    }

    public BigDecimal getReceiptId() {
        return receiptId;
    }

    public void setReceiptId(BigDecimal receiptId) {
        this.receiptId = receiptId;
    }

    public BigDecimal getVehicleSaleAmt() {
        return vehicleSaleAmt;
    }

    public void setVehicleSaleAmt(BigDecimal vehicleSaleAmt) {
        this.vehicleSaleAmt = vehicleSaleAmt;
    }

    public BigDecimal getAssetStockregisterAmt() {
        return assetStockregisterAmt;
    }

    public void setAssetStockregisterAmt(BigDecimal assetStockregisterAmt) {
        this.assetStockregisterAmt = assetStockregisterAmt;
    }

    public Date getAssetReturnDte() {
        return assetReturnDte;
    }

    public void setAssetReturnDte(Date assetReturnDte) {
        this.assetReturnDte = assetReturnDte;
    }

    public String getRegistrationCategoryTyp() {
        return registrationCategoryTyp;
    }

    public void setRegistrationCategoryTyp(String registrationCategoryTyp) {
        this.registrationCategoryTyp = registrationCategoryTyp;
    }

    public BigDecimal getListPriceAmt() {
        return listPriceAmt;
    }

    public void setListPriceAmt(BigDecimal listPriceAmt) {
        this.listPriceAmt = listPriceAmt;
    }

    public String getLadenMaxweightMsr() {
        return ladenMaxweightMsr;
    }

    public void setLadenMaxweightMsr(String ladenMaxweightMsr) {
        this.ladenMaxweightMsr = ladenMaxweightMsr;
    }

    public String getRegistrationUsageCde() {
        return registrationUsageCde;
    }

    public void setRegistrationUsageCde(String registrationUsageCde) {
        this.registrationUsageCde = registrationUsageCde;
    }

    public String getInsuranceUsageCde() {
        return insuranceUsageCde;
    }

    public void setInsuranceUsageCde(String insuranceUsageCde) {
        this.insuranceUsageCde = insuranceUsageCde;
    }

    public String getAssetBrandCde() {
        return assetBrandCde;
    }

    public void setAssetBrandCde(String assetBrandCde) {
        this.assetBrandCde = assetBrandCde;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public Date getEtlDate() {
        return etlDate;
    }

    public void setEtlDate(Date etlDate) {
        this.etlDate = etlDate;
    }
}
