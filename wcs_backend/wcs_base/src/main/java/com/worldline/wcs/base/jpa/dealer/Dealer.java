package com.worldline.wcs.base.jpa.dealer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_DEALER")
public class Dealer {

    @Id
    @Column(name = "DEALER_ID", length = 42)
    private String id;

    @Column(name = "DEALER_NAME")
    private String dealerName;

    @Column(name = "DEALER_PHONE", length = 18)
    private String dealerPhone;

    @Column(name = "DEALER_ADDR")
    private String dealerAddr;

    @Column(name = "DEALER_CONTACT_NAME")
    private String dealerContactName;

    @Column(name = "DEALER_CONTACT_PHONE", length = 18)
    private String dealerContactPhone;

    @Column(name = "DEALER_EMAIL")
    private String dealerEmail;

    @Column(name = "DEALER_FAFC", length = 5)
    private String dealerFafc;

    @Column(name = "DEALER_FAFC_PHONE", length = 18)
    private String dealerFafcPhone;

    @Column(name = "DEALER_DM")
    private String dealerDm;

    @Column(name = "IS_MAINTENANCE", length = 1)
    private String isMaintenance;

    @Column(name = "IS_HELP_FIND", length = 1)
    private String isHelpFind;

    @Column(name = "IS_HELP_GPS", length = 1)
    private String isHelpGps;

    @Column(name = "IS_HELP_COLLECTION", length = 1)
    private String isHelpCollection;

    @Column(name = "IS_HELP_RETURN", length = 1)
    private String isHelpReturn;

    @Column(name = "IS_HELP_PHONE", length = 1)
    private String isHelpPhone;

    @Column(name = "IS_HELP_FV", length = 1)
    private String isHelpFv;

    @Column(name = "IS_HELP_FILE", length = 1)
    private String isHelpFile;

    @Column(name = "IS_HELP_COLLECTION_INFO", length = 1)
    private String isHelpCollectionInfo;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_TIME")
    private Date createTime;

    @Column(name = "IS_MODIFY", length = 1)
    private String isModify;

    @Column(name = "DEALER_FA", length = 16)
    private String dealerFa;

    @Column(name = "DEALER_FC", length = 16)
    private String dealerFc;

    @Column(name = "DEALER_FA_NAME", length = 60)
    private String dealerFaName;

    @Column(name = "DEALER_FC_NAME", length = 60)
    private String dealerFcName;

    @Column(name = "DEALER_DM_NAME", length = 60)
    private String dealerDmName;

    @Column(name = "DEALER_FA_PHONE", length = 18)
    private String dealerFaPhone;

    @Column(name = "DEALER_FC_PHONE", length = 18)
    private String dealerFcPhone;

    @Column(name = "DEALER_DM_PHONE", length = 18)
    private String dealerDmPhone;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDealerName() {
        return dealerName;
    }

    public void setDealerName(String dealerName) {
        this.dealerName = dealerName;
    }

    public String getDealerPhone() {
        return dealerPhone;
    }

    public void setDealerPhone(String dealerPhone) {
        this.dealerPhone = dealerPhone;
    }

    public String getDealerAddr() {
        return dealerAddr;
    }

    public void setDealerAddr(String dealerAddr) {
        this.dealerAddr = dealerAddr;
    }

    public String getDealerContactName() {
        return dealerContactName;
    }

    public void setDealerContactName(String dealerContactName) {
        this.dealerContactName = dealerContactName;
    }

    public String getDealerContactPhone() {
        return dealerContactPhone;
    }

    public void setDealerContactPhone(String dealerContactPhone) {
        this.dealerContactPhone = dealerContactPhone;
    }

    public String getDealerEmail() {
        return dealerEmail;
    }

    public void setDealerEmail(String dealerEmail) {
        this.dealerEmail = dealerEmail;
    }

    public String getDealerFafc() {
        return dealerFafc;
    }

    public void setDealerFafc(String dealerFafc) {
        this.dealerFafc = dealerFafc;
    }

    public String getDealerFafcPhone() {
        return dealerFafcPhone;
    }

    public void setDealerFafcPhone(String dealerFafcPhone) {
        this.dealerFafcPhone = dealerFafcPhone;
    }

    public String getDealerDm() {
        return dealerDm;
    }

    public void setDealerDm(String dealerDm) {
        this.dealerDm = dealerDm;
    }

    public String getIsMaintenance() {
        return isMaintenance;
    }

    public void setIsMaintenance(String isMaintenance) {
        this.isMaintenance = isMaintenance;
    }

    public String getIsHelpFind() {
        return isHelpFind;
    }

    public void setIsHelpFind(String isHelpFind) {
        this.isHelpFind = isHelpFind;
    }

    public String getIsHelpGps() {
        return isHelpGps;
    }

    public void setIsHelpGps(String isHelpGps) {
        this.isHelpGps = isHelpGps;
    }

    public String getIsHelpCollection() {
        return isHelpCollection;
    }

    public void setIsHelpCollection(String isHelpCollection) {
        this.isHelpCollection = isHelpCollection;
    }

    public String getIsHelpReturn() {
        return isHelpReturn;
    }

    public void setIsHelpReturn(String isHelpReturn) {
        this.isHelpReturn = isHelpReturn;
    }

    public String getIsHelpPhone() {
        return isHelpPhone;
    }

    public void setIsHelpPhone(String isHelpPhone) {
        this.isHelpPhone = isHelpPhone;
    }

    public String getIsHelpFv() {
        return isHelpFv;
    }

    public void setIsHelpFv(String isHelpFv) {
        this.isHelpFv = isHelpFv;
    }

    public String getIsHelpFile() {
        return isHelpFile;
    }

    public void setIsHelpFile(String isHelpFile) {
        this.isHelpFile = isHelpFile;
    }

    public String getIsHelpCollectionInfo() {
        return isHelpCollectionInfo;
    }

    public void setIsHelpCollectionInfo(String isHelpCollectionInfo) {
        this.isHelpCollectionInfo = isHelpCollectionInfo;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getIsModify() {
        return isModify;
    }

    public void setIsModify(String isModify) {
        this.isModify = isModify;
    }

    public String getDealerFa() {
        return dealerFa;
    }

    public void setDealerFa(String dealerFa) {
        this.dealerFa = dealerFa;
    }

    public String getDealerFc() {
        return dealerFc;
    }

    public void setDealerFc(String dealerFc) {
        this.dealerFc = dealerFc;
    }

    public String getDealerFaName() {
        return dealerFaName;
    }

    public void setDealerFaName(String dealerFaName) {
        this.dealerFaName = dealerFaName;
    }

    public String getDealerFcName() {
        return dealerFcName;
    }

    public void setDealerFcName(String dealerFcName) {
        this.dealerFcName = dealerFcName;
    }

    public String getDealerDmName() {
        return dealerDmName;
    }

    public void setDealerDmName(String dealerDmName) {
        this.dealerDmName = dealerDmName;
    }

    public String getDealerFaPhone() {
        return dealerFaPhone;
    }

    public void setDealerFaPhone(String dealerFaPhone) {
        this.dealerFaPhone = dealerFaPhone;
    }

    public String getDealerFcPhone() {
        return dealerFcPhone;
    }

    public void setDealerFcPhone(String dealerFcPhone) {
        this.dealerFcPhone = dealerFcPhone;
    }

    public String getDealerDmPhone() {
        return dealerDmPhone;
    }

    public void setDealerDmPhone(String dealerDmPhone) {
        this.dealerDmPhone = dealerDmPhone;
    }
}
