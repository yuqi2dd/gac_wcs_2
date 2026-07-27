package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "RM_CONDITION")
public class RMCondition {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "rmConditionSeq")
    @SequenceGenerator(name = "rmConditionSeq", sequenceName = "HIBERNATE_SEQUENCE", allocationSize = 1)
    @Column(name = "SEQ")
    private String seq;

    @Column(name = "OPERATOR")
    private String operator;

    @Column(name = "CONDITION_VALUE")
    private String value;

    @Column(name = "ROW_SEQ")
    private String row;

    @Column(name = "CONDITION_DEF_SEQ")
    private String conditionDef;

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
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

    public String getConditionDef() {
        return conditionDef;
    }

    public void setConditionDef(String conditionDef) {
        this.conditionDef = conditionDef;
    }
}
