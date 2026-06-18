package com.worldline.wcs.base.jpa.collectioncode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "bd_lose_collection_record")
public class LoseCollectionRecord {

    @Id
    @Column(name = "COLLECTION_ID", length = 20)
    private String collectionId;

    @Column(name = "case_id", nullable = false, length = 20)
    private String caseId;

    @Column(name = "COLLECTION_CODE_NAME", nullable = false, length = 15)
    private String collectionCodeName;

    @Column(name = "COLLECTION_CODE_COMMENT", length = 60)
    private String collectionCodeComment;

    @Column(name = "collection_User", length = 20)
    private String collectionUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "create_Datetime")
    private Date createDatetime;

    @Column(name = "lost_Contact_Flag", length = 1)
    private String lostContactFlag;

    public String getCollectionId() {
        return collectionId;
    }

    public void setCollectionId(String collectionId) {
        this.collectionId = collectionId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getCollectionCodeName() {
        return collectionCodeName;
    }

    public void setCollectionCodeName(String collectionCodeName) {
        this.collectionCodeName = collectionCodeName;
    }

    public String getCollectionCodeComment() {
        return collectionCodeComment;
    }

    public void setCollectionCodeComment(String collectionCodeComment) {
        this.collectionCodeComment = collectionCodeComment;
    }

    public String getCollectionUser() {
        return collectionUser;
    }

    public void setCollectionUser(String collectionUser) {
        this.collectionUser = collectionUser;
    }

    public Date getCreateDatetime() {
        return createDatetime;
    }

    public void setCreateDatetime(Date createDatetime) {
        this.createDatetime = createDatetime;
    }

    public String getLostContactFlag() {
        return lostContactFlag;
    }

    public void setLostContactFlag(String lostContactFlag) {
        this.lostContactFlag = lostContactFlag;
    }
}
