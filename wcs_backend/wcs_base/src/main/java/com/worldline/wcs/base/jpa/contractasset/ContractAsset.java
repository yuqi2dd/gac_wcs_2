package com.worldline.wcs.base.jpa.contractasset;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@IdClass(ContractAssetId.class)
@Table(name = "CONTRACT_ASSET")
public class ContractAsset {

    @Id
    @Column(name = "CONTRACT_ID", precision = 22, scale = 0)
    private BigDecimal contractId;

    @Id
    @Column(name = "ASSET_ID", precision = 22, scale = 0)
    private BigDecimal assetId;

    @Temporal(TemporalType.DATE)
    @Column(name = "EXECUTION_DTE")
    private Date executionDte;

    @Column(name = "INSERTED_BY", length = 20)
    private String insertedBy;

    @Column(name = "MAINTENANCE_POLICY_STS", length = 1)
    private String maintenancePolicySts;

    @Column(name = "MAKEMODEL_GROUP_CDE", length = 5)
    private String makemodelGroupCde;

    @Column(name = "SOURCE_CODE", length = 20)
    private String sourceCode;

    @Temporal(TemporalType.DATE)
    @Column(name = "ETL_DATE")
    private Date etlDate;

    @Column(name = "JNT_FINC_SHRG_PCNT", precision = 8, scale = 5)
    private BigDecimal jntFincShrgPcnt;

    public BigDecimal getContractId() {
        return contractId;
    }

    public void setContractId(BigDecimal contractId) {
        this.contractId = contractId;
    }

    public BigDecimal getAssetId() {
        return assetId;
    }

    public void setAssetId(BigDecimal assetId) {
        this.assetId = assetId;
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

    public String getMaintenancePolicySts() {
        return maintenancePolicySts;
    }

    public void setMaintenancePolicySts(String maintenancePolicySts) {
        this.maintenancePolicySts = maintenancePolicySts;
    }

    public String getMakemodelGroupCde() {
        return makemodelGroupCde;
    }

    public void setMakemodelGroupCde(String makemodelGroupCde) {
        this.makemodelGroupCde = makemodelGroupCde;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public Date getEtlDate() {
        return etlDate;
    }

    public void setEtlDate(Date etlDate) {
        this.etlDate = etlDate;
    }

    public BigDecimal getJntFincShrgPcnt() {
        return jntFincShrgPcnt;
    }

    public void setJntFincShrgPcnt(BigDecimal jntFincShrgPcnt) {
        this.jntFincShrgPcnt = jntFincShrgPcnt;
    }
}
