package com.worldline.wcs.web.bizparameters.collectioncode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.sql.Timestamp;

@Entity
@Table(name = "CT_COLLECTION_CODE")
public class CollectionCode {

    @Id
    @Column(name = "COLLECTION_CODE_ID", length = 8, nullable = false)
    private String collectionCodeId;

    @Column(name = "COLLECTION_CODE_NAME", length = 15, nullable = false)
    private String collectionCodeName;

    @Column(name = "COLLECTION_CODE_COMMENT", length = 60)
    private String collectionCodeComment;

    @Column(name = "COLLECTION_CODE_NAME_EN", length = 15)
    private String collectionCodeNameEn;

    @Column(name = "COLLECTION_CODE_COMMENT_EN", length = 60)
    private String collectionCodeCommentEn;

    @Column(name = "SCORE", nullable = false)
    private Integer score;

    @Column(name = "IS_CONTACTABLE", length = 1, nullable = false)
    private String isContactable;

    @Column(name = "IS_EFFECTABLE", length = 1, nullable = false)
    private String isEffectable;

    @Column(name = "IS_PTP_AMOUNT", length = 1, nullable = false)
    private String isPtpAmount;

    @Column(name = "IS_STATBLE", length = 1, nullable = false)
    private String isStatble;

    @Column(name = "TIME_UNIT", length = 1, nullable = false)
    private String timeUnit;

    @Column(name = "APPOINTMENT_DAY")
    private Integer appointmentDay;

    @Column(name = "BL_PHONE_COLL", length = 1)
    private String blPhoneColl;

    @Column(name = "BL_FIELD_COLL", length = 1)
    private String blFieldColl;

    @Column(name = "BL_OUTSR_COLL", length = 1)
    private String blOutsrColl;

    @Column(name = "BL_LITIG_COLL", length = 1)
    private String blLitigColl;

    @Column(name = "BL_PRE_WRTOFF", length = 1)
    private String blPreWrtoff;

    @Column(name = "BL_OTHER_BOWL", length = 1)
    private String blOtherBowl;

    @Column(name = "BL_REPOSS_COL", length = 1)
    private String blRepossCol;

    @Column(name = "BL_INF_REPAIR", length = 1)
    private String blInfRepair;

    @Column(name = "MODIFY_USER")
    private String modifyUser;

    @Column(name = "MODIFY_DATETIME")
    private Timestamp modifyDatetime;

    public String getCollectionCodeId() {
        return collectionCodeId;
    }

    public void setCollectionCodeId(String collectionCodeId) {
        this.collectionCodeId = collectionCodeId;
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

    public String getCollectionCodeNameEn() {
        return collectionCodeNameEn;
    }

    public void setCollectionCodeNameEn(String collectionCodeNameEn) {
        this.collectionCodeNameEn = collectionCodeNameEn;
    }

    public String getCollectionCodeCommentEn() {
        return collectionCodeCommentEn;
    }

    public void setCollectionCodeCommentEn(String collectionCodeCommentEn) {
        this.collectionCodeCommentEn = collectionCodeCommentEn;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public String getIsContactable() {
        return isContactable;
    }

    public void setIsContactable(String isContactable) {
        this.isContactable = isContactable;
    }

    public String getIsEffectable() {
        return isEffectable;
    }

    public void setIsEffectable(String isEffectable) {
        this.isEffectable = isEffectable;
    }

    public String getIsPtpAmount() {
        return isPtpAmount;
    }

    public void setIsPtpAmount(String isPtpAmount) {
        this.isPtpAmount = isPtpAmount;
    }

    public String getIsStatble() {
        return isStatble;
    }

    public void setIsStatble(String isStatble) {
        this.isStatble = isStatble;
    }

    public String getTimeUnit() {
        return timeUnit;
    }

    public void setTimeUnit(String timeUnit) {
        this.timeUnit = timeUnit;
    }

    public Integer getAppointmentDay() {
        return appointmentDay;
    }

    public void setAppointmentDay(Integer appointmentDay) {
        this.appointmentDay = appointmentDay;
    }

    public String getBlPhoneColl() {
        return blPhoneColl;
    }

    public void setBlPhoneColl(String blPhoneColl) {
        this.blPhoneColl = blPhoneColl;
    }

    public String getBlFieldColl() {
        return blFieldColl;
    }

    public void setBlFieldColl(String blFieldColl) {
        this.blFieldColl = blFieldColl;
    }

    public String getBlOutsrColl() {
        return blOutsrColl;
    }

    public void setBlOutsrColl(String blOutsrColl) {
        this.blOutsrColl = blOutsrColl;
    }

    public String getBlLitigColl() {
        return blLitigColl;
    }

    public void setBlLitigColl(String blLitigColl) {
        this.blLitigColl = blLitigColl;
    }

    public String getBlPreWrtoff() {
        return blPreWrtoff;
    }

    public void setBlPreWrtoff(String blPreWrtoff) {
        this.blPreWrtoff = blPreWrtoff;
    }

    public String getBlOtherBowl() {
        return blOtherBowl;
    }

    public void setBlOtherBowl(String blOtherBowl) {
        this.blOtherBowl = blOtherBowl;
    }

    public String getBlRepossCol() {
        return blRepossCol;
    }

    public void setBlRepossCol(String blRepossCol) {
        this.blRepossCol = blRepossCol;
    }

    public String getBlInfRepair() {
        return blInfRepair;
    }

    public void setBlInfRepair(String blInfRepair) {
        this.blInfRepair = blInfRepair;
    }

    public String getModifyUser() {
        return modifyUser;
    }

    public void setModifyUser(String modifyUser) {
        this.modifyUser = modifyUser;
    }

    public Timestamp getModifyDatetime() {
        return modifyDatetime;
    }

    public void setModifyDatetime(Timestamp modifyDatetime) {
        this.modifyDatetime = modifyDatetime;
    }
}
