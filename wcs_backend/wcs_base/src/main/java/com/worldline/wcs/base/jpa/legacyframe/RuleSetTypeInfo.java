package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "RM_RuleSet_Type")
public class RuleSetTypeInfo {

    @Id
    @Column(name = "SEQ")
    private String seq;

    @Column(name = "RULESET_NAME")
    private String ruleSetName;

    @Column(name = "DESCRIPTION")
    private String description;

    @Column(name = "DESCRIPTION_EN")
    private String descriptionEn;

    @Column(name = "CUR_RULESET_SEQ")
    private String curRuleSetSeq;

    @Column(name = "PRE_RULESET_SEQ")
    private String preRuleSetSeq;

    @Column(name = "SCRIPT_CONTENT")
    private String scriptContent;

    public String getRuleSetName() {
        return ruleSetName;
    }

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    public void setRuleSetName(String ruleSetName) {
        this.ruleSetName = ruleSetName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDescriptionEn() {
        return descriptionEn;
    }

    public void setDescriptionEn(String descriptionEn) {
        this.descriptionEn = descriptionEn;
    }

    public String getCurRuleSetSeq() {
        return curRuleSetSeq;
    }

    public void setCurRuleSetSeq(String curRuleSetSeq) {
        this.curRuleSetSeq = curRuleSetSeq;
    }

    public String getPreRuleSetSeq() {
        return preRuleSetSeq;
    }

    public void setPreRuleSetSeq(String preRuleSetSeq) {
        this.preRuleSetSeq = preRuleSetSeq;
    }

    public String getScriptContent() {
        return scriptContent;
    }

    public void setScriptContent(String scriptContent) {
        this.scriptContent = scriptContent;
    }
}
