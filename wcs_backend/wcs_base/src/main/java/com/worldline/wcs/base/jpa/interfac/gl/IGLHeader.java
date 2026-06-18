package com.worldline.wcs.base.jpa.interfac.gl;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_GL_HEAD")
public class IGLHeader {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "TRANS_DATE", nullable = false)
    private Date transDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "FILE_EXPORT_DATE", nullable = false)
    private Date fileExportDate;

    @Column(name = "LINE_COUNT")
    private Integer lineCount;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Date getTransDate() {
        return transDate;
    }

    public void setTransDate(Date transDate) {
        this.transDate = transDate;
    }

    public Date getFileExportDate() {
        return fileExportDate;
    }

    public void setFileExportDate(Date fileExportDate) {
        this.fileExportDate = fileExportDate;
    }

    public Integer getLineCount() {
        return lineCount;
    }

    public void setLineCount(Integer lineCount) {
        this.lineCount = lineCount;
    }
}
