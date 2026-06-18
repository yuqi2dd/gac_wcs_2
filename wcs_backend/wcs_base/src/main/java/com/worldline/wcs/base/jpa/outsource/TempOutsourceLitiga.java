package com.worldline.wcs.base.jpa.outsource;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "PM_TEMP_OUTSOURCE_LITIGA")
public class TempOutsourceLitiga {

    @Id
    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "OUTSOURCE_TASK_ID", nullable = false)
    private String outsourceTaskId;

    @Column(name = "LITIGA_TASK_ID", nullable = false)
    private String litigaTaskId;

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getOutsourceTaskId() {
        return outsourceTaskId;
    }

    public void setOutsourceTaskId(String outsourceTaskId) {
        this.outsourceTaskId = outsourceTaskId;
    }

    public String getLitigaTaskId() {
        return litigaTaskId;
    }

    public void setLitigaTaskId(String litigaTaskId) {
        this.litigaTaskId = litigaTaskId;
    }
}
