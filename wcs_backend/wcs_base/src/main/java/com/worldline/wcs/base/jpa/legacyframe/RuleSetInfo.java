package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "RM_RULESET")
public class RuleSetInfo {

    /**
     * 新增时保持 seq 为 null，由 JPA 在 persist 时生成（勿再手写 UUID）。
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "rmRuleSetSeq")
    @SequenceGenerator(
            name = "rmRuleSetSeq",
            sequenceName = "HIBERNATE_SEQUENCE",
            allocationSize = 1)
    @Column(name = "SEQ")
    private String seq;

    @Column(name = "DEPLOY_METHOD")
    private String deployMethod;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "DEPLOY_TIME")
    private Date deployTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "PRE_DEPLOY_TIME")
    private Date preDeployTime;

    @Column(name = "MODIFY_USER")
    private String modifyUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFY_TIME")
    private Date modifyTime;

    @Column(name = "APPROVE_USER")
    private String approveUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "APPROVE_TIME")
    private Date approveTime;

    @Column(name = "RULESET_TYPE_SEQ")
    private String ruleSetType;

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    public String getDeployMethod() {
        return deployMethod;
    }

    public void setDeployMethod(String deployMethod) {
        this.deployMethod = deployMethod;
    }

    public Date getDeployTime() {
        return deployTime;
    }

    public void setDeployTime(Date deployTime) {
        this.deployTime = deployTime;
    }

    public Date getPreDeployTime() {
        return preDeployTime;
    }

    public void setPreDeployTime(Date preDeployTime) {
        this.preDeployTime = preDeployTime;
    }

    public String getModifyUser() {
        return modifyUser;
    }

    public void setModifyUser(String modifyUser) {
        this.modifyUser = modifyUser;
    }

    public Date getModifyTime() {
        return modifyTime;
    }

    public void setModifyTime(Date modifyTime) {
        this.modifyTime = modifyTime;
    }

    public String getApproveUser() {
        return approveUser;
    }

    public void setApproveUser(String approveUser) {
        this.approveUser = approveUser;
    }

    public Date getApproveTime() {
        return approveTime;
    }

    public void setApproveTime(Date approveTime) {
        this.approveTime = approveTime;
    }

    public String getRuleSetType() {
        return ruleSetType;
    }

    public void setRuleSetType(String ruleSetType) {
        this.ruleSetType = ruleSetType;
    }
}
