package com.worldline.wcs.base.jpa.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.Date;

@Entity
@Table(name = "SM_SYSTEM_PARAM")
public class SystemParam {

    @EmbeddedId
    private SystemParamId id;

    @Column(name = "PARAM_VALUE")
    private String paramValue;

    @Column(name = "PARAM_DESC")
    private String paramDesc;

    @Column(name = "PARAM_DESC_EN")
    private String paramDescEn;

    @Column(name = "ISVALID")
    private String isvalid;

    @Column(name = "UPDATE_DATE")
    private Date updateDate;

    public SystemParamId getId() { return id; }
    public void setId(SystemParamId id) { this.id = id; }
    public String getParamValue() { return paramValue; }
    public void setParamValue(String paramValue) { this.paramValue = paramValue; }
    public String getParamDesc() { return paramDesc; }
    public void setParamDesc(String paramDesc) { this.paramDesc = paramDesc; }
    public String getParamDescEn() { return paramDescEn; }
    public void setParamDescEn(String paramDescEn) { this.paramDescEn = paramDescEn; }
    public String getIsvalid() { return isvalid; }
    public void setIsvalid(String isvalid) { this.isvalid = isvalid; }
    public Date getUpdateDate() { return updateDate; }
    public void setUpdateDate(Date updateDate) { this.updateDate = updateDate; }
}
