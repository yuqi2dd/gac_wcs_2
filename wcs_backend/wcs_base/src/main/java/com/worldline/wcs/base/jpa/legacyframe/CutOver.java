package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "SM_CUTOVER")
public class CutOver {

    @Id
    @Column(name = "CASE_TYPE_ID", length = 4)
    private String caseTypeId;

    @Column(name = "CURR_DATE", nullable = false)
    private LocalDate currDate;

    @Column(name = "PRE_DATE", nullable = false)
    private LocalDate preDate;

    @Column(name = "NEXT_DATE")
    private LocalDate nextDate;

    @Column(name = "ISVALID", nullable = false, length = 1)
    private String isvalid;

    @Column(name = "HOLIDAY_FLAG", length = 1)
    private String holidayFlag;

    @Column(name = "DESCRIPTION", length = 100)
    private String description;

    public String getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(String caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public LocalDate getCurrDate() {
        return currDate;
    }

    public void setCurrDate(LocalDate currDate) {
        this.currDate = currDate;
    }

    public LocalDate getPreDate() {
        return preDate;
    }

    public void setPreDate(LocalDate preDate) {
        this.preDate = preDate;
    }

    public LocalDate getNextDate() {
        return nextDate;
    }

    public void setNextDate(LocalDate nextDate) {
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
