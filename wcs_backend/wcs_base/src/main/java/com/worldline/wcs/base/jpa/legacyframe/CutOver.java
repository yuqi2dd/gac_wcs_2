package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "SM_CUTOVER")
public class CutOver {

    @Id
    @Column(name = "CASE_TYPE_ID", length = 4)
    private String caseTypeId;

    @Temporal(TemporalType.DATE)
    @Column(name = "CURR_DATE", nullable = false)
    private Date currDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "PRE_DATE", nullable = false)
    private Date preDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "NEXT_DATE", nullable = true)
    private Date nextDate;

    @Column(name = "ISVALID", nullable = false, length = 1)
    private String isvalid;

    @Column(name = "HOLIDAY_FLAG", nullable = true, length = 1)
    private String holidayFlag;

    @Column(name = "DESCRIPTION", nullable = true, length = 100)
    private String description;

    public String getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(String caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public Date getCurrDate() {
        return currDate;
    }

    public void setCurrDate(Date currDate) {
        this.currDate = currDate;
    }

    public Date getPreDate() {
        return preDate;
    }

    public void setPreDate(Date preDate) {
        this.preDate = preDate;
    }

    public Date getNextDate() {
        return nextDate;
    }

    public void setNextDate(Date nextDate) {
        this.nextDate = nextDate;
    }

    public String getIsvalid() {
        return isvalid;
    }

    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }

    public String getHolidayFlag() {
        return holidayFlag;
    }

    public void setHolidayFlag(String holidayFlag) {
        this.holidayFlag = holidayFlag;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
