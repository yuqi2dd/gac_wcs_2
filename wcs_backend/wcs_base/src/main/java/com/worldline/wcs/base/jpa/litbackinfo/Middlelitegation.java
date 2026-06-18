package com.worldline.wcs.base.jpa.litbackinfo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@IdClass(MiddlelitegationId.class)
@Table(name = "MIDDLELITEGATION")
public class Middlelitegation {

    @Id
    @Column(name = "SEQNO")
    private Long seqno;

    @Id
    @Column(name = "CONTRACTNO", length = 20)
    private String contractno;

    @Column(name = "BPROLE", length = 10)
    private String bprole;

@Column(name = "PETITIONAMOUNT")
    private Double petitionamount;

    @Column(name = "REQUESTTYPE", length = 1)
    private String requesttype;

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

    @Column(name = "MESSAGE")
    private String message;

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

    public String getBprole() {
        return bprole;
    }

    public void setBprole(String bprole) {
        this.bprole = bprole;
    }

    public Double getPetitionamount() {
        return petitionamount;
    }

    public void setPetitionamount(Double petitionamount) {
        this.petitionamount = petitionamount;
    }

    public String getRequesttype() {
        return requesttype;
    }

    public void setRequesttype(String requesttype) {
        this.requesttype = requesttype;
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
