package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "RP_CALLING_STAT_QUERY_LOG")
public class CallingStatQueryLog {

    @Id
    @Column(name = "ID")
    private Integer id;

    @Column(name = "DBUSER_ID", length = 255)
    private String dbUserId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "QUERY_TIME")
    private Date queryTime;

    @Column(name = "QUERY_SQL")
    private String querySQL;

    @Column(name = "QUERY_RESULT")
    private String queryResult;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDbUserId() {
        return dbUserId;
    }

    public void setDbUserId(String dbUserId) {
        this.dbUserId = dbUserId;
    }

    public Date getQueryTime() {
        return queryTime;
    }

    public void setQueryTime(Date queryTime) {
        this.queryTime = queryTime;
    }

    public String getQuerySQL() {
        return querySQL;
    }

    public void setQuerySQL(String querySQL) {
        this.querySQL = querySQL;
    }

    public String getQueryResult() {
        return queryResult;
    }

    public void setQueryResult(String queryResult) {
        this.queryResult = queryResult;
    }
}
