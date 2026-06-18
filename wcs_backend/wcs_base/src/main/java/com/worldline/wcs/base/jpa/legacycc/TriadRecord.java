package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CM_TRIAD_RECORD")
public class TriadRecord {

    @Id
    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "CUST_ENTITY_ID", nullable = false, length = 20)
    private String custEntityId;

    @Column(name = "ACCT_ENTITY_ID", length = 20)
    private String acctEntityId;

    @Column(name = "BANKNBR", length = 4)
    private String banknbr;

    @Column(name = "ACCTNBR", nullable = false, length = 19)
    private String acctnbr;

    @Column(name = "CUSTNBR", nullable = false, length = 16)
    private String custnbr;

    @Column(name = "SCENARIO_ID", nullable = false)
    private Integer scenarioId;

    @Column(name = "FIXED_ACTION_1", length = 5)
    private String fixedAction1;

    @Column(name = "FIXED_ACTION_2", length = 5)
    private String fixedAction2;

    @Column(name = "TIMED_ACTION_1", length = 6)
    private String timedAction1;

    @Column(name = "TIMED_ACTION_2", length = 4)
    private String timedAction2;

    @Column(name = "TIMED_ACTION_3", length = 5)
    private String timedAction3;

    @Column(name = "CATCH_UP_CONTROL", length = 1)
    private String catchUpControl;

    @Column(name = "TIMED_ACTION_4", length = 5)
    private String timedAction4;

    @Column(name = "TIMED_ACTION_5", length = 5)
    private String timedAction5;

    @Column(name = "RECLASS_REASON")
    private Integer reclassReason;

    @Column(name = "RECLASS_INDICATOR")
    private Integer reclassIndicator;

    @Temporal(TemporalType.DATE)
    @Column(name = "TRIAD_RECORD_DATE", nullable = false)
    private Date triadRecordDate;

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getCustEntityId() {
        return custEntityId;
    }

    public void setCustEntityId(String custEntityId) {
        this.custEntityId = custEntityId;
    }

    public String getAcctEntityId() {
        return acctEntityId;
    }

    public void setAcctEntityId(String acctEntityId) {
        this.acctEntityId = acctEntityId;
    }

    public String getBanknbr() {
        return banknbr;
    }

    public void setBanknbr(String banknbr) {
        this.banknbr = banknbr;
    }

    public String getAcctnbr() {
        return acctnbr;
    }

    public void setAcctnbr(String acctnbr) {
        this.acctnbr = acctnbr;
    }

    public String getCustnbr() {
        return custnbr;
    }

    public void setCustnbr(String custnbr) {
        this.custnbr = custnbr;
    }

    public Integer getScenarioId() {
        return scenarioId;
    }

    public void setScenarioId(Integer scenarioId) {
        this.scenarioId = scenarioId;
    }

    public String getFixedAction1() {
        return fixedAction1;
    }

    public void setFixedAction1(String fixedAction1) {
        this.fixedAction1 = fixedAction1;
    }

    public String getFixedAction2() {
        return fixedAction2;
    }

    public void setFixedAction2(String fixedAction2) {
        this.fixedAction2 = fixedAction2;
    }

    public String getTimedAction1() {
        return timedAction1;
    }

    public void setTimedAction1(String timedAction1) {
        this.timedAction1 = timedAction1;
    }

    public String getTimedAction2() {
        return timedAction2;
    }

    public void setTimedAction2(String timedAction2) {
        this.timedAction2 = timedAction2;
    }

    public String getTimedAction3() {
        return timedAction3;
    }

    public void setTimedAction3(String timedAction3) {
        this.timedAction3 = timedAction3;
    }

    public String getCatchUpControl() {
        return catchUpControl;
    }

    public void setCatchUpControl(String catchUpControl) {
        this.catchUpControl = catchUpControl;
    }

    public String getTimedAction4() {
        return timedAction4;
    }

    public void setTimedAction4(String timedAction4) {
        this.timedAction4 = timedAction4;
    }

    public String getTimedAction5() {
        return timedAction5;
    }

    public void setTimedAction5(String timedAction5) {
        this.timedAction5 = timedAction5;
    }

    public Integer getReclassReason() {
        return reclassReason;
    }

    public void setReclassReason(Integer reclassReason) {
        this.reclassReason = reclassReason;
    }

    public Integer getReclassIndicator() {
        return reclassIndicator;
    }

    public void setReclassIndicator(Integer reclassIndicator) {
        this.reclassIndicator = reclassIndicator;
    }

    public Date getTriadRecordDate() {
        return triadRecordDate;
    }

    public void setTriadRecordDate(Date triadRecordDate) {
        this.triadRecordDate = triadRecordDate;
    }
}
