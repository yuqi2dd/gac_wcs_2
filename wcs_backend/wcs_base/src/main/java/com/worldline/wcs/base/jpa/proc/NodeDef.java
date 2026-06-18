package com.worldline.wcs.base.jpa.proc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "WF_NODE_DEF")
public class NodeDef {

    @Id
    @Column(name = "NODE_DEF_KEY")
    private String nodeDefKey;

    @Column(name = "NODE_DEF_NAME_CN")
    private String nodeDefNameCn;

    @Column(name = "NODE_DEF_NAME_EN")
    private String nodeDefNameEn;

    @Column(name = "NODE_SORT")
    private Integer nodeSort;

    @Column(name = "NODE_DEF_DESC")
    private String nodeDefDesc;

    @Column(name = "NODE_PRIVILEGE")
    private String nodePrivilege;

    @Column(name = "PROC_DEF_KEY")
    private String procDef;

    public String getNodeDefKey() {
        return nodeDefKey;
    }

    public void setNodeDefKey(String nodeDefKey) {
        this.nodeDefKey = nodeDefKey;
    }

    public String getNodeDefNameCn() {
        return nodeDefNameCn;
    }

    public void setNodeDefNameCn(String nodeDefNameCn) {
        this.nodeDefNameCn = nodeDefNameCn;
    }

    public String getNodeDefNameEn() {
        return nodeDefNameEn;
    }

    public void setNodeDefNameEn(String nodeDefNameEn) {
        this.nodeDefNameEn = nodeDefNameEn;
    }

    public Integer getNodeSort() {
        return nodeSort;
    }

    public void setNodeSort(Integer nodeSort) {
        this.nodeSort = nodeSort;
    }

    public String getNodeDefDesc() {
        return nodeDefDesc;
    }

    public void setNodeDefDesc(String nodeDefDesc) {
        this.nodeDefDesc = nodeDefDesc;
    }

    public String getNodePrivilege() {
        return nodePrivilege;
    }

    public void setNodePrivilege(String nodePrivilege) {
        this.nodePrivilege = nodePrivilege;
    }

    public String getProcDef() {
        return procDef;
    }

    public void setProcDef(String procDef) {
        this.procDef = procDef;
    }
}
