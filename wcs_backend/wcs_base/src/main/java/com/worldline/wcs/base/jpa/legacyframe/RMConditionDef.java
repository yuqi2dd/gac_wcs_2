package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "RM_CONDITION_DEF")
public class RMConditionDef {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "rmConditionDefSeq")
    @SequenceGenerator(name = "rmConditionDefSeq", sequenceName = "HIBERNATE_SEQUENCE", allocationSize = 1)
    @Column(name = "SEQ")
    private String seq;

    @Column(name = "SORT_SEQ")
    private String sortSeq;

    @Column(name = "ENTITY_KEY")
    private String entityKey;

    @Column(name = "ATTRIBUTE_KEY")
    private String attributeKey;

    @Column(name = "Table_SEQ")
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

    public String getEntityKey() {
        return entityKey;
    }

    public void setEntityKey(String entityKey) {
        this.entityKey = entityKey;
    }

    public String getAttributeKey() {
        return attributeKey;
    }

    public void setAttributeKey(String attributeKey) {
        this.attributeKey = attributeKey;
    }

    public String getTable() {
        return table;
    }

    public void setTable(String table) {
        this.table = table;
    }
}
