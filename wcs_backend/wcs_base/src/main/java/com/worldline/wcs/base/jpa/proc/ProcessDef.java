package com.worldline.wcs.base.jpa.proc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "WF_PROC_DEF")
public class ProcessDef {

    @Id
    @Column(name = "PROC_DEF_KEY")
    private String procDefKey;

    @Column(name = "PROC_DEF_NAME_CN")
    private String procDefNameCn;

    @Column(name = "PROC_DEF_NAME_EN")
    private String procDefNameEn;

    @Column(name = "PROC_DEF_DESC")
    private String procDefDesc;

    @Column(name = "APPROVE_URL")
    private String approveUrl;

    public String getProcDefKey() {
        return procDefKey;
    }

    public void setProcDefKey(String procDefKey) {
        this.procDefKey = procDefKey;
    }

    public String getProcDefNameCn() {
        return procDefNameCn;
    }

    public void setProcDefNameCn(String procDefNameCn) {
        this.procDefNameCn = procDefNameCn;
    }

    public String getProcDefNameEn() {
        return procDefNameEn;
    }

    public void setProcDefNameEn(String procDefNameEn) {
        this.procDefNameEn = procDefNameEn;
    }

    public String getProcDefDesc() {
        return procDefDesc;
    }

    public void setProcDefDesc(String procDefDesc) {
        this.procDefDesc = procDefDesc;
    }

    public String getApproveUrl() {
        return approveUrl;
    }

    public void setApproveUrl(String approveUrl) {
        this.approveUrl = approveUrl;
    }
}
