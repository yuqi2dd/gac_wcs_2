package net.atos.wcs.entity.cms;

import java.math.BigDecimal;
import java.util.Date;

/**
 * BpEmployment entity. @author MyEclipse Persistence Tools
 */
public class GacBpEmployment implements java.io.Serializable {

    // Fields
    private GacBpEmploymentId id;
    private Date fromDte;
    private Date toDte;
    private String designationCde;
    private String employmentTypeCde;
    private String salaryRangeCde;
    private BigDecimal durationInYy;
    private BigDecimal durationInMm;
    private String jobDsc;
    private Date executionDte;
    private String insertedBy;
    private BigDecimal salaryAmt;
    private BigDecimal durationInYymm;
    private String sourceCode;
    private String nme;
    private String extrCode;
    private String phnNumb;

    // Constructors

    /** default constructor */
    public GacBpEmployment() {
    }

    /** minimal constructor */
    public GacBpEmployment(GacBpEmploymentId id) {
        this.id = id;
    }

    // Property accessors

    public GacBpEmploymentId getId() {
        return this.id;
    }

    public void setId(GacBpEmploymentId id) {
        this.id = id;
    }

    public Date getFromDte() {
        return this.fromDte;
    }

    public void setFromDte(Date fromDte) {
        this.fromDte = fromDte;
    }

    public Date getToDte() {
        return this.toDte;
    }

    public void setToDte(Date toDte) {
        this.toDte = toDte;
    }

    public String getDesignationCde() {
        return this.designationCde;
    }

    public void setDesignationCde(String designationCde) {
        this.designationCde = designationCde;
    }

    public String getEmploymentTypeCde() {
        return this.employmentTypeCde;
    }

    public void setEmploymentTypeCde(String employmentTypeCde) {
        this.employmentTypeCde = employmentTypeCde;
    }

    public String getSalaryRangeCde() {
        return this.salaryRangeCde;
    }

    public void setSalaryRangeCde(String salaryRangeCde) {
        this.salaryRangeCde = salaryRangeCde;
    }

    public BigDecimal getDurationInYy() {
        return this.durationInYy;
    }

    public void setDurationInYy(BigDecimal durationInYy) {
        this.durationInYy = durationInYy;
    }

    public BigDecimal getDurationInMm() {
        return this.durationInMm;
    }

    public void setDurationInMm(BigDecimal durationInMm) {
        this.durationInMm = durationInMm;
    }

    public String getJobDsc() {
        return this.jobDsc;
    }

    public void setJobDsc(String jobDsc) {
        this.jobDsc = jobDsc;
    }

    public Date getExecutionDte() {
        return this.executionDte;
    }

    public void setExecutionDte(Date executionDte) {
        this.executionDte = executionDte;
    }

    public String getInsertedBy() {
        return this.insertedBy;
    }

    public void setInsertedBy(String insertedBy) {
        this.insertedBy = insertedBy;
    }

    public BigDecimal getSalaryAmt() {
        return this.salaryAmt;
    }

    public void setSalaryAmt(BigDecimal salaryAmt) {
        this.salaryAmt = salaryAmt;
    }

    public BigDecimal getDurationInYymm() {
        return this.durationInYymm;
    }

    public void setDurationInYymm(BigDecimal durationInYymm) {
        this.durationInYymm = durationInYymm;
    }

    public String getSourceCode() {
        return this.sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public String getNme() {
        return this.nme;
    }

    public void setNme(String nme) {
        this.nme = nme;
    }

    public String getExtrCode() {
        return this.extrCode;
    }

    public void setExtrCode(String extrCode) {
        this.extrCode = extrCode;
    }

    public String getPhnNumb() {
        return this.phnNumb;
    }

    public void setPhnNumb(String phnNumb) {
        this.phnNumb = phnNumb;
    }

    @Override
    public boolean equals(Object other) {
        if ((this == other)) return true;
        if ((other == null)) return false;
        if (!(other instanceof GacBpEmployment)) return false;
        GacBpEmployment castOther = (GacBpEmployment) other;
        
        return ((this.getId() == castOther.getId()) || 
                (this.getId() != null && castOther.getId() != null && 
                 this.getId().equals(castOther.getId())));
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 37 * result + ((getId() == null) ? 0 : this.getId().hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "GacBpEmployment{" +
                "id=" + id +
                ", employmentTypeCde='" + employmentTypeCde + '\'' +
                ", designationCde='" + designationCde + '\'' +
                ", salaryAmt=" + salaryAmt +
                ", sourceCode='" + sourceCode + '\'' +
                '}';
    }
}
