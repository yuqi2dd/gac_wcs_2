package com.worldline.wcs.base.jpa.gl;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_GL_HEAD")
public class GlHead {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "RECORD_TYPE", length = 2)
    private String recordType;

    @Column(name = "FILECODE", length = 20)
    private String filecode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "TRANSACTION_DATE")
    private Date transactionDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "SYSTEM_DATE")
    private Date systemDate;

    @Column(name = "SYSTEM_TIME", length = 6)
    private String systemTime;

    @Column(name = "TOTAL_LINES_COUNT")
    private Integer totalLinesCount;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "FILE_EXPORT_DATE")
    private Date fileExportDate;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRecordType() {
        return recordType;
    }

    public void setRecordType(String recordType) {
        this.recordType = recordType;
    }

    public String getFilecode() {
        return filecode;
    }

    public void setFilecode(String filecode) {
        this.filecode = filecode;
    }

    public Date getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(Date transactionDate) {
        this.transactionDate = transactionDate;
    }

    public Date getSystemDate() {
        return systemDate;
    }

    public void setSystemDate(Date systemDate) {
        this.systemDate = systemDate;
    }

    public String getSystemTime() {
        return systemTime;
    }

    public void setSystemTime(String systemTime) {
        this.systemTime = systemTime;
    }

    public Integer getTotalLinesCount() {
        return totalLinesCount;
    }

    public void setTotalLinesCount(Integer totalLinesCount) {
        this.totalLinesCount = totalLinesCount;
    }

    public Date getFileExportDate() {
        return fileExportDate;
    }

    public void setFileExportDate(Date fileExportDate) {
        this.fileExportDate = fileExportDate;
    }
}
