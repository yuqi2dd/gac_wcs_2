package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "PM_MATCH_FAILURE")
public class AgentMatchFailure {

    @Id
    @Column(name = "ID", length = 10)
    private String id;

    @Column(name = "AGENT_ID", length = 10)
    private String agentId;

    @Column(name = "FILE_NAME", length = 1024)
    private String fileName;

    @Column(name = "FILE_TYPE", length = 2)
    private String fileType;

    @Temporal(TemporalType.DATE)
    @Column(name = "IMPORT_DATE")
    private Date importDate;

    @Column(name = "CUST_NBR", length = 16)
    private String custNbr;

    @Column(name = "CUST_ID_NBR", length = 18)
    private String custIdNbr;

    @Column(name = "CUST_NAME", length = 30)
    private String custName;

    @Column(name = "REASON_CODE", length = 2)
    private String reasonCode;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public Date getImportDate() {
        return importDate;
    }

    public void setImportDate(Date importDate) {
        this.importDate = importDate;
    }

    public String getCustNbr() {
        return custNbr;
    }

    public void setCustNbr(String custNbr) {
        this.custNbr = custNbr;
    }

    public String getCustIdNbr() {
        return custIdNbr;
    }

    public void setCustIdNbr(String custIdNbr) {
        this.custIdNbr = custIdNbr;
    }

    public String getCustName() {
        return custName;
    }

    public void setCustName(String custName) {
        this.custName = custName;
    }

    public String getReasonCode() {
        return reasonCode;
    }

    public void setReasonCode(String reasonCode) {
        this.reasonCode = reasonCode;
    }
}
