package com.worldline.wcs.base.jpa.writeoff;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "MIDDLEWRITEOFF")
public class Middlewriteoff {

    @Id
    @Column(name = "SEQNO")
    private Long seqno;

    @Column(name = "CONTRACTNO", length = 20)
    private String contractno;

    @Column(name = "BORROWERNAME", length = 20)
    private String borrowername;

@Column(name = "APPROVEDPRINCIPAL")
    private Double approvedprincipal;

@Column(name = "APPROVEDINTEREST")
    private Double approvedinterest;

@Column(name = "APPROVEDODI")
    private Double approvedodi;

@Column(name = "APPROVEDCHARGE")
    private Double approvedcharge;

@Column(name = "APPROVEDTOTAL")
    private Double approvedtotal;

    @Column(name = "APPROVEDDATE", length = 10)
    private String approveddate;

    @Column(name = "REQUESTDATE", length = 10)
    private String requestdate;

    @Column(name = "REQUESTIME", length = 10)
    private String requestime;

    @Column(name = "REQUESTUSERID", length = 20)
    private String requestuserid;

    @Column(name = "REQEUSTUSERNAME", length = 20)
    private String reqeustusername;

    @Column(name = "REQUESTSTATUS", length = 1)
    private String requeststatus;

    @Column(name = "REQUESTWCSREMARK")
    private String requestwcsremark;

    @Column(name = "REQUESTCMSREMARK")
    private String requestcmsremark;

@Column(name = "PACKAGEPRINCIPAL")
    private Double packageprincipal;

@Column(name = "PACKAGEINTEREST")
    private Double packageinterest;

@Column(name = "PACKAGECHARGE")
    private Double packagecharge;

    @Column(name = "REQUESTPOCESSDATE", length = 10)
    private String requestpocessdate;

    @Column(name = "REQUESTPOCESSTIME", length = 10)
    private String requestpocesstime;

    public Long getSeqno() {
        return seqno;
    }

    public void setSeqno(Long seqno) {
        this.seqno = seqno;
    }

    public String getContractno() {
        return contractno;
    }

    public void setContractno(String contractno) {
        this.contractno = contractno;
    }

    public String getBorrowername() {
        return borrowername;
    }

    public void setBorrowername(String borrowername) {
        this.borrowername = borrowername;
    }

    public Double getApprovedprincipal() {
        return approvedprincipal;
    }

    public void setApprovedprincipal(Double approvedprincipal) {
        this.approvedprincipal = approvedprincipal;
    }

    public Double getApprovedinterest() {
        return approvedinterest;
    }

    public void setApprovedinterest(Double approvedinterest) {
        this.approvedinterest = approvedinterest;
    }

    public Double getApprovedodi() {
        return approvedodi;
    }

    public void setApprovedodi(Double approvedodi) {
        this.approvedodi = approvedodi;
    }

    public Double getApprovedcharge() {
        return approvedcharge;
    }

    public void setApprovedcharge(Double approvedcharge) {
        this.approvedcharge = approvedcharge;
    }

    public Double getApprovedtotal() {
        return approvedtotal;
    }

    public void setApprovedtotal(Double approvedtotal) {
        this.approvedtotal = approvedtotal;
    }

    public String getApproveddate() {
        return approveddate;
    }

    public void setApproveddate(String approveddate) {
        this.approveddate = approveddate;
    }

    public String getRequestdate() {
        return requestdate;
    }

    public void setRequestdate(String requestdate) {
        this.requestdate = requestdate;
    }

    public String getRequestime() {
        return requestime;
    }

    public void setRequestime(String requestime) {
        this.requestime = requestime;
    }

    public String getRequestuserid() {
        return requestuserid;
    }

    public void setRequestuserid(String requestuserid) {
        this.requestuserid = requestuserid;
    }

    public String getReqeustusername() {
        return reqeustusername;
    }

    public void setReqeustusername(String reqeustusername) {
        this.reqeustusername = reqeustusername;
    }

    public String getRequeststatus() {
        return requeststatus;
    }

    public void setRequeststatus(String requeststatus) {
        this.requeststatus = requeststatus;
    }

    public String getRequestwcsremark() {
        return requestwcsremark;
    }

    public void setRequestwcsremark(String requestwcsremark) {
        this.requestwcsremark = requestwcsremark;
    }

    public String getRequestcmsremark() {
        return requestcmsremark;
    }

    public void setRequestcmsremark(String requestcmsremark) {
        this.requestcmsremark = requestcmsremark;
    }

    public Double getPackageprincipal() {
        return packageprincipal;
    }

    public void setPackageprincipal(Double packageprincipal) {
        this.packageprincipal = packageprincipal;
    }

    public Double getPackageinterest() {
        return packageinterest;
    }

    public void setPackageinterest(Double packageinterest) {
        this.packageinterest = packageinterest;
    }

    public Double getPackagecharge() {
        return packagecharge;
    }

    public void setPackagecharge(Double packagecharge) {
        this.packagecharge = packagecharge;
    }

    public String getRequestpocessdate() {
        return requestpocessdate;
    }

    public void setRequestpocessdate(String requestpocessdate) {
        this.requestpocessdate = requestpocessdate;
    }

    public String getRequestpocesstime() {
        return requestpocesstime;
    }

    public void setRequestpocesstime(String requestpocesstime) {
        this.requestpocesstime = requestpocesstime;
    }
}
