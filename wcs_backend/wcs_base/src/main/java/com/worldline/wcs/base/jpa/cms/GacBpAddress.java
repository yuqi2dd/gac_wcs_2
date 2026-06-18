package com.worldline.wcs.base.jpa.cms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@IdClass(GacBpAddressId.class)
@Table(name = "BP_ADDRESS")
public class GacBpAddress {

    @Id
    @Column(name = "ADDRESS_SEQ")
    private Integer addressSeq;

    @Id
    @Column(name = "BUSINESS_PARTNER_ID")
    private Long bpMain;

    @Column(name = "COUNTRY_CDE", length = 5)
    private String countryCde;

    @Column(name = "STATE_CDE", length = 5)
    private String stateCde;

    @Column(name = "ADDRESS_TYPE_CDE", length = 5)
    private String addressTypeCde;

    @Column(name = "CITY_CDE", length = 5)
    private String cityCde;

    @Column(name = "STREET_TYPE_CDE", length = 5)
    private String streetTypeCde;

    @Column(name = "STREET_NME", length = 100)
    private String streetNme;

    @Column(name = "POSTAL_CDE", length = 10)
    private String postalCde;

    @Column(name = "BUILDING_NME")
    private String buildingNme;

    @Column(name = "STREET_NBR", length = 10)
    private String streetNbr;

    @Column(name = "UNIT_NBR", length = 20)
    private String unitNbr;

    @Column(name = "POB_IND", length = 1)
    private String pobInd;

    @Column(name = "POB_ADD", length = 30)
    private String pobAdd;

    @Column(name = "STAY_IN_YY")
    private Integer stayInYy;

    @Column(name = "STAY_IN_MM")
    private Integer stayInMm;

    @Temporal(TemporalType.DATE)
    @Column(name = "EXECUTION_DTE")
    private Date executionDte;

    @Column(name = "INSERTED_BY", length = 20)
    private String insertedBy;

    @Column(name = "ATTENTION_TO_NME", length = 100)
    private String attentionToNme;

    @Column(name = "STREET_ADDRESS_DSC")
    private String streetAddressDsc;

    @Column(name = "INTERNATIONAL_ADDRESS_IND", length = 1)
    private String internationalAddressInd;

    @Column(name = "TAMBORN_DSC_MLG", length = 510)
    private String tambornDscMlg;

    @Column(name = "AMPHUR_DSC_MLG", length = 510)
    private String amphurDscMlg;

    @Column(name = "ADDRESS_STS", length = 1)
    private String addressSts;

    @Temporal(TemporalType.DATE)
    @Column(name = "LIVING_FROM_DTE")
    private Date livingFromDte;

    public Integer getAddressSeq() {
        return addressSeq;
    }

    public void setAddressSeq(Integer addressSeq) {
        this.addressSeq = addressSeq;
    }

    public Long getBpMain() {
        return bpMain;
    }

    public void setBpMain(Long bpMain) {
        this.bpMain = bpMain;
    }

    public String getCountryCde() {
        return countryCde;
    }

    public void setCountryCde(String countryCde) {
        this.countryCde = countryCde;
    }

    public String getStateCde() {
        return stateCde;
    }

    public void setStateCde(String stateCde) {
        this.stateCde = stateCde;
    }

    public String getAddressTypeCde() {
        return addressTypeCde;
    }

    public void setAddressTypeCde(String addressTypeCde) {
        this.addressTypeCde = addressTypeCde;
    }

    public String getCityCde() {
        return cityCde;
    }

    public void setCityCde(String cityCde) {
        this.cityCde = cityCde;
    }

    public String getStreetTypeCde() {
        return streetTypeCde;
    }

    public void setStreetTypeCde(String streetTypeCde) {
        this.streetTypeCde = streetTypeCde;
    }

    public String getStreetNme() {
        return streetNme;
    }

    public void setStreetNme(String streetNme) {
        this.streetNme = streetNme;
    }

    public String getPostalCde() {
        return postalCde;
    }

    public void setPostalCde(String postalCde) {
        this.postalCde = postalCde;
    }

    public String getBuildingNme() {
        return buildingNme;
    }

    public void setBuildingNme(String buildingNme) {
        this.buildingNme = buildingNme;
    }

    public String getStreetNbr() {
        return streetNbr;
    }

    public void setStreetNbr(String streetNbr) {
        this.streetNbr = streetNbr;
    }

    public String getUnitNbr() {
        return unitNbr;
    }

    public void setUnitNbr(String unitNbr) {
        this.unitNbr = unitNbr;
    }

    public String getPobInd() {
        return pobInd;
    }

    public void setPobInd(String pobInd) {
        this.pobInd = pobInd;
    }

    public String getPobAdd() {
        return pobAdd;
    }

    public void setPobAdd(String pobAdd) {
        this.pobAdd = pobAdd;
    }

    public Integer getStayInYy() {
        return stayInYy;
    }

    public void setStayInYy(Integer stayInYy) {
        this.stayInYy = stayInYy;
    }

    public Integer getStayInMm() {
        return stayInMm;
    }

    public void setStayInMm(Integer stayInMm) {
        this.stayInMm = stayInMm;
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

    public String getAttentionToNme() {
        return attentionToNme;
    }

    public void setAttentionToNme(String attentionToNme) {
        this.attentionToNme = attentionToNme;
    }

    public String getStreetAddressDsc() {
        return streetAddressDsc;
    }

    public void setStreetAddressDsc(String streetAddressDsc) {
        this.streetAddressDsc = streetAddressDsc;
    }

    public String getInternationalAddressInd() {
        return internationalAddressInd;
    }

    public void setInternationalAddressInd(String internationalAddressInd) {
        this.internationalAddressInd = internationalAddressInd;
    }

    public String getTambornDscMlg() {
        return tambornDscMlg;
    }

    public void setTambornDscMlg(String tambornDscMlg) {
        this.tambornDscMlg = tambornDscMlg;
    }

    public String getAmphurDscMlg() {
        return amphurDscMlg;
    }

    public void setAmphurDscMlg(String amphurDscMlg) {
        this.amphurDscMlg = amphurDscMlg;
    }

    public String getAddressSts() {
        return addressSts;
    }

    public void setAddressSts(String addressSts) {
        this.addressSts = addressSts;
    }

    public Date getLivingFromDte() {
        return livingFromDte;
    }

    public void setLivingFromDte(Date livingFromDte) {
        this.livingFromDte = livingFromDte;
    }
}
