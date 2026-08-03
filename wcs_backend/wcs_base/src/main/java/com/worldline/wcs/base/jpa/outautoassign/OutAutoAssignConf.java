package com.worldline.wcs.base.jpa.outautoassign;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

/**
 * 外包自动派案规则主表实体，对应 {@code PM_OUT_AUTOASSIGN_CONF}。
 */
@Entity
@Table(name = "PM_OUT_AUTOASSIGN_CONF")
public class OutAutoAssignConf {

    @Id
    @Column(name = "ID", length = 10)
    private String id;

    @Column(name = "OVERDUE_DD_START", nullable = false)
    private Integer overdueDdStart;

    @Column(name = "OVERDUE_DD_END", nullable = false)
    private Integer overdueDdEnd;

    @Column(name = "PLAC_TYPE", nullable = false, length = 20)
    private String placType;

    @Column(name = "WEIGHT_CONDITION", nullable = false, length = 20)
    private String weightCondition;

    @Column(name = "WEIGHT_SCOPE", nullable = false, length = 20)
    private String weightScope;

    @Temporal(TemporalType.DATE)
    @Column(name = "RETURN_DATE")
    private Date returnDate;

    @Column(name = "ASSIGN_FREQUENCY")
    private Integer assignFrequency;

    @Column(name = "CREATE_BY", nullable = false, length = 20)
    private String createBy;

    @Temporal(TemporalType.DATE)
    @Column(name = "CREATE_TIME", nullable = false)
    private Date createTime;

    @Column(name = "UPDATE_BY", nullable = false, length = 20)
    private String updateBy;

    @Temporal(TemporalType.DATE)
    @Column(name = "UPDATE_TIME", nullable = false)
    private Date updateTime;

    @Column(name = "STATUS", length = 1)
    private String status;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getOverdueDdStart() {
        return overdueDdStart;
    }

    public void setOverdueDdStart(Integer overdueDdStart) {
        this.overdueDdStart = overdueDdStart;
    }

    public Integer getOverdueDdEnd() {
        return overdueDdEnd;
    }

    public void setOverdueDdEnd(Integer overdueDdEnd) {
        this.overdueDdEnd = overdueDdEnd;
    }

    public String getPlacType() {
        return placType;
    }

    public void setPlacType(String placType) {
        this.placType = placType;
    }

    public String getWeightCondition() {
        return weightCondition;
    }

    public void setWeightCondition(String weightCondition) {
        this.weightCondition = weightCondition;
    }

    public String getWeightScope() {
        return weightScope;
    }

    public void setWeightScope(String weightScope) {
        this.weightScope = weightScope;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Date returnDate) {
        this.returnDate = returnDate;
    }

    public Integer getAssignFrequency() {
        return assignFrequency;
    }

    public void setAssignFrequency(Integer assignFrequency) {
        this.assignFrequency = assignFrequency;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
