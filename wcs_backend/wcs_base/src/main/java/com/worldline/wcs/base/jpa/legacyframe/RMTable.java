package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "RM_TABLE")
public class RMTable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "rmTableSeq")
    @SequenceGenerator(name = "rmTableSeq", sequenceName = "HIBERNATE_SEQUENCE", allocationSize = 1)
    @Column(name = "SEQ")
    private String seq;

    @Column(name = "SORT_SEQ")
    private String sortSeq;

    @Column(name = "TABLE_NAME")
    private String tableName;

    @Column(name = "RULESET_SEQ")
    private String ruleSetInfo;

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    public String getSortSeq() {
        return sortSeq;
    }

    public void setSortSeq(String sortSeq) {
        this.sortSeq = sortSeq;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getRuleSetInfo() {
        return ruleSetInfo;
    }

    public void setRuleSetInfo(String ruleSetInfo) {
        this.ruleSetInfo = ruleSetInfo;
    }
}
