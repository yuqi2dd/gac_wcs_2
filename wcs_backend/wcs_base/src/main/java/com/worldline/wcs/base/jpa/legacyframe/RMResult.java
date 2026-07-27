package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "RM_RESULT")
public class RMResult {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "rmResultSeq")
    @SequenceGenerator(name = "rmResultSeq", sequenceName = "HIBERNATE_SEQUENCE", allocationSize = 1)
    @Column(name = "SEQ")
    private String seq;

    @Column(name = "RS_KEY")
    private String key;

    @Column(name = "RS_VALUE")
    private String value;

    @Column(name = "ROW_SEQ")
    private String row;

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getRow() {
        return row;
    }

    public void setRow(String row) {
        this.row = row;
    }
}
