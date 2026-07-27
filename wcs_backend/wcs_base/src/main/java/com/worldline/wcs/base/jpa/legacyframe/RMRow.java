package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "RM_ROW")
public class RMRow {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "rmRowSeq")
    @SequenceGenerator(name = "rmRowSeq", sequenceName = "HIBERNATE_SEQUENCE", allocationSize = 1)
    @Column(name = "SEQ")
    private String seq;

    @Column(name = "SORT_SEQ")
    private String sortSeq;

    @Column(name = "TABLE_SEQ")
    private String table;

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

    public String getTable() {
        return table;
    }

    public void setTable(String table) {
        this.table = table;
    }
}
