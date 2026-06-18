package com.worldline.wcs.base.jpa.letter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CASE_SUM_LETTER")
public class CaseSumLetter {

    @Id
    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "CONTRACT_ID")
    private Long contractId;

    @Column(name = "BUSINESS_PARTNER_ID")
    private Long businessPartnerId;

    @Column(name = "POSTALCODE", length = 10)
    private String postalcode;

    @Column(name = "ADDRESS")
    private String address;

    @Column(name = "CONTRACTNO", length = 20)
    private String contractno;

@Column(name = "OVERDUEAMT")
    private Double overdueamt;

@Column(name = "FINANCEDAMT")
    private Double financedamt;

    @Column(name = "BORROWER")
    private String borrower;

    @Column(name = "GENDER", length = 1)
    private String gender;

    @Column(name = "COBORROWER", length = 0)
    private String coborrower;

    @Column(name = "GUATANTOR", length = 0)
    private String guatantor;

    @Column(name = "INSTALLMENTAMT", length = 0)
    private String installmentamt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "DUEDAY")
    private Date dueday;

    @Column(name = "OVERDUE_PERIOD")
    private Long overduePeriod;

    @Column(name = "state_Name")
    private String stateName;

    @Column(name = "city_Name")
    private String cityName;

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public Long getBusinessPartnerId() {
        return businessPartnerId;
    }

    public void setBusinessPartnerId(Long businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    public String getPostalcode() {
        return postalcode;
    }

    public void setPostalcode(String postalcode) {
        this.postalcode = postalcode;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContractno() {
        return contractno;
    }

    public void setContractno(String contractno) {
        this.contractno = contractno;
    }

    public Double getOverdueamt() {
        return overdueamt;
    }

    public void setOverdueamt(Double overdueamt) {
        this.overdueamt = overdueamt;
    }

    public Double getFinancedamt() {
        return financedamt;
    }

    public void setFinancedamt(Double financedamt) {
        this.financedamt = financedamt;
    }

    public String getBorrower() {
        return borrower;
    }

    public void setBorrower(String borrower) {
        this.borrower = borrower;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getCoborrower() {
        return coborrower;
    }

    public void setCoborrower(String coborrower) {
        this.coborrower = coborrower;
    }

    public String getGuatantor() {
        return guatantor;
    }

    public void setGuatantor(String guatantor) {
        this.guatantor = guatantor;
    }

    public String getInstallmentamt() {
        return installmentamt;
    }

    public void setInstallmentamt(String installmentamt) {
        this.installmentamt = installmentamt;
    }

    public Date getDueday() {
        return dueday;
    }

    public void setDueday(Date dueday) {
        this.dueday = dueday;
    }

    public Long getOverduePeriod() {
        return overduePeriod;
    }

    public void setOverduePeriod(Long overduePeriod) {
        this.overduePeriod = overduePeriod;
    }

    public String getStateName() {
        return stateName;
    }

    public void setStateName(String stateName) {
        this.stateName = stateName;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }
}
