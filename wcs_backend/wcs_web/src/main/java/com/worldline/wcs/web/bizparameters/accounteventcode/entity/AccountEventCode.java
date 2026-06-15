package com.worldline.wcs.web.bizparameters.accounteventcode.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.sql.Timestamp;

@Entity
@Table(name = "SM_ACCOUNT_EVENT_CODE")
public class AccountEventCode {

    @Id
    @Column(name = "EVENT_KEY", nullable = false, length = 100)
    private String eventKey;

    @Column(name = "MAIN_EVENT_TYPE", nullable = false, length = 10)
    private String mainEventType;

    @Column(name = "MAIN_EVENT_DEC", length = 100)
    private String mainEventDec;

    @Column(name = "SUB_EVENT_TYPE", nullable = false, length = 10)
    private String subEventType;

    @Column(name = "SUB_EVENT_DEC", length = 100)
    private String subEventDec;

    @Column(name = "AMOUNT_CODE", nullable = false, length = 10)
    private String amountCode;

    @Column(name = "AMOUNT_DEC", length = 100)
    private String amountDec;

    @Column(name = "UPDATE_USER_ID")
    private String updateUserId;

    @Column(name = "UPDATE_DT")
    private Timestamp updateDt;

    public String getEventKey() {
        return eventKey;
    }

    public void setEventKey(String eventKey) {
        this.eventKey = eventKey;
    }

    public String getMainEventType() {
        return mainEventType;
    }

    public void setMainEventType(String mainEventType) {
        this.mainEventType = mainEventType;
    }

    public String getMainEventDec() {
        return mainEventDec;
    }

    public void setMainEventDec(String mainEventDec) {
        this.mainEventDec = mainEventDec;
    }

    public String getSubEventType() {
        return subEventType;
    }

    public void setSubEventType(String subEventType) {
        this.subEventType = subEventType;
    }

    public String getSubEventDec() {
        return subEventDec;
    }

    public void setSubEventDec(String subEventDec) {
        this.subEventDec = subEventDec;
    }

    public String getAmountCode() {
        return amountCode;
    }

    public void setAmountCode(String amountCode) {
        this.amountCode = amountCode;
    }

    public String getAmountDec() {
        return amountDec;
    }

    public void setAmountDec(String amountDec) {
        this.amountDec = amountDec;
    }

    public String getUpdateUserId() {
        return updateUserId;
    }

    public void setUpdateUserId(String updateUserId) {
        this.updateUserId = updateUserId;
    }

    public Timestamp getUpdateDt() {
        return updateDt;
    }

    public void setUpdateDt(Timestamp updateDt) {
        this.updateDt = updateDt;
    }
}
