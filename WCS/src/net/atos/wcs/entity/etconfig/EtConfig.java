package net.atos.wcs.entity.etconfig;

import net.atos.wcs.entity.base.BaseEntity;

import java.math.BigDecimal;

/**
 * 提前还款补偿金比例规则配置实体类
 */
public class EtConfig extends BaseEntity {

    private String id;
    private String etConfigType;
    private Integer priorityId;
    private Integer rentalIdStart;
    private Integer rentalIdEnd;
    private BigDecimal customerRteStart;
    private BigDecimal customerRteEnd;
    private Integer overdueDdStart;
    private Integer overdueDdEnd;
    private String requestStatusDsc;
    private String financialProductNme;
    private BigDecimal etChargePercentage;
    private String remark;
    private String isValid;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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
