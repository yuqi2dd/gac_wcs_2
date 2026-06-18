package com.worldline.wcs.base.jpa.legacycss;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CM_ATTACHMENT")
public class Attachment {

    @Id
    @Column(name = "ATMT_ID", length = 32)
    private String atmtId;

    @Column(name = "ATMT_TYPE", nullable = false, length = 4)
    private String atmtType;

    @Column(name = "UPLOAD_USER_ID", nullable = false)
    private String uploadUserId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPLOAD_TIME", nullable = false)
    private Date uploadTime;

    @Column(name = "UPLOAD_POSITION", nullable = false, length = 10)
    private String uploadPosition;

    @Column(name = "FILE_LOCATION", nullable = false, length = 200)
    private String fileLocation;

    @Column(name = "FILE_NAME", nullable = false, length = 200)
    private String fileName;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "REAL_NAME", length = 256)
    private String realName;

    @Column(name = "CONTRACT_NO")
    private String contractNo;

    public String getAtmtId() {
        return atmtId;
    }

    public void setAtmtId(String atmtId) {
        this.atmtId = atmtId;
    }

    public String getAtmtType() {
        return atmtType;
    }

    public void setAtmtType(String atmtType) {
        this.atmtType = atmtType;
    }

    public String getUploadUserId() {
        return uploadUserId;
    }

    public void setUploadUserId(String uploadUserId) {
        this.uploadUserId = uploadUserId;
    }

    public Date getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(Date uploadTime) {
        this.uploadTime = uploadTime;
    }

    public String getUploadPosition() {
        return uploadPosition;
    }

    public void setUploadPosition(String uploadPosition) {
        this.uploadPosition = uploadPosition;
    }

    public String getFileLocation() {
        return fileLocation;
    }

    public void setFileLocation(String fileLocation) {
        this.fileLocation = fileLocation;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }
}
