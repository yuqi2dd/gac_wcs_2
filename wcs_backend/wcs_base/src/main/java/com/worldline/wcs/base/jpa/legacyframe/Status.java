package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_STATUS")
public class Status {

    @Id
    @Column(name = "STATUS_ID", length = 4)
    private String statusId;

    @Column(name = "STATUS_NAME", nullable = false, length = 60)
    private String statusName;

    @Column(name = "STATUS_DESC", length = 90)
    private String statusDesc;

    @Column(name = "ISVALID", nullable = false, length = 1)
    private String isvalid;

    public String getStatusId() {
        return statusId;
    }

    public void setStatusId(String statusId) {
        this.statusId = statusId;
    }

    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }

    public String getStatusDesc() {
        return statusDesc;
    }

    public void setStatusDesc(String statusDesc) {
        this.statusDesc = statusDesc;
    }

    public String getIsvalid() {
        return isvalid;
    }

    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }
}
