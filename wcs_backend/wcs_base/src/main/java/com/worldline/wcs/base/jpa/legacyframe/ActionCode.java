package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CM_ACTION_CODE")
public class ActionCode {

    @Id
    @Column(name = "ACTION_CODE_ID", length = 8)
    private String actionCodeId;

    @Column(name = "ACTION_CODE_NAME", nullable = false, length = 15)
    private String actionCodeName;

    @Column(name = "ACTION_CODE_NAME_EN", length = 15)
    private String actionCodeNameEn;

    @Column(name = "ACTION_CODE_COMMENT", length = 60)
    private String actionCodeComment;

    @Column(name = "ACTION_CODE_COMMENT_EN", length = 60)
    private String actionCodeCommentEn;

    @Column(name = "SCORE", nullable = false)
    private Integer score;

    @Column(name = "IS_CONTACTABLE", nullable = false, length = 1)
    private String isContactable;

    @Column(name = "IS_EFFECTABLE", nullable = false, length = 1)
    private String isEffectable;

    @Column(name = "IS_PTP_AMOUNT", nullable = false, length = 1)
    private String isPtpAmount;

    @Column(name = "IS_STATBLE", nullable = false, length = 1)
    private String isStatble;

    @Column(name = "TIME_UNIT", nullable = false, length = 1)
    private String timeUnit;

    @Column(name = "REORG_TIME_AMOUNT", nullable = false)
    private Integer reorgTimeAmount;

    @Column(name = "MAX_REORG_AMOUNT", nullable = false)
    private Integer maxReorgAmount;

    @Column(name = "PERFORMANCE_ID", nullable = false, length = 8)
    private String performanceId;

    @Column(name = "ACTION_CODE_TYPE", length = 7)
    private String actionCodeType;

    @Column(name = "APPOINT_DAYS", nullable = false)
    private Integer appointDays;

    @Column(name = "APPOINT_HOURS", nullable = false)
    private Integer appointHours;

    @Column(name = "appoint_Minute", nullable = false)
    private Integer appointMinute;

    @Column(name = "PROMISE_DAYS", nullable = false)
    private Integer promiseDays;

    @Column(name = "ACTION_TO_CUST", length = 4)
    private String actionToCust;

    @Column(name = "ACTION_CODE_MODE", length = 2)
    private String actionCodeMode;

    @Column(name = "DEF_CONTACT_PER", length = 10)
    private String defContactPer;

    @Column(name = "DEF_CONTACT_TYPE", length = 10)
    private String defContactType;

    @Column(name = "MODIFY_USER")
    private String modifyUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFY_DATETIME")
    private Date modifyDatetime;

    public String getActionCodeId() {
        return actionCodeId;
    }

    public void setActionCodeId(String actionCodeId) {
        this.actionCodeId = actionCodeId;
    }

    public String getActionCodeName() {
        return actionCodeName;
    }

    public void setActionCodeName(String actionCodeName) {
        this.actionCodeName = actionCodeName;
    }

    public String getActionCodeNameEn() {
        return actionCodeNameEn;
    }

    public void setActionCodeNameEn(String actionCodeNameEn) {
        this.actionCodeNameEn = actionCodeNameEn;
    }

    public String getActionCodeComment() {
        return actionCodeComment;
    }

    public void setActionCodeComment(String actionCodeComment) {
        this.actionCodeComment = actionCodeComment;
    }

    public String getActionCodeCommentEn() {
        return actionCodeCommentEn;
    }

    public void setActionCodeCommentEn(String actionCodeCommentEn) {
        this.actionCodeCommentEn = actionCodeCommentEn;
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

    public Integer getReorgTimeAmount() {
        return reorgTimeAmount;
    }

    public void setReorgTimeAmount(Integer reorgTimeAmount) {
        this.reorgTimeAmount = reorgTimeAmount;
    }

    public Integer getMaxReorgAmount() {
        return maxReorgAmount;
    }

    public void setMaxReorgAmount(Integer maxReorgAmount) {
        this.maxReorgAmount = maxReorgAmount;
    }

    public String getPerformanceId() {
        return performanceId;
    }

    public void setPerformanceId(String performanceId) {
        this.performanceId = performanceId;
    }

    public String getActionCodeType() {
        return actionCodeType;
    }

    public void setActionCodeType(String actionCodeType) {
        this.actionCodeType = actionCodeType;
    }

    public Integer getAppointDays() {
        return appointDays;
    }

    public void setAppointDays(Integer appointDays) {
        this.appointDays = appointDays;
    }

    public Integer getAppointHours() {
        return appointHours;
    }

    public void setAppointHours(Integer appointHours) {
        this.appointHours = appointHours;
    }

    public Integer getAppointMinute() {
        return appointMinute;
    }

    public void setAppointMinute(Integer appointMinute) {
        this.appointMinute = appointMinute;
    }

    public Integer getPromiseDays() {
        return promiseDays;
    }

    public void setPromiseDays(Integer promiseDays) {
        this.promiseDays = promiseDays;
    }

    public String getActionToCust() {
        return actionToCust;
    }

    public void setActionToCust(String actionToCust) {
        this.actionToCust = actionToCust;
    }

    public String getActionCodeMode() {
        return actionCodeMode;
    }

    public void setActionCodeMode(String actionCodeMode) {
        this.actionCodeMode = actionCodeMode;
    }

    public String getDefContactPer() {
        return defContactPer;
    }

    public void setDefContactPer(String defContactPer) {
        this.defContactPer = defContactPer;
    }

    public String getDefContactType() {
        return defContactType;
    }

    public void setDefContactType(String defContactType) {
        this.defContactType = defContactType;
    }

    public String getModifyUser() {
        return modifyUser;
    }

    public void setModifyUser(String modifyUser) {
        this.modifyUser = modifyUser;
    }

    public Date getModifyDatetime() {
        return modifyDatetime;
    }

    public void setModifyDatetime(Date modifyDatetime) {
        this.modifyDatetime = modifyDatetime;
    }
}
