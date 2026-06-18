package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CM_VISIT_ATTACHMENT")
public class VisitAttachment {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "TYP", nullable = false, length = 1)
    private String typ;

    @Column(name = "FILE_NAME", nullable = false, length = 50)
    private String fileName;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPLOAD_TIME", nullable = false)
    private Date uploadTime;

    @Column(name = "URL", length = 512)
    private String url;

    @Column(name = "VISIT_ID")
    private Long visitId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTyp() {
        return typ;
    }

    public void setTyp(String typ) {
        this.typ = typ;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Date getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(Date uploadTime) {
        this.uploadTime = uploadTime;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Long getVisitId() {
        return visitId;
    }

    public void setVisitId(Long visitId) {
        this.visitId = visitId;
    }
}
