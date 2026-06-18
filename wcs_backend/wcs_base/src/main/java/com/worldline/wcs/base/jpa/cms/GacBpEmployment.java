package com.worldline.wcs.base.jpa.cms;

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
@IdClass(GacBpEmploymentId.class)
@Table(name = "BP_EMPLOYMENT")
public class GacBpEmployment {

    @Id
    @Column(name = "BP_PRIMARY_ID")
    private Long bpPrimaryId;

    @Id
    @Column(name = "BP_SECONDARY_ID")
    private Long bpSecondaryId;

    @Id
    @Column(name = "RELATIONSHIP_CDE", length = 5)
    private String relationshipCde;

    @Id
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ETL_DATE")
    private Date etlDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "FROM_DTE")
    private Date fromDte;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "TO_DTE")
    private Date toDte;

    @Column(name = "DESIGNATION_CDE", length = 5)
    private String designationCde;

    @Column(name = "EMPLOYMENT_TYPE_CDE", length = 5)
    private String employmentTypeCde;

    @Column(name = "SALARY_RANGE_CDE", length = 5)
    private String salaryRangeCde;

    @Column(name = "DURATION_IN_YY", precision = 10, scale = 0)
    private BigDecimal durationInYy;

    @Column(name = "DURATION_IN_MM", precision = 10, scale = 0)
    private BigDecimal durationInMm;

    @Column(name = "JOB_DSC", length = 100)
    private String jobDsc;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "EXECUTION_DTE")
    private Date executionDte;

    @Column(name = "INSERTED_BY", length = 20)
    private String insertedBy;

    @Column(name = "SALARY_AMT", precision = 10, scale = 0)
    private BigDecimal salaryAmt;

    @Column(name = "DURATION_IN_YYMM", precision = 10, scale = 0)
    private BigDecimal durationInYymm;

    @Column(name = "SOURCE_CODE", length = 20)
    private String sourceCode;

    @Column(name = "NME", length = 10)
    private String nme;

    @Column(name = "EXTR_CODE", length = 5)
    private String extrCode;

    @Column(name = "PHN_NUMB", length = 11)
    private String phnNumb;

    public Long getBpPrimaryId() {
        return bpPrimaryId;
    }

    public void setBpPrimaryId(Long bpPrimaryId) {
        this.bpPrimaryId = bpPrimaryId;
    }

    public Long getBpSecondaryId() {
        return bpSecondaryId;
    }

    public void setBpSecondaryId(Long bpSecondaryId) {
        this.bpSecondaryId = bpSecondaryId;
    }

    public String getRelationshipCde() {
        return relationshipCde;
    }

    public void setRelationshipCde(String relationshipCde) {
        this.relationshipCde = relationshipCde;
    }

    public Date getEtlDate() {
        return etlDate;
    }

    public void setEtlDate(Date etlDate) {
        this.etlDate = etlDate;
    }

    public Date getFromDte() {
        return fromDte;
    }

    public void setFromDte(Date fromDte) {
        this.fromDte = fromDte;
    }

    public Date getToDte() {
        return toDte;
    }

    public void setToDte(Date toDte) {
        this.toDte = toDte;
    }

    public String getDesignationCde() {
        return designationCde;
    }

    public void setDesignationCde(String designationCde) {
        this.designationCde = designationCde;
    }

    public String getEmploymentTypeCde() {
        return employmentTypeCde;
    }

    public void setEmploymentTypeCde(String employmentTypeCde) {
        this.employmentTypeCde = employmentTypeCde;
    }

    public String getSalaryRangeCde() {
        return salaryRangeCde;
    }

    public void setSalaryRangeCde(String salaryRangeCde) {
        this.salaryRangeCde = salaryRangeCde;
    }

    public BigDecimal getDurationInYy() {
        return durationInYy;
    }

    public void setDurationInYy(BigDecimal durationInYy) {
        this.durationInYy = durationInYy;
    }

    public BigDecimal getDurationInMm() {
        return durationInMm;
    }

    public void setDurationInMm(BigDecimal durationInMm) {
        this.durationInMm = durationInMm;
    }

    public String getJobDsc() {
        return jobDsc;
    }

    public void setJobDsc(String jobDsc) {
        this.jobDsc = jobDsc;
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

    public BigDecimal getSalaryAmt() {
        return salaryAmt;
    }

    public void setSalaryAmt(BigDecimal salaryAmt) {
        this.salaryAmt = salaryAmt;
    }

    public BigDecimal getDurationInYymm() {
        return durationInYymm;
    }

    public void setDurationInYymm(BigDecimal durationInYymm) {
        this.durationInYymm = durationInYymm;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public String getNme() {
        return nme;
    }

    public void setNme(String nme) {
        this.nme = nme;
    }

    public String getExtrCode() {
        return extrCode;
    }

    public void setExtrCode(String extrCode) {
        this.extrCode = extrCode;
    }

    public String getPhnNumb() {
        return phnNumb;
    }

    public void setPhnNumb(String phnNumb) {
        this.phnNumb = phnNumb;
    }
}
