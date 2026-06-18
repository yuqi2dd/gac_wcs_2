package com.worldline.wcs.base.jpa.assesscompany;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CM_ASSESS_COMPANY")
public class AssessCompany {

    @Id
    @Column(name = "ACA_ID", length = 20)
    private String acaId;

    @Column(name = "COMPANY", nullable = false, length = 30)
    private String company;

    @Column(name = "CONTACT", nullable = false, length = 20)
    private String contact;

    @Column(name = "MOBILE", length = 11)
    private String mobile;

    @Column(name = "PHONE", length = 15)
    private String phone;

    @Column(name = "ADDRESS", length = 100)
    private String address;

    @Column(name = "EMAIL", length = 30)
    private String email;

    @Column(name = "AREA", length = 20)
    private String area;

    @Column(name = "ACA_DESC", length = 500)
    private String acaDesc;

    @Column(name = "ASSESSNER", length = 20)
    private String assessner;

    public String getAcaId() {
        return acaId;
    }

    public void setAcaId(String acaId) {
        this.acaId = acaId;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getAcaDesc() {
        return acaDesc;
    }

    public void setAcaDesc(String acaDesc) {
        this.acaDesc = acaDesc;
    }

    public String getAssessner() {
        return assessner;
    }

    public void setAssessner(String assessner) {
        this.assessner = assessner;
    }
}
