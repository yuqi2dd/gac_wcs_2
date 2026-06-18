package com.worldline.wcs.base.jpa.etconfig;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "CT_ET_CONFIG")
public class EtConfig {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_TIME")
    private Date createTime;

    @Column(name = "CREATE_USER")
    private String createUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_TIME")
    private Date updateTime;

    @Column(name = "UPDATE_USER")
    private String updateUser;

    @Column(name = "ET_CONFIG_TYPE")
    private String etConfigType;

    @Column(name = "PRIORITY_ID")
    private Integer priorityId;

    @Column(name = "RENTAL_ID_START")
    private Integer rentalIdStart;

    @Column(name = "RENTAL_ID_END")
    private Integer rentalIdEnd;

    @Column(name = "CUSTOMER_RTE_START")
    private BigDecimal customerRteStart;

    @Column(name = "CUSTOMER_RTE_END")
    private BigDecimal customerRteEnd;

    @Column(name = "OVERDUE_DD_START")
    private Integer overdueDdStart;

    @Column(name = "OVERDUE_DD_END")
    private Integer overdueDdEnd;

    @Column(name = "REQUEST_STATUS_DSC")
    private String requestStatusDsc;

    @Column(name = "FINANCIAL_PRODUCT_NME")
    private String financialProductNme;

    @Column(name = "ET_CHARGE_PERCENTAGE")
    private BigDecimal etChargePercentage;

    @Column(name = "REMARK")
    private String remark;

    @Column(name = "IS_VALID")
    private String isValid;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    public String getEtConfigType() {
        return etConfigType;
    }

    public void setEtConfigType(String etConfigType) {
        this.etConfigType = etConfigType;
    }

    public Integer getPriorityId() {
        return priorityId;
    }

    public void setPriorityId(Integer priorityId) {
        this.priorityId = priorityId;
    }

    public Integer getRentalIdStart() {
        return rentalIdStart;
    }

    public void setRentalIdStart(Integer rentalIdStart) {
        this.rentalIdStart = rentalIdStart;
    }

    public Integer getRentalIdEnd() {
        return rentalIdEnd;
    }

    public void setRentalIdEnd(Integer rentalIdEnd) {
        this.rentalIdEnd = rentalIdEnd;
    }

    public BigDecimal getCustomerRteStart() {
        return customerRteStart;
    }

    public void setCustomerRteStart(BigDecimal customerRteStart) {
        this.customerRteStart = customerRteStart;
    }

    public BigDecimal getCustomerRteEnd() {
        return customerRteEnd;
    }

    public void setCustomerRteEnd(BigDecimal customerRteEnd) {
        this.customerRteEnd = customerRteEnd;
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

    public String getRequestStatusDsc() {
        return requestStatusDsc;
    }

    public void setRequestStatusDsc(String requestStatusDsc) {
        this.requestStatusDsc = requestStatusDsc;
    }

    public String getFinancialProductNme() {
        return financialProductNme;
    }

    public void setFinancialProductNme(String financialProductNme) {
        this.financialProductNme = financialProductNme;
    }

    public BigDecimal getEtChargePercentage() {
        return etChargePercentage;
    }

    public void setEtChargePercentage(BigDecimal etChargePercentage) {
        this.etChargePercentage = etChargePercentage;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getIsValid() {
        return isValid;
    }

    public void setIsValid(String isValid) {
        this.isValid = isValid;
    }
}
