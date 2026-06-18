package com.worldline.wcs.base.jpa.cms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@IdClass(GacBpRoleId.class)
@Table(name = "BP_ROLE")
public class GacBpRole {

    @Id
    @Column(name = "BUSINESS_PARTNER_ID")
    private Long businessPartnerId;

    @Id
    @Column(name = "ROLE_CDE", length = 5)
    private String roleCde;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ROLE_FROM_DTE")
    private Date roleFromDte;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ROLE_TO_DTE")
    private Date roleToDte;

    @Column(name = "CORRESPONDENCE_IND", length = 1)
    private String correspondenceInd;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "EXECUTION_DTE")
    private Date executionDte;

    @Column(name = "INSERTED_BY", length = 20)
    private String insertedBy;

    @Column(name = "APPROVED_IND", length = 1)
    private String approvedInd;

    @Column(name = "CHART_PRIORITY_RNK")
    private Short chartPriorityRnk;

    @Column(name = "ACTIVATE_IND", length = 1)
    private String activateInd;

    @Column(name = "SELF_REG_IND", length = 1)
    private String selfRegInd;

    @Column(name = "SELF_INS_IND", length = 1)
    private String selfInsInd;

@Column(name = "INSURANCE_COMM_PCT")
    private Double insuranceCommPct;

    @Column(name = "ASSET_REGISTRATION_IND", length = 1)
    private String assetRegistrationInd;

    @Column(name = "ACTIVATED_IND", length = 1)
    private String activatedInd;

    @Column(name = "CLEARING_CDE", length = 17)
    private String clearingCde;

    @Column(name = "CITY_CDE", length = 5)
    private String cityCde;

    @Column(name = "STATE_CDE", length = 5)
    private String stateCde;

    @Column(name = "NOTE_DSC", length = 1000)
    private String noteDsc;

@Column(name = "AVG_FAMILY_INCOME")
    private Double avgFamilyIncome;

    @Column(name = "LR_GUARANTEE_IND", length = 1)
    private String lrGuaranteeInd;

    @Column(name = "DEALER_NETOFF_IND", length = 1)
    private String dealerNetoffInd;

    @Column(name = "GUARANTEE_METHOD_CDE", length = 5)
    private String guaranteeMethodCde;

    public Long getBusinessPartnerId() {
        return businessPartnerId;
    }

    public void setBusinessPartnerId(Long businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    public String getRoleCde() {
        return roleCde;
    }

    public void setRoleCde(String roleCde) {
        this.roleCde = roleCde;
    }

    public Date getRoleFromDte() {
        return roleFromDte;
    }

    public void setRoleFromDte(Date roleFromDte) {
        this.roleFromDte = roleFromDte;
    }

    public Date getRoleToDte() {
        return roleToDte;
    }

    public void setRoleToDte(Date roleToDte) {
        this.roleToDte = roleToDte;
    }

    public String getCorrespondenceInd() {
        return correspondenceInd;
    }

    public void setCorrespondenceInd(String correspondenceInd) {
        this.correspondenceInd = correspondenceInd;
    }

    public Date getExecutionDte() {
        return executionDte;
    }

    public void setExecutionDte(Date executionDte) {
        this.executionDte = executionDte;
    }

    public String getInsertedBy() {
        return insertedBy;
    }

    public void setInsertedBy(String insertedBy) {
        this.insertedBy = insertedBy;
    }

    public String getApprovedInd() {
        return approvedInd;
    }

    public void setApprovedInd(String approvedInd) {
        this.approvedInd = approvedInd;
    }

    public Short getChartPriorityRnk() {
        return chartPriorityRnk;
    }

    public void setChartPriorityRnk(Short chartPriorityRnk) {
        this.chartPriorityRnk = chartPriorityRnk;
    }

    public String getActivateInd() {
        return activateInd;
    }

    public void setActivateInd(String activateInd) {
        this.activateInd = activateInd;
    }

    public String getSelfRegInd() {
        return selfRegInd;
    }

    public void setSelfRegInd(String selfRegInd) {
        this.selfRegInd = selfRegInd;
    }

    public String getSelfInsInd() {
        return selfInsInd;
    }

    public void setSelfInsInd(String selfInsInd) {
        this.selfInsInd = selfInsInd;
    }

    public Double getInsuranceCommPct() {
        return insuranceCommPct;
    }

    public void setInsuranceCommPct(Double insuranceCommPct) {
        this.insuranceCommPct = insuranceCommPct;
    }

    public String getAssetRegistrationInd() {
        return assetRegistrationInd;
    }

    public void setAssetRegistrationInd(String assetRegistrationInd) {
        this.assetRegistrationInd = assetRegistrationInd;
    }

    public String getActivatedInd() {
        return activatedInd;
    }

    public void setActivatedInd(String activatedInd) {
        this.activatedInd = activatedInd;
    }

    public String getClearingCde() {
        return clearingCde;
    }

    public void setClearingCde(String clearingCde) {
        this.clearingCde = clearingCde;
    }

    public String getCityCde() {
        return cityCde;
    }

    public void setCityCde(String cityCde) {
        this.cityCde = cityCde;
    }

    public String getStateCde() {
        return stateCde;
    }

    public void setStateCde(String stateCde) {
        this.stateCde = stateCde;
    }

    public String getNoteDsc() {
        return noteDsc;
    }

    public void setNoteDsc(String noteDsc) {
        this.noteDsc = noteDsc;
    }

    public Double getAvgFamilyIncome() {
        return avgFamilyIncome;
    }

    public void setAvgFamilyIncome(Double avgFamilyIncome) {
        this.avgFamilyIncome = avgFamilyIncome;
    }

    public String getLrGuaranteeInd() {
        return lrGuaranteeInd;
    }

    public void setLrGuaranteeInd(String lrGuaranteeInd) {
        this.lrGuaranteeInd = lrGuaranteeInd;
    }

    public String getDealerNetoffInd() {
        return dealerNetoffInd;
    }

    public void setDealerNetoffInd(String dealerNetoffInd) {
        this.dealerNetoffInd = dealerNetoffInd;
    }

    public String getGuaranteeMethodCde() {
        return guaranteeMethodCde;
    }

    public void setGuaranteeMethodCde(String guaranteeMethodCde) {
        this.guaranteeMethodCde = guaranteeMethodCde;
    }
}
