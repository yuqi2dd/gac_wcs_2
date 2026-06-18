package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "SM_TABLE_LOG")
public class TableLog {

    @Id
    @Column(name = "ID", length = 4)
    private String id;

    @Column(name = "TABLENAME", nullable = false, length = 30)
    private String tablename;

    @Column(name = "DISCRIPTION", nullable = false, length = 60)
    private String discription;

    @Column(name = "DISCRIPTION_EN", length = 60)
    private String discriptionEn;

    @Column(name = "ISLOG", nullable = false, length = 1)
    private String islog;

    @Column(name = "ISVALID", nullable = false, length = 1)
    private String isvalid;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTablename() {
        return tablename;
    }

    public void setTablename(String tablename) {
        this.tablename = tablename;
    }

    public String getDiscription() {
        return discription;
    }

    public void setDiscription(String discription) {
        this.discription = discription;
    }

    public String getDiscriptionEn() {
        return discriptionEn;
    }

    public void setDiscriptionEn(String discriptionEn) {
        this.discriptionEn = discriptionEn;
    }

    public String getIslog() {
        return islog;
    }

    public void setIslog(String islog) {
        this.islog = islog;
    }

    public String getIsvalid() {
        return isvalid;
    }

    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }
}
